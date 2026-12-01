package com.music.controller;

import com.music.service.ITranscodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;

@RestController
@Slf4j
@RequestMapping("/transcode")
public class TranscodeController {

    @Resource
    private ITranscodeService transcodeService;

    /**
     * 音频转码接口
     * @param file 源音频文件（FormData格式）
     * @param fromFormat 源格式（如mp3/wav）
     * @param toFormat 目标格式（如mp3/wav）
     * @return 转码后的文件名
     */
    @PostMapping("/audio")
    public String transcodeAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam("fromFormat") String fromFormat,
            @RequestParam("toFormat") String toFormat) {
        try {
            // 调用service层转码
            String fileName = transcodeService.transcodeAudio(file, fromFormat, toFormat);
            log.info("音频转码成功，转码后文件名：{}", fileName);
            return fileName;
        } catch (Exception e) {
            log.error("音频转码失败：", e);
            throw new RuntimeException("音频转码失败：" + e.getMessage());
        }
    }

    /**
     * 下载转码后的文件接口
     * @param filename 转码后的文件名
     * @param response HTTP响应
     */
    @GetMapping("/download")
    public void downloadTranscodedFile(
            @RequestParam("filename") String filename,
            HttpServletResponse response) {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            // 读取转码后的文件
            inputStream = transcodeService.getTranscodedFile(filename);
            if (inputStream == null) {
                throw new RuntimeException("文件不存在或已过期");
            }

            // 设置下载响应头
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(filename, "UTF-8"));

            // 获取输出流
            outputStream = response.getOutputStream();

            // 流拷贝
            byte[] buffer = new byte[1024 * 1024];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();

        } catch (Exception e) {
            log.error("下载转码文件失败：", e);
            throw new RuntimeException("下载转码文件失败：" + e.getMessage());

        } finally {
            // 先关输出流，再关输入流
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("流关闭失败", e);
            }
        }
    }
}
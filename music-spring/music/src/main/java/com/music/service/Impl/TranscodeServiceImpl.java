package com.music.service.impl;

import com.music.service.ITranscodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ws.schild.jave.Encoder;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.encode.AudioAttributes;
import ws.schild.jave.encode.EncodingAttributes;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Slf4j
public class TranscodeServiceImpl implements ITranscodeService {

    // 转码文件临时存储目录
    private static final String TRANSCODE_DIR = System.getProperty("user.dir") + "/transcode/";

    // 初始化目录
    static {
        File dir = new File(TRANSCODE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }


    //只写了mp3  -->  wav
    @Override
    public String transcodeAudio(MultipartFile file, String fromFormat, String toFormat) throws Exception {
        // 1. 校验参数
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        if (!fromFormat.equalsIgnoreCase("mp3") && !fromFormat.equalsIgnoreCase("wav")) {
            throw new RuntimeException("暂不支持的源格式：" + fromFormat);
        }
        if (!toFormat.equalsIgnoreCase("mp3") && !toFormat.equalsIgnoreCase("wav")) {
            throw new RuntimeException("暂不支持的目标格式：" + toFormat);
        }

        // 生成临时文件
        String sourceFileName = UUID.randomUUID() + "." + fromFormat;
        File sourceFile = new File(TRANSCODE_DIR + sourceFileName);
        file.transferTo(sourceFile);

        //生成转码后的文件名
        String targetFileName = UUID.randomUUID() + "." + toFormat;
        File targetFile = new File(TRANSCODE_DIR + targetFileName);

        // 配置参数
        AudioAttributes audio = new AudioAttributes();
        audio.setCodec(toFormat.equalsIgnoreCase("mp3") ? "libmp3lame" : "pcm_s16le");
        audio.setBitRate(128000); // 128kbps
        audio.setChannels(2);
        audio.setSamplingRate(44100);

        EncodingAttributes attrs = new EncodingAttributes();
        attrs.setOutputFormat(toFormat);
        attrs.setAudioAttributes(audio);

        // 5. 执行转码
        Encoder encoder = new Encoder();
        encoder.encode(new MultimediaObject(sourceFile), targetFile, attrs);

        // 6. 删除源临时文件（可选，节省空间）
        sourceFile.delete();

        return targetFileName;
    }

    @Override
    public InputStream getTranscodedFile(String filename) {
        try {
            Path filePath = Paths.get(TRANSCODE_DIR + filename);
            if (!Files.exists(filePath)) {
                return null;
            }
            return Files.newInputStream(filePath);
        } catch (IOException e) {
            log.error("读取转码文件失败：", e);
            return null;
        }
    }
}
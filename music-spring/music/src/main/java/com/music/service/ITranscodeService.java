package com.music.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface ITranscodeService {
    /**
     * 音频转码
     * @param file 源文件
     * @param fromFormat 源格式
     * @param toFormat 目标格式
     * @return 转码后的文件名
     * @throws Exception 转码异常
     */
    String transcodeAudio(MultipartFile file, String fromFormat, String toFormat) throws Exception;

    /**
     * 获取转码后的文件流
     * @param filename 转码后的文件名
     * @return 文件输入流
     */
    InputStream getTranscodedFile(String filename);
}
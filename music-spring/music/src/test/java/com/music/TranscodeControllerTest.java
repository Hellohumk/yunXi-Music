package com.music;

import com.music.service.ITranscodeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.File;
import java.nio.file.Files;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TranscodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ITranscodeService transcodeService;

    private static final String TEST_MP3_PATH = "test.mp3"; // 把你的测试MP3放在项目根目录

    // ====================== 测试1：音频转码 ======================
    @Test
    public void testTranscodeAudio() throws Exception {
        // 1. 读取测试文件
        File file = new File(TEST_MP3_PATH);
        byte[] content = Files.readAllBytes(file.toPath());

        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.mp3",
                "audio/mpeg",
                content
        );

        // 2. 调用转码接口
        MvcResult result = mockMvc.perform(multipart("/transcode/audio")
                        .file(multipartFile)
                        .param("fromFormat", "mp3")
                        .param("toFormat", "wav"))
                .andExpect(status().isOk())
                .andReturn();

        // 3. 获取返回的UUID文件名
        String filename = result.getResponse().getContentAsString();
        System.out.println("转码成功，返回文件名：" + filename);
    }

    // ====================== 测试2：下载转码后的文件 ======================
    @Test
    public void testDownloadFile() throws Exception {
        // 先转码拿到文件名
        File file = new File(TEST_MP3_PATH);
        byte[] content = Files.readAllBytes(file.toPath());
        MockMultipartFile multipartFile = new MockMultipartFile("file", "test.mp3", "audio/mpeg", content);
        String filename = transcodeService.transcodeAudio(multipartFile, "mp3", "wav");

        // 调用下载接口
        mockMvc.perform(get("/transcode/download")
                        .param("filename", filename))
                .andExpect(status().isOk());

        System.out.println("文件下载成功：" + filename);
    }
}
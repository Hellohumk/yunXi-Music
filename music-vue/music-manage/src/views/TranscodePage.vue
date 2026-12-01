<template>
  <div class="container">
    <div class="transcode-container">
      <h2>音频转码</h2>
      
      <el-form label-width="120px">
        <!-- 文件上传 -->
        <el-form-item label="选择文件">
          <el-upload
            class="upload-demo"
            :auto-upload="false"
            :on-change="handleFileChange"
            :show-file-list="true"
            accept=".mp3,.wav,.aac,.flac,.ogg,.wma"
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传 MP3、WAV、AAC、FLAC、OGG、WMA 格式的音频文件
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <!-- 格式选择 -->
        <el-form-item label="转码设置">
          <div class="format-selector">
            <el-select v-model="fromFormat" placeholder="从格式" class="format-select">
              <el-option v-for="format in formats" :key="format.value" :label="format.label" :value="format.value"></el-option>
            </el-select>
            <span class="arrow">→</span>
            <el-select v-model="toFormat" placeholder="到格式" class="format-select">
              <el-option v-for="format in formats" :key="format.value" :label="format.label" :value="format.value"></el-option>
            </el-select>
          </div>
        </el-form-item>
        
        <!-- 转码按钮 -->
        <el-form-item>
          <el-button type="primary" @click="transcode" :disabled="!selectedFile || !fromFormat || !toFormat">开始转码</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 转码状态 -->
      <div v-if="transcoding" class="transcoding-status">
        <el-progress :percentage="progress" :status="progressStatus"></el-progress>
        <p>{{ statusMessage }}</p>
      </div>
      
      <!-- 转码结果 -->
      <div v-if="transcodeResult" class="transcode-result">
        <el-alert
          :title="transcodeResult.success ? '转码成功' : '转码失败'"
          :type="transcodeResult.success ? 'success' : 'error'"
          show-icon
        >
          <template #default>
            <div v-if="transcodeResult.success">
              <p>转码后的文件：{{ transcodeResult.filename }}</p>
              <el-button type="primary" @click="downloadFile">下载文件</el-button>
            </div>
            <div v-else>
              <p>错误信息：{{ transcodeResult.message }}</p>
            </div>
          </template>
        </el-alert>
      </div>
      
      <!-- 格式说明 -->
      <div class="format-info">
        <h3>格式说明</h3>
        <el-table :data="formatInfo" border style="width: 100%">
          <el-table-column prop="format" label="格式" width="100"></el-table-column>
          <el-table-column prop="usage" label="适用场景"></el-table-column>
          <el-table-column prop="features" label="特点"></el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, reactive } from "vue";
import { HttpManager } from "@/api";

export default defineComponent({
  setup() {
    // 文件上传相关
    const selectedFile = ref(null);
    const handleFileChange = (file) => {
      selectedFile.value = file.raw;
      // 自动检测文件格式
      const fileName = file.name;
      const fileExtension = fileName.split('.').pop().toLowerCase();
      fromFormat.value = fileExtension;
    };
    
    // 格式选择相关
    const formats = [
      { label: 'MP3', value: 'mp3' },
      { label: 'WAV', value: 'wav' },
      { label: 'AAC', value: 'aac' },
      { label: 'FLAC', value: 'flac' },
      { label: 'OGG', value: 'ogg' },
      { label: 'WMA', value: 'wma' }
    ];
    const fromFormat = ref('');
    const toFormat = ref('');
    
    // 转码状态相关
    const transcoding = ref(false);
    const progress = ref(0);
    const progressStatus = ref('');
    const statusMessage = ref('');
    const transcodeResult = ref(null);
    
    // 转码功能
    const transcode = async () => {
      if (!selectedFile.value || !fromFormat.value || !toFormat.value) {
        return;
      }
      
      transcoding.value = true;
      progress.value = 0;
      statusMessage.value = '准备转码...';
      
      // 显示转码进度
      const interval = setInterval(() => {
        if (progress.value < 90) {
          progress.value += 10;
          if (progress.value < 30) {
            statusMessage.value = '正在上传文件...';
          } else if (progress.value < 60) {
            statusMessage.value = '正在分析文件...';
          } else {
            statusMessage.value = '正在转码...';
          }
        }
      }, 1000);
      
      try {
        const formData = new FormData();
        formData.append('file', selectedFile.value);
        formData.append('fromFormat', fromFormat.value);
        formData.append('toFormat', toFormat.value);
        
        const result = await HttpManager.transcodeAudio(formData);
        clearInterval(interval);
        progress.value = 100;
        progressStatus.value = 'success';
        statusMessage.value = '转码完成';
        
        if (result && result !== 'null' && result !== null) {
          transcoding.value = false;
          transcodeResult.value = {
            success: true,
            filename: result
          };
        } else {
          transcoding.value = false;
          transcodeResult.value = {
            success: false,
            message: '转码失败，未生成文件'
          };
        }
      } catch (error) {
        clearInterval(interval);
        console.error('转码失败:', error);
        transcoding.value = false;
        transcodeResult.value = {
          success: false,
          message: '转码失败，请重试'
        };
      }
    };
    
    // 下载文件
    const downloadFile = () => {
      if (transcodeResult.value && transcodeResult.value.filename) {
        window.open(HttpManager.attachImageUrl(`/transcode/download?filename=${transcodeResult.value.filename}`), '_blank');
      }
    };
    
    // 格式说明数据
    const formatInfo = [
      { format: 'MP3', usage: '通用音频存储，流媒体播放', features: '兼容性强，压缩率高，文件体积小，解码速度快' },
      { format: 'WAV', usage: '音频编辑，专业音频处理', features: '音质无损，编码简单，支持采样率和位深' },
      { format: 'AAC', usage: '流媒体音频，苹果生态', features: '同码率音质优于MP3，压缩效率高，兼容性好' },
      { format: 'FLAC', usage: '高质量音频归档，无损存储', features: '音质与原始音频完全一致，开源免费' },
      { format: 'OGG', usage: '开源流媒体', features: '开源免费，压缩效率高，支持多声道和可变比特率' },
      { format: 'WMA', usage: '早期Windows平台音频', features: '微软生态系统兼容好，支持数字版权管理（DRM）' }
    ];
    
    return {
      selectedFile,
      handleFileChange,
      formats,
      fromFormat,
      toFormat,
      transcoding,
      progress,
      progressStatus,
      statusMessage,
      transcodeResult,
      transcode,
      downloadFile,
      formatInfo
    };
  }
});
</script>

<style scoped>
.transcode-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.format-selector {
  display: flex;
  align-items: center;
  gap: 20px;
}

.format-select {
  width: 150px;
}

.arrow {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}

.transcoding-status {
  margin-top: 20px;
  padding: 20px;
  background: #ecf5ff;
  border-radius: 4px;
}

.transcode-result {
  margin-top: 20px;
}

.format-info {
  margin-top: 40px;
}

.format-info h3 {
  margin-bottom: 15px;
  color: #303133;
}
</style>
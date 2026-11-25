<template>
  <div class="image-upload">
    <el-upload
      :action="uploadUrl"
      :headers="headers"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="onSuccess"
      :on-error="onError"
      accept="image/jpeg,image/png,image/jpg"
    >
      <div v-if="imageUrl" class="preview-wrap">
        <img :src="imageUrl" class="preview-image" />
        <div class="preview-mask">
          <el-icon><Plus /></el-icon>
          <span>更换图片</span>
        </div>
      </div>
      <div v-else class="upload-placeholder">
        <el-icon :size="32"><Plus /></el-icon>
        <span>上传图片</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getImageUrl } from '@/utils'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const uploadUrl = '/api/file/upload'
const headers = computed(() => ({
  Authorization: localStorage.getItem('token') || ''
}))

const imageUrl = computed(() => getImageUrl(props.modelValue))

function beforeUpload(file) {
  const isImage = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG 格式图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

function onSuccess(res) {
  if (res.code === 200) {
    emit('update:modelValue', res.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

function onError() {
  ElMessage.error('上传失败')
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}
.preview-wrap {
  position: relative;
  width: 148px;
  height: 148px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}
.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.preview-mask {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
}
.preview-wrap:hover .preview-mask {
  opacity: 1;
}
.upload-placeholder {
  width: 148px;
  height: 148px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  cursor: pointer;
  transition: border-color 0.3s;
}
.upload-placeholder:hover {
  border-color: var(--primary-light);
  color: var(--primary-light);
}
.upload-placeholder span {
  margin-top: 8px;
  font-size: 13px;
}
</style>

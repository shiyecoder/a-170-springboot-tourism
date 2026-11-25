<template>
  <div class="page-card guide-page">
    <div class="ai-card-header guide">
      <el-icon :size="24"><Compass /></el-icon>
      <h3>AI导游讲解</h3>
    </div>
    <el-form label-position="top" class="form-body">
      <el-form-item label="景点名称">
        <el-input v-model="form.scenicName" placeholder="如：承德避暑山庄" />
      </el-form-item>
      <el-form-item label="所在城市">
        <el-input v-model="form.city" placeholder="如：承德" />
      </el-form-item>
      <el-form-item label="行程天数">
        <el-input v-model="form.days" placeholder="如：2" />
      </el-form-item>
      <el-button type="success" :loading="loading" @click="submit" style="width:100%">生成讲解</el-button>
    </el-form>
    <div class="ai-result" v-if="result" v-html="formatResult(result)" />
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { guideStream } from '@/api/ai'

const form = reactive({ scenicName: '', city: '', days: '1' })
const result = ref('')
const loading = ref(false)

function formatResult(text) {
  return text?.replace(/\n/g, '<br/>')?.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>') || ''
}

async function submit() {
  if (!form.scenicName) return ElMessage.warning('请输入景点名称')
  loading.value = true
  result.value = ''
  try {
    await guideStream(form, {
      onChunk: (chunk) => {
        result.value += chunk
      },
      onError: (msg) => {
        result.value = msg || '抱歉，讲解生成失败，请稍后再试。'
      }
    })
    if (!result.value) result.value = '抱歉，暂时没有生成内容，请稍后再试。'
  } catch {
    result.value = '抱歉，讲解生成失败，请稍后再试。'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.guide-page { overflow: hidden; }
.ai-card-header { padding: 16px 20px; color: #fff; display: flex; align-items: center; gap: 10px; }
.guide { background: linear-gradient(135deg, #27ae60, #2ecc71); }
.form-body { padding: 16px; }
.ai-result {
  padding: 16px;
  background: #f8f9fa;
  margin: 0 16px 16px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.7;
  min-height: 120px;
}
</style>

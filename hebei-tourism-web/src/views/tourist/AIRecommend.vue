<template>
  <div class="page-card recommend-page">
    <div class="ai-card-header recommend">
      <el-icon :size="24"><Star /></el-icon>
      <h3>智能推荐</h3>
    </div>
    <el-form label-position="top" class="form-body">
      <el-form-item label="旅行偏好">
        <el-input v-model="form.preferences" placeholder="如：自然风光、历史古迹..." />
      </el-form-item>
      <el-form-item label="出游天数">
        <el-input v-model="form.days" placeholder="如：3" />
      </el-form-item>
      <el-form-item label="预算(元)">
        <el-input v-model="form.budget" placeholder="如：3000" />
      </el-form-item>
      <el-button type="primary" :loading="loading || planSaving" @click="submit" style="width:100%">
        {{ planSaving ? '正在生成并保存行程...' : '获取推荐' }}
      </el-button>
    </el-form>
    <div class="ai-result" v-if="result" v-html="formatResult(result)" />
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { recommendationStream, autoCreatePlanByRecommendation } from '@/api/ai'

const form = reactive({ preferences: '', days: '', budget: '' })
const result = ref('')
const loading = ref(false)
const planSaving = ref(false)

function formatResult(text) {
  return text?.replace(/\n/g, '<br/>')?.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>') || ''
}

async function submit() {
  if (!form.preferences) return ElMessage.warning('请输入旅行偏好')
  loading.value = true
  result.value = ''
  try {
    await recommendationStream(form, {
      onChunk: (chunk) => {
        result.value += chunk
      },
      onError: (msg) => {
        result.value = msg || '抱歉，推荐生成失败，请稍后再试。'
      }
    })
    if (!result.value) result.value = '抱歉，暂时没有生成内容，请稍后再试。'
    if (result.value) {
      planSaving.value = true
      try {
        const saveRes = await autoCreatePlanByRecommendation({
          preferences: form.preferences,
          days: form.days || '3',
          budget: form.budget || '',
          recommendation: result.value
        })
        ElMessage.success(`已自动生成行程：${saveRes.data?.name || 'AI行程'}`)
      } catch {
        ElMessage.warning('推荐已生成，但自动保存行程失败，可稍后重试')
      } finally {
        planSaving.value = false
      }
    }
  } catch {
    result.value = '抱歉，推荐生成失败，请稍后再试。'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.recommend-page { overflow: hidden; }
.ai-card-header { padding: 16px 20px; color: #fff; display: flex; align-items: center; gap: 10px; }
.recommend { background: linear-gradient(135deg, #1a5276, #2980b9); }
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
.recommend-page :deep(.el-loading-mask) {
  border-radius: 8px;
}
</style>

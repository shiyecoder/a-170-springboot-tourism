<template>
  <div class="news-edit">
    <div class="page-card">
      <h2 class="page-title">{{ isEdit ? '编辑资讯' : '发布资讯' }}</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" style="max-width:800px">
        <el-form-item label="封面图">
          <ImageUpload v-model="form.coverImage" />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width:100%">
            <el-option label="政策" value="POLICY" />
            <el-option label="活动" value="EVENT" />
            <el-option label="攻略" value="GUIDE" />
            <el-option label="非遗" value="HERITAGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" rows="2" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" rows="12" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
          <el-button @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getNewsDetail, addNews, updateNews } from '@/api/news'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const saving = ref(false)
const isEdit = computed(() => !!route.params.id)
const form = reactive({ id: null, title: '', category: 'GUIDE', summary: '', content: '', coverImage: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

onMounted(async () => {
  if (route.params.id) {
    const res = await getNewsDetail(route.params.id)
    Object.assign(form, res.data)
  }
})

async function submitForm() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (isEdit.value) await updateNews(form)
    else await addNews(form)
    ElMessage.success('保存成功')
    router.push('/admin/news')
  } finally { saving.value = false }
}
</script>

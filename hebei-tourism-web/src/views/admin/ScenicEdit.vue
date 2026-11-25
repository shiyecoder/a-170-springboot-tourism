<template>
  <div class="scenic-edit">
    <div class="page-card">
      <h2 class="page-title">{{ isEdit ? '编辑景点' : '新增景点' }}</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:800px">
        <el-form-item label="封面图">
          <ImageUpload v-model="form.coverImage" />
        </el-form-item>
        <el-form-item label="景点名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="等级" prop="level">
          <el-select v-model="form.level" style="width:100%">
            <el-option label="5A" value="5A" />
            <el-option label="4A" value="4A" />
            <el-option label="3A" value="3A" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属城市" prop="city">
          <el-select v-model="form.city" style="width:100%">
            <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="开放时间">
          <el-input v-model="form.openTime" placeholder="如：08:00-18:00" />
        </el-form-item>
        <el-form-item label="门票价格">
          <el-input-number v-model="form.ticketPrice" :min="0" :precision="2" style="width:200px" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" rows="4" />
        </el-form-item>
        <el-form-item label="详细介绍">
          <el-input v-model="form.detail" type="textarea" rows="8" />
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
import { getScenicDetail, addScenic, updateScenic } from '@/api/scenic'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const saving = ref(false)
const isEdit = computed(() => !!route.params.id)
const cities = ['石家庄', '承德', '秦皇岛', '保定', '张家口', '唐山', '邯郸', '邢台', '廊坊', '沧州', '衡水']

const form = reactive({
  id: null, name: '', level: '4A', city: '', address: '', openTime: '',
  ticketPrice: 0, description: '', detail: '', coverImage: ''
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  city: [{ required: true, message: '请选择城市', trigger: 'change' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  description: [{ required: true, message: '请输入简介', trigger: 'blur' }]
}

onMounted(async () => {
  if (route.params.id) {
    const res = await getScenicDetail(route.params.id)
    const data = res.data || {}
    Object.assign(form, {
      id: data.id ?? null,
      name: data.name || '',
      level: data.level || '4A',
      city: data.city || '',
      address: data.location || '',
      openTime: data.openTime || '',
      ticketPrice: data.ticketPrice ?? 0,
      description: data.description || '',
      detail: data.detail || '',
      coverImage: data.coverImage || ''
    })
  }
})

async function submitForm() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      id: form.id,
      name: form.name,
      level: form.level,
      city: form.city,
      location: form.address,
      openTime: form.openTime,
      ticketPrice: form.ticketPrice,
      description: form.description,
      detail: form.detail,
      coverImage: form.coverImage
    }
    if (isEdit.value) await updateScenic(payload)
    else await addScenic(payload)
    ElMessage.success('保存成功')
    router.push('/admin/scenic')
  } finally { saving.value = false }
}
</script>

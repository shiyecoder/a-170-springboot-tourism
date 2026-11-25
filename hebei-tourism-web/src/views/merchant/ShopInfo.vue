<template>
  <div class="shop-info">
    <div class="page-card">
      <h2 class="page-title">店铺信息</h2>
      <el-alert v-if="info.auditStatus === 'PENDING'" type="warning" :closable="false" title="店铺信息正在审核中，请耐心等待" style="margin-bottom:16px" />
      <el-alert v-if="info.auditStatus === 'REJECTED'" type="error" :closable="false" :title="'审核未通过：' + (info.rejectReason || '')" style="margin-bottom:16px" />

      <el-form :model="info" label-width="100px" style="max-width:700px">
        <el-form-item label="店铺封面">
          <ImageUpload v-model="info.coverImage" />
        </el-form-item>
        <el-form-item label="店铺名称">
          <el-input v-model="info.shopName" />
        </el-form-item>
        <el-form-item label="经营类型">
          <el-select v-model="info.businessType" disabled style="width:100%">
            <el-option label="景点" value="SCENIC" />
            <el-option label="住宿" value="HOTEL" />
            <el-option label="餐饮" value="RESTAURANT" />
          </el-select>
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="info.description" type="textarea" rows="4" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="info.businessHours" placeholder="如：08:00-18:00" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="info.contact" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="info.address" />
        </el-form-item>
        <el-form-item label="所在城市">
          <el-input v-model="info.city" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="saveInfo">保存修改</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantInfo, updateMerchantInfo } from '@/api/merchant'
import ImageUpload from '@/components/ImageUpload.vue'

const saving = ref(false)
const info = reactive({
  id: null, shopName: '', businessType: '', description: '', businessHours: '',
  contact: '', address: '', city: '', coverImage: '', auditStatus: '', rejectReason: ''
})

onMounted(async () => {
  const res = await getMerchantInfo()
  if (res.data) Object.assign(info, res.data)
})

async function saveInfo() {
  saving.value = true
  try {
    await updateMerchantInfo(info)
    ElMessage.success('保存成功')
  } finally { saving.value = false }
}
</script>

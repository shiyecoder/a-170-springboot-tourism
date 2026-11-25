<template>
  <div class="product-edit">
    <div class="page-card">
      <h2 class="page-title">{{ isEdit ? '编辑产品' : '添加产品' }}</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:700px">
        <el-form-item label="产品封面">
          <ImageUpload v-model="form.coverImage" />
        </el-form-item>
        <el-form-item label="产品名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="产品类型" prop="type">
          <el-select v-model="form.type" style="width:100%">
            <el-option label="门票" value="TICKET" />
            <el-option label="房型" value="ROOM" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width:200px" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width:200px" />
        </el-form-item>
        <el-form-item label="规格信息">
          <el-input v-model="form.spec" placeholder="如：成人票/大床房" />
        </el-form-item>
        <el-form-item label="使用规则">
          <el-input v-model="form.rules" type="textarea" rows="3" placeholder="购买须知、使用规则等" />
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
import { getProductDetail, addProduct, updateProduct } from '@/api/product'
import { getMerchantInfo } from '@/api/merchant'
import ImageUpload from '@/components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const saving = ref(false)
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null, merchantId: null, name: '', type: 'TICKET', price: 0, stock: 0,
  spec: '', rules: '', coverImage: ''
})

const rules = {
  name: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格' }],
  stock: [{ required: true, message: '请输入库存' }]
}

onMounted(async () => {
  const mRes = await getMerchantInfo()
  form.merchantId = mRes.data?.id

  if (route.params.id) {
    const res = await getProductDetail(route.params.id)
    Object.assign(form, res.data)
  }
})

async function submitForm() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (isEdit.value) {
      await updateProduct(form)
    } else {
      await addProduct(form)
    }
    ElMessage.success('保存成功')
    router.push('/merchant/products')
  } finally { saving.value = false }
}
</script>

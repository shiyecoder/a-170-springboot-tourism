<template>
  <div class="order-create">
    <div class="page-card" v-if="product">
      <h2 class="page-title">确认订单</h2>
      <div class="product-info">
        <img :src="getImageUrl(product.coverImage)" class="product-img" />
        <div class="product-detail">
          <h3>{{ product.name }}</h3>
          <el-tag>{{ product.type === 'TICKET' ? '门票' : '房型' }}</el-tag>
          <div class="price">¥{{ product.price }}</div>
          <p v-if="product.spec">规格：{{ product.spec }}</p>
        </div>
      </div>

      <el-divider />

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" :max="product.stock" />
          <span class="stock-tip">库存：{{ product.stock }}</span>
        </el-form-item>
        <el-form-item v-if="product.type === 'TICKET'" label="游玩日期" prop="visitDate">
          <el-date-picker v-model="form.visitDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD"
            :disabled-date="d => d.getTime() < Date.now() - 86400000" />
        </el-form-item>
        <el-form-item v-if="product.type === 'ROOM'" label="入住日期" prop="checkInDate">
          <el-date-picker v-model="form.checkInDate" type="date" placeholder="入住日期" value-format="YYYY-MM-DD"
            :disabled-date="d => d.getTime() < Date.now() - 86400000" />
        </el-form-item>
        <el-form-item v-if="product.type === 'ROOM'" label="离店日期" prop="checkOutDate">
          <el-date-picker v-model="form.checkOutDate" type="date" placeholder="离店日期" value-format="YYYY-MM-DD"
            :disabled-date="d => d.getTime() < Date.now()" />
        </el-form-item>
        <el-form-item v-if="product.type === 'ROOM'" label="入住人数" prop="guestCount">
          <el-input-number v-model="form.guestCount" :min="1" :max="10" />
        </el-form-item>

        <el-divider />
        <div class="total-row">
          <span>合计：</span>
          <span class="total-price">¥{{ totalPrice }}</span>
        </div>

        <div style="text-align:right;margin-top:20px">
          <el-button @click="$router.back()">返回</el-button>
          <el-button type="primary" :loading="loading" @click="submitOrder">提交订单</el-button>
        </div>
      </el-form>
    </div>
    <el-dialog v-model="payVisible" title="订单支付" width="460px" append-to-body>
      <div class="pay-summary" v-if="currentOrder">
        <div>订单号：{{ currentOrder.orderNo }}</div>
        <div class="pay-amount">支付金额：¥{{ currentOrder.totalPrice }}</div>
      </div>
      <el-form label-width="90px">
        <el-form-item label="支付方式">
          <el-radio-group v-model="payMethod">
            <el-radio label="ALIPAY">支付宝</el-radio>
            <el-radio label="WECHAT">微信支付</el-radio>
            <el-radio label="BANK">银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false; router.push('/my/orders')">稍后支付</el-button>
        <el-button type="primary" :loading="paying" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
import { createOrder, payOrder } from '@/api/order'
import { getImageUrl } from '@/utils'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const product = ref(null)
const payVisible = ref(false)
const paying = ref(false)
const payMethod = ref('ALIPAY')
const currentOrder = ref(null)

const form = reactive({
  quantity: 1, visitDate: '', checkInDate: '', checkOutDate: '', guestCount: 1
})

const rules = {
  quantity: [{ required: true, message: '请输入数量' }],
  visitDate: [{ required: true, message: '请选择游玩日期', trigger: 'change' }],
  checkInDate: [{ required: true, message: '请选择入住日期', trigger: 'change' }],
  checkOutDate: [{ required: true, message: '请选择离店日期', trigger: 'change' }]
}

const totalPrice = computed(() => {
  if (!product.value) return '0.00'
  return (product.value.price * form.quantity).toFixed(2)
})

onMounted(async () => {
  const pid = route.query.productId
  if (!pid) { ElMessage.error('缺少产品信息'); router.back(); return }
  const res = await getProductDetail(pid)
  product.value = res.data
})

async function submitOrder() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = {
      productId: product.value.id,
      merchantId: product.value.merchantId,
      productName: product.value.name,
      productType: product.value.type,
      quantity: form.quantity,
      totalPrice: totalPrice.value,
      visitDate: form.visitDate || null,
      checkInDate: form.checkInDate || null,
      checkOutDate: form.checkOutDate || null,
      guestCount: form.guestCount
    }
    const res = await createOrder(data)
    currentOrder.value = res.data
    payMethod.value = 'ALIPAY'
    payVisible.value = true
  } catch (e) {
    console.error(e)
  } finally { loading.value = false }
}

async function confirmPay() {
  if (!currentOrder.value?.id) return
  paying.value = true
  try {
    await payOrder(currentOrder.value.id)
    ElMessage.success(`支付成功（${payMethod.value === 'ALIPAY' ? '支付宝' : payMethod.value === 'WECHAT' ? '微信支付' : '银行卡'}）`)
    payVisible.value = false
    router.push('/my/orders')
  } finally {
    paying.value = false
  }
}
</script>

<style scoped>
.product-info { display: flex; gap: 20px; }
.product-img { width: 200px; height: 140px; border-radius: 8px; object-fit: cover; }
.product-detail { flex: 1; }
.product-detail h3 { font-size: 18px; margin-bottom: 8px; }
.price { font-size: 22px; color: #e74c3c; font-weight: 700; margin: 8px 0; }
.stock-tip { margin-left: 12px; color: #909399; font-size: 13px; }
.total-row { display: flex; align-items: center; justify-content: flex-end; gap: 8px; font-size: 16px; }
.total-price { font-size: 28px; color: #e74c3c; font-weight: 700; }
.pay-summary { margin-bottom: 16px; background: #f8f9fa; padding: 12px; border-radius: 8px; }
.pay-amount { color: #e74c3c; font-size: 22px; font-weight: 700; margin-top: 6px; }
</style>

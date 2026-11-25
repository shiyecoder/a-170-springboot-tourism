<template>
  <div class="my-orders">
    <div class="page-card">
      <h2 class="page-title">我的订单</h2>
      <div class="search-bar">
        <el-radio-group v-model="query.status" @change="loadData">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="PENDING">待支付</el-radio-button>
          <el-radio-button label="PAID">已支付</el-radio-button>
          <el-radio-button label="VERIFIED">已核销</el-radio-button>
          <el-radio-button label="REFUNDED">已退款</el-radio-button>
          <el-radio-button label="CANCELLED">已取消</el-radio-button>
        </el-radio-group>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="productName" label="产品" min-width="140" />
        <el-table-column prop="productType" label="类型">
          <template #default="{ row }">{{ row.productType === 'TICKET' ? '门票' : '房型' }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="totalPrice" label="金额">
          <template #default="{ row }"><span style="color:#e74c3c;font-weight:600">¥{{ row.totalPrice }}</span></template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="orderStatusMap[row.status]?.type">{{ orderStatusMap[row.status]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="primary" size="small" @click="doPay(row)">支付</el-button>
            <el-button v-if="row.status === 'PENDING'" size="small" @click="doCancel(row)">取消</el-button>
            <el-button v-if="row.status === 'PAID'" type="warning" size="small" @click="doRefund(row)">退款</el-button>
            <el-button v-if="row.status === 'VERIFIED' && row.reviewed !== 1" type="success" size="small" @click="openReview(row)">评价</el-button>
            <el-tag v-if="row.status === 'VERIFIED' && row.reviewed === 1" type="info" size="small">已评价</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </div>

    <!-- 退款弹窗 -->
    <el-dialog v-model="refundVisible" title="申请退款" width="400px">
      <el-input v-model="refundReason" type="textarea" rows="3" placeholder="请输入退款原因" />
      <template #footer>
        <el-button @click="refundVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRefund">确认退款</el-button>
      </template>
    </el-dialog>

    <!-- 支付弹窗 -->
    <el-dialog v-model="payVisible" title="订单支付" width="460px">
      <div class="pay-summary" v-if="payOrderRow">
        <div>订单号：{{ payOrderRow.orderNo }}</div>
        <div class="pay-amount">支付金额：¥{{ payOrderRow.totalPrice }}</div>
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
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="订单评价" width="520px">
      <el-form label-width="90px">
        <el-form-item label="订单号">
          <span>{{ reviewOrder?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="产品名称">
          <span>{{ reviewOrder?.productName }}</span>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请填写您的真实体验，帮助其他游客更好决策"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewSaving" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, payOrder, cancelOrder, refundOrder } from '@/api/order'
import { addReview } from '@/api/review'
import { formatDateTime, orderStatusMap } from '@/utils'

const router = useRouter()
const list = ref([])
const total = ref(0)
const query = reactive({ status: '', pageNum: 1, pageSize: 10 })
const refundVisible = ref(false)
const refundReason = ref('')
const refundOrderId = ref(null)
const payVisible = ref(false)
const payMethod = ref('ALIPAY')
const paying = ref(false)
const payOrderRow = ref(null)
const reviewVisible = ref(false)
const reviewSaving = ref(false)
const reviewOrder = ref(null)
const reviewForm = reactive({ rating: 5, content: '' })

onMounted(() => loadData())

async function loadData() {
  const res = await getMyOrders(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

function doPay(row) {
  payOrderRow.value = row
  payMethod.value = 'ALIPAY'
  payVisible.value = true
}

async function confirmPay() {
  if (!payOrderRow.value?.id) return
  paying.value = true
  try {
    await payOrder(payOrderRow.value.id)
    ElMessage.success(`支付成功（${payMethod.value === 'ALIPAY' ? '支付宝' : payMethod.value === 'WECHAT' ? '微信支付' : '银行卡'}）`)
    payVisible.value = false
    loadData()
  } finally {
    paying.value = false
  }
}

async function doCancel(row) {
  await ElMessageBox.confirm('确认取消此订单？', '取消订单')
  await cancelOrder(row.id)
  ElMessage.success('已取消')
  loadData()
}

function doRefund(row) {
  refundOrderId.value = row.id
  refundReason.value = ''
  refundVisible.value = true
}

async function confirmRefund() {
  if (!refundReason.value.trim()) return ElMessage.warning('请输入退款原因')
  await refundOrder(refundOrderId.value, refundReason.value)
  ElMessage.success('退款成功')
  refundVisible.value = false
  loadData()
}

function openReview(row) {
  reviewOrder.value = row
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewVisible.value = true
}

async function submitReview() {
  if (!reviewOrder.value?.id) return
  if (!reviewForm.rating) return ElMessage.warning('请选择评分')
  if (!reviewForm.content.trim()) return ElMessage.warning('请填写评价内容')
  reviewSaving.value = true
  try {
    await addReview({
      orderId: reviewOrder.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content.trim()
    })
    ElMessage.success('评价提交成功')
    reviewVisible.value = false
    loadData()
  } finally {
    reviewSaving.value = false
  }
}
</script>

<style scoped>
.pay-summary { margin-bottom: 16px; background: #f8f9fa; padding: 12px; border-radius: 8px; }
.pay-amount { color: #e74c3c; font-size: 22px; font-weight: 700; margin-top: 6px; }
</style>

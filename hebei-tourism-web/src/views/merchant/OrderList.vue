<template>
  <div class="order-list">
    <div class="page-card">
      <h2 class="page-title">订单管理</h2>
      <div class="search-bar">
        <el-radio-group v-model="query.status" @change="loadData">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="PENDING">待支付</el-radio-button>
          <el-radio-button label="PAID">已支付</el-radio-button>
          <el-radio-button label="VERIFIED">已核销</el-radio-button>
          <el-radio-button label="REFUNDED">已退款</el-radio-button>
        </el-radio-group>
        <el-input v-model="query.keyword" placeholder="搜索订单号/产品" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="productName" label="产品" min-width="140" />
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
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PAID'" type="success" size="small" @click="doVerify(row)">核销</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, verifyOrder } from '@/api/order'
import { getMerchantInfo } from '@/api/merchant'
import { formatDateTime, orderStatusMap } from '@/utils'

const list = ref([])
const total = ref(0)
const merchantId = ref(null)
const query = reactive({ status: '', keyword: '', pageNum: 1, pageSize: 10 })

onMounted(async () => {
  const res = await getMerchantInfo()
  merchantId.value = res.data?.id
  loadData()
})

async function loadData() {
  const res = await getOrderList({ ...query, merchantId: merchantId.value })
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function doVerify(row) {
  await ElMessageBox.confirm('确认核销此订单？', '核销确认')
  await verifyOrder(row.id)
  ElMessage.success('核销成功')
  loadData()
}
</script>

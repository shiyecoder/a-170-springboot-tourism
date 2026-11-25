<template>
  <div class="review-list">
    <div class="page-card">
      <h2 class="page-title">评价管理</h2>
      <el-table :data="list" style="width:100%">
        <el-table-column label="用户" min-width="120">
          <template #default="{ row }">{{ row.userNickname || ('用户#' + row.userId) }}</template>
        </el-table-column>
        <el-table-column prop="rating" label="评分">
          <template #default="{ row }"><el-rate :model-value="row.rating" disabled /></template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '已屏蔽' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getReviewList } from '@/api/review'
import { getMerchantInfo } from '@/api/merchant'
import { formatDateTime } from '@/utils'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

onMounted(async () => {
  const res = await getMerchantInfo()
  loadData(res.data?.id)
})

async function loadData(mid) {
  const params = { merchantId: mid, pageNum: pageNum.value, pageSize: pageSize.value }
  const res = await getReviewList(params)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}
</script>

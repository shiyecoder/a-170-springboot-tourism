<template>
  <div class="review-moderation">
    <div class="page-card">
      <h2 class="page-title">评价审核</h2>
      <div class="search-bar">
        <el-select v-model="query.status" placeholder="状态" clearable style="width:120px" @change="loadData">
          <el-option label="正常" :value="1" />
          <el-option label="已屏蔽" :value="0" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索评价内容" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column label="用户" min-width="120">
          <template #default="{ row }">{{ row.userNickname || ('用户#' + row.userId) }}</template>
        </el-table-column>
        <el-table-column prop="rating" label="评分">
          <template #default="{ row }"><el-rate :model-value="row.rating" disabled size="small" /></template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="targetType" label="评价对象">
          <template #default="{ row }">{{ row.targetType === 'SCENIC' ? '景点' : '住宿' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '已屏蔽' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评价时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" text type="danger" size="small" @click="toggleStatus(row, 0)">屏蔽</el-button>
            <el-button v-else text type="success" size="small" @click="toggleStatus(row, 1)">恢复</el-button>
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
import { ElMessage } from 'element-plus'
import { getReviewList, updateReviewStatus } from '@/api/review'
import { formatDateTime } from '@/utils'

const list = ref([])
const total = ref(0)
const query = reactive({ status: null, keyword: '', pageNum: 1, pageSize: 10 })

onMounted(() => loadData())

async function loadData() {
  const res = await getReviewList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function toggleStatus(row, status) {
  await updateReviewStatus(row.id, status)
  ElMessage.success(status ? '已恢复' : '已屏蔽')
  loadData()
}
</script>

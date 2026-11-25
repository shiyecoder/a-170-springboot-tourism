<template>
  <div class="my-messages">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">我的消息</h2>
        <el-button type="primary" text @click="readAll">全部已读</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column label="" width="40">
          <template #default="{ row }">
            <el-badge is-dot :hidden="row.isRead === 1" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">
            <el-tag size="small">{{ typeMap[row.type] || row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button v-if="!row.isRead" text size="small" type="primary" @click="doRead(row)">已读</el-button>
          </template>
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
import { ElMessage } from 'element-plus'
import { getMessageList, markRead, markAllRead } from '@/api/message'
import { formatDateTime } from '@/utils'
import { useUserStore } from '@/store'

const userStore = useUserStore()
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const typeMap = { ORDER: '订单', AUDIT: '审核', COMPLAINT: '投诉', SYSTEM: '系统' }

onMounted(() => loadData())

async function loadData() {
  const res = await getMessageList({ pageNum: pageNum.value, pageSize: pageSize.value })
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function doRead(row) {
  await markRead(row.id)
  row.isRead = 1
  userStore.fetchUnreadCount()
}

async function readAll() {
  await markAllRead()
  ElMessage.success('全部已读')
  loadData()
  userStore.fetchUnreadCount()
}
</script>

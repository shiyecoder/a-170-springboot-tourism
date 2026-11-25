<template>
  <div class="admin-messages">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">消息中心</h2>
        <el-button type="primary" plain @click="readAll">全部已读</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <span :class="{ 'unread': row.isRead === 0 }">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="isRead" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isRead ? 'info' : 'danger'" size="small">{{ row.isRead ? '已读' : '未读' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button v-if="!row.isRead" text type="primary" size="small" @click="markRead(row)">已读</el-button>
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
import { getMessageList, markRead as readMessage, markAllRead as readAllMessages } from '@/api/message'
import { formatDateTime } from '@/utils'

const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

onMounted(() => loadData())

async function loadData() {
  const res = await getMessageList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function markRead(row) {
  await readMessage(row.id)
  row.isRead = 1
}

async function readAll() {
  await readAllMessages()
  ElMessage.success('已全部标为已读')
  loadData()
}
</script>

<style scoped>
.unread { font-weight: 600; }
</style>

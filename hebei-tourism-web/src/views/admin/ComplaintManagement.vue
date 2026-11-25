<template>
  <div class="complaint-management">
    <div class="page-card">
      <h2 class="page-title">投诉管理</h2>
      <div class="search-bar">
        <el-select v-model="query.status" placeholder="状态" clearable style="width:120px" @change="loadData">
          <el-option label="待处理" value="PENDING" />
          <el-option label="处理中" value="PROCESSING" />
          <el-option label="已解决" value="RESOLVED" />
          <el-option label="已驳回" value="REJECTED" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索投诉内容" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column label="投诉人" min-width="120">
          <template #default="{ row }">{{ row.userNickname || ('用户#' + row.userId) }}</template>
        </el-table-column>
        <el-table-column prop="targetName" label="投诉对象" min-width="130" show-overflow-tooltip />
        <el-table-column prop="content" label="投诉内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="投诉时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="150">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING' || row.status === 'PROCESSING'" text type="success" size="small" @click="showHandle(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="投诉详情" width="600px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="投诉人">{{ detail.userNickname || ('用户#' + detail.userId) }}</el-descriptions-item>
        <el-descriptions-item label="投诉对象">{{ detail.targetName }}</el-descriptions-item>
        <el-descriptions-item label="投诉内容" :span="2">{{ detail.content }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
        <el-descriptions-item label="投诉时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.result" label="处理结果" :span="2">{{ detail.result }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleVisible" title="处理投诉" width="500px">
      <el-form label-width="80px">
        <el-form-item label="处理结果">
          <el-select v-model="handleForm.status" style="width:100%">
            <el-option label="已解决" value="RESOLVED" />
            <el-option label="驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="回复">
          <el-input v-model="handleForm.reply" type="textarea" rows="3" placeholder="请输入处理回复" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getComplaintList, getComplaintDetail, handleComplaint } from '@/api/complaint'
import { formatDateTime } from '@/utils'

const list = ref([])
const total = ref(0)
const query = reactive({ status: '', keyword: '', pageNum: 1, pageSize: 10 })
const detail = ref(null)
const detailVisible = ref(false)
const handleVisible = ref(false)
const handleForm = reactive({ id: null, status: 'RESOLVED', reply: '' })

const statusMap = { PENDING: { label: '待处理', type: 'warning' }, PROCESSING: { label: '处理中', type: '' }, RESOLVED: { label: '已解决', type: 'success' }, REJECTED: { label: '已驳回', type: 'info' } }
const statusLabel = (s) => statusMap[s]?.label || s
const statusType = (s) => statusMap[s]?.type || ''

onMounted(() => loadData())

async function loadData() {
  const res = await getComplaintList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function viewDetail(row) {
  const res = await getComplaintDetail(row.id)
  detail.value = res.data
  detailVisible.value = true
}

function showHandle(row) {
  handleForm.id = row.id
  handleForm.status = 'RESOLVED'
  handleForm.reply = ''
  handleVisible.value = true
}

async function confirmHandle() {
  if (!handleForm.reply.trim()) return ElMessage.warning('请输入处理回复')
  await handleComplaint(handleForm.id, handleForm)
  ElMessage.success('处理成功')
  handleVisible.value = false
  loadData()
}
</script>

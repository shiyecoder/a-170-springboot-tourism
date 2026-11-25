<template>
  <div class="my-complaints">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">我的投诉</h2>
        <el-button type="primary" @click="showSubmit = true">
          <el-icon><EditPen /></el-icon> 提交投诉
        </el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="complaintNo" label="投诉编号" min-width="140" />
        <el-table-column prop="complaintType" label="投诉类型" />
        <el-table-column prop="content" label="投诉内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="complaintStatusMap[row.status]?.type">{{ complaintStatusMap[row.status]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" text type="warning" size="small" @click="doWithdraw(row)">撤诉</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 提交投诉 -->
    <el-dialog v-model="showSubmit" title="提交投诉" width="500px">
      <el-form :model="submitForm" label-width="80px">
        <el-form-item label="投诉类型">
          <el-select v-model="submitForm.complaintType" placeholder="选择" style="width:100%">
            <el-option label="服务质量" value="服务质量" />
            <el-option label="虚假宣传" value="虚假宣传" />
            <el-option label="安全隐患" value="安全隐患" />
            <el-option label="收费问题" value="收费问题" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="投诉对象">
          <el-select v-model="submitForm.targetType" placeholder="选择" style="width:100%">
            <el-option label="景点" value="SCENIC" />
            <el-option label="商家" value="MERCHANT" />
            <el-option label="平台" value="PLATFORM" />
          </el-select>
        </el-form-item>
        <el-form-item label="投诉内容">
          <el-input v-model="submitForm.content" type="textarea" rows="4" placeholder="请详细描述您的投诉..." />
        </el-form-item>
        <el-form-item label="图片凭证">
          <ImageUpload v-model="submitForm.image" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSubmit = false">取消</el-button>
        <el-button type="primary" @click="doSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="showDetail" title="投诉详情" width="500px">
      <el-descriptions :column="1" border v-if="detail">
        <el-descriptions-item label="投诉编号">{{ detail.complaintNo }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ detail.complaintType }}</el-descriptions-item>
        <el-descriptions-item label="内容">{{ detail.content }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="complaintStatusMap[detail.status]?.type">{{ complaintStatusMap[detail.status]?.label }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理结果" v-if="detail.result">{{ detail.result }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyComplaints, submitComplaint, withdrawComplaint, getComplaintDetail } from '@/api/complaint'
import { formatDateTime, complaintStatusMap } from '@/utils'
import ImageUpload from '@/components/ImageUpload.vue'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const showSubmit = ref(false)
const showDetail = ref(false)
const detail = ref(null)
const submitForm = reactive({ complaintType: '', targetType: 'PLATFORM', content: '', image: '' })

onMounted(() => loadData())

async function loadData() {
  const res = await getMyComplaints({ pageNum: pageNum.value, pageSize: pageSize.value })
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function doSubmit() {
  if (!submitForm.content.trim()) return ElMessage.warning('请输入投诉内容')
  await submitComplaint(submitForm)
  ElMessage.success('投诉已提交')
  showSubmit.value = false
  Object.assign(submitForm, { complaintType: '', targetType: 'PLATFORM', content: '', image: '' })
  loadData()
}

async function doWithdraw(row) {
  await ElMessageBox.confirm('确认撤诉？', '提示')
  await withdrawComplaint(row.id)
  ElMessage.success('已撤诉')
  loadData()
}

async function viewDetail(row) {
  const res = await getComplaintDetail(row.id)
  detail.value = res.data
  showDetail.value = true
}
</script>

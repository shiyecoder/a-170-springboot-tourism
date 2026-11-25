<template>
  <div class="merchant-audit">
    <div class="page-card">
      <h2 class="page-title">商家审核</h2>
      <div class="search-bar">
        <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width:120px" @change="loadData">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
        </el-select>
        <el-select v-model="query.businessType" placeholder="经营类型" clearable style="width:120px" @change="loadData">
          <el-option label="景点" value="SCENIC" />
          <el-option label="住宿" value="HOTEL" />
          <el-option label="餐饮" value="RESTAURANT" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索商家" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="shopName" label="店铺名称" min-width="140" />
        <el-table-column prop="businessType" label="类型">
          <template #default="{ row }">{{ businessTypeMap[row.businessType] }}</template>
        </el-table-column>
        <el-table-column prop="contact" label="联系方式" min-width="120" />
        <el-table-column prop="city" label="城市" />
        <el-table-column prop="auditStatus" label="状态">
          <template #default="{ row }">
            <el-tag :type="auditStatusMap[row.auditStatus]?.type">{{ auditStatusMap[row.auditStatus]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.auditStatus === 'PENDING'" text type="success" size="small" @click="doAudit(row, 'APPROVED')">通过</el-button>
            <el-button v-if="row.auditStatus === 'PENDING'" text type="danger" size="small" @click="showReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="showDetailDialog" title="商家详情" width="600px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="店铺名称" :span="2">{{ detail.shopName }}</el-descriptions-item>
        <el-descriptions-item label="经营类型">{{ businessTypeMap[detail.businessType] }}</el-descriptions-item>
        <el-descriptions-item label="城市">{{ detail.city }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ detail.contact }}</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ detail.businessHours }}</el-descriptions-item>
        <el-descriptions-item label="简介" :span="2">{{ detail.description }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 拒绝弹窗 -->
    <el-dialog v-model="rejectVisible" title="拒绝理由" width="400px">
      <el-input v-model="rejectReason" type="textarea" rows="3" placeholder="请输入拒绝理由" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMerchantList, getMerchantDetail, auditMerchant } from '@/api/merchant'
import { formatDateTime, auditStatusMap, businessTypeMap } from '@/utils'

const list = ref([])
const total = ref(0)
const query = reactive({ auditStatus: '', businessType: '', keyword: '', pageNum: 1, pageSize: 10 })
const detail = ref(null)
const showDetailDialog = ref(false)
const rejectVisible = ref(false)
const rejectReason = ref('')
const rejectTarget = ref(null)

onMounted(() => loadData())

async function loadData() {
  const res = await getMerchantList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function viewDetail(row) {
  const res = await getMerchantDetail(row.id)
  detail.value = res.data
  showDetailDialog.value = true
}

async function doAudit(row, status) {
  await ElMessageBox.confirm('确认通过审核？', '审核确认')
  await auditMerchant(row.id, { auditStatus: status })
  ElMessage.success('审核通过')
  loadData()
}

function showReject(row) {
  rejectTarget.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function confirmReject() {
  if (!rejectReason.value.trim()) return ElMessage.warning('请输入拒绝理由')
  await auditMerchant(rejectTarget.value.id, { auditStatus: 'REJECTED', rejectReason: rejectReason.value })
  ElMessage.success('已拒绝')
  rejectVisible.value = false
  loadData()
}
</script>

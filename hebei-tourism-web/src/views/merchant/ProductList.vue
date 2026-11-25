<template>
  <div class="product-list">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">产品管理</h2>
        <el-button type="primary" @click="$router.push('/merchant/product/edit')">
          <el-icon><Plus /></el-icon> 添加产品
        </el-button>
      </div>
      <div class="search-bar">
        <el-select v-model="query.type" placeholder="产品类型" clearable style="width:120px" @change="loadData">
          <el-option label="门票" value="TICKET" />
          <el-option label="房型" value="ROOM" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width:100px" @change="loadData">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索产品" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%" @selection-change="onSelect">
        <el-table-column type="selection" />
        <el-table-column prop="name" label="产品名称" min-width="160" />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">{{ row.type === 'TICKET' ? '门票' : '房型' }}</template>
        </el-table-column>
        <el-table-column prop="price" label="价格">
          <template #default="{ row }"><span style="color:#e74c3c">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push('/merchant/product/edit/' + row.id)">编辑</el-button>
            <el-button v-if="row.status === 1" text type="warning" size="small" @click="toggleStatus(row, 0)">下架</el-button>
            <el-button v-else text type="success" size="small" @click="toggleStatus(row, 1)">上架</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="display:flex;justify-content:space-between;align-items:center;margin-top:16px">
        <div>
          <el-button :disabled="!selected.length" @click="batchAction(1)">批量上架</el-button>
          <el-button :disabled="!selected.length" @click="batchAction(0)">批量下架</el-button>
        </div>
        <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :total="total" layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProductList, updateProductStatus, batchUpdateProductStatus } from '@/api/product'
import { getMerchantInfo } from '@/api/merchant'

const list = ref([])
const total = ref(0)
const selected = ref([])
const merchantId = ref(null)
const query = reactive({ type: '', status: null, keyword: '', pageNum: 1, pageSize: 10 })

onMounted(async () => {
  const res = await getMerchantInfo()
  merchantId.value = res.data?.id
  query.merchantId = merchantId.value
  loadData()
})

async function loadData() {
  const res = await getProductList({ ...query, merchantId: merchantId.value })
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

function onSelect(rows) { selected.value = rows }

async function toggleStatus(row, status) {
  await updateProductStatus(row.id, status)
  ElMessage.success(status ? '已上架' : '已下架')
  loadData()
}

async function batchAction(status) {
  const ids = selected.value.map(r => r.id)
  await batchUpdateProductStatus(ids, status)
  ElMessage.success('操作成功')
  loadData()
}
</script>

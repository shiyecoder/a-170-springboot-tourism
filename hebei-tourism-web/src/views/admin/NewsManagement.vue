<template>
  <div class="news-management">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">资讯管理</h2>
        <el-button type="primary" @click="$router.push('/admin/news/edit')">
          <el-icon><Plus /></el-icon> 发布资讯
        </el-button>
      </div>
      <div class="search-bar">
        <el-select v-model="query.category" placeholder="分类" clearable style="width:120px" @change="loadData">
          <el-option label="政策" value="POLICY" />
          <el-option label="活动" value="EVENT" />
          <el-option label="攻略" value="GUIDE" />
          <el-option label="非遗" value="HERITAGE" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索标题" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="category" label="分类">
          <template #default="{ row }">{{ categoryMap[row.category] }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '已下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="150">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push('/admin/news/edit/' + row.id)">编辑</el-button>
            <el-button v-if="row.status === 1" text type="warning" size="small" @click="toggleStatus(row, 0)">下架</el-button>
            <el-button v-else text type="success" size="small" @click="toggleStatus(row, 1)">上架</el-button>
            <el-button text type="danger" size="small" @click="doDelete(row)">删除</el-button>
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
import { getNewsList, updateNewsStatus, deleteNews } from '@/api/news'
import { formatDateTime } from '@/utils'

const categoryMap = { POLICY: '政策', EVENT: '活动', GUIDE: '攻略', HERITAGE: '非遗' }
const list = ref([])
const total = ref(0)
const query = reactive({ category: '', keyword: '', pageNum: 1, pageSize: 10 })

onMounted(() => loadData())

async function loadData() {
  const res = await getNewsList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function toggleStatus(row, status) {
  await updateNewsStatus(row.id, status)
  ElMessage.success(status ? '已上架' : '已下架')
  loadData()
}

async function doDelete(row) {
  await ElMessageBox.confirm('确认删除？', '删除确认')
  await deleteNews(row.id)
  ElMessage.success('已删除')
  loadData()
}
</script>

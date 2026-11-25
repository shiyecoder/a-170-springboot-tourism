<template>
  <div class="scenic-management">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">景点管理</h2>
        <el-button type="primary" @click="$router.push('/admin/scenic/edit')">
          <el-icon><Plus /></el-icon> 新增景点
        </el-button>
      </div>
      <div class="search-bar">
        <el-select v-model="query.city" placeholder="城市" clearable style="width:120px" @change="loadData">
          <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索景点名称" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <el-table :data="list" style="width:100%">
        <el-table-column label="封面图" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="getImageUrl(row.coverImage)"
              fit="cover"
              style="width: 56px; height: 42px; border-radius: 4px"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="景点名称" min-width="160" />
        <el-table-column prop="city" label="城市" />
        <el-table-column label="等级">
          <template #default="{ row }">{{ row.level || '-' }}</template>
        </el-table-column>
        <el-table-column prop="rating" label="评分">
          <template #default="{ row }">{{ row.rating || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push('/admin/scenic/edit/' + row.id)">编辑</el-button>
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
import { getScenicList, updateScenicStatus, deleteScenic } from '@/api/scenic'
import { getImageUrl } from '@/utils'

const cities = ['石家庄', '承德', '秦皇岛', '保定', '张家口', '唐山', '邯郸', '邢台', '廊坊', '沧州', '衡水']
const list = ref([])
const total = ref(0)
const query = reactive({ city: '', keyword: '', pageNum: 1, pageSize: 10 })

onMounted(() => loadData())

async function loadData() {
  const res = await getScenicList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

async function toggleStatus(row, status) {
  await updateScenicStatus(row.id, status)
  ElMessage.success(status ? '已上架' : '已下架')
  loadData()
}

async function doDelete(row) {
  await ElMessageBox.confirm('确认删除该景点？', '删除确认')
  await deleteScenic(row.id)
  ElMessage.success('已删除')
  loadData()
}
</script>

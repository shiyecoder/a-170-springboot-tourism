<template>
  <div class="my-collections">
    <div class="page-card">
      <h2 class="page-title">我的收藏</h2>
      <div class="search-bar">
        <el-radio-group v-model="targetType" @change="loadData">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="SCENIC">景点</el-radio-button>
          <el-radio-button label="NEWS">资讯</el-radio-button>
        </el-radio-group>
      </div>

      <el-row :gutter="16">
        <el-col :xs="12" :sm="8" :md="6" v-for="item in list" :key="item.id">
          <div class="collect-card" @click="goDetail(item)">
            <div class="card-type">
              <el-tag size="small">{{ item.targetType === 'SCENIC' ? '景点' : '资讯' }}</el-tag>
            </div>
            <h3>{{ item.targetName || '收藏项 #' + item.targetId }}</h3>
            <p class="date">收藏于 {{ formatDate(item.createTime) }}</p>
            <el-button text type="danger" size="small" @click.stop="cancelCollect(item)">取消收藏</el-button>
          </div>
        </el-col>
      </el-row>

      <el-empty v-if="!list.length" description="暂无收藏" />

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
          :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCollectionList, toggleCollection } from '@/api/collection'
import { formatDate } from '@/utils'

const router = useRouter()
const list = ref([])
const total = ref(0)
const targetType = ref('')
const pageNum = ref(1)
const pageSize = ref(12)

onMounted(() => loadData())

async function loadData() {
  const res = await getCollectionList({ targetType: targetType.value, pageNum: pageNum.value, pageSize: pageSize.value })
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

function goDetail(item) {
  if (item.targetType === 'SCENIC') router.push('/scenic/' + item.targetId)
  else router.push('/news/' + item.targetId)
}

async function cancelCollect(item) {
  await toggleCollection({ targetType: item.targetType, targetId: item.targetId })
  ElMessage.success('已取消收藏')
  loadData()
}
</script>

<style scoped>
.collect-card {
  background: #fff; border-radius: 10px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 16px; cursor: pointer;
  transition: all 0.3s;
}
.collect-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
.card-type { margin-bottom: 8px; }
.collect-card h3 { font-size: 15px; margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.date { font-size: 12px; color: #c0c4cc; margin-bottom: 8px; }
</style>

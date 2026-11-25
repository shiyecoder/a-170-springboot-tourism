<template>
  <div class="news-detail" v-if="news">
    <div class="page-card">
      <div class="detail-header">
        <el-tag :type="categoryType(news.category)">{{ categoryLabel(news.category) }}</el-tag>
        <h1>{{ news.title }}</h1>
        <div class="meta">
          <span>{{ formatDateTime(news.createTime) }}</span>
          <el-button text type="primary" @click="collectToggle">
            <el-icon><Star /></el-icon> {{ isCollected ? '取消收藏' : '收藏' }}
          </el-button>
        </div>
      </div>
      <el-divider />
      <div class="news-content" v-html="news.content?.replace(/\n/g,'<br/>')"></div>
    </div>
    <div style="text-align:center;margin-top:16px">
      <el-button @click="$router.back()">返回列表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getNewsDetail } from '@/api/news'
import { toggleCollection } from '@/api/collection'
import { formatDateTime } from '@/utils'
import { useUserStore } from '@/store'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const news = ref(null)
const isCollected = ref(false)

onMounted(async () => {
  const res = await getNewsDetail(route.params.id)
  news.value = res.data
  isCollected.value = res.data?.collected || false
})

async function collectToggle() {
  if (!userStore.isLogin) return router.push('/login')
  await toggleCollection({ targetType: 'NEWS', targetId: news.value.id })
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '已收藏' : '已取消')
}

const categoryMap = { POLICY: '政策', EVENT: '活动', GUIDE: '攻略', HERITAGE: '非遗' }
const categoryTypes = { POLICY: '', EVENT: 'success', GUIDE: 'warning', HERITAGE: 'danger' }
function categoryLabel(c) { return categoryMap[c] || c }
function categoryType(c) { return categoryTypes[c] || '' }
</script>

<style scoped>
.detail-header { margin-bottom: 0; }
.detail-header h1 { font-size: 24px; color: #1a5276; margin: 12px 0 8px; }
.meta { display: flex; justify-content: space-between; align-items: center; color: #909399; font-size: 14px; }
.news-content { line-height: 1.8; color: #303133; font-size: 15px; }
</style>

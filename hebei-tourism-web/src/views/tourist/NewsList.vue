<template>
  <div class="news-list">
    <div class="page-card">
      <h2 class="page-title">文旅资讯</h2>
      <div class="search-bar">
        <el-radio-group v-model="query.category" @change="loadData">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="POLICY">政策</el-radio-button>
          <el-radio-button label="EVENT">活动</el-radio-button>
          <el-radio-button label="GUIDE">攻略</el-radio-button>
          <el-radio-button label="HERITAGE">非遗</el-radio-button>
        </el-radio-group>
        <el-input v-model="query.keyword" placeholder="搜索资讯" style="width:200px" clearable @keyup.enter="loadData" />
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :md="8" v-for="item in list" :key="item.id">
        <div class="news-card" @click="$router.push('/news/' + item.id)">
          <div class="news-image" v-if="item.coverImage">
            <img :src="getImageUrl(item.coverImage)" />
          </div>
          <div class="news-body">
            <el-tag size="small" :type="categoryType(item.category)">{{ categoryLabel(item.category) }}</el-tag>
            <h3>{{ item.title }}</h3>
            <p>{{ item.summary }}</p>
            <span class="date">{{ formatDate(item.createTime) }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <div v-if="!list.length" class="empty-state">
      <el-empty description="暂无资讯" />
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :total="total" :page-sizes="[6, 9, 12]" layout="total, sizes, prev, pager, next" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getNewsList } from '@/api/news'
import { getImageUrl, formatDate } from '@/utils'

const list = ref([])
const total = ref(0)
const query = reactive({ category: '', keyword: '', pageNum: 1, pageSize: 9, status: 1 })

onMounted(() => loadData())

async function loadData() {
  const res = await getNewsList(query)
  list.value = res.data?.list || []
  total.value = res.data?.total || 0
}

const categoryMap = { POLICY: '政策', EVENT: '活动', GUIDE: '攻略', HERITAGE: '非遗' }
const categoryTypes = { POLICY: '', EVENT: 'success', GUIDE: 'warning', HERITAGE: 'danger' }
function categoryLabel(c) { return categoryMap[c] || c }
function categoryType(c) { return categoryTypes[c] || '' }
</script>

<style scoped>
.news-card {
  background: #fff; border-radius: 10px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer;
  transition: all 0.3s; margin-bottom: 16px;
}
.news-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
.news-image { height: 160px; overflow: hidden; }
.news-image img { width: 100%; height: 100%; object-fit: cover; }
.news-body { padding: 14px; }
.news-body h3 { margin: 8px 0 6px; font-size: 15px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.news-body p { font-size: 13px; color: #909399; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.date { font-size: 12px; color: #c0c4cc; display: inline-block; margin-top: 8px; }
</style>

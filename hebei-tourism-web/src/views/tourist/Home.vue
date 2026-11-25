<template>
  <div class="home-page">
    <!-- Banner -->
    <section class="banner">
      <div class="banner-content">
        <h1>探索河北之美</h1>
        <p>发现燕赵大地的自然风光与人文瑰宝</p>
        <div class="search-box">
          <el-input v-model="keyword" placeholder="搜索景点、城市..." size="large" @keyup.enter="doSearch">
            <template #append>
              <el-button type="primary" @click="doSearch">
                <el-icon><Search /></el-icon> 搜索
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </section>

    <!-- 热门景点 -->
    <section class="section">
      <div class="section-header">
        <h2>热门景点推荐</h2>
        <router-link to="/scenic" class="more-link">查看更多 →</router-link>
      </div>
      <el-row :gutter="16">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="item in topScenic" :key="item.id">
          <div class="scenic-card" @click="$router.push('/scenic/' + item.id)">
            <div class="card-image">
              <img :src="getImageUrl(item.coverImage)" :alt="item.name" />
              <div class="card-rating"><el-icon><Star /></el-icon> {{ item.rating }}</div>
            </div>
            <div class="card-info">
              <h3>{{ item.name }}</h3>
              <p class="card-loc"><el-icon><Location /></el-icon> {{ item.city }} {{ item.district }}</p>
              <div class="card-action-row">
                <p class="card-price" v-if="item.ticketPrice">¥{{ item.ticketPrice }}</p>
                <p class="card-price free" v-else>免费</p>
                <el-button
                  v-if="item.ticketPrice"
                  size="small"
                  type="primary"
                  @click.stop="quickBook(item)"
                >
                  立即购票
                </el-button>
                <el-button v-else size="small" @click.stop="$router.push('/scenic/' + item.id)">
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </section>

    <!-- 文旅资讯 -->
    <section class="section">
      <div class="section-header">
        <h2>文旅资讯</h2>
        <router-link to="/news" class="more-link">查看更多 →</router-link>
      </div>
      <el-row :gutter="16">
        <el-col :xs="24" :sm="12" :md="8" v-for="item in newsList" :key="item.id">
          <div class="news-card" @click="$router.push('/news/' + item.id)">
            <div class="news-image" v-if="item.coverImage">
              <img :src="getImageUrl(item.coverImage)" :alt="item.title" />
            </div>
            <div class="news-info">
              <el-tag size="small" :type="categoryType(item.category)">{{ categoryLabel(item.category) }}</el-tag>
              <h3>{{ item.title }}</h3>
              <p class="news-summary">{{ item.summary }}</p>
              <span class="news-date">{{ formatDate(item.createTime) }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </section>

    <!-- AI推荐入口 -->
    <section class="section ai-section">
      <div class="ai-banner">
        <div class="ai-text">
          <h2><el-icon><MagicStick /></el-icon> AI智能旅游助手</h2>
          <p>让AI为您规划专属的河北旅程，智能推荐景点线路</p>
        </div>
        <el-button type="primary" size="large" @click="$router.push('/ai')" round>
          立即体验
        </el-button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTopRated } from '@/api/scenic'
import { getProductList } from '@/api/product'
import { getNewsList } from '@/api/news'
import { getImageUrl, formatDate } from '@/utils'
import { useUserStore } from '@/store'

const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')
const topScenic = ref([])
const newsList = ref([])

onMounted(async () => {
  const [s, n] = await Promise.all([
    getTopRated(6),
    getNewsList({ pageNum: 1, pageSize: 6, status: 1 })
  ])
  topScenic.value = s.data || []
  newsList.value = n.data?.list || []
})

function doSearch() {
  if (keyword.value.trim()) {
    router.push({ path: '/scenic', query: { keyword: keyword.value } })
  }
}

async function quickBook(item) {
  if (!userStore.isLogin) return router.push('/login')
  const res = await getProductList({ scenicSpotId: item.id, status: 1, pageNum: 1, pageSize: 1 })
  const first = res.data?.list?.[0]
  if (!first) {
    ElMessage.warning('该景点暂无可下单票务，已为你打开景点详情')
    router.push('/scenic/' + item.id)
    return
  }
  router.push({ path: '/order/create', query: { productId: first.id } })
}

const categoryMap = { POLICY: '政策', EVENT: '活动', GUIDE: '攻略', HERITAGE: '非遗' }
const categoryTypes = { POLICY: '', EVENT: 'success', GUIDE: 'warning', HERITAGE: 'danger' }
function categoryLabel(c) { return categoryMap[c] || c }
function categoryType(c) { return categoryTypes[c] || '' }
</script>

<style scoped>
.banner {
  background: linear-gradient(135deg, #1a5276, #2980b9);
  border-radius: 12px;
  padding: 60px 40px;
  text-align: center;
  color: #fff;
  margin-bottom: 32px;
}
.banner h1 { font-size: 36px; font-weight: 700; margin-bottom: 12px; }
.banner p { font-size: 16px; opacity: 0.85; margin-bottom: 24px; }
.search-box { max-width: 560px; margin: 0 auto; }
.section { margin-bottom: 32px; }
.section-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 16px;
}
.section-header h2 { font-size: 20px; font-weight: 600; color: #1a5276; }
.more-link { color: #2980b9; font-size: 14px; }

.scenic-card {
  background: #fff; border-radius: 10px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s; margin-bottom: 16px;
}
.scenic-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.card-image { position: relative; height: 160px; overflow: hidden; }
.card-image img { width: 100%; height: 100%; object-fit: cover; }
.card-rating {
  position: absolute; top: 8px; right: 8px;
  background: rgba(0,0,0,0.6); color: #ffd700; padding: 2px 8px;
  border-radius: 12px; font-size: 12px; display: flex; align-items: center; gap: 2px;
}
.card-info { padding: 12px; }
.card-info h3 { font-size: 15px; margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.card-loc { font-size: 12px; color: #909399; display: flex; align-items: center; gap: 2px; }
.card-price { font-size: 16px; color: #e74c3c; font-weight: 700; margin-top: 4px; }
.card-price.free { color: #27ae60; }
.card-action-row { display: flex; align-items: center; justify-content: space-between; margin-top: 4px; }

.news-card {
  background: #fff; border-radius: 10px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer;
  transition: transform 0.3s; margin-bottom: 16px; display: flex; flex-direction: column;
}
.news-card:hover { transform: translateY(-2px); }
.news-image { height: 140px; overflow: hidden; }
.news-image img { width: 100%; height: 100%; object-fit: cover; }
.news-info { padding: 12px; flex: 1; }
.news-info h3 { font-size: 15px; margin: 8px 0 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.news-summary { font-size: 13px; color: #909399; line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.news-date { font-size: 12px; color: #c0c4cc; margin-top: 8px; display: inline-block; }

.ai-banner {
  background: linear-gradient(135deg, #1a5276, #0ea5e9);
  border-radius: 12px; padding: 40px; display: flex;
  align-items: center; justify-content: space-between; color: #fff;
}
.ai-text h2 {
  font-size: 22px; display: flex; align-items: center; gap: 8px;
}
.ai-text p { margin-top: 8px; opacity: 0.85; }
</style>

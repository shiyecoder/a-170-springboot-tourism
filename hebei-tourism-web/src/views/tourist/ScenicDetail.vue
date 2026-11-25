<template>
  <div class="scenic-detail" v-if="scenic">
    <div class="detail-header">
      <div class="cover-area">
        <img :src="getImageUrl(scenic.coverImage)" :alt="scenic.name" class="cover-img" />
      </div>
      <div class="info-area">
        <h1>{{ scenic.name }}</h1>
        <div class="meta">
          <span class="rating"><el-icon><Star /></el-icon> {{ scenic.rating || '暂无评分' }}</span>
          <span class="reviews">{{ scenic.reviewCount || 0 }}条评价</span>
        </div>
        <div class="info-row"><el-icon><Location /></el-icon> {{ scenic.city }} {{ scenic.district }} · {{ scenic.location }}</div>
        <div class="info-row"><el-icon><Clock /></el-icon> {{ scenic.openTime || '全天开放' }}</div>
        <div class="info-row price-row">
          <span class="price-label">门票价格：</span>
          <span class="price" v-if="scenic.ticketPrice">¥{{ scenic.ticketPrice }}</span>
          <span class="price free" v-else>免费</span>
        </div>
        <div class="actions">
          <el-button type="primary" @click="collectToggle">
            <el-icon><Star /></el-icon> {{ isCollected ? '取消收藏' : '收藏' }}
          </el-button>
          <el-button type="success" @click="goBook" v-if="products.length">
            <el-icon><Ticket /></el-icon> 立即购票
          </el-button>
        </div>
      </div>
    </div>

    <!-- 景点描述 -->
    <div class="page-card">
      <h3>景点介绍</h3>
      <div class="description" v-html="scenic.description?.replace(/\n/g,'<br/>')"></div>
    </div>

    <!-- 可购买产品 -->
    <div class="page-card" v-if="products.length">
      <h3>可购买产品</h3>
      <el-table :data="products" style="width:100%">
        <el-table-column prop="name" label="产品名称" />
        <el-table-column prop="type" label="类型">
          <template #default="{ row }">{{ row.type === 'TICKET' ? '门票' : '房型' }}</template>
        </el-table-column>
        <el-table-column prop="price" label="价格">
          <template #default="{ row }"><span style="color:#e74c3c;font-weight:700">¥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="goOrder(row)" :disabled="row.stock <= 0">预订</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 评价列表 -->
    <div class="page-card">
      <h3>游客评价 ({{ reviewTotal }})</h3>
      <div v-if="reviews.length">
        <div class="review-item" v-for="r in reviews" :key="r.id">
          <div class="review-header">
            <el-avatar :size="32">{{ r.nickname?.charAt(0) }}</el-avatar>
            <span class="review-name">{{ r.nickname || '匿名' }}</span>
            <el-rate :model-value="r.rating" disabled size="small" />
            <span class="review-date">{{ formatDate(r.createTime) }}</span>
          </div>
          <p class="review-content">{{ r.content }}</p>
        </div>
        <div class="pagination-wrap">
          <el-pagination :current-page="reviewPage" :page-size="5" :total="reviewTotal"
            layout="prev, pager, next" @current-change="loadReviews" />
        </div>
      </div>
      <el-empty v-else description="暂无评价" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getScenicDetail } from '@/api/scenic'
import { getProductList } from '@/api/product'
import { getReviewList } from '@/api/review'
import { toggleCollection } from '@/api/collection'
import { getImageUrl, formatDate } from '@/utils'
import { useUserStore } from '@/store'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const scenic = ref(null)
const products = ref([])
const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const isCollected = ref(false)

onMounted(async () => {
  const res = await getScenicDetail(route.params.id)
  scenic.value = res.data
  isCollected.value = res.data?.collected || false
  loadProducts()
  loadReviews(1)
})

async function loadProducts() {
  const res = await getProductList({ scenicSpotId: route.params.id, status: 1, pageSize: 50 })
  products.value = res.data?.list || []
}

async function loadReviews(page) {
  reviewPage.value = page
  const res = await getReviewList({ targetType: 'SCENIC', targetId: route.params.id, status: 1, pageNum: page, pageSize: 5 })
  reviews.value = res.data?.list || []
  reviewTotal.value = res.data?.total || 0
}

async function collectToggle() {
  if (!userStore.isLogin) return router.push('/login')
  const res = await toggleCollection({ targetType: 'SCENIC', targetId: scenic.value.id })
  isCollected.value = !isCollected.value
  ElMessage.success(res.data || (isCollected.value ? '已收藏' : '已取消'))
}

function goBook() {
  if (!userStore.isLogin) return router.push('/login')
  const first = products.value[0]
  goOrder(first)
}

function goOrder(product) {
  if (!userStore.isLogin) return router.push('/login')
  router.push({ path: '/order/create', query: { productId: product.id } })
}
</script>

<style scoped>
.detail-header {
  display: flex; gap: 24px; background: #fff; border-radius: 12px;
  padding: 24px; margin-bottom: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.cover-area { width: 480px; height: 320px; border-radius: 8px; overflow: hidden; flex-shrink: 0; }
.cover-img { width: 100%; height: 100%; object-fit: cover; }
.info-area { flex: 1; display: flex; flex-direction: column; gap: 12px; }
.info-area h1 { font-size: 26px; color: #1a5276; }
.meta { display: flex; align-items: center; gap: 16px; }
.rating { display: flex; align-items: center; gap: 4px; color: #ffa500; font-size: 16px; font-weight: 600; }
.reviews { color: #909399; font-size: 14px; }
.info-row { display: flex; align-items: center; gap: 6px; color: #606266; font-size: 14px; }
.price-row { margin-top: 8px; }
.price { font-size: 28px; color: #e74c3c; font-weight: 700; }
.price.free { color: #27ae60; font-size: 20px; }
.actions { margin-top: auto; display: flex; gap: 12px; }
.description { color: #606266; line-height: 1.8; }
.page-card h3 { font-size: 18px; color: #1a5276; margin-bottom: 16px; }
.review-item { padding: 16px 0; border-bottom: 1px solid #f0f0f0; }
.review-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.review-name { font-weight: 600; }
.review-date { color: #c0c4cc; font-size: 12px; margin-left: auto; }
.review-content { color: #606266; line-height: 1.6; }
@media (max-width: 768px) {
  .detail-header { flex-direction: column; }
  .cover-area { width: 100%; height: 220px; }
}
</style>

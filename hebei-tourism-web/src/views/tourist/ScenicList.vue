<template>
  <div class="scenic-list">
    <div class="page-card">
      <h2 class="page-title">文旅资源列表</h2>
      <el-tabs v-model="activeType">
        <el-tab-pane label="景点" name="SCENIC" />
        <el-tab-pane label="住宿" name="HOTEL" />
        <el-tab-pane label="餐饮" name="RESTAURANT" />
      </el-tabs>
      <div class="search-bar">
        <el-select v-model="query.city" placeholder="选择城市" clearable style="width:140px" @change="loadData">
          <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
        </el-select>
        <el-input
          v-model="query.keyword"
          :placeholder="activeType === 'SCENIC' ? '搜索景点名称' : '搜索店铺名称'"
          style="width:220px"
          clearable
          @keyup.enter="loadData"
        />
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </div>

    <el-row :gutter="16" v-if="activeType === 'SCENIC'">
      <el-col :xs="12" :sm="8" :md="6" v-for="item in list" :key="item.id">
        <div class="scenic-card" @click="$router.push('/scenic/' + item.id)">
          <div class="card-image">
            <img :src="getImageUrl(item.coverImage)" :alt="item.name" />
            <div class="card-badge"><el-icon><Star /></el-icon> {{ item.rating || '暂无' }}</div>
          </div>
          <div class="card-body">
            <h3>{{ item.name }}</h3>
            <p class="loc"><el-icon><Location /></el-icon> {{ item.city }} {{ item.district }}</p>
          <div class="card-bottom">
              <span class="price" v-if="item.ticketPrice">¥{{ item.ticketPrice }}</span>
              <span class="price" v-else>免费</span>
              <el-button
                v-if="item.ticketPrice"
                size="small"
                type="primary"
                @click.stop="quickBook(item)"
              >
                立即购票
              </el-button>
              <span class="reviews" v-else>{{ item.reviewCount || 0 }}条评价</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" v-else>
      <el-col :xs="12" :sm="8" :md="6" v-for="item in merchantList" :key="item.id">
        <div class="scenic-card merchant-card">
          <div class="card-image">
            <img :src="getImageUrl(item.coverImage)" :alt="item.shopName" />
          </div>
          <div class="card-body">
            <h3>{{ item.shopName }}</h3>
            <p class="loc"><el-icon><Location /></el-icon> {{ item.city }} {{ item.address || '' }}</p>
            <p class="merchant-desc">{{ item.description || '暂无简介' }}</p>
            <div class="card-bottom">
              <span class="reviews">{{ activeType === 'HOTEL' ? '住宿商家' : '餐饮商家' }}</span>
              <el-button size="small" type="primary" @click.stop="quickBookMerchant(item)">
                {{ activeType === 'HOTEL' ? '立即预订' : '查看产品' }}
              </el-button>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <div v-if="isEmpty" class="empty-state">
      <el-empty :description="activeType === 'SCENIC' ? '暂无景点数据' : '暂无商家数据'" />
    </div>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[8, 12, 16, 24]"
        layout="total, sizes, prev, pager, next"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getScenicList, getCities } from '@/api/scenic'
import { getProductList } from '@/api/product'
import { getMerchantList } from '@/api/merchant'
import { getImageUrl } from '@/utils'
import { useUserStore } from '@/store'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeType = ref('SCENIC')
const list = ref([])
const merchantList = ref([])
const total = ref(0)
const cities = ref([])
const query = reactive({
  city: '', keyword: route.query.keyword || '',
  pageNum: 1, pageSize: 12, status: 1
})

onMounted(async () => {
  const res = await getCities()
  cities.value = res.data || []
  loadData()
})

watch(activeType, () => {
  query.pageNum = 1
  loadData()
})

async function loadData() {
  if (activeType.value === 'SCENIC') {
    const res = await getScenicList(query)
    list.value = res.data?.list || []
    merchantList.value = []
    total.value = res.data?.total || 0
    return
  }
  const res = await getMerchantList({
    businessType: activeType.value,
    auditStatus: 'APPROVED',
    city: query.city,
    keyword: query.keyword,
    pageNum: query.pageNum,
    pageSize: query.pageSize
  })
  merchantList.value = res.data?.list || []
  list.value = []
  total.value = res.data?.total || 0
}

function resetQuery() {
  query.city = ''; query.keyword = ''; query.pageNum = 1
  loadData()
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

async function quickBookMerchant(item) {
  if (!userStore.isLogin) return router.push('/login')
  const res = await getProductList({ merchantId: item.id, status: 1, pageNum: 1, pageSize: 1 })
  const first = res.data?.list?.[0]
  if (!first) {
    ElMessage.warning('该商家暂未发布可下单产品')
    return
  }
  router.push({ path: '/order/create', query: { productId: first.id } })
}

const isEmpty = computed(() => (activeType.value === 'SCENIC' ? !list.value.length : !merchantList.value.length))
</script>

<style scoped>
.scenic-card {
  background: #fff; border-radius: 10px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer;
  transition: all 0.3s; margin-bottom: 16px;
}
.scenic-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.card-image { position: relative; height: 180px; overflow: hidden; }
.card-image img { width: 100%; height: 100%; object-fit: cover; }
.card-badge {
  position: absolute; top: 8px; right: 8px;
  background: rgba(0,0,0,0.6); color: #ffd700; padding: 2px 8px;
  border-radius: 12px; font-size: 12px; display: flex; align-items: center; gap: 2px;
}
.card-body { padding: 12px; }
.card-body h3 { font-size: 15px; margin-bottom: 6px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.loc { font-size: 12px; color: #909399; display: flex; align-items: center; gap: 2px; margin-bottom: 8px; }
.card-bottom { display: flex; justify-content: space-between; align-items: center; }
.price { font-size: 18px; color: #e74c3c; font-weight: 700; }
.reviews { font-size: 12px; color: #c0c4cc; }
</style>

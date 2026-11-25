<template>
  <div class="merchant-dashboard">
    <h2 class="page-title">数据概览</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :sm="12" :md="6" v-for="(item, idx) in statCards" :key="idx">
        <div class="stat-card" :style="{ borderTop: '3px solid ' + item.color }">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="16">
      <el-col :md="12">
        <div class="page-card">
          <h3>近7日订单趋势</h3>
          <div ref="orderChartRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :md="12">
        <div class="page-card">
          <h3>产品销售占比</h3>
          <div ref="productChartRef" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getMerchantDashboard } from '@/api/dashboard'

const statCards = ref([])
const orderChartRef = ref()
const productChartRef = ref()

onMounted(async () => {
  const res = await getMerchantDashboard()
  const data = res.data || {}

  statCards.value = [
    { label: '总订单数', value: data.totalOrders || 0, color: '#1a5276' },
    { label: '总收入(元)', value: '¥' + (data.totalRevenue || 0), color: '#27ae60' },
    { label: '在售产品', value: data.onSaleProducts || 0, color: '#0ea5e9' },
    { label: '今日订单', value: data.todayOrders || 0, color: '#f39c12' }
  ]

  await nextTick()

  // 订单趋势
  if (orderChartRef.value) {
    const chart = echarts.init(orderChartRef.value)
    const trend = data.orderTrend || []
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: trend.map(i => i.date) },
      yAxis: { type: 'value' },
      series: [{ type: 'line', data: trend.map(i => i.count), smooth: true, areaStyle: { color: 'rgba(26,82,118,0.1)' }, lineStyle: { color: '#1a5276' }, itemStyle: { color: '#1a5276' } }],
      grid: { left: 40, right: 20, top: 20, bottom: 30 }
    })
  }

  // 产品销售
  if (productChartRef.value) {
    const chart = echarts.init(productChartRef.value)
    const sales = data.productSales || []
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie', radius: ['40%', '70%'],
        data: sales.map(i => ({ name: i.name, value: i.count })),
        label: { formatter: '{b}: {c}' }
      }],
      color: ['#1a5276', '#2980b9', '#5dade2', '#85c1e9', '#aed6f1']
    })
  }
})
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.stat-card { margin-bottom: 16px; }
.page-card h3 { font-size: 16px; color: #1a5276; margin-bottom: 16px; }
</style>

<template>
  <div class="admin-dashboard">
    <h2 class="page-title">数据概览</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :sm="12" :md="6" :lg="4" v-for="(item, idx) in statCards" :key="idx">
        <div class="stat-card" :style="{ borderTop: '3px solid ' + item.color }">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16">
      <el-col :md="12">
        <div class="page-card">
          <h3>近7日订单趋势</h3>
          <div ref="orderTrendRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :md="12">
        <div class="page-card">
          <h3>城市景点分布</h3>
          <div ref="cityDistRef" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :md="8">
        <div class="page-card">
          <h3>订单状态分布</h3>
          <div ref="orderStatusRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :md="8">
        <div class="page-card">
          <h3>用户角色分布</h3>
          <div ref="userRoleRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :md="8">
        <div class="page-card">
          <h3>商家类型分布</h3>
          <div ref="merchantTypeRef" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :md="12">
        <div class="page-card">
          <h3>近7日收入趋势</h3>
          <div ref="revenueTrendRef" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :md="12">
        <div class="page-card">
          <h3>景点评分TOP10</h3>
          <div ref="scenicRatingRef" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getAdminDashboard } from '@/api/dashboard'

const statCards = ref([])
const orderTrendRef = ref()
const cityDistRef = ref()
const orderStatusRef = ref()
const userRoleRef = ref()
const merchantTypeRef = ref()
const revenueTrendRef = ref()
const scenicRatingRef = ref()

const colors = ['#1a5276', '#2980b9', '#5dade2', '#85c1e9', '#27ae60', '#f39c12', '#e74c3c']

onMounted(async () => {
  const res = await getAdminDashboard()
  const d = res.data || {}

  statCards.value = [
    { label: '用户总数', value: d.totalUsers || 0, color: '#1a5276' },
    { label: '商家数', value: d.totalMerchants || 0, color: '#2980b9' },
    { label: '景点数', value: d.totalScenic || 0, color: '#27ae60' },
    { label: '总订单', value: d.totalOrders || 0, color: '#0ea5e9' },
    { label: '总收入(元)', value: '¥' + (d.totalRevenue || 0), color: '#f39c12' },
    { label: '待审核', value: d.pendingAudit || 0, color: '#e74c3c' },
    { label: '待处理投诉', value: d.pendingComplaints || 0, color: '#8e44ad' }
  ]

  await nextTick()
  initCharts(d)
})

function initCharts(d) {
  // 订单趋势
  initLine(orderTrendRef.value, d.orderTrend || [], '订单数')

  // 城市分布
  initBar(cityDistRef.value, d.cityDist || [])

  // 订单状态
  initPie(orderStatusRef.value, d.orderStatusDist || [])

  // 用户角色
  initPie(userRoleRef.value, d.userRoleDist || [])

  // 商家类型
  initPie(merchantTypeRef.value, d.merchantTypeDist || [])

  // 收入趋势
  initLine(revenueTrendRef.value, d.revenueTrend || [], '收入(元)')

  // 景点评分
  initHBar(scenicRatingRef.value, d.scenicRating || [])
}

function initLine(el, data, name) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.map(i => i.name ?? i.date) },
    yAxis: { type: 'value' },
    series: [{ type: 'line', name, data: data.map(i => Number(i.value ?? i.count ?? 0)), smooth: true,
      areaStyle: { color: 'rgba(26,82,118,0.1)' }, lineStyle: { color: '#1a5276' }, itemStyle: { color: '#1a5276' } }],
    grid: { left: 50, right: 20, top: 20, bottom: 30 }
  })
}

function initBar(el, data) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.map(i => i.name), axisLabel: { rotate: 30 } },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: data.map(i => i.value), itemStyle: { color: '#2980b9', borderRadius: [4,4,0,0] } }],
    grid: { left: 50, right: 20, top: 10, bottom: 50 }
  })
}

function initPie(el, data) {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption({
    tooltip: { trigger: 'item' },
    series: [{ type: 'pie', radius: ['35%', '65%'], data: data.map(i => ({ name: i.name, value: i.value })),
      label: { formatter: '{b}\n{c} ({d}%)' } }],
    color: colors
  })
}

function initHBar(el, data) {
  if (!el) return
  const chart = echarts.init(el)
  const sorted = [...data].sort((a, b) => a.value - b.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'value', max: 5 },
    yAxis: { type: 'category', data: sorted.map(i => i.name) },
    series: [{ type: 'bar', data: sorted.map(i => i.value), itemStyle: { color: '#f39c12', borderRadius: [0,4,4,0] } }],
    grid: { left: 120, right: 30, top: 10, bottom: 20 }
  })
}
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.stat-card { margin-bottom: 16px; }
.page-card { margin-bottom: 16px; }
.page-card h3 { font-size: 16px; color: #1a5276; margin-bottom: 12px; }
</style>

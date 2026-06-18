<template>
  <AppLayout title="Dashboard">
    <div class="dashboard">
      <div class="stats-grid">
        <div v-for="stat in stats" :key="stat.label" class="stat-card">
          <div class="stat-icon" :style="{ background: stat.color }">{{ stat.icon }}</div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>

      <div class="charts-row">
        <div class="chart-card">
          <h3>Platform Performance</h3>
          <v-chart :option="platformChartOption" style="height: 300px" autoresize />
        </div>
        <div class="chart-card">
          <h3>Category Engagement</h3>
          <v-chart :option="categoryChartOption" style="height: 300px" autoresize />
        </div>
      </div>

      <div class="chart-card full-width">
        <h3>Top 5 Content Performers</h3>
        <v-chart :option="topPerformersOption" style="height: 300px" autoresize />
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import AppLayout from '../components/AppLayout.vue'
import { reportApi, analyticsApi, contentApi } from '../api'

use([CanvasRenderer, BarChart, PieChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const summaryData = ref({})
const platformData = ref([])
const categoryData = ref([])
const topPerformers = ref([])

const stats = computed(() => [
  { label: 'Total Content', value: summaryData.value.totalContent || 0, icon: '📝', color: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { label: 'Total Views', value: formatNumber(summaryData.value.totalViews || 0), icon: '👁', color: 'linear-gradient(135deg,#f093fb,#f5576c)' },
  { label: 'Total Likes', value: formatNumber(summaryData.value.totalLikes || 0), icon: '❤️', color: 'linear-gradient(135deg,#4facfe,#00f2fe)' },
  { label: 'Total Shares', value: formatNumber(summaryData.value.totalShares || 0), icon: '🔄', color: 'linear-gradient(135deg,#43e97b,#38f9d7)' }
])

const platformChartOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0, itemWidth: 12 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: platformData.value.map(p => ({ name: p.name, value: p.totalViews })),
    emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
  }]
}))

const categoryChartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: categoryData.value.map(c => c.name) },
  yAxis: { type: 'value' },
  series: [{
    data: categoryData.value.map(c => c.totalLikes),
    type: 'bar',
    itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#667eea' }, { offset: 1, color: '#764ba2' }] } },
    barMaxWidth: 50
  }]
}))

const topPerformersOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'value' },
  yAxis: { type: 'category', data: topPerformers.value.map(t => t.title?.substring(0, 25) + '...') },
  series: [{
    name: 'Views',
    type: 'bar',
    data: topPerformers.value.map(t => t.totalViews),
    itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#667eea' }, { offset: 1, color: '#f093fb' }] } }
  }]
}))

function formatNumber(n) {
  if (n >= 1000000) return (n / 1000000).toFixed(1) + 'M'
  if (n >= 1000) return (n / 1000).toFixed(1) + 'K'
  return n.toString()
}

onMounted(async () => {
  try {
    const [reportRes, platformRes, categoryRes] = await Promise.all([
      reportApi.generate(),
      analyticsApi.allPlatforms(),
      analyticsApi.allCategories()
    ])
    summaryData.value = reportRes.data.summary || {}
    topPerformers.value = reportRes.data.topPerformers || []
    platformData.value = platformRes.data || []
    categoryData.value = categoryRes.data || []
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 24px; }

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a1f36;
}

.stat-label {
  font-size: 13px;
  color: #888;
  margin-top: 2px;
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.chart-card h3 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1f36;
  margin-bottom: 16px;
}

.full-width {
  grid-column: 1 / -1;
}
</style>

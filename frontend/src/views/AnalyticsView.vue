<template>
  <AppLayout title="Multi-Dimensional Analytics">
    <div class="analytics-view">
      <div class="filter-bar">
        <div class="filter-tabs">
          <button v-for="tab in tabs" :key="tab.key" :class="['tab-btn', { active: activeTab === tab.key }]" @click="switchTab(tab.key)">
            {{ tab.label }}
          </button>
        </div>
        <div class="filter-controls">
          <template v-if="activeTab === 'platform'">
            <select v-model="selectedPlatform" @change="loadPlatformData">
              <option value="">Select Platform</option>
              <option v-for="p in platforms" :key="p" :value="p">{{ p }}</option>
            </select>
          </template>
          <template v-if="activeTab === 'category'">
            <select v-model="selectedCategory" @change="loadCategoryData">
              <option value="">Select Category</option>
              <option v-for="c in categories" :key="c" :value="c">{{ c }}</option>
            </select>
          </template>
          <template v-if="activeTab === 'period'">
            <input type="date" v-model="startDate" />
            <span>to</span>
            <input type="date" v-model="endDate" />
            <button class="btn-primary" @click="loadPeriodData">Analyze</button>
          </template>
        </div>
      </div>

      <div v-if="analyticsData" class="metrics-row">
        <div v-for="m in metricCards" :key="m.label" class="metric-card">
          <div class="metric-value">{{ m.value }}</div>
          <div class="metric-label">{{ m.label }}</div>
        </div>
      </div>

      <div v-if="analyticsData && analyticsData.timeSeries && analyticsData.timeSeries.length" class="charts-grid">
        <div class="chart-card">
          <h3>Views Over Time</h3>
          <v-chart :option="viewsTimeChart" style="height: 280px" autoresize />
        </div>
        <div class="chart-card">
          <h3>Engagement Metrics</h3>
          <v-chart :option="engagementChart" style="height: 280px" autoresize />
        </div>
      </div>

      <div v-if="activeTab === 'overview'" class="charts-grid">
        <div class="chart-card">
          <h3>Views by Platform</h3>
          <v-chart :option="platformOverviewChart" style="height: 280px" autoresize />
        </div>
        <div class="chart-card">
          <h3>Engagement Rate by Category</h3>
          <v-chart :option="categoryEngagementChart" style="height: 280px" autoresize />
        </div>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import AppLayout from '../components/AppLayout.vue'
import { analyticsApi, contentApi } from '../api'

use([CanvasRenderer, BarChart, LineChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const activeTab = ref('overview')
const analyticsData = ref(null)
const platforms = ref([])
const categories = ref([])
const selectedPlatform = ref('')
const selectedCategory = ref('')
const startDate = ref('')
const endDate = ref('')
const overviewPlatforms = ref([])
const overviewCategories = ref([])

const tabs = [
  { key: 'overview', label: 'Overview' },
  { key: 'platform', label: 'By Platform' },
  { key: 'category', label: 'By Category' },
  { key: 'period', label: 'By Period' }
]

const metricCards = computed(() => {
  if (!analyticsData.value) return []
  return [
    { label: 'Total Views', value: formatNumber(analyticsData.value.totalViews) },
    { label: 'Total Likes', value: formatNumber(analyticsData.value.totalLikes) },
    { label: 'Total Shares', value: formatNumber(analyticsData.value.totalShares) },
    { label: 'Total Comments', value: formatNumber(analyticsData.value.totalComments) },
    { label: 'Avg Watch Time', value: (analyticsData.value.avgWatchTime || 0).toFixed(1) + ' min' },
    { label: 'Avg Bounce Rate', value: (analyticsData.value.avgBounceRate || 0).toFixed(1) + '%' },
    { label: 'Engagement Rate', value: (analyticsData.value.engagementRate || 0).toFixed(2) + '%' }
  ]
})

const viewsTimeChart = computed(() => {
  const ts = analyticsData.value?.timeSeries || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ts.map(t => t.date), axisLabel: { rotate: 45 } },
    yAxis: { type: 'value' },
    series: [{ name: 'Views', type: 'line', data: ts.map(t => t.views), smooth: true, areaStyle: { opacity: 0.3 }, itemStyle: { color: '#667eea' } }]
  }
})

const engagementChart = computed(() => {
  const ts = analyticsData.value?.timeSeries || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['Likes', 'Shares', 'Comments'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ts.map(t => t.date), axisLabel: { rotate: 45 } },
    yAxis: { type: 'value' },
    series: [
      { name: 'Likes', type: 'bar', data: ts.map(t => t.likes), itemStyle: { color: '#f093fb' } },
      { name: 'Shares', type: 'bar', data: ts.map(t => t.shares), itemStyle: { color: '#43e97b' } },
      { name: 'Comments', type: 'bar', data: ts.map(t => t.comments), itemStyle: { color: '#4facfe' } }
    ]
  }
})

const platformOverviewChart = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['35%', '65%'],
    data: overviewPlatforms.value.map(p => ({ name: p.name, value: p.totalViews }))
  }]
}))

const categoryEngagementChart = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: overviewCategories.value.map(c => c.name) },
  yAxis: { type: 'value', name: 'Rate (%)' },
  series: [{
    name: 'Engagement Rate',
    type: 'bar',
    data: overviewCategories.value.map(c => c.engagementRate?.toFixed(2)),
    itemStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#43e97b' }, { offset: 1, color: '#38f9d7' }] } }
  }]
}))

function formatNumber(n) {
  if (!n) return '0'
  if (n >= 1000000) return (n / 1000000).toFixed(1) + 'M'
  if (n >= 1000) return (n / 1000).toFixed(1) + 'K'
  return n.toString()
}

async function switchTab(tab) {
  activeTab.value = tab
  analyticsData.value = null
}

async function loadPlatformData() {
  if (!selectedPlatform.value) return
  const res = await analyticsApi.byPlatform(selectedPlatform.value)
  analyticsData.value = res.data
}

async function loadCategoryData() {
  if (!selectedCategory.value) return
  const res = await analyticsApi.byCategory(selectedCategory.value)
  analyticsData.value = res.data
}

async function loadPeriodData() {
  if (!startDate.value || !endDate.value) return
  const res = await analyticsApi.byPeriod(startDate.value, endDate.value)
  analyticsData.value = res.data
}

onMounted(async () => {
  const [pRes, cRes, platRes, catRes] = await Promise.all([
    contentApi.getPlatforms(),
    contentApi.getCategories(),
    analyticsApi.allPlatforms(),
    analyticsApi.allCategories()
  ])
  platforms.value = pRes.data
  categories.value = cRes.data
  overviewPlatforms.value = platRes.data
  overviewCategories.value = catRes.data
})
</script>

<style scoped>
.analytics-view { display: flex; flex-direction: column; gap: 20px; }

.filter-bar {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.filter-tabs { display: flex; gap: 6px; }

.tab-btn {
  padding: 7px 16px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.2s;
}

.tab-btn.active {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border-color: transparent;
}

.filter-controls { display: flex; align-items: center; gap: 10px; flex: 1; }
.filter-controls select, .filter-controls input[type=date] { padding: 8px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; }

.btn-primary { padding: 8px 16px; background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; border: none; border-radius: 8px; cursor: pointer; font-size: 13px; }

.metrics-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.metric-card {
  flex: 1;
  min-width: 120px;
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.metric-value { font-size: 20px; font-weight: 700; color: #667eea; }
.metric-label { font-size: 12px; color: #888; margin-top: 4px; }

.charts-grid {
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

.chart-card h3 { font-size: 14px; font-weight: 600; color: #1a1f36; margin-bottom: 14px; }
</style>

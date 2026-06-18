<template>
  <AppLayout title="Performance Reports">
    <div class="report-view">
      <div class="report-actions">
        <button class="btn-primary" @click="loadReport" :disabled="loading">
          {{ loading ? 'Generating...' : 'Generate Report' }}
        </button>
      </div>

      <div v-if="report" class="report-content">
        <div class="summary-cards">
          <div v-for="(value, key) in summaryItems" :key="key" class="summary-card">
            <div class="summary-value">{{ value }}</div>
            <div class="summary-label">{{ formatKey(key) }}</div>
          </div>
        </div>

        <div class="ranking-section">
          <h3>Content Ranking by Composite Score</h3>
          <v-chart :option="rankingChartOption" style="height: 360px" autoresize />
        </div>

        <div class="performers-grid">
          <div class="performer-card top">
            <h3>Top 5 Performers</h3>
            <div v-for="(item, idx) in report.topPerformers" :key="item.id" class="performer-item">
              <span class="rank top-rank">{{ idx + 1 }}</span>
              <div class="performer-info">
                <div class="performer-title">{{ item.title }}</div>
                <div class="performer-meta">
                  <span class="badge">{{ item.platform }}</span>
                  <span class="score">Score: {{ item.compositeScore?.toFixed(0) }}</span>
                </div>
              </div>
              <div class="performer-views">{{ formatNumber(item.totalViews) }} views</div>
            </div>
          </div>

          <div class="performer-card bottom">
            <h3>Bottom 5 Performers</h3>
            <div v-for="(item, idx) in report.bottomPerformers" :key="item.id" class="performer-item">
              <span class="rank bottom-rank">{{ idx + 1 }}</span>
              <div class="performer-info">
                <div class="performer-title">{{ item.title }}</div>
                <div class="performer-meta">
                  <span class="badge">{{ item.platform }}</span>
                  <span class="score">Score: {{ item.compositeScore?.toFixed(0) }}</span>
                </div>
              </div>
              <div class="performer-views">{{ formatNumber(item.totalViews) }} views</div>
            </div>
          </div>
        </div>

        <div class="trend-section">
          <h3>Performance Trend</h3>
          <v-chart :option="trendChartOption" style="height: 300px" autoresize />
        </div>

        <div v-if="ranking.length" class="benchmark-section">
          <h3>Content Benchmarking</h3>
          <div class="benchmark-select">
            <select v-model="selectedContentId" @change="loadBenchmark">
              <option value="">Select content to benchmark...</option>
              <option v-for="item in ranking" :key="item.id" :value="item.id">{{ item.title }}</option>
            </select>
          </div>
          <div v-if="benchmark" class="benchmark-result">
            <div class="bench-cards">
              <div class="bench-card">
                <div class="bench-label">Composite Score</div>
                <div class="bench-value primary">{{ benchmark.compositeScore?.toFixed(1) }}</div>
              </div>
              <div class="bench-card">
                <div class="bench-label">Category Average</div>
                <div class="bench-value">{{ benchmark.categoryAverageScore?.toFixed(1) }}</div>
              </div>
              <div class="bench-card">
                <div class="bench-label">vs Category</div>
                <div class="bench-value" :class="benchmark.percentageVsCategory >= 0 ? 'positive' : 'negative'">
                  {{ benchmark.percentageVsCategory >= 0 ? '+' : '' }}{{ benchmark.percentageVsCategory?.toFixed(1) }}%
                </div>
              </div>
            </div>
            <v-chart :option="benchmarkChartOption" style="height: 260px" autoresize />
          </div>
        </div>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, RadarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent, RadarComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import AppLayout from '../components/AppLayout.vue'
import { reportApi } from '../api'

use([CanvasRenderer, BarChart, LineChart, RadarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, RadarComponent])

const report = ref(null)
const ranking = ref([])
const benchmark = ref(null)
const loading = ref(false)
const selectedContentId = ref('')

const summaryItems = computed(() => {
  if (!report.value?.summary) return {}
  const s = report.value.summary
  return {
    totalContent: s.totalContent,
    totalViews: formatNumber(s.totalViews),
    totalLikes: formatNumber(s.totalLikes),
    totalShares: formatNumber(s.totalShares),
    totalComments: formatNumber(s.totalComments),
    avgBounceRate: (s.avgBounceRate || 0).toFixed(1) + '%',
    avgWatchTime: (s.avgWatchTime || 0).toFixed(1) + ' min'
  }
})

const rankingChartOption = computed(() => {
  const data = (report.value?.rankingData || []).slice(0, 10)
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: 'Score' },
    yAxis: { type: 'category', data: data.map(d => d.title?.substring(0, 20) + '...'), axisLabel: { fontSize: 11 } },
    series: [{
      name: 'Composite Score',
      type: 'bar',
      data: data.map(d => d.compositeScore?.toFixed(0)),
      itemStyle: { color: (params) => {
        const colors = ['#667eea', '#764ba2', '#f093fb', '#4facfe', '#43e97b', '#f5576c', '#fa709a', '#fee140', '#30cfd0', '#a18cd1']
        return colors[params.dataIndex % colors.length]
      }}
    }]
  }
})

const trendChartOption = computed(() => {
  const td = report.value?.trendData || []
  const grouped = {}
  td.forEach(d => {
    if (!grouped[d.date]) grouped[d.date] = { views: 0, likes: 0 }
    grouped[d.date].views += d.views
    grouped[d.date].likes += d.likes
  })
  const dates = Object.keys(grouped).sort()
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['Total Views', 'Total Likes'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
    yAxis: { type: 'value' },
    series: [
      { name: 'Total Views', type: 'line', data: dates.map(d => grouped[d].views), smooth: true, itemStyle: { color: '#667eea' } },
      { name: 'Total Likes', type: 'line', data: dates.map(d => grouped[d].likes), smooth: true, itemStyle: { color: '#f093fb' } }
    ]
  }
})

const benchmarkChartOption = computed(() => {
  if (!benchmark.value) return {}
  const cs = benchmark.value.contentStats || {}
  const cat = benchmark.value.categoryStats || {}
  return {
    tooltip: {},
    legend: { data: ['This Content', 'Category Average'] },
    radar: {
      indicator: [
        { name: 'Views', max: Math.max(cs.totalViews || 0, (cat.avgViews || 0) * 2) },
        { name: 'Likes', max: Math.max(cs.totalLikes || 0, (cat.avgLikes || 0) * 2) },
        { name: 'Shares', max: Math.max(cs.totalShares || 0, (cat.avgShares || 0) * 2) },
        { name: 'Comments', max: Math.max(cs.totalComments || 0, (cat.avgComments || 0) * 2) }
      ]
    },
    series: [{
      type: 'radar',
      data: [
        { value: [cs.totalViews, cs.totalLikes, cs.totalShares, cs.totalComments], name: 'This Content', itemStyle: { color: '#667eea' }, areaStyle: { opacity: 0.3 } },
        { value: [cat.avgViews, cat.avgLikes, cat.avgShares, cat.avgComments], name: 'Category Average', itemStyle: { color: '#f093fb' }, areaStyle: { opacity: 0.3 } }
      ]
    }]
  }
})

function formatNumber(n) {
  if (!n && n !== 0) return '-'
  if (n >= 1000000) return (n / 1000000).toFixed(1) + 'M'
  if (n >= 1000) return (n / 1000).toFixed(1) + 'K'
  return n.toString()
}

function formatKey(key) {
  return key.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase())
}

async function loadReport() {
  loading.value = true
  try {
    const res = await reportApi.generate()
    report.value = res.data
    const rankRes = await reportApi.getRanking()
    ranking.value = rankRes.data
  } finally {
    loading.value = false
  }
}

async function loadBenchmark() {
  if (!selectedContentId.value) { benchmark.value = null; return }
  const res = await reportApi.getBenchmark(selectedContentId.value)
  benchmark.value = res.data
}

onMounted(() => {
  loadReport()
})
</script>

<style scoped>
.report-view { display: flex; flex-direction: column; gap: 24px; }

.report-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-primary { padding: 10px 24px; background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; font-weight: 600; }
.btn-primary:disabled { opacity: 0.7; cursor: not-allowed; }

.report-content { display: flex; flex-direction: column; gap: 24px; }

.summary-cards { display: grid; grid-template-columns: repeat(7, 1fr); gap: 12px; }
.summary-card { background: #fff; border-radius: 10px; padding: 16px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.summary-value { font-size: 20px; font-weight: 700; color: #1a1f36; }
.summary-label { font-size: 11px; color: #888; margin-top: 4px; }

.ranking-section, .trend-section, .benchmark-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.ranking-section h3, .trend-section h3, .benchmark-section h3 { font-size: 15px; font-weight: 700; color: #1a1f36; margin-bottom: 16px; }

.performers-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }

.performer-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.performer-card h3 { font-size: 15px; font-weight: 700; margin-bottom: 16px; }
.performer-card.top h3 { color: #38a169; }
.performer-card.bottom h3 { color: #e53e3e; }

.performer-item { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.performer-item:last-child { border-bottom: none; }

.rank { width: 28px; height: 28px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 700; flex-shrink: 0; }
.top-rank { background: #c6f6d5; color: #276749; }
.bottom-rank { background: #fed7d7; color: #c53030; }

.performer-info { flex: 1; }
.performer-title { font-size: 13px; font-weight: 600; color: #1a1f36; }
.performer-meta { display: flex; align-items: center; gap: 8px; margin-top: 3px; }
.badge { padding: 2px 8px; background: #e8effe; color: #667eea; border-radius: 10px; font-size: 11px; font-weight: 600; }
.score { font-size: 11px; color: #888; }
.performer-views { font-size: 13px; font-weight: 700; color: #667eea; flex-shrink: 0; }

.benchmark-select { margin-bottom: 16px; }
.benchmark-select select { padding: 10px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; min-width: 300px; outline: none; }

.bench-cards { display: flex; gap: 16px; margin-bottom: 20px; }
.bench-card { flex: 1; background: #f8f9fa; border-radius: 10px; padding: 16px; text-align: center; }
.bench-label { font-size: 12px; color: #888; margin-bottom: 6px; }
.bench-value { font-size: 22px; font-weight: 700; color: #1a1f36; }
.bench-value.primary { color: #667eea; }
.bench-value.positive { color: #38a169; }
.bench-value.negative { color: #e53e3e; }
</style>

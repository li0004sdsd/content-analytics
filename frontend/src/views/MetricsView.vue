<template>
  <AppLayout title="Metrics Ingestion">
    <div class="metrics-view">
      <div class="ingest-card">
        <h3>Ingest Metrics Data</h3>
        <form @submit.prevent="handleIngest">
          <div class="form-row">
            <div class="form-group">
              <label>Content</label>
              <select v-model="form.contentId" required>
                <option value="">Select content...</option>
                <option v-for="c in contents" :key="c.id" :value="c.id">{{ c.title }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>Date</label>
              <input v-model="form.date" type="date" required />
            </div>
          </div>
          <div class="metrics-grid">
            <div class="form-group">
              <label>Views</label>
              <input v-model.number="form.views" type="number" min="0" placeholder="0" />
            </div>
            <div class="form-group">
              <label>Likes</label>
              <input v-model.number="form.likes" type="number" min="0" placeholder="0" />
            </div>
            <div class="form-group">
              <label>Shares</label>
              <input v-model.number="form.shares" type="number" min="0" placeholder="0" />
            </div>
            <div class="form-group">
              <label>Comments</label>
              <input v-model.number="form.comments" type="number" min="0" placeholder="0" />
            </div>
            <div class="form-group">
              <label>Watch Time (min)</label>
              <input v-model.number="form.watchTime" type="number" min="0" step="0.1" placeholder="0.0" />
            </div>
            <div class="form-group">
              <label>Bounce Rate (%)</label>
              <input v-model.number="form.bounceRate" type="number" min="0" max="100" step="0.1" placeholder="0.0" />
            </div>
          </div>
          <div v-if="successMsg" class="success-msg">{{ successMsg }}</div>
          <div v-if="errorMsg" class="error-msg">{{ errorMsg }}</div>
          <button type="submit" class="btn-primary" :disabled="loading">
            {{ loading ? 'Ingesting...' : 'Ingest Metrics' }}
          </button>
        </form>
      </div>

      <div class="table-card">
        <h3>Recent Metrics</h3>
        <table>
          <thead>
            <tr>
              <th>Content</th>
              <th>Date</th>
              <th>Views</th>
              <th>Likes</th>
              <th>Shares</th>
              <th>Comments</th>
              <th>Watch Time</th>
              <th>Bounce Rate</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="m in recentMetrics" :key="m.id">
              <td>{{ m.content?.title?.substring(0, 30) }}...</td>
              <td>{{ m.date }}</td>
              <td>{{ m.views?.toLocaleString() }}</td>
              <td>{{ m.likes?.toLocaleString() }}</td>
              <td>{{ m.shares?.toLocaleString() }}</td>
              <td>{{ m.comments?.toLocaleString() }}</td>
              <td>{{ m.watchTime?.toFixed(1) }} min</td>
              <td>{{ m.bounceRate?.toFixed(1) }}%</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import AppLayout from '../components/AppLayout.vue'
import { contentApi, metricsApi } from '../api'

const contents = ref([])
const recentMetrics = ref([])
const loading = ref(false)
const successMsg = ref('')
const errorMsg = ref('')

const form = reactive({
  contentId: '',
  date: new Date().toISOString().split('T')[0],
  views: 0,
  likes: 0,
  shares: 0,
  comments: 0,
  watchTime: 0,
  bounceRate: 0
})

async function handleIngest() {
  loading.value = true
  successMsg.value = ''
  errorMsg.value = ''
  try {
    await metricsApi.ingest(form)
    successMsg.value = 'Metrics ingested successfully!'
    await loadMetrics()
  } catch (e) {
    errorMsg.value = 'Failed to ingest metrics. Please try again.'
  } finally {
    loading.value = false
  }
}

async function loadMetrics() {
  const res = await metricsApi.getAll()
  recentMetrics.value = res.data.slice(-20).reverse()
}

onMounted(async () => {
  const res = await contentApi.getAll()
  contents.value = res.data
  await loadMetrics()
})
</script>

<style scoped>
.metrics-view { display: flex; flex-direction: column; gap: 24px; }

.ingest-card, .table-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.ingest-card h3, .table-card h3 { font-size: 16px; font-weight: 700; color: #1a1f36; margin-bottom: 20px; }

.form-row { display: flex; gap: 16px; margin-bottom: 4px; }
.metrics-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; margin-bottom: 16px; }

.form-group { flex: 1; margin-bottom: 16px; }
.form-group label { display: block; font-size: 13px; font-weight: 600; color: #555; margin-bottom: 6px; }
.form-group input, .form-group select { width: 100%; padding: 10px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; }
.form-group input:focus, .form-group select:focus { border-color: #667eea; }

.success-msg { background: #f0fff4; color: #38a169; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 16px; border: 1px solid #c6f6d5; }
.error-msg { background: #fff5f5; color: #e53e3e; padding: 10px 14px; border-radius: 8px; font-size: 13px; margin-bottom: 16px; border: 1px solid #fed7d7; }

.btn-primary { padding: 10px 24px; background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; font-weight: 600; }
.btn-primary:disabled { opacity: 0.7; cursor: not-allowed; }

table { width: 100%; border-collapse: collapse; }
th { background: #f8f9fa; padding: 10px 14px; text-align: left; font-size: 12px; font-weight: 600; color: #888; border-bottom: 1px solid #eee; }
td { padding: 10px 14px; font-size: 13px; border-bottom: 1px solid #f5f5f5; }
tr:last-child td { border-bottom: none; }
tr:hover td { background: #fafafa; }
</style>

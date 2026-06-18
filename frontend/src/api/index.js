import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8049/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data)
}

export const contentApi = {
  getAll: () => api.get('/content'),
  getById: (id) => api.get(`/content/${id}`),
  create: (data) => api.post('/content', data),
  update: (id, data) => api.put(`/content/${id}`, data),
  delete: (id) => api.delete(`/content/${id}`),
  getPlatforms: () => api.get('/content/platforms'),
  getCategories: () => api.get('/content/categories'),
  getAuthors: () => api.get('/content/authors')
}

export const metricsApi = {
  ingest: (data) => api.post('/metrics/ingest', data),
  getByContent: (contentId) => api.get(`/metrics/content/${contentId}`),
  getAll: () => api.get('/metrics')
}

export const analyticsApi = {
  byPlatform: (platform) => api.get(`/analytics/platform/${platform}`),
  byCategory: (category) => api.get(`/analytics/category/${category}`),
  byAuthor: (author) => api.get(`/analytics/author/${author}`),
  byPeriod: (startDate, endDate) => api.get('/analytics/period', { params: { startDate, endDate } }),
  allPlatforms: () => api.get('/analytics/platforms'),
  allCategories: () => api.get('/analytics/categories')
}

export const reportApi = {
  generate: () => api.get('/reports'),
  getRanking: () => api.get('/reports/ranking'),
  getBenchmark: (contentId) => api.get(`/reports/benchmark/${contentId}`)
}

export default api

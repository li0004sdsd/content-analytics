import { defineStore } from 'pinia'
import { ref } from 'vue'
import { analyticsApi } from '../api'

export const useAnalyticsStore = defineStore('analytics', () => {
  const platformData = ref([])
  const categoryData = ref([])
  const currentAnalytics = ref(null)
  const loading = ref(false)

  async function fetchAllPlatforms() {
    loading.value = true
    try {
      const res = await analyticsApi.allPlatforms()
      platformData.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function fetchAllCategories() {
    loading.value = true
    try {
      const res = await analyticsApi.allCategories()
      categoryData.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function analyzeByPlatform(platform) {
    loading.value = true
    try {
      const res = await analyticsApi.byPlatform(platform)
      currentAnalytics.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function analyzeByCategory(category) {
    loading.value = true
    try {
      const res = await analyticsApi.byCategory(category)
      currentAnalytics.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function analyzeByPeriod(startDate, endDate) {
    loading.value = true
    try {
      const res = await analyticsApi.byPeriod(startDate, endDate)
      currentAnalytics.value = res.data
    } finally {
      loading.value = false
    }
  }

  return { platformData, categoryData, currentAnalytics, loading, fetchAllPlatforms, fetchAllCategories, analyzeByPlatform, analyzeByCategory, analyzeByPeriod }
})

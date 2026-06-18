import { defineStore } from 'pinia'
import { ref } from 'vue'
import { reportApi } from '../api'

export const useReportStore = defineStore('report', () => {
  const report = ref(null)
  const ranking = ref([])
  const benchmark = ref(null)
  const loading = ref(false)

  async function generateReport() {
    loading.value = true
    try {
      const res = await reportApi.generate()
      report.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function fetchRanking() {
    loading.value = true
    try {
      const res = await reportApi.getRanking()
      ranking.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function fetchBenchmark(contentId) {
    loading.value = true
    try {
      const res = await reportApi.getBenchmark(contentId)
      benchmark.value = res.data
    } finally {
      loading.value = false
    }
  }

  return { report, ranking, benchmark, loading, generateReport, fetchRanking, fetchBenchmark }
})

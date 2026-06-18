import { defineStore } from 'pinia'
import { ref } from 'vue'
import { contentApi } from '../api'

export const useContentStore = defineStore('content', () => {
  const contents = ref([])
  const platforms = ref([])
  const categories = ref([])
  const authors = ref([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try {
      const res = await contentApi.getAll()
      contents.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function fetchFilters() {
    const [p, c, a] = await Promise.all([
      contentApi.getPlatforms(),
      contentApi.getCategories(),
      contentApi.getAuthors()
    ])
    platforms.value = p.data
    categories.value = c.data
    authors.value = a.data
  }

  async function create(data) {
    await contentApi.create(data)
    await fetchAll()
  }

  async function update(id, data) {
    await contentApi.update(id, data)
    await fetchAll()
  }

  async function remove(id) {
    await contentApi.delete(id)
    await fetchAll()
  }

  return { contents, platforms, categories, authors, loading, fetchAll, fetchFilters, create, update, remove }
})

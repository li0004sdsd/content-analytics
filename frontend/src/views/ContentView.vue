<template>
  <AppLayout title="Content Management">
    <div class="content-view">
      <div class="toolbar">
        <div class="filters">
          <select v-model="filterPlatform" @change="applyFilter">
            <option value="">All Platforms</option>
            <option v-for="p in contentStore.platforms" :key="p" :value="p">{{ p }}</option>
          </select>
          <select v-model="filterCategory" @change="applyFilter">
            <option value="">All Categories</option>
            <option v-for="c in contentStore.categories" :key="c" :value="c">{{ c }}</option>
          </select>
        </div>
        <button class="btn-primary" @click="openCreateModal">+ Add Content</button>
      </div>

      <div class="table-card">
        <table>
          <thead>
            <tr>
              <th>Title</th>
              <th>Platform</th>
              <th>Category</th>
              <th>Author</th>
              <th>Published</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredContent" :key="item.id">
              <td>{{ item.title }}</td>
              <td><span class="badge platform">{{ item.platform }}</span></td>
              <td><span class="badge category">{{ item.category }}</span></td>
              <td>{{ item.author }}</td>
              <td>{{ formatDate(item.publishedAt) }}</td>
              <td>
                <button class="btn-edit" @click="openEditModal(item)">Edit</button>
                <button class="btn-delete" @click="deleteItem(item.id)">Delete</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
        <div class="modal">
          <h3>{{ editingId ? 'Edit Content' : 'Add Content' }}</h3>
          <form @submit.prevent="saveContent">
            <div class="form-row">
              <div class="form-group">
                <label>Title</label>
                <input v-model="form.title" required placeholder="Content title" />
              </div>
              <div class="form-group">
                <label>Platform</label>
                <input v-model="form.platform" required placeholder="e.g. YouTube" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>Category</label>
                <input v-model="form.category" required placeholder="e.g. Technology" />
              </div>
              <div class="form-group">
                <label>Author</label>
                <input v-model="form.author" required placeholder="Author name" />
              </div>
            </div>
            <div class="form-group">
              <label>Description</label>
              <textarea v-model="form.description" placeholder="Content description" rows="3" />
            </div>
            <div class="modal-actions">
              <button type="button" class="btn-cancel" @click="closeModal">Cancel</button>
              <button type="submit" class="btn-primary">{{ editingId ? 'Update' : 'Create' }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import AppLayout from '../components/AppLayout.vue'
import { useContentStore } from '../stores/content'

const contentStore = useContentStore()
const filterPlatform = ref('')
const filterCategory = ref('')
const showModal = ref(false)
const editingId = ref(null)
const form = reactive({ title: '', platform: '', category: '', author: '', description: '' })

const filteredContent = computed(() => {
  return contentStore.contents.filter(c => {
    if (filterPlatform.value && c.platform !== filterPlatform.value) return false
    if (filterCategory.value && c.category !== filterCategory.value) return false
    return true
  })
})

function openCreateModal() {
  editingId.value = null
  Object.assign(form, { title: '', platform: '', category: '', author: '', description: '' })
  showModal.value = true
}

function openEditModal(item) {
  editingId.value = item.id
  Object.assign(form, { title: item.title, platform: item.platform, category: item.category, author: item.author, description: item.description || '' })
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

function applyFilter() {}

async function saveContent() {
  if (editingId.value) {
    await contentStore.update(editingId.value, form)
  } else {
    await contentStore.create(form)
  }
  closeModal()
}

async function deleteItem(id) {
  if (confirm('Delete this content?')) {
    await contentStore.remove(id)
  }
}

function formatDate(d) {
  if (!d) return '-'
  return new Date(d).toLocaleDateString()
}

onMounted(async () => {
  await Promise.all([contentStore.fetchAll(), contentStore.fetchFilters()])
})
</script>

<style scoped>
.content-view { display: flex; flex-direction: column; gap: 16px; }

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.filters { display: flex; gap: 12px; }

.filters select {
  padding: 8px 14px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  outline: none;
}

.btn-primary {
  padding: 8px 20px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
}

.table-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  overflow: hidden;
}

table { width: 100%; border-collapse: collapse; }

th {
  background: #f8f9fa;
  padding: 12px 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: #888;
  border-bottom: 1px solid #eee;
}

td {
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f5f5f5;
}

tr:last-child td { border-bottom: none; }
tr:hover td { background: #fafafa; }

.badge {
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.badge.platform { background: #e8effe; color: #667eea; }
.badge.category { background: #e8fef3; color: #38a169; }

.btn-edit {
  padding: 4px 12px;
  background: #e8effe;
  color: #667eea;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 6px;
}

.btn-delete {
  padding: 4px 12px;
  background: #fff5f5;
  color: #e53e3e;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  width: 560px;
  max-width: 95vw;
}

.modal h3 { font-size: 18px; font-weight: 700; margin-bottom: 20px; color: #1a1f36; }

.form-row { display: flex; gap: 16px; }

.form-group { flex: 1; margin-bottom: 16px; }
.form-group label { display: block; font-size: 13px; font-weight: 600; color: #555; margin-bottom: 6px; }
.form-group input, .form-group textarea { width: 100%; padding: 10px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; resize: vertical; }
.form-group input:focus, .form-group textarea:focus { border-color: #667eea; }

.modal-actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 8px; }

.btn-cancel { padding: 8px 20px; background: #f5f5f5; color: #666; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; }
</style>

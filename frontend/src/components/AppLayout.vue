<template>
  <div class="layout">
    <AppSidebar />
    <div class="main-content">
      <AppHeader :title="title" />
      <div class="page-content">
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup>
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'

const props = defineProps({
  title: { type: String, default: 'Dashboard' }
})
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.main-content {
  margin-left: 240px;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.page-content {
  flex: 1;
  padding: 24px;
}
</style>

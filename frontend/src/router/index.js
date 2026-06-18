import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import DashboardView from '../views/DashboardView.vue'
import ContentView from '../views/ContentView.vue'
import MetricsView from '../views/MetricsView.vue'
import AnalyticsView from '../views/AnalyticsView.vue'
import ReportView from '../views/ReportView.vue'

const routes = [
  { path: '/login', component: LoginView, meta: { public: true } },
  { path: '/', redirect: '/dashboard' },
  {
    path: '/dashboard',
    component: DashboardView,
    meta: { requiresAuth: true }
  },
  {
    path: '/content',
    component: ContentView,
    meta: { requiresAuth: true }
  },
  {
    path: '/metrics',
    component: MetricsView,
    meta: { requiresAuth: true }
  },
  {
    path: '/analytics',
    component: AnalyticsView,
    meta: { requiresAuth: true }
  },
  {
    path: '/reports',
    component: ReportView,
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.path === '/login' && authStore.isAuthenticated) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router

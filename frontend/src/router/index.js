import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'batches', name: 'batches', component: () => import('../views/Batches.vue') },
      { path: 'farming', name: 'farming', component: () => import('../views/Farming.vue') },
      { path: 'inspection', name: 'inspection', component: () => import('../views/Inspection.vue') },
      { path: 'trace', name: 'trace', component: () => import('../views/TraceCodes.vue') },
      { path: 'recall', name: 'recall', component: () => import('../views/Recall.vue') },
      { path: 'users', name: 'users', component: () => import('../views/Users.vue') }
    ]
  }
]

const router = createRouter({
  // 使用 hash 模式：部署到网关的 /admin/ 静态目录时，不需要服务端做路由回退
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const hasToken = !!localStorage.getItem('token')
  if (to.path !== '/login' && !hasToken) {
    return '/login'
  }
  return true
})

export default router

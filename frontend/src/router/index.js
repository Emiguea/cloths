import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '../views/Layout.vue'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '工作台', icon: 'el-icon-s-home' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('../views/orders/OrderList.vue'),
        meta: { title: '生产订单管理', icon: 'el-icon-s-order' }
      },
      {
        path: 'materials',
        name: 'Materials',
        component: () => import('../views/materials/MaterialList.vue'),
        meta: { title: '物料库存查询', icon: 'el-icon-s-goods' }
      },
      {
        path: 'progress',
        name: 'Progress',
        component: () => import('../views/progress/ProgressList.vue'),
        meta: { title: '生产进度跟踪', icon: 'el-icon-time' }
      },
      {
        path: 'inventory-alerts',
        name: 'InventoryAlerts',
        component: () => import('../views/inventory/InventoryAlertList.vue'),
        meta: { title: '库存预警列表', icon: 'el-icon-warning-outline' }
      },
      {
        path: 'quality-inspections',
        name: 'QualityInspections',
        component: () => import('../views/quality/QualityInspectionList.vue'),
        meta: { title: '质检记录', icon: 'el-icon-s-claim' }
      },
      {
        path: 'defective-products',
        name: 'DefectiveProducts',
        component: () => import('../views/quality/DefectiveProductList.vue'),
        meta: { title: '不合格品管理', icon: 'el-icon-error' }
      },
      {
        path: 'quality-trace',
        name: 'QualityTrace',
        component: () => import('../views/quality/QualityTrace.vue'),
        meta: { title: '质量追溯', icon: 'el-icon-search' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/statistics/Statistics.vue'),
        meta: { title: '产量统计报表', icon: 'el-icon-s-data' }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    next()
  } else {
    const isLoggedIn = store.getters.isLoggedIn
    if (isLoggedIn) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router

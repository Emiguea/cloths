import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '../views/Layout.vue'

Vue.use(VueRouter)

const routes = [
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

export default router

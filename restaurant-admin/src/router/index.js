import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { useAuthStore } from '@/stores/auth'

NProgress.configure({ showSpinner: false })

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页概况', icon: 'Odometer', requiresAuth: true }
      },
      {
        path: 'dish',
        name: 'Dish',
        component: () => import('@/views/dish/DishManage.vue'),
        meta: { title: '菜品管理', icon: 'Food', requiresAuth: true }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/OrderManage.vue'),
        meta: { title: '订单管理', icon: 'List', requiresAuth: true }
      },
      {
        path: 'kitchen',
        name: 'Kitchen',
        component: () => import('@/views/kitchen/KitchenBoard.vue'),
        meta: { title: '厨房看板', icon: 'SetUp', requiresAuth: true }
      },
      {
        path: 'member',
        name: 'Member',
        component: () => import('@/views/member/MemberManage.vue'),
        meta: { title: '会员管理', icon: 'User', requiresAuth: true }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('@/views/inventory/InventoryManage.vue'),
        meta: { title: '库存管理', icon: 'Box', requiresAuth: true }
      },
      {
        path: 'report',
        name: 'Report',
        component: () => import('@/views/report/DataReport.vue'),
        meta: { title: '数据报表', icon: 'TrendCharts', requiresAuth: true }
      },
      {
        path: 'system',
        name: 'System',
        component: () => import('@/views/system/SystemManage.vue'),
        meta: { title: '系统管理', icon: 'Setting', requiresAuth: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  NProgress.start()
  const authStore = useAuthStore()
  if (to.meta.requiresAuth !== false && !authStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && authStore.isLoggedIn) {
    next('/dashboard')
  } else {
    document.title = `${to.meta.title || ''} - 餐饮管理系统`
    next()
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router

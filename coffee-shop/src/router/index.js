import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/modules/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据控制台', icon: 'DataBoard' }
      }
    ]
  },
  {
    path: '/goods',
    component: () => import('@/layout/index.vue'),
    redirect: '/goods/list',
    meta: { title: '商品管理', icon: 'Goods' },
    children: [
      {
        path: 'list',
        name: 'GoodsList',
        component: () => import('@/views/goods/list.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: 'category',
        name: 'CategoryList',
        component: () => import('@/views/goods/category.vue'),
        meta: { title: '商品分类' }
      }
    ]
  },
  {
    path: '/order',
    component: () => import('@/layout/index.vue'),
    redirect: '/order/list',
    meta: { title: '订单管理', icon: 'Tickets' },
    children: [
      {
        path: 'list',
        name: 'OrderList',
        component: () => import('@/views/order/list.vue'),
        meta: { title: '订单列表' }
      }
    ]
  },
  {
    path: '/member',
    component: () => import('@/layout/index.vue'),
    redirect: '/member/list',
    meta: { title: '会员管理', icon: 'UserFilled' },
    children: [
      {
        path: 'list',
        name: 'MemberList',
        component: () => import('@/views/member/list.vue'),
        meta: { title: '会员列表' }
      }
    ]
  },
  {
    path: '/coupon',
    component: () => import('@/layout/index.vue'),
    redirect: '/coupon/list',
    meta: { title: '优惠券管理', icon: 'Ticket' },
    children: [
      {
        path: 'list',
        name: 'CouponList',
        component: () => import('@/views/coupon/list.vue'),
        meta: { title: '优惠券列表' }
      }
    ]
  },
  {
    path: '/stock',
    component: () => import('@/layout/index.vue'),
    redirect: '/stock/list',
    meta: { title: '原料库存', icon: 'Box' },
    children: [
      {
        path: 'list',
        name: 'StockList',
        component: () => import('@/views/stock/list.vue'),
        meta: { title: '库存管理' }
      }
    ]
  },
  {
    path: '/formula',
    component: () => import('@/layout/index.vue'),
    redirect: '/formula/list',
    meta: { title: '配方管理', icon: 'CoffeeCup' },
    children: [
      {
        path: 'list',
        name: 'FormulaList',
        component: () => import('@/views/formula/list.vue'),
        meta: { title: '配方列表' }
      }
    ]
  },
  {
    path: '/employee',
    component: () => import('@/layout/index.vue'),
    redirect: '/employee/list',
    meta: { title: '员工管理', icon: 'User' },
    children: [
      {
        path: 'list',
        name: 'EmployeeList',
        component: () => import('@/views/employee/list.vue'),
        meta: { title: '员工列表' }
      },
      {
        path: 'role',
        name: 'RoleList',
        component: () => import('@/views/employee/role.vue'),
        meta: { title: '角色管理' }
      }
    ]
  },
  {
    path: '/statistics',
    component: () => import('@/layout/index.vue'),
    redirect: '/statistics/sales',
    meta: { title: '数据统计', icon: 'TrendCharts' },
    children: [
      {
        path: 'sales',
        name: 'SalesStatistics',
        component: () => import('@/views/statistics/sales.vue'),
        meta: { title: '销售统计' }
      },
      {
        path: 'goods',
        name: 'GoodsStatistics',
        component: () => import('@/views/statistics/goods.vue'),
        meta: { title: '商品统计' }
      }
    ]
  },
  {
    path: '/setting',
    component: () => import('@/layout/index.vue'),
    redirect: '/setting/store',
    meta: { title: '门店设置', icon: 'Setting' },
    children: [
      {
        path: 'store',
        name: 'StoreSetting',
        component: () => import('@/views/setting/store.vue'),
        meta: { title: '基础设置' }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 咖啡店管理系统` : '咖啡店管理系统'
  
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.path === '/login') {
    if (token) {
      next({ path: '/' })
    } else {
      next()
    }
  } else {
    if (!token) {
      ElMessage.warning('请先登录')
      next({ path: '/login', query: { redirect: to.fullPath } })
    } else {
      next()
    }
  }
})

router.afterEach(() => {
})

export default router

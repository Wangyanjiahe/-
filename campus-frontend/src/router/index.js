import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { startProgress, doneProgress } from '@/utils/progress'

const ADMIN_ROLES = ['PROVINCE_ADMIN', 'CITY_ADMIN', 'CAMPUS_MANAGER']

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    meta: { roles: ADMIN_ROLES },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '首页仪表盘' } },
      { path: 'accounts', name: 'Accounts', component: () => import('@/views/admin/Accounts.vue'), meta: { title: '账号管理' } },
      { path: 'members', name: 'Members', component: () => import('@/views/admin/Members.vue'), meta: { title: '青创人员管理' } },
      { path: 'audit', name: 'Audit', component: () => import('@/views/admin/Audit.vue'), meta: { title: '业务审核' } },
      { path: 'commission-config', name: 'CommissionConfig', component: () => import('@/views/admin/CommissionConfig.vue'), meta: { title: '佣金配置' } },
      { path: 'stats', name: 'Stats', component: () => import('@/views/admin/Stats.vue'), meta: { title: '统计报表' } },
      { path: 'logs', name: 'Logs', component: () => import('@/views/admin/Logs.vue'), meta: { title: '操作日志' } }
    ]
  },
  {
    path: '/member',
    component: () => import('@/layout/MemberLayout.vue'),
    meta: { roles: ['PRESIDENT', 'CAPTAIN', 'MEMBER'] },
    redirect: '/member/profile',
    children: [
      { path: 'profile', name: 'Profile', component: () => import('@/views/member/Profile.vue'), meta: { title: '个人中心' } },
      { path: 'develop', name: 'Develop', component: () => import('@/views/member/Develop.vue'), meta: { title: '发展成员' } },
      { path: 'business', name: 'Business', component: () => import('@/views/member/Business.vue'), meta: { title: '业务发展登记' } },
      { path: 'performance', name: 'Performance', component: () => import('@/views/member/Performance.vue'), meta: { title: '我的业绩' } },
      { path: 'commission', name: 'Commission', component: () => import('@/views/member/Commission.vue'), meta: { title: '佣金查询' } }
    ]
  },
  { path: '/', redirect: '/login' },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  startProgress()
  const userStore = useUserStore()
  // 公开页面
  if (to.meta.public) {
    // 已登录访问登录页 → 跳首页
    if (to.path === '/login' && userStore.token) {
      return next(userStore.homePath)
    }
    return next()
  }
  // 需要登录
  if (!userStore.token) {
    return next('/login')
  }
  // 角色校验
  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    return next(userStore.homePath)
  }
  next()
})

router.afterEach(() => {
  doneProgress()
})

export default router

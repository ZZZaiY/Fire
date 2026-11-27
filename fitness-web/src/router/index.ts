import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { TEACHER_ROLE } from '@/config'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '教师登录', public: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '数据总览', icon: 'Odometer' }
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('@/views/student/StudentListView.vue'),
        meta: { title: '学生管理', icon: 'User' }
      },
      {
        path: 'scores',
        name: 'Scores',
        component: () => import('@/views/score/ScoreListView.vue'),
        meta: { title: '成绩管理', icon: 'Tickets' }
      },
      {
        path: 'scores/import',
        name: 'ScoreImport',
        component: () => import('@/views/score/ScoreImportView.vue'),
        meta: { title: '成绩导入', icon: 'Upload' }
      },
      {
        path: 'stat/class',
        name: 'ClassStat',
        component: () => import('@/views/stat/ClassStatView.vue'),
        meta: { title: '班级统计', icon: 'DataLine' }
      },
      {
        path: 'stat/grade',
        name: 'GradeStat',
        component: () => import('@/views/stat/GradeStatView.vue'),
        meta: { title: '年级统计', icon: 'TrendCharts' }
      },
      {
        path: 'clock',
        name: 'ClockData',
        component: () => import('@/views/clock/ClockDataView.vue'),
        meta: { title: '打卡数据', icon: 'Calendar' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfileView.vue'),
        meta: { title: '个人中心', icon: 'Setting' }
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
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 路由守卫：无 token 跳登录；教师角色校验；已登录访问登录页回到首页
router.beforeEach((to) => {
  const userStore = useUserStore()
  const title = (to.meta.title as string) || ''
  document.title = title ? `${title} · 体测管理后台` : '体测管理后台'

  if (to.meta.public) {
    if (userStore.isLoggedIn && to.path === '/login') return { path: '/dashboard' }
    return true
  }

  if (!userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (userStore.role && userStore.role !== TEACHER_ROLE) {
    userStore.clear()
    return { path: '/login' }
  }

  return true
})

export default router

import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/user',
    component: () => import('@/layouts/UserLayout.vue'),
    redirect: '/user/home',
    meta: { title: '用户端', requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'UserHome',
        component: () => import('@/views/user/home/index.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'notice',
        name: 'UserNoticeList',
        component: () => import('@/views/user/notice/index.vue'),
        meta: { title: '公告通知', requiresAuth: true }
      },
      {
        path: 'notice/:id',
        name: 'UserNoticeDetail',
        component: () => import('@/views/user/notice/detail.vue'),
        meta: { title: '公告详情', requiresAuth: true }
      },
      {
        path: 'project',
        name: 'UserProject',
        component: () => import('@/views/user/project/index.vue'),
        meta: { title: '项目管理', requiresAuth: true }
      },
      {
        path: 'task',
        name: 'UserTask',
        component: () => import('@/views/user/task/index.vue'),
        meta: { title: '任务管理', requiresAuth: true }
      },
      {
        path: 'attendance',
        name: 'UserAttendance',
        component: () => import('@/views/user/attendance/index.vue'),
        meta: { title: '考勤签到', requiresAuth: true }
      },
      {
        path: 'leave',
        name: 'UserLeave',
        component: () => import('@/views/user/leave/index.vue'),
        meta: { title: '请假管理', requiresAuth: true }
      }
    ]
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { title: '管理端', requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/settings/index.vue'),
        meta: { title: '个人设置', requiresAuth: true }
      },
      {
        path: 'system/user',
        name: 'UserManagement',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', requiresAuth: true }
      },
      {
        path: 'office/notice',
        name: 'NoticeManagement',
        component: () => import('@/views/office/notice/index.vue'),
        meta: { title: '通知公告', requiresAuth: true }
      },
      {
        path: 'office/notice/:id',
        name: 'NoticeDetail',
        component: () => import('@/views/office/notice/detail.vue'),
        meta: { title: '公告详情', requiresAuth: true }
      },
      {
        path: 'office/project',
        name: 'ProjectManagement',
        component: () => import('@/views/office/project/index.vue'),
        meta: { title: '项目管理', requiresAuth: true }
      },
      {
        path: 'office/task',
        name: 'TaskManagement',
        component: () => import('@/views/office/task/index.vue'),
        meta: { title: '任务管理', requiresAuth: true }
      },
      {
        path: 'office/document',
        name: 'DocumentManagement',
        component: () => import('@/views/office/document/index.vue'),
        meta: { title: '文档管理', requiresAuth: true }
      },
      {
        path: 'office/attendance',
        name: 'AttendanceManagement',
        component: () => import('@/views/office/attendance/index.vue'),
        meta: { title: '考勤管理', requiresAuth: true }
      },
      {
        path: 'office/leave',
        name: 'LeaveManagement',
        component: () => import('@/views/office/leave/index.vue'),
        meta: { title: '请假管理', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 智能办公管理系统` : '智能办公管理系统'
  
  const userStore = useUserStore()
  const token = userStore.token || localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if ((to.name === 'Login' || to.name === 'Register') && token) {
    if (userStore.isAdmin) {
      next({ name: 'Dashboard' })
    } else {
      next({ name: 'UserHome' })
    }
  } else {
    const parentRequiresAdmin = to.matched.some(record => record.meta.requiresAdmin)
    if (parentRequiresAdmin && !userStore.isAdmin) {
      next({ name: 'UserHome' })
    } else {
      next()
    }
  }
})

export default router

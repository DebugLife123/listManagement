import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', noAuth: true },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册', noAuth: true },
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '数据仪表盘' },
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('../views/Course.vue'),
        meta: { title: '课程表' },
      },
      {
        path: 'task',
        name: 'Task',
        component: () => import('../views/Task.vue'),
        meta: { title: '每日任务' },
      },
      {
        path: 'pomodoro',
        name: 'Pomodoro',
        component: () => import('../views/Pomodoro.vue'),
        meta: { title: '番茄钟' },
      },
      {
        path: 'learn',
        name: 'Learn',
        component: () => import('../views/Learn.vue'),
        meta: { title: '学习拓展' },
      },
      {
        path: 'note',
        name: 'Note',
        component: () => import('../views/Note.vue'),
        meta: { title: '学习笔记' },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人信息' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 日程管理` : '日程安排管理系统'
  const token = localStorage.getItem('token')
  if (!to.meta.noAuth && !token) {
    next('/login')
  } else if (to.meta.noAuth && token) {
    next('/')
  } else {
    next()
  }
})

export default router

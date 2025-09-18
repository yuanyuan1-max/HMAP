import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: '/teams',
        name: 'Teams',
        component: () => import('@/views/Teams.vue'),
        meta: { title: '团队管理' }
      },
      {
        path: '/teams/:id',
        name: 'TeamDetail',
        component: () => import('@/views/TeamDetail.vue'),
        meta: { title: '团队详情' }
      },
      {
        path: '/teams/:id/projects',
        name: 'TeamProjects',
        component: () => import('@/views/TeamProjects.vue'),
        meta: { title: '团队项目' }
      },
      {
        path: '/teams/:id/modules',
        name: 'TeamModules',
        component: () => import('@/views/TeamModules.vue'),
        meta: { title: '团队模块' }
      },
      {
        path: '/projects',
        name: 'Projects',
        component: () => import('@/views/Projects.vue'),
        meta: { title: '项目管理' }
      },
      {
        path: '/projects/:id',
        name: 'ProjectDetail',
        component: () => import('@/views/ProjectDetail.vue'),
        meta: { title: '项目详情' }
      },
      {
        path: '/modules',
        name: 'Modules',
        component: () => import('@/views/Modules.vue'),
        meta: { title: '模块管理' }
      },
      {
        path: '/modules/:id',
        name: 'ModuleDetail',
        component: () => import('@/views/ModuleDetail.vue'),
        meta: { title: '模块详情' }
      },
      {
        path: '/modules/:id/comments',
        name: 'ModuleComments',
        component: () => import('@/views/ModuleComments.vue'),
        meta: { title: '模块评论' }
      },
      {
        path: '/files',
        name: 'Files',
        component: () => import('@/views/Files.vue'),
        meta: { title: '文件管理' }
      },
      {
        path: '/comments',
        name: 'Comments',
        component: () => import('@/views/Comments.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人资料' }
      },
      {
        path: '/activities',
        name: 'Activities',
        component: () => import('@/views/Activities.vue'),
        meta: { title: '活动记录' }
      },
      {
        path: '/questions',
        name: 'Questions',
        component: () => import('@/views/QuestionModules.vue'),
        meta: { title: '引导性题目' }
      },
      {
        path: '/questions/module/:id',
        name: 'QuestionModuleDetail',
        component: () => import('@/views/QuestionModuleDetail.vue'),
        meta: { title: '题目详情' }
      },
      {
        path: '/feedback',
        name: 'Feedback',
        component: () => import('@/views/Feedback.vue'),
        meta: { title: '意见反馈' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth !== false && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router

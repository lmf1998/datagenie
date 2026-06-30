import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/modules/user'
import { SessionStorageKey } from '@/utils/constant'
import NProgress from '@/utils/n-progress'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/auth',
      component: () => import('@/pages/auth/index.vue'),
      children: [
        {
          path: 'login',
          name: 'auth-login',
          component: () => import('@/pages/auth/login/index.vue'),
          meta: { title: '登录', requiresAuth: false }
        }
      ]
    },
    {
      path: '/',
      component: () => import('@/pages/layout/index.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          redirect: '/smart-query'
        },
        {
          path: 'smart-query',
          name: 'smart-query',
          component: () => import('@/pages/smart-query/index.vue'),
          meta: { title: '智能问数', requiresAuth: true }
        },
        {
          path: 'query-history',
          name: 'query-history',
          component: () => import('@/pages/query-history/index.vue'),
          meta: { title: '查询历史', requiresAuth: true }
        },
        {
          path: 'system-management',
          component: () => import('@/pages/system-management/index.vue'),
          meta: { title: '系统管理', requiresAuth: true },
          children: [
            {
              path: 'user-management',
              name: 'user-management',
              component: () => import('@/pages/system-management/user-management/index.vue'),
              meta: { title: '用户管理', requiresAuth: true }
            }
          ]
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/pages/error/404.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

/** 设置跳转前路由 */
function setPreRoute(path: string): void {
  sessionStorage.setItem(SessionStorageKey.PRE_ROUTE, path)
}

/** 获取跳转前路由 */
function getPreRoute(): string | null {
  return sessionStorage.getItem(SessionStorageKey.PRE_ROUTE)
}

/** 路由守卫 */
router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLogin) {
    setPreRoute(to.fullPath)
    next({ name: 'auth-login' })
    return
  }

  NProgress.start()
  next()
})

router.afterEach(() => {
  NProgress.done()
})

export default router

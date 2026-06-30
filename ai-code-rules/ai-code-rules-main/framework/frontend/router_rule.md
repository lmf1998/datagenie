---
trigger: manual
alwaysApply: false
---
# router模块规范



## `index.ts`文件

- 规则：
  - 需要在路由守卫中需配置完整的认证逻辑（如登录状态校验、权限校验等）
- ✅ 正例：路由守卫
  ```ts
  import { StatusCodes } from 'http-status-codes';
  
  // ...
  
  router.beforeEach(async (to, from, next) => {
      if (to.meta.requireDesktop && to.meta.requireDesktop == true) {
          if (!isDesktop()) {
              next({path: '/require-desktop'});
          }
      }
  
      if (to.meta.isMaintaining && to.meta.isMaintaining == true) {
          next({path: '/maintenance'});
      }
  
      const userStore = useUserStore();
      if (!userStore.isAuthenticated) {
          await userStore.loadUser();
      }
  
      if (to.meta.requiresAuth && !userStore.isAuthenticated) {
          setPreRoute(to.fullPath);
          next({name: 'auth-login'});
      }
      if (to.meta.permissions) {
          if (!hasAnyPermission(to.meta.permissions as string[])) {
              setPreRoute(to.fullPath);
              // 避免配置遗漏
              if (!userStore.isAuthenticated) {
                  next({name: 'auth-login'})
              }
              next({path: `/${StatusCodes.FORBIDDEN}`});
          }
      }
      if (to.path.startsWith('/auth') && !from.path.startsWith('/auth')) {
          if (!getPreRoute()) {
              setPreRoute(from.fullPath);
          }
      }
  
      NProgress.start();
      next();
  })
  ```


## 具体的路由文件

- 规则：
	- 非首屏加载的组件，必须通过异步组件方式引入，优化页面加载性能
	- 路由`path`必须为 **kebab-case** 格式，与【菜单模块表】中的英文标识一致，参数用 `:param` 标识
	- 404 路由需放在最后，匹配所有未定义路径
	- `meta` 字段必须包含`title`字段，用于定义页面标题，取值为【菜单模块表】中的中文名，特殊的`title`参考spec中的特殊说明
- ✅ 正例：页面组件引入
  ```ts
  const routes = [
    {
      path: '/customer-search',
      component: () => import('@/pages/customer-search/index.vue'),
      meta: { title: '客户检索' },
      children: [
        {
            path: 'advanced-search',
            component: () => import('@/pages/customer-search/advanced-search/index.vue'),
            meta: { title: '高级检索' }
        },
        {
            path: 'search-config',
            component: () => import('@/pages/customer-search/search-config/index.vue'),
            meta: { title: '检索配置' }
        },
      ]
    }
  ]
  ```
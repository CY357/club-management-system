import router from './index'
import { getToken, getUserInfo } from '@/utils/auth'

const APP_TITLE = process.env.VUE_APP_TITLE || '高校社团活动报名管理系统'

/**
 * 全局前置守卫
 * 1. 未登录访问受保护页面 -> 跳转登录页并记录来源地址
 * 2. 已登录访问登录页 -> 直接进入工作台
 * 3. 角色不在白名单内 -> 进入 404，避免越权页面闪现
 */
router.beforeEach((to, from, next) => {
  document.title = to.meta && to.meta.title ? `${to.meta.title} · ${APP_TITLE}` : APP_TITLE

  const token = getToken()

  if (to.meta && to.meta.public) {
    if (to.path === '/login' && token) {
      return next('/dashboard')
    }
    return next()
  }

  if (!token) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  const roles = to.meta && to.meta.roles
  if (roles && roles.length) {
    const info = getUserInfo()
    if (!info || roles.indexOf(info.role) === -1) {
      return next('/404')
    }
  }

  next()
})

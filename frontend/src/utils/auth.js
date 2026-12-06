/**
 * 登录态本地存储工具
 * Token 与用户信息同存同清，避免出现「有 Token 无角色」的不一致状态
 */
const TOKEN_KEY = 'club_signup_token'
const USER_KEY = 'club_signup_user'

export function getToken() {
  return window.localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  window.localStorage.setItem(TOKEN_KEY, token)
}

export function getUserInfo() {
  const raw = window.localStorage.getItem(USER_KEY)
  if (!raw || raw.charAt(0) !== '{') {
    return null
  }
  return JSON.parse(raw)
}

export function setUserInfo(info) {
  window.localStorage.setItem(USER_KEY, JSON.stringify(info || {}))
}

/**
 * 清空登录态（退出登录、Token 失效时调用）
 */
export function clearAuth() {
  window.localStorage.removeItem(TOKEN_KEY)
  window.localStorage.removeItem(USER_KEY)
}

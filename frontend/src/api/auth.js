import request from '@/utils/request'

/**
 * 登录
 * @param {{ username: string, password: string }} data
 */
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

/**
 * 学生注册
 * @param {{ username: string, realName: string, college: string, major: string, phone: string, password: string }} data
 */
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

/**
 * 退出登录
 */
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

/**
 * 获取当前登录用户资料
 */
export function getProfile() {
  return request({
    url: '/auth/me',
    method: 'get'
  })
}

/**
 * 修改当前登录用户资料
 * @param {{ realName?: string, gender?: number, phone?: string, email?: string,
 *           college?: string, major?: string, className?: string, avatar?: string }} data
 */
export function updateProfile(data) {
  return request({
    url: '/auth/profile',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 * @param {{ oldPassword: string, newPassword: string }} data
 */
export function updatePassword(data) {
  return request({
    url: '/auth/password',
    method: 'put',
    data
  })
}

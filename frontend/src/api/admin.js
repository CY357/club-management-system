import request from '@/utils/request'

/**
 * 管理员端用户管理接口
 * 对应后端 AdminUserController（/api/admin/users），仅 ADMIN 角色可调用
 */

/**
 * 用户分页查询
 * @param {{ pageNum: number, pageSize: number, keyword?: string, role?: string,
 *           status?: number|null, clubId?: number|null }} params
 */
export function pageUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

/**
 * 用户详情
 * @param {number} id
 */
export function getUserDetail(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'get'
  })
}

/**
 * 启用 / 禁用账号
 * @param {number} id 用户ID
 * @param {number} status 1正常 0禁用
 */
export function updateUserStatus(id, status) {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 分配社团负责人身份并绑定社团
 * @param {number} id 用户ID
 * @param {number} clubId 社团ID
 */
export function assignPresident(id, clubId) {
  return request({
    url: `/admin/users/${id}/president`,
    method: 'put',
    data: { clubId }
  })
}

/**
 * 撤销社团负责人身份（降级为学生）
 * @param {number} id 用户ID
 */
export function revokePresident(id) {
  return request({
    url: `/admin/users/${id}/president`,
    method: 'delete'
  })
}

/**
 * 社团下拉选项（仅已通过审核的社团）
 */
export function getClubOptions() {
  return request({
    url: '/admin/users/club-options',
    method: 'get'
  })
}

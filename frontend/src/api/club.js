import request from '@/utils/request'

/**
 * 社团相关接口
 * 学生端 / 社长端 / 管理员端按后端权限划分
 */

/** 已通过审核的社团分页（学生端、社团一览） */
export function pageClubs(params) {
  return request({ url: '/clubs', method: 'get', params })
}

/** 社团详情（仅已通过） */
export function getClub(id) {
  return request({ url: `/clubs/${id}`, method: 'get' })
}

/** 我所属 / 最近一次申请的社团（含审核进度） */
export function getMyClub() {
  return request({ url: '/clubs/my', method: 'get' })
}

/** 学生提交社团创建申请 */
export function applyClub(data) {
  return request({ url: '/clubs/apply', method: 'post', data })
}

/** 社长：查看本社团 */
export function getPresidentClub() {
  return request({ url: '/president/club', method: 'get' })
}

/** 社长：修改本社团信息 */
export function updatePresidentClub(data) {
  return request({ url: '/president/club', method: 'put', data })
}

/** 管理员：全部社团分页（可按状态筛选） */
export function pageAdminClubs(params) {
  return request({ url: '/admin/clubs', method: 'get', params })
}

/** 管理员：审核社团申请 */
export function auditClub(id, data) {
  return request({ url: `/admin/clubs/${id}/audit`, method: 'put', data })
}

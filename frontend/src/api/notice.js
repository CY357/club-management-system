import request from '@/utils/request'

/**
 * 系统公告接口
 * 可见范围 targetRole：ALL 全体 / STUDENT 学生 / PRESIDENT 社长
 * 状态 status：1 已发布 / 0 已下线
 */

/** 登录用户：可见公告分页（仅已发布且角色可见） */
export function pageVisibleNotices(params) {
  return request({ url: '/notices', method: 'get', params })
}

/** 管理员：公告分页（含已下线） */
export function pageAdminNotices(params) {
  return request({ url: '/admin/notices', method: 'get', params })
}

/** 管理员：发布公告 */
export function createNotice(data) {
  return request({ url: '/admin/notices', method: 'post', data })
}

/** 管理员：编辑公告 */
export function updateNotice(id, data) {
  return request({ url: `/admin/notices/${id}`, method: 'put', data })
}

/** 管理员：上线 / 下线 */
export function updateNoticeStatus(id, status) {
  return request({
    url: `/admin/notices/${id}/status`,
    method: 'put',
    params: { status }
  })
}

/** 管理员：删除公告 */
export function deleteNotice(id) {
  return request({ url: `/admin/notices/${id}`, method: 'delete' })
}

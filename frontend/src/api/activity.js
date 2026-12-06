import request from '@/utils/request'

/**
 * 活动相关接口
 * 状态：0草稿 1待审核 2已发布(报名中) 3进行中 4已结束 5已下架 6已驳回
 */

/** 学生端活动分页（默认仅报名中，可传 status=2/3/4） */
export function pageActivities(params) {
  return request({ url: '/activities', method: 'get', params })
}

/** 学生端活动详情 */
export function getActivity(id) {
  return request({ url: `/activities/${id}`, method: 'get' })
}

/** 社长：本社团活动分页 */
export function pageMyActivities(params) {
  return request({ url: '/president/activities', method: 'get', params })
}

/** 社长：活动详情（含非公开状态） */
export function getMyActivity(id) {
  return request({ url: `/president/activities/${id}`, method: 'get' })
}

/** 社长：发布活动（data.submit=true 直接提交审核） */
export function createActivity(data) {
  return request({ url: '/president/activities', method: 'post', data })
}

/** 社长：编辑活动 */
export function updateActivity(id, data) {
  return request({ url: `/president/activities/${id}`, method: 'put', data })
}

/** 社长：提交审核 */
export function submitActivity(id) {
  return request({ url: `/president/activities/${id}/submit`, method: 'post' })
}

/** 社长：下架活动 */
export function offlineActivity(id) {
  return request({ url: `/president/activities/${id}/offline`, method: 'post' })
}

/** 社长：删除草稿 / 已驳回活动 */
export function deleteActivity(id) {
  return request({ url: `/president/activities/${id}`, method: 'delete' })
}

/** 管理员：全部活动分页 */
export function pageAdminActivities(params) {
  return request({ url: '/admin/activities', method: 'get', params })
}

/** 管理员：审核活动 */
export function auditActivity(id, data) {
  return request({ url: `/admin/activities/${id}/audit`, method: 'put', data })
}

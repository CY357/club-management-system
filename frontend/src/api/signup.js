import request from '@/utils/request'

/**
 * 报名 / 签到相关接口
 * 状态：0待审核 1已通过 2已取消 3已签到 4已驳回
 */

/** 学生报名活动（need_audit=1 时进入待审核） */
export function signupActivity(data) {
  return request({ url: '/signups', method: 'post', data })
}

/** 取消报名（仅待审核 / 已通过可取消） */
export function cancelSignup(id) {
  return request({ url: `/signups/${id}`, method: 'delete' })
}

/** 我的报名分页 */
export function pageMySignups(params) {
  return request({ url: '/signups/my', method: 'get', params })
}

/** 我在某个活动下的报名 / 签到记录 */
export function getMySignup(activityId) {
  return request({ url: `/signups/my/activity/${activityId}`, method: 'get' })
}

/** 学生签到：需在社长设置的签到时间窗内 */
export function checkinActivity(data) {
  return request({ url: '/signups/checkin', method: 'post', data })
}

/** 社长：本社团报名名单分页 */
export function pagePresidentSignups(params) {
  return request({ url: '/president/signups', method: 'get', params })
}

/**
 * 社长：批量审核报名
 * @param {{ signupIds: number[], approved: boolean, auditRemark?: string }} data
 */
export function auditSignups(data) {
  return request({ url: '/president/signups/audit', method: 'put', data })
}

/** 社长：导出报名名单 Excel（返回 Blob） */
export function exportSignups(params) {
  return request({
    url: '/president/signups/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

/** 管理员：全校报名记录分页 */
export function pageAllSignups(params) {
  return request({ url: '/admin/signups', method: 'get', params })
}

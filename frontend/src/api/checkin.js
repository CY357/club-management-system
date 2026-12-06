import request from '@/utils/request'

/**
 * 活动签到接口
 * 社长端：开启 / 关闭签到、签到名单、签到率统计
 * 学生端签到接口在 api/signup.js 的 checkinActivity
 */

/** 社长：开启 / 修改签到时间窗（重复调用覆盖上一次） */
export function openCheckin(activityId, data) {
  return request({
    url: `/president/checkins/activity/${activityId}`,
    method: 'put',
    data
  })
}

/** 社长：关闭签到（清空时间窗，已签到记录保留） */
export function closeCheckin(activityId) {
  return request({
    url: `/president/checkins/activity/${activityId}`,
    method: 'delete'
  })
}

/**
 * 社长：签到名单分页
 * @param {{ activityId: number, status?: number, keyword?: string,
 *           pageNum: number, pageSize: number }} params
 */
export function pageCheckins(params) {
  return request({ url: '/president/checkins', method: 'get', params })
}

/** 社长：签到率统计（应到 / 实到 / 未到 / 签到率） */
export function getCheckinStats(activityId) {
  return request({
    url: `/president/checkins/statistics/${activityId}`,
    method: 'get'
  })
}

import request from '@/utils/request'

/**
 * 数据统计接口
 * 出参统一为 { rows, categories, series, pie }，可直接渲染 ECharts 柱状图 / 饼图
 */

/* ---------------- 管理员：全校视角 ---------------- */

/** 全校总览 */
export function getAdminOverview() {
  return request({ url: '/admin/statistics/overview', method: 'get' })
}

/** 社团维度：活动数 / 报名人次 / 参与率 */
export function getAdminClubStats(params) {
  return request({ url: '/admin/statistics/clubs', method: 'get', params })
}

/** 活动维度：报名人数 / 签到人数 / 参与率（clubId 可选） */
export function getAdminActivityStats(params) {
  return request({ url: '/admin/statistics/activities', method: 'get', params })
}

/** 按月报名人次趋势（clubId 可选） */
export function getAdminTrend(params) {
  return request({ url: '/admin/statistics/trend', method: 'get', params })
}

/* ---------------- 社长：本社团视角 ---------------- */

/** 本社团总览 */
export function getPresidentOverview() {
  return request({ url: '/president/statistics/overview', method: 'get' })
}

/** 本社团活动维度统计 */
export function getPresidentActivityStats(params) {
  return request({ url: '/president/statistics/activities', method: 'get', params })
}

/** 本社团月度趋势 */
export function getPresidentTrend(params) {
  return request({ url: '/president/statistics/trend', method: 'get', params })
}

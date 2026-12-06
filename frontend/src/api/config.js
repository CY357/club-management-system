import request from '@/utils/request'

/**
 * 系统配置接口（仅 ADMIN）
 * 出参包含配置值与控件元数据（valueType / min / max / options / unit / danger），
 * 前端据此动态渲染 el-switch、el-input-number、el-select、el-input。
 */

/** 全部分组（4 个 el-tab 的数据一次拉取） */
export function getConfigGroups() {
  return request({ url: '/admin/configs/groups', method: 'get' })
}

/** 指定分组 */
export function getConfigGroup(group) {
  return request({ url: `/admin/configs/groups/${group}`, method: 'get' })
}

/** 按 key 查询单个配置 */
export function getConfigItem(configKey) {
  return request({ url: `/admin/configs/key/${configKey}`, method: 'get' })
}

/**
 * 批量修改同分组配置项
 * @param {string} group 分组编码 system / signup / security / upload
 * @param {Array<{configKey: string, configValue: string}>} items
 */
export function updateConfigGroup(group, items) {
  return request({
    url: `/admin/configs/groups/${group}`,
    method: 'put',
    data: { items }
  })
}

/** 手动刷新后端内存缓存（无需重启服务） */
export function refreshConfigCache() {
  return request({ url: '/admin/configs/refresh', method: 'post' })
}

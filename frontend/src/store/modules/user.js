import { login as loginApi, logout as logoutApi, getProfile, updateProfile as updateProfileApi } from '@/api/auth'
import { getToken, setToken, getUserInfo, setUserInfo, clearAuth } from '@/utils/auth'

const state = {
  token: getToken(),
  userInfo: getUserInfo()
}

const getters = {
  token: (state) => state.token,
  userInfo: (state) => state.userInfo || {},
  role: (state) => (state.userInfo && state.userInfo.role) || '',
  roleName: (state) => (state.userInfo && state.userInfo.roleName) || '访客',
  realName: (state) => (state.userInfo && state.userInfo.realName) || '未登录',
  isLogin: (state) => !!state.token
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
  },
  SET_USER_INFO(state, info) {
    state.userInfo = info
  },
  RESET_USER(state) {
    state.token = ''
    state.userInfo = null
  }
}

const actions = {
  /**
   * 登录：保存 Token 与角色信息
   */
  async login({ commit }, form) {
    const data = await loginApi(form)
    const info = {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      role: data.role,
      roleName: data.roleName,
      avatar: data.avatar,
      clubId: data.clubId
    }
    setToken(data.token)
    setUserInfo(info)
    commit('SET_TOKEN', data.token)
    commit('SET_USER_INFO', info)
    return data
  },

  /**
   * 拉取最新用户资料（页面刷新后同步服务端数据）
   */
  async fetchProfile({ commit }) {
    const data = await getProfile()
    setUserInfo(data)
    commit('SET_USER_INFO', data)
    return data
  },

  /**
   * 修改个人资料：成功后同步 Vuex 与 localStorage，保证顶栏/侧栏立即刷新
   */
  async updateProfile({ commit }, form) {
    const data = await updateProfileApi(form)
    setUserInfo(data)
    commit('SET_USER_INFO', data)
    return data
  },

  /**
   * 退出登录：无论接口是否成功都清除本地登录态
   */
  async logout({ commit }) {
    await logoutApi().catch(() => {})
    clearAuth()
    commit('RESET_USER')
  },

  /**
   * 仅清理本地状态（401 时使用）
   */
  resetState({ commit }) {
    clearAuth()
    commit('RESET_USER')
  }
}

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions
}

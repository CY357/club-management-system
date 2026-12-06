/**
 * 角色菜单与主题配置
 * enabled=false 的菜单为「即将上线」占位，点击后提示所属开发阶段
 */

export const ROLE_META = {
  STUDENT: {
    label: '学生',
    color: '#3d5afe',
    bg: 'rgba(61, 90, 254, 0.10)',
    home: '/dashboard'
  },
  PRESIDENT: {
    label: '社团负责人',
    color: '#00a48f',
    bg: 'rgba(0, 194, 168, 0.12)',
    home: '/dashboard'
  },
  ADMIN: {
    label: '系统管理员',
    color: '#e06a00',
    bg: 'rgba(255, 125, 0, 0.12)',
    home: '/dashboard'
  }
}

export const ROLE_MENUS = {
  STUDENT: [
    {
      title: '概览',
      items: [
        { title: '工作台', path: '/dashboard', icon: 'el-icon-odometer', enabled: true }
      ]
    },
    {
      title: '活动与报名',
      items: [
        { title: '活动广场', path: '/activities', icon: 'el-icon-search', enabled: true },
        { title: '我的报名', path: '/my-signups', icon: 'el-icon-tickets', enabled: true },
        { title: '社团一览', path: '/clubs', icon: 'el-icon-office-building', enabled: true }
      ]
    },
    {
      title: '账户',
      items: [
        { title: '个人中心', path: '/profile', icon: 'el-icon-user', enabled: true }
      ]
    }
  ],
  PRESIDENT: [
    {
      title: '概览',
      items: [
        { title: '工作台', path: '/dashboard', icon: 'el-icon-odometer', enabled: true }
      ]
    },
    {
      title: '社团运营',
      items: [
        { title: '社团信息', path: '/club', icon: 'el-icon-office-building', enabled: true },
        { title: '活动管理', path: '/activity-manage', icon: 'el-icon-date', enabled: true },
        { title: '报名审核', path: '/signup-audit', icon: 'el-icon-document-checked', enabled: true },
        { title: '签到管理', path: '/checkin', icon: 'el-icon-postcard', enabled: true },
        { title: '数据统计', path: '/statistics', icon: 'el-icon-data-analysis', enabled: true }
      ]
    },
    {
      title: '我参与的',
      items: [
        { title: '活动广场', path: '/activities', icon: 'el-icon-search', enabled: true },
        { title: '我的报名', path: '/my-signups', icon: 'el-icon-tickets', enabled: true }
      ]
    },
    {
      title: '账户',
      items: [
        { title: '个人中心', path: '/profile', icon: 'el-icon-user', enabled: true }
      ]
    }
  ],
  ADMIN: [
    {
      title: '概览',
      items: [
        { title: '工作台', path: '/dashboard', icon: 'el-icon-odometer', enabled: true }
      ]
    },
    {
      title: '平台管理',
      items: [
        { title: '用户管理', path: '/users', icon: 'el-icon-user-solid', enabled: true },
        { title: '社团审核', path: '/club-audit', icon: 'el-icon-s-check', enabled: true },
        { title: '活动审核', path: '/activity-audit', icon: 'el-icon-finished', enabled: true },
        { title: '报名记录', path: '/admin/signups', icon: 'el-icon-document', enabled: true },
        { title: '公告管理', path: '/admin/notices', icon: 'el-icon-chat-line-square', enabled: true }
      ]
    },
    {
      title: '数据与配置',
      items: [
        { title: '全校统计', path: '/admin/statistics', icon: 'el-icon-data-line', enabled: true },
        { title: '系统配置', path: '/admin/settings', icon: 'el-icon-setting', enabled: true }
      ]
    },
    {
      title: '账户',
      items: [
        { title: '个人中心', path: '/profile', icon: 'el-icon-user', enabled: true }
      ]
    }
  ]
}

/**
 * 按角色获取菜单，未知角色回退到学生菜单
 */
export function getMenusByRole(role) {
  return ROLE_MENUS[role] || ROLE_MENUS.STUDENT
}

/**
 * 角色主题色
 */
export function getRoleMeta(role) {
  return ROLE_META[role] || ROLE_META.STUDENT
}

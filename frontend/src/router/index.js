import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '@/layout/index.vue'

Vue.use(VueRouter)

/**
 * 路由表
 * meta.public：无需登录即可访问
 * meta.roles：允许访问的角色白名单，缺省表示所有已登录角色可访问
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', public: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', roles: ['STUDENT', 'PRESIDENT', 'ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', roles: ['STUDENT', 'PRESIDENT', 'ADMIN'] }
      },
      /* ---------- 学生端：活动广场 / 社团 / 我的报名（含签到） ---------- */
      {
        path: 'activities',
        name: 'ActivitySquare',
        component: () => import('@/views/student/activity-square.vue'),
        meta: { title: '活动广场', roles: ['STUDENT', 'PRESIDENT'] }
      },
      {
        path: 'activities/:id(\\d+)',
        name: 'ActivityDetail',
        component: () => import('@/views/student/activity-detail/index.vue'),
        meta: { title: '活动详情', roles: ['STUDENT', 'PRESIDENT'] }
      },
      {
        path: 'clubs',
        name: 'ClubList',
        component: () => import('@/views/student/club-list.vue'),
        meta: { title: '社团一览', roles: ['STUDENT', 'PRESIDENT'] }
      },
      {
        path: 'my-signups',
        name: 'MySignups',
        component: () => import('@/views/student/my-signups/index.vue'),
        meta: { title: '我的报名', roles: ['STUDENT', 'PRESIDENT'] }
      },
      /* ---------- 社长端 ---------- */
      {
        path: 'club',
        name: 'PresidentClub',
        component: () => import('@/views/president/club/index.vue'),
        meta: { title: '社团信息', roles: ['PRESIDENT'] }
      },
      {
        path: 'activity-manage',
        name: 'PresidentActivity',
        component: () => import('@/views/president/activity/index.vue'),
        meta: { title: '活动管理', roles: ['PRESIDENT'] }
      },
      {
        path: 'signup-audit',
        name: 'SignupAudit',
        component: () => import('@/views/president/signup-audit/index.vue'),
        meta: { title: '报名审核', roles: ['PRESIDENT'] }
      },
      {
        path: 'checkin',
        name: 'CheckinManage',
        component: () => import('@/views/president/checkin/index.vue'),
        meta: { title: '签到管理', roles: ['PRESIDENT'] }
      },
      {
        path: 'statistics',
        name: 'PresidentStatistics',
        component: () => import('@/views/president/statistics/index.vue'),
        meta: { title: '数据统计', roles: ['PRESIDENT'] }
      },
      /* ---------- 管理员端：报名记录 / 全校统计 ---------- */
      {
        path: 'admin/notices',
        name: 'AdminNotices',
        component: () => import('@/views/admin/notices/index.vue'),
        meta: { title: '公告管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/signups',
        name: 'AdminSignups',
        component: () => import('@/views/admin/signups/index.vue'),
        meta: { title: '报名记录', roles: ['ADMIN'] }
      },
      {
        path: 'admin/settings',
        name: 'AdminSettings',
        component: () => import('@/views/admin/settings/index.vue'),
        meta: { title: '系统配置', roles: ['ADMIN'] }
      },
      {
        path: 'admin/statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/statistics/index.vue'),
        meta: { title: '全校统计', roles: ['ADMIN'] }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/users/index.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'club-audit',
        name: 'ClubAudit',
        component: () => import('@/views/admin/club-audit/index.vue'),
        meta: { title: '社团审核', roles: ['ADMIN'] }
      },
      {
        path: 'activity-audit',
        name: 'ActivityAudit',
        component: () => import('@/views/admin/activity-audit/index.vue'),
        meta: { title: '活动审核', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', public: true }
  },
  {
    path: '*',
    redirect: '/404'
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes,
  scrollBehavior: () => ({ y: 0 })
})

export default router

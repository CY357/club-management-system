<template>
  <div class="dashboard">
    <!-- 欢迎横幅 -->
    <section class="welcome fade-up">
      <div class="welcome__text">
        <p class="welcome__eyebrow">{{ greeting }}，{{ realName }}</p>
        <h2 class="welcome__title">{{ roleName }}工作台</h2>
        <p class="welcome__desc">{{ roleDesc }}</p>
        <div class="welcome__meta">
          <span><i class="el-icon-date"></i>{{ today }}</span>
          <span><i class="el-icon-office-building"></i>{{ orgText }}</span>
        </div>
      </div>

      <div class="welcome__art">
        <span class="orbit orbit--1"></span>
        <span class="orbit orbit--2"></span>
        <span class="art-core"><i :class="roleIcon"></i></span>
      </div>
    </section>

    <!-- 指标卡 -->
    <section class="stats">
      <div v-for="card in metricCards" :key="card.label" class="stat-card fade-up">
        <span class="stat-card__icon" :style="{ background: card.bg, color: card.color }">
          <i :class="card.icon"></i>
        </span>
        <div class="stat-card__body">
          <p class="stat-card__value">{{ card.value }}</p>
          <p class="stat-card__label">{{ card.label }}</p>
        </div>
        <span class="stat-card__tag">待接入</span>
      </div>
    </section>

    <!-- 内容两栏 -->
    <section class="panels">
      <div class="app-card panel">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">近期活动</p>
            <p class="app-card__sub">活动发布模块上线后将在此展示最新活动</p>
          </div>
          <el-tag size="small" type="info">即将上线</el-tag>
        </div>

        <div class="empty">
          <div class="empty__icon"><i class="el-icon-date"></i></div>
          <p class="empty__title">暂无活动数据</p>
          <p class="empty__desc">
            活动发布与在线报名功能将在下一阶段接入，届时这里会展示活动列表、报名进度与报名入口。
          </p>
        </div>
      </div>

      <div class="app-card panel">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">数据概览</p>
            <p class="app-card__sub">报名人数与参与率统计</p>
          </div>
          <el-tag size="small" type="info">ECharts</el-tag>
        </div>

        <div class="chart-box">
          <div class="chart-bars">
            <span v-for="(height, index) in chartBars" :key="index" :style="{ height: height + '%' }"></span>
          </div>
          <p class="chart-tip">数据统计模块开发中</p>
          <p class="chart-desc">接入后支持按活动、社团、时间维度统计报名人数与参与率</p>
        </div>
      </div>
    </section>

    <!-- 角色提示 -->
    <section class="app-card tips fade-up">
      <div class="tips__head">
        <span class="tips__badge"><i class="el-icon-guide"></i></span>
        <div>
          <p class="app-card__title">当前阶段说明</p>
          <p class="app-card__sub">第一阶段交付内容：工程骨架、数据库结构、JWT 三角色登录鉴权</p>
        </div>
      </div>
      <ul class="tips__list">
        <li v-for="tip in roleTips" :key="tip">
          <i class="el-icon-caret-right"></i>
          <span>{{ tip }}</span>
        </li>
      </ul>
    </section>
  </div>
</template>

<script>
const ROLE_DESC = {
  STUDENT: '浏览社团活动、在线报名与签到，所有参与记录都会沉淀在这里。',
  PRESIDENT: '维护社团信息、发布活动、审核报名并跟踪活动参与情况。',
  ADMIN: '统一管理用户、社团与活动审核，掌握全校社团运行数据。'
}

const ROLE_TIPS = {
  STUDENT: [
    '活动广场将展示全校可报名活动，支持按社团、类别、时间检索',
    '报名成功后可在「我的报名」查看审核状态与活动凭证',
    '现场签到开放后，可直接在活动详情页完成一键签到'
  ],
  PRESIDENT: [
    '活动管理支持设置报名人数上限、报名时间与是否需要审核',
    '报名名额采用数据库原子扣减，高并发报名不会超报',
    '报名名单支持导出 Excel，签到管理可核销到场记录'
  ],
  ADMIN: [
    '社团注册与活动发布都需要管理员审核通过后方可对外展示',
    '用户管理支持角色调整、账号禁用与密码重置',
    '全校统计将按社团、时间维度展示活动数与参与率排行'
  ]
}

export default {
  name: 'DashboardPage',
  data() {
    return {
      chartBars: [38, 62, 45, 78, 54, 92, 66]
    }
  },
  computed: {
    userInfo() {
      return this.$store.getters['user/userInfo']
    },
    realName() {
      return this.$store.getters['user/realName']
    },
    role() {
      return this.$store.getters['user/role']
    },
    roleName() {
      return this.$store.getters['user/roleName']
    },
    greeting() {
      const hour = new Date().getHours()
      if (hour < 6) return '夜深了'
      if (hour < 11) return '早上好'
      if (hour < 14) return '中午好'
      if (hour < 18) return '下午好'
      return '晚上好'
    },
    today() {
      const date = new Date()
      const week = ['日', '一', '二', '三', '四', '五', '六'][date.getDay()]
      return `${date.getFullYear()} 年 ${date.getMonth() + 1} 月 ${date.getDate()} 日 · 星期${week}`
    },
    roleDesc() {
      return ROLE_DESC[this.role] || ROLE_DESC.STUDENT
    },
    roleTips() {
      return ROLE_TIPS[this.role] || ROLE_TIPS.STUDENT
    },
    roleIcon() {
      if (this.role === 'ADMIN') return 'el-icon-s-tools'
      if (this.role === 'PRESIDENT') return 'el-icon-s-flag'
      return 'el-icon-s-opportunity'
    },
    orgText() {
      if (this.role === 'ADMIN') return '信息中心 · 平台运营'
      if (this.role === 'PRESIDENT') return '所属社团：星火文学社'
      const college = (this.userInfo && this.userInfo.college) || ''
      return college ? `${college} · 学生` : '在校学生'
    },
    metricCards() {
      return [
        {
          label: '活动总数',
          value: '--',
          icon: 'el-icon-date',
          color: '#3d5afe',
          bg: 'rgba(61, 90, 254, 0.1)'
        },
        {
          label: '报名人次',
          value: '--',
          icon: 'el-icon-tickets',
          color: '#00a48f',
          bg: 'rgba(0, 194, 168, 0.12)'
        },
        {
          label: '待审核事项',
          value: '--',
          icon: 'el-icon-s-check',
          color: '#e06a00',
          bg: 'rgba(255, 125, 0, 0.12)'
        },
        {
          label: '平均签到率',
          value: '--',
          icon: 'el-icon-data-line',
          color: '#7b61ff',
          bg: 'rgba(123, 97, 255, 0.12)'
        }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ---------- 欢迎横幅 ---------- */
.welcome {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30px 34px;
  overflow: hidden;
  border-radius: $radius-lg;
  background: linear-gradient(120deg, #16224a 0%, #24387a 52%, #3d5afe 100%);
  box-shadow: 0 18px 40px rgba(22, 34, 74, 0.24);
}

.welcome::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 38px 38px;
  mask-image: radial-gradient(circle at 78% 30%, #000, transparent 72%);
  -webkit-mask-image: radial-gradient(circle at 78% 30%, #000, transparent 72%);
  pointer-events: none;
}

.welcome__text {
  position: relative;
  z-index: 2;
}

.welcome__eyebrow {
  font-size: 12.5px;
  letter-spacing: 1.2px;
  color: rgba(255, 255, 255, 0.62);
}

.welcome__title {
  margin-top: 8px;
  font-size: 26px;
  font-weight: 600;
  letter-spacing: 0.6px;
  color: #fff;
}

.welcome__desc {
  margin-top: 10px;
  max-width: 520px;
  font-size: 13px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.66);
}

.welcome__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: 20px;

  span {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: rgba(255, 255, 255, 0.58);
  }
}

.welcome__art {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 150px;
  height: 130px;
  flex-shrink: 0;
  margin-right: 10px;
}

.orbit {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.22);
}

.orbit--1 {
  width: 112px;
  height: 112px;
  animation: float-slow 9s $ease infinite;
}

.orbit--2 {
  width: 148px;
  height: 148px;
  border-style: dashed;
  border-color: rgba(0, 194, 168, 0.34);
  animation: float-slow 12s $ease infinite reverse;
}

.art-core {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 66px;
  height: 66px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.28);
  backdrop-filter: blur(8px);
  color: #fff;
  font-size: 26px;
}

/* ---------- 指标卡 ---------- */
.stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  border-radius: $radius-md;
  background: $bg-card;
  border: 1px solid rgba(227, 232, 243, 0.7);
  box-shadow: $shadow-card;
  transition: transform 0.22s $ease, box-shadow 0.22s $ease;

  &:hover {
    transform: translateY(-3px);
    box-shadow: $shadow-hover;
  }
}

.stat-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  border-radius: 12px;
  font-size: 20px;
}

.stat-card__value {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.5px;
  color: $text-main;
}

.stat-card__label {
  margin-top: 4px;
  font-size: 12.5px;
  color: $text-secondary;
}

.stat-card__tag {
  position: absolute;
  top: 14px;
  right: 14px;
  padding: 1px 7px;
  border-radius: 999px;
  background: rgba(169, 174, 184, 0.14);
  font-size: 10px;
  color: $text-secondary;
}

/* ---------- 两栏面板 ---------- */
.panels {
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  gap: 16px;
}

.panel {
  display: flex;
  flex-direction: column;
  min-height: 300px;
}

.empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 26px 36px 34px;
  text-align: center;
}

.empty__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 62px;
  height: 62px;
  margin-bottom: 16px;
  border-radius: 50%;
  background: rgba(61, 90, 254, 0.08);
  color: $primary;
  font-size: 26px;
}

.empty__title {
  font-size: 14.5px;
  font-weight: 600;
  color: $text-main;
}

.empty__desc {
  margin-top: 8px;
  max-width: 380px;
  font-size: 12.5px;
  line-height: 1.85;
  color: $text-secondary;
}

.chart-box {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: 18px 24px 24px;
  padding: 22px;
  border: 1px dashed rgba(61, 90, 254, 0.34);
  border-radius: $radius-md;
  background: linear-gradient(180deg, rgba(61, 90, 254, 0.04), rgba(61, 90, 254, 0.01));
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  width: 100%;
  height: 108px;

  span {
    flex: 1;
    border-radius: 6px 6px 3px 3px;
    background: linear-gradient(180deg, rgba(61, 90, 254, 0.55), rgba(61, 90, 254, 0.12));
  }
}

.chart-tip {
  margin-top: 20px;
  font-size: 13px;
  font-weight: 500;
  color: $text-regular;
}

.chart-desc {
  margin-top: 6px;
  font-size: 11.5px;
  text-align: center;
  color: $text-secondary;
}

/* ---------- 阶段说明 ---------- */
.tips {
  padding: 22px 24px 24px;
}

.tips__head {
  display: flex;
  align-items: center;
  gap: 14px;
}

.tips__badge {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 11px;
  background: rgba(0, 194, 168, 0.12);
  color: #00a48f;
  font-size: 18px;
}

.tips__list {
  display: grid;
  gap: 10px;
  margin-top: 18px;

  li {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    font-size: 12.5px;
    line-height: 1.7;
    color: $text-regular;

    i {
      margin-top: 4px;
      color: $primary;
      font-size: 11px;
    }
  }
}

@media (max-width: 1200px) {
  .stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 992px) {
  .panels {
    grid-template-columns: 1fr;
  }

  .welcome__art {
    display: none;
  }
}

@media (max-width: 640px) {
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>

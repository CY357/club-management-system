<template>
  <div v-loading="loading" class="activity-detail">
    <div class="page-header page-header--flex">
      <div class="page-header__left">
        <el-button type="text" class="back-link" @click="$router.push('/activities')">
          <i class="el-icon-arrow-left"></i> 返回活动大厅
        </el-button>
        <h1 class="page-header__title">{{ activity.title || '活动详情' }}</h1>
        <p class="page-header__desc">
          {{ activity.clubName || '未知社团' }} · {{ activity.statusText || '' }}
        </p>
      </div>
    </div>

    <template v-if="activity.id">
      <!-- 封面 -->
      <section class="hero fade-up" :style="coverStyle">
        <div class="hero__mask"></div>
        <div class="hero__inner">
          <span class="hero__badge">{{ activity.statusText }}</span>
          <h2 class="hero__title">{{ activity.title }}</h2>
          <p class="hero__sub">{{ activity.clubName }}</p>
        </div>
      </section>

      <div class="detail-grid">
        <!-- 左：信息 -->
        <section class="app-card info-card fade-up">
          <div class="app-card__header">
            <div>
              <p class="app-card__title">活动信息</p>
              <p class="app-card__sub">报名前请确认时间与地点</p>
            </div>
          </div>

          <div class="info-grid">
            <div class="info-item">
              <p class="info-item__label"><i class="el-icon-time"></i> 活动时间</p>
              <p class="info-item__value">{{ activity.startTime }} ~ {{ activity.endTime }}</p>
            </div>
            <div class="info-item">
              <p class="info-item__label"><i class="el-icon-location-outline"></i> 活动地点</p>
              <p class="info-item__value">{{ activity.location || '地点待定' }}</p>
            </div>
            <div class="info-item">
              <p class="info-item__label"><i class="el-icon-date"></i> 报名时间</p>
              <p class="info-item__value">
                {{ activity.signupStartTime }} ~ {{ activity.signupEndTime }}
              </p>
            </div>
            <div class="info-item">
              <p class="info-item__label"><i class="el-icon-postcard"></i> 签到时间</p>
              <p class="info-item__value">
                {{ activity.checkinStartTime
                  ? activity.checkinStartTime + ' ~ ' + activity.checkinEndTime
                  : '社团尚未开启签到' }}
              </p>
            </div>
            <div class="info-item">
              <p class="info-item__label"><i class="el-icon-s-check"></i> 报名审核</p>
              <p class="info-item__value">
                {{ activity.needAudit === 1 ? '需社团负责人审核' : '报名即通过' }}
              </p>
            </div>
            <div class="info-item">
              <p class="info-item__label"><i class="el-icon-user"></i> 名额</p>
              <p class="info-item__value">
                {{ capacityText }}
              </p>
            </div>
          </div>

          <el-progress
            v-if="activity.maxParticipants > 0"
            class="capacity-progress"
            :percentage="percentage"
            :color="progressColor"
            :stroke-width="10"
          />

          <div class="content-block">
            <p class="content-block__label">活动详情</p>
            <p class="content-block__text">{{ activity.content || '社团暂未填写活动详情' }}</p>
          </div>
        </section>

        <!-- 右：报名操作 -->
        <section class="app-card action-card fade-up">
          <p class="action-card__title">报名状态</p>

          <div class="action-status" :class="statusClass">
            <i :class="statusIcon"></i>
            <div>
              <p class="action-status__text">{{ mySignup ? mySignup.statusText : '尚未报名' }}</p>
              <p class="action-status__hint">{{ statusHint }}</p>
            </div>
          </div>

          <div v-if="mySignup && mySignup.signTime" class="action-row">
            <span class="action-row__label">签到时间</span>
            <span class="action-row__value">{{ mySignup.signTime }}</span>
          </div>

          <div class="action-buttons">
            <el-button
              v-if="mySignup && mySignup.status === 1"
              type="success"
              class="action-btn"
              :loading="acting"
              @click="handleCheckin"
            >
              <i class="el-icon-postcard"></i> 立即签到
            </el-button>

            <el-button
              v-if="mySignup && mySignup.cancelable"
              type="danger"
              plain
              class="action-btn"
              :loading="acting"
              @click="handleCancel"
            >
              取消报名
            </el-button>

            <el-button
              v-if="!mySignup && activity.signupable"
              type="primary"
              class="action-btn"
              :loading="acting"
              @click="handleSignup"
            >
              立即报名
            </el-button>

            <el-button v-if="!mySignup && !activity.signupable" class="action-btn" disabled>
              {{ activity.signupPhase || '当前不可报名' }}
            </el-button>

            <el-button
              v-if="mySignup && [2, 4].indexOf(mySignup.status) > -1 && activity.signupable"
              type="primary"
              class="action-btn"
              :loading="acting"
              @click="handleSignup"
            >
              重新报名
            </el-button>
          </div>

          <p class="action-card__tip">
            <i class="el-icon-info"></i>
            {{ activity.needAudit === 1 ? '提交报名后需社团负责人审核通过' : '报名后即可参加活动' }}
          </p>
        </section>
      </div>
    </template>

    <el-empty v-else-if="!loading" description="活动不存在或已下线" />
  </div>
</template>

<script>
import { getActivity } from '@/api/activity'
import { signupActivity, cancelSignup, getMySignup, checkinActivity } from '@/api/signup'

const STATUS_CLASS = {
  0: 'is-pending',
  1: 'is-approved',
  2: 'is-canceled',
  3: 'is-checked',
  4: 'is-rejected'
}

export default {
  name: 'ActivityDetailPage',
  data() {
    return {
      loading: false,
      acting: false,
      activity: {},
      mySignup: null
    }
  },
  computed: {
    activityId() {
      return this.$route.params.id
    },
    percentage() {
      if (!this.activity.maxParticipants || this.activity.maxParticipants <= 0) {
        return 0
      }
      const used = this.activity.currentParticipants || 0
      return Math.min(100, Math.round((used / this.activity.maxParticipants) * 100))
    },
    progressColor() {
      if (this.percentage >= 100) return '#f53f3f'
      if (this.percentage >= 80) return '#ff7d00'
      return '#3d5afe'
    },
    capacityText() {
      if (!this.activity.maxParticipants || this.activity.maxParticipants <= 0) {
        return `已报名 ${this.activity.currentParticipants || 0} 人 · 不限名额`
      }
      const remaining = Math.max(
        0,
        this.activity.maxParticipants - (this.activity.currentParticipants || 0)
      )
      return `${this.activity.currentParticipants || 0} / ${this.activity.maxParticipants} 人（剩余 ${remaining} 个名额）`
    },
    coverStyle() {
      const palettes = [
        ['#3d5afe', '#5c7cfa'],
        ['#00c2a8', '#3d5afe'],
        ['#ff7d00', '#f53f3f'],
        ['#7b61ff', '#3d5afe'],
        ['#00806f', '#00c2a8']
      ]
      const index = (this.activity.clubId || this.activity.id || 0) % palettes.length
      const [from, to] = palettes[index]
      return { backgroundImage: `linear-gradient(135deg, ${from}, ${to})` }
    },
    statusClass() {
      if (!this.mySignup) return 'is-none'
      return STATUS_CLASS[this.mySignup.status] || 'is-none'
    },
    statusIcon() {
      if (!this.mySignup) return 'el-icon-time'
      const icons = {
        0: 'el-icon-time',
        1: 'el-icon-circle-check',
        2: 'el-icon-close',
        3: 'el-icon-success',
        4: 'el-icon-warning-outline'
      }
      return icons[this.mySignup.status] || 'el-icon-time'
    },
    statusHint() {
      if (!this.mySignup) return '点击下方按钮报名该活动'
      const hints = {
        0: '等待社团负责人审核',
        1: '审核已通过，请在签到时间内签到',
        2: '报名已取消，可在报名截止前重新报名',
        3: '已完成签到，感谢参与',
        4: '报名被驳回，可修改后重新报名'
      }
      return hints[this.mySignup.status] || ''
    }
  },
  watch: {
    activityId() {
      this.loadAll()
    }
  },
  mounted() {
    this.loadAll()
  },
  methods: {
    loadAll() {
      this.loading = true
      getActivity(this.activityId)
        .then((data) => {
          this.activity = data || {}
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
      this.loadMySignup()
    },
    loadMySignup() {
      getMySignup(this.activityId)
        .then((data) => {
          this.mySignup = data
        })
        .catch(() => {
          this.mySignup = null
        })
    },
    refreshActivity() {
      getActivity(this.activityId)
        .then((data) => {
          this.activity = data || {}
        })
        .catch(() => {})
    },
    handleSignup() {
      this.acting = true
      signupActivity({ activityId: Number(this.activityId) })
        .then((res) => {
          this.$message.success(
            res && res.status === 0 ? '报名已提交，等待社团负责人审核' : '报名成功'
          )
          this.loadMySignup()
          this.refreshActivity()
        })
        .catch(() => {})
        .finally(() => {
          this.acting = false
        })
    },
    handleCancel() {
      this.$confirm('确认取消本次报名吗？取消后可在截止前重新报名。', '取消报名', {
        type: 'warning',
        confirmButtonText: '确认取消',
        cancelButtonText: '再想想'
      })
        .then(() => {
          this.acting = true
          return cancelSignup(this.mySignup.id)
        })
        .then(() => {
          this.$message.success('已取消报名')
          this.loadMySignup()
          this.refreshActivity()
        })
        .catch(() => {})
        .finally(() => {
          this.acting = false
        })
    },
    handleCheckin() {
      this.acting = true
      checkinActivity({ activityId: Number(this.activityId) })
        .then((data) => {
          this.$message.success(`签到成功，签到时间 ${data.signTime}`)
          this.loadMySignup()
        })
        .catch(() => {})
        .finally(() => {
          this.acting = false
        })
    }
  }
}
</script>

<style lang="scss" scoped>
.page-header--flex {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.back-link {
  padding: 0;
  font-size: 13px;
  color: $text-secondary;

  &:hover {
    color: $primary;
  }
}

.hero {
  position: relative;
  overflow: hidden;
  height: 190px;
  margin-bottom: 18px;
  border-radius: 16px;
  box-shadow: 0 12px 28px rgba(20, 34, 79, 0.14);
}

.hero__mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.16), rgba(255, 255, 255, 0));
}

.hero__inner {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  height: 100%;
  padding: 22px 26px;
  color: #fff;
}

.hero__badge {
  align-self: flex-start;
  padding: 3px 10px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.22);
  border-radius: 999px;
  backdrop-filter: blur(2px);
}

.hero__title {
  margin-top: 12px;
  font-size: 26px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.hero__sub {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.86;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(280px, 1fr);
  gap: 16px;
  align-items: start;
}

.info-card {
  padding: 6px 22px 22px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 14px 20px;
  padding: 6px 0 18px;
}

.info-item__label {
  font-size: 12.5px;
  color: $text-secondary;

  i {
    margin-right: 4px;
  }
}

.info-item__value {
  margin-top: 6px;
  font-size: 14px;
  color: $text-main;
}

.capacity-progress {
  margin-bottom: 20px;
}

.content-block {
  padding-top: 18px;
  border-top: 1px dashed $border-base;
}

.content-block__label {
  font-size: 13px;
  font-weight: 600;
  color: $text-main;
}

.content-block__text {
  margin-top: 10px;
  font-size: 13.5px;
  line-height: 1.9;
  color: $text-regular;
  white-space: pre-wrap;
}

.action-card {
  position: sticky;
  top: 84px;
  padding: 20px;
}

.action-card__title {
  font-size: 15px;
  font-weight: 600;
  color: $text-main;
}

.action-status {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 14px;
  padding: 14px 16px;
  border-radius: 12px;
  background: #f5f7fb;
  color: $text-regular;

  i {
    font-size: 22px;
  }
}

.action-status__text {
  font-size: 14px;
  font-weight: 600;
  color: $text-main;
}

.action-status__hint {
  margin-top: 2px;
  font-size: 12px;
  color: $text-secondary;
}

.action-status.is-pending {
  background: rgba(255, 125, 0, 0.10);
  color: $warning;
}

.action-status.is-approved,
.action-status.is-checked {
  background: rgba(0, 180, 42, 0.10);
  color: $success;
}

.action-status.is-canceled {
  background: #f2f3f5;
  color: $text-secondary;
}

.action-status.is-rejected {
  background: rgba(245, 63, 63, 0.10);
  color: $danger;
}

.action-row {
  display: flex;
  justify-content: space-between;
  margin-top: 14px;
  padding: 0 4px;
  font-size: 12.5px;
}

.action-row__label {
  color: $text-secondary;
}

.action-row__value {
  color: #00806f;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 18px;
}

.action-btn {
  width: 100%;
  margin-left: 0 !important;
}

.action-card__tip {
  margin-top: 14px;
  font-size: 12px;
  line-height: 1.7;
  color: $text-secondary;
}

@media (max-width: 960px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .action-card {
    position: static;
  }
}
</style>

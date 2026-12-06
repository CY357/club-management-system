<template>
  <div class="square">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">活动广场</h1>
        <p class="page-header__desc">浏览全校社团已发布的活动，按社团与状态快速筛选</p>
      </div>
      <el-button size="small" :loading="loading" @click="loadActivities">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <!-- 筛选 -->
    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-input
          v-model="query.keyword"
          class="filter__input"
          placeholder="搜索活动标题 / 地点"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>

        <el-select v-model="query.clubId" class="filter__select" clearable placeholder="全部社团" filterable>
          <el-option v-for="club in clubs" :key="club.id" :label="club.name" :value="club.id" />
        </el-select>

        <el-radio-group v-model="query.status" size="small" @change="handleSearch">
          <el-radio-button :label="2">报名中</el-radio-button>
          <el-radio-button :label="3">进行中</el-radio-button>
          <el-radio-button :label="4">已结束</el-radio-button>
        </el-radio-group>

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </section>

    <!-- 卡片列表 -->
    <div v-loading="loading" class="grid">
      <article
        v-for="item in rows"
        :key="item.id"
        class="app-card act-card fade-up"
        @click="openDetail(item)"
      >
        <div class="act-card__cover" :style="coverStyle(item)">
          <span class="act-card__status" :class="statusClass(item.status)">{{ item.statusText }}</span>
          <span class="act-card__club">{{ item.clubName || '未知社团' }}</span>
        </div>

        <div class="act-card__body">
          <h3 class="act-card__title" :title="item.title">{{ item.title }}</h3>
          <p class="act-card__meta"><i class="el-icon-time"></i>{{ item.startTime }}</p>
          <p class="act-card__meta"><i class="el-icon-location-outline"></i>{{ item.location }}</p>

          <div class="act-card__progress">
            <div class="act-card__progress-head">
              <span>{{ progressText(item) }}</span>
              <b>{{ item.signupPhase }}</b>
            </div>
            <el-progress
              :percentage="percentage(item)"
              :show-text="false"
              :stroke-width="6"
              :color="progressColor(item)"
            />
          </div>
        </div>

        <div class="act-card__footer">
          <span class="act-card__org"><i class="el-icon-postcard"></i>报名截止 {{ shortTime(item.signupEndTime) }}</span>
          <span class="act-card__actions">
            <el-button type="text" size="mini" @click.stop="$router.push('/activities/' + item.id)">
              详情
            </el-button>
            <el-button type="primary" size="mini" :disabled="!item.signupable" @click.stop="openDetail(item)">
              {{ item.signupable ? '我要报名' : item.signupPhase }}
            </el-button>
          </span>
        </div>
      </article>

      <el-empty v-if="!loading && !rows.length" class="grid__empty" description="暂无符合条件的活动" />
    </div>

    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="page.total"
        :current-page="page.current"
        :page-size="page.size"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 详情 -->
    <el-dialog title="活动详情" :visible.sync="detailVisible" width="640px">
      <template v-if="detail">
        <div class="detail-head">
          <div>
            <h3 class="detail-head__title">{{ detail.title }}</h3>
            <p class="detail-head__club">{{ detail.clubName }}</p>
          </div>
          <span class="act-card__status" :class="statusClass(detail.status)">{{ detail.statusText }}</span>
        </div>

        <el-descriptions :column="2" border size="small" class="detail-desc">
          <el-descriptions-item label="活动时间" :span="2">
            {{ detail.startTime }} ~ {{ detail.endTime }}
          </el-descriptions-item>
          <el-descriptions-item label="报名时间" :span="2">
            {{ detail.signupStartTime }} ~ {{ detail.signupEndTime }}
          </el-descriptions-item>
          <el-descriptions-item label="活动地点">{{ detail.location }}</el-descriptions-item>
          <el-descriptions-item label="报名名额">
            {{ detail.maxParticipants > 0 ? '限 ' + detail.maxParticipants + ' 人' : '不限' }}
            <template v-if="detail.maxParticipants > 0">（已报 {{ detail.currentParticipants }} 人）</template>
          </el-descriptions-item>
          <el-descriptions-item label="报名审核">{{ detail.needAudit === 1 ? '需要社长审核' : '报名即通过' }}</el-descriptions-item>
          <el-descriptions-item label="当前阶段">{{ detail.signupPhase }}</el-descriptions-item>
          <el-descriptions-item label="签到时间" :span="2">
            {{ detail.checkinStartTime ? detail.checkinStartTime + ' ~ ' + detail.checkinEndTime : '社长尚未开启签到' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-content">
          <p class="detail-content__label">活动详情</p>
          <p class="detail-content__text">{{ detail.content }}</p>
        </div>
      </template>

      <div slot="footer" class="detail-footer">
        <span class="detail-footer__tip">
          <template v-if="mySignup">
            <i class="el-icon-circle-check"></i>
            我的报名：{{ mySignup.statusText }}
            <template v-if="mySignup.signTime">· 签到时间 {{ mySignup.signTime }}</template>
          </template>
          <template v-else><i class="el-icon-info"></i>报名后可在此查看进度与签到</template>
        </span>
        <el-button @click="detailVisible = false">关 闭</el-button>
        <el-button
          v-if="mySignup && mySignup.status === 1"
          type="success"
          :loading="acting"
          @click="handleCheckin"
        >
          立即签到
        </el-button>
        <el-button
          v-if="mySignup && mySignup.cancelable"
          type="danger"
          plain
          :loading="acting"
          @click="handleCancel"
        >
          取消报名
        </el-button>
        <el-button
          v-if="!mySignup && detail && detail.signupable"
          type="primary"
          :loading="acting"
          @click="handleSignup"
        >
          我要报名
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { pageActivities } from '@/api/activity'
import { pageClubs } from '@/api/club'
import { signupActivity, cancelSignup, getMySignup, checkinActivity } from '@/api/signup'

const STATUS_CLASS = {
  2: 'is-open',
  3: 'is-ongoing',
  4: 'is-closed'
}

export default {
  name: 'ActivitySquarePage',
  data() {
    return {
      loading: false,
      rows: [],
      clubs: [],
      query: {
        keyword: '',
        clubId: null,
        status: 2
      },
      page: { total: 0, current: 1, size: 9 },
      detailVisible: false,
      detail: null,
      mySignup: null,
      acting: false
    }
  },
  mounted() {
    this.loadClubs()
    this.loadActivities()
  },
  methods: {
    loadClubs() {
      pageClubs({ pageNum: 1, pageSize: 100 })
        .then((data) => {
          this.clubs = data.records || []
        })
        .catch(() => {})
    },
    loadActivities() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        keyword: this.query.keyword.trim() || undefined,
        clubId: this.query.clubId || undefined,
        status: this.query.status
      }
      this.loading = true
      pageActivities(params)
        .then((data) => {
          this.rows = data.records || []
          this.page.total = data.total || 0
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.page.current = 1
      this.loadActivities()
    },
    handleReset() {
      this.query = { keyword: '', clubId: null, status: 2 }
      this.page.current = 1
      this.loadActivities()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadActivities()
    },
    openDetail(item) {
      this.detail = item
      this.detailVisible = true
      this.mySignup = null
      this.loadMySignup(item.id)
    },
    loadMySignup(activityId) {
      getMySignup(activityId)
        .then((data) => {
          this.mySignup = data
        })
        .catch(() => {
          this.mySignup = null
        })
    },
    handleSignup() {
      this.acting = true
      signupActivity({ activityId: this.detail.id })
        .then((res) => {
          this.$message.success(
            res && res.status === 0 ? '报名已提交，等待社团负责人审核' : '报名成功'
          )
          this.loadMySignup(this.detail.id)
          this.loadActivities()
        })
        .catch(() => {})
        .finally(() => {
          this.acting = false
        })
    },
    handleCancel() {
      this.$confirm('确认取消本次报名吗？取消后可重新报名。', '取消报名', {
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
          this.loadMySignup(this.detail.id)
          this.loadActivities()
        })
        .catch(() => {})
        .finally(() => {
          this.acting = false
        })
    },
    handleCheckin() {
      this.acting = true
      checkinActivity({ activityId: this.detail.id })
        .then((data) => {
          this.$message.success(`签到成功，签到时间 ${data.signTime}`)
          this.loadMySignup(this.detail.id)
        })
        .catch(() => {})
        .finally(() => {
          this.acting = false
        })
    },
    coverStyle(item) {
      // 用标题首字生成稳定的渐变色封面，避免依赖图片资源
      const palettes = [
        ['#3d5afe', '#5c7cfa'],
        ['#00c2a8', '#3d5afe'],
        ['#ff7d00', '#f53f3f'],
        ['#7b61ff', '#3d5afe'],
        ['#00806f', '#00c2a8']
      ]
      const index = (item.clubId || item.id) % palettes.length
      const [from, to] = palettes[index]
      return { background: `linear-gradient(135deg, ${from}, ${to})` }
    },
    statusClass(status) {
      return STATUS_CLASS[status] || 'is-closed'
    },
    percentage(item) {
      if (!item.maxParticipants || item.maxParticipants <= 0) {
        return 0
      }
      return Math.min(100, Math.round(((item.currentParticipants || 0) / item.maxParticipants) * 100))
    },
    progressColor(item) {
      const p = this.percentage(item)
      if (p >= 100) return '#f53f3f'
      if (p >= 80) return '#ff7d00'
      return '#3d5afe'
    },
    progressText(item) {
      if (!item.maxParticipants || item.maxParticipants <= 0) {
        return `已报名 ${item.currentParticipants || 0} 人 · 不限名额`
      }
      return `${item.currentParticipants || 0} / ${item.maxParticipants} 人`
    },
    shortTime(value) {
      return value ? value.substring(5, 16) : '—'
    }
  }
}
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.filter {
  margin-bottom: 18px;
  padding: 16px 22px;
}

.filter__row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.filter__input {
  width: 240px;
}

.filter__select {
  width: 180px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
  min-height: 120px;
}

.grid__empty {
  grid-column: 1 / -1;
}

.act-card {
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.22s $ease, box-shadow 0.22s $ease;

  &:hover {
    transform: translateY(-3px);
    box-shadow: $shadow-hover;
  }
}

.act-card__cover {
  position: relative;
  display: flex;
  align-items: flex-end;
  height: 104px;
  padding: 14px 16px;
}

.act-card__status {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  font-size: 11.5px;
  font-weight: 500;
}

.act-card__status.is-open {
  color: #00806f;
}

.act-card__status.is-ongoing {
  color: #b25c00;
}

.act-card__status.is-closed {
  color: $text-secondary;
}

.act-card__club {
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.22);
  color: #fff;
  font-size: 11.5px;
}

.act-card__body {
  padding: 14px 16px 10px;
}

.act-card__title {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 15px;
  font-weight: 600;
  color: $text-main;
}

.act-card__meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 12.5px;
  color: $text-regular;

  i {
    color: $text-secondary;
  }
}

.act-card__progress {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px dashed $border-base;
}

.act-card__progress-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 12px;
  color: $text-secondary;

  b {
    font-weight: 500;
    color: $primary;
  }
}

.act-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px 14px;
}

.act-card__org {
  font-size: 11.5px;
  color: $text-secondary;
}

.act-card__actions {
  display: flex;
  align-items: center;
  gap: 2px;

  .el-button--text {
    padding: 0 4px;
    color: $text-secondary;

    &:hover {
      color: $primary;
    }
  }
}

.pager {
  display: flex;
  justify-content: center;
  padding: 22px 0 4px;
}

/* ---------- 详情弹窗 ---------- */
.detail-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;

  .act-card__status {
    position: static;
    background: rgba(61, 90, 254, 0.1);
  }
}

.detail-head__title {
  font-size: 17px;
  font-weight: 600;
  color: $text-main;
}

.detail-head__club {
  margin-top: 5px;
  font-size: 12.5px;
  color: $text-secondary;
}

.detail-desc ::v-deep .el-descriptions__label {
  width: 88px;
  background: #f7f8fc !important;
  color: $text-regular;
  font-weight: 500;
}

.detail-content {
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 10px;
  background: #f7f8fc;
}

.detail-content__label {
  font-size: 12.5px;
  font-weight: 600;
  color: $text-main;
}

.detail-content__text {
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.8;
  color: $text-regular;
  white-space: pre-wrap;
}

.detail-footer {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-footer__tip {
  margin-right: auto;
  font-size: 12px;
  color: $text-secondary;
}
</style>

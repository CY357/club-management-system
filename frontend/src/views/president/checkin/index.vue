<template>
  <div class="checkin-page">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">签到管理</h1>
        <p class="page-header__desc">
          开启活动签到并设置有效时间，实时查看签到名单与签到率
        </p>
      </div>
      <el-button size="small" :loading="loading" @click="reload">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <!-- 活动选择 -->
    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-select
          v-model="activityId"
          class="filter__select activity-select"
          placeholder="请选择活动"
          filterable
          @change="handleActivityChange"
        >
          <el-option v-for="act in activities" :key="act.id" :label="act.title" :value="act.id" />
        </el-select>

        <el-button type="primary" :disabled="!activityId" @click="openDialog">
          <i class="el-icon-alarm-clock"></i> {{ stats.checkinOpened ? '修改签到时间' : '开启签到' }}
        </el-button>
        <el-button v-if="stats.checkinOpened" type="danger" plain @click="handleClose">
          关闭签到
        </el-button>
      </div>
    </section>

    <!-- 统计卡片 -->
    <section class="stat-grid fade-up">
      <div class="app-card stat-card">
        <p class="stat-card__label">应到人数</p>
        <p class="stat-card__value">{{ stats.shouldAttend || 0 }}</p>
        <p class="stat-card__hint">已通过 + 已签到</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">已签到</p>
        <p class="stat-card__value is-success">{{ stats.checkedIn || 0 }}</p>
        <p class="stat-card__hint">已签到报名记录</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">未签到</p>
        <p class="stat-card__value is-warning">{{ stats.notCheckedIn || 0 }}</p>
        <p class="stat-card__hint">应到但尚未签到</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">签到率</p>
        <p class="stat-card__value is-primary">{{ stats.checkinRate || '0.00' }}%</p>
        <p class="stat-card__hint">
          {{ stats.checkinOpened
            ? shortRange(stats.checkinStartTime, stats.checkinEndTime)
            : '签到未开启' }}
        </p>
      </div>
    </section>

    <!-- 名单 -->
    <section class="app-card table-card fade-up">
      <div class="toolbar">
        <div class="filter__row">
          <el-select v-model="query.status" class="filter__select" clearable placeholder="全部名单">
            <el-option label="未签到" :value="1" />
            <el-option label="已签到" :value="3" />
          </el-select>
          <el-input
            v-model="query.keyword"
            class="filter__input"
            placeholder="姓名 / 学号 / 账号"
            clearable
            @keyup.enter.native="handleSearch"
            @clear="handleSearch"
          >
            <i slot="prefix" class="el-icon-search"></i>
          </el-input>
          <el-button type="primary" size="small" @click="handleSearch">查询</el-button>
        </div>
        <span class="toolbar__tip">未签到学员排在前面，便于现场点名</span>
      </div>

      <el-table v-loading="loading" :data="rows" row-key="id" empty-text="该活动暂无应到名单">
        <el-table-column label="姓名" width="120">
          <template slot-scope="{ row }">{{ row.realName }}</template>
        </el-table-column>
        <el-table-column label="学号" width="140">
          <template slot-scope="{ row }">{{ row.studentNo || '—' }}</template>
        </el-table-column>
        <el-table-column label="学院" min-width="150">
          <template slot-scope="{ row }">{{ row.college || '—' }}</template>
        </el-table-column>
        <el-table-column label="联系方式" width="140">
          <template slot-scope="{ row }">{{ row.phone || '—' }}</template>
        </el-table-column>
        <el-table-column label="报名时间" width="170">
          <template slot-scope="{ row }">{{ row.createTime || '—' }}</template>
        </el-table-column>
        <el-table-column label="签到状态" width="110">
          <template slot-scope="{ row }">
            <el-tag size="small" :type="row.status === 3 ? 'success' : 'info'" effect="light">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="签到时间" width="170">
          <template slot-scope="{ row }">
            <span v-if="row.signTime" class="cell-time">{{ row.signTime }}</span>
            <span v-else class="cell-sub">—</span>
          </template>
        </el-table-column>
      </el-table>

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
    </section>

    <!-- 开启签到 -->
    <el-dialog title="设置签到时间" :visible.sync="dialogVisible" width="440px">
      <el-form label-width="88px">
        <el-form-item label="签到时间">
          <el-date-picker
            v-model="range"
            type="datetimerange"
            value-format="yyyy-MM-dd HH:mm:ss"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="截止时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="当前设置">
          <span class="cell-sub">
            {{ stats.checkinOpened
              ? shortRange(stats.checkinStartTime, stats.checkinEndTime)
              : '尚未开启' }}
          </span>
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存并开启</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { pageMyActivities } from '@/api/activity'
import { openCheckin, closeCheckin, pageCheckins, getCheckinStats } from '@/api/checkin'

export default {
  name: 'PresidentCheckinPage',
  data() {
    return {
      loading: false,
      saving: false,
      activities: [],
      activityId: null,
      rows: [],
      stats: {},
      range: [],
      dialogVisible: false,
      query: { status: null, keyword: '' },
      page: { total: 0, current: 1, size: 10 }
    }
  },
  mounted() {
    this.loadActivities()
  },
  methods: {
    loadActivities() {
      pageMyActivities({ pageNum: 1, pageSize: 100 })
        .then((data) => {
          this.activities = data.records || []
          if (this.activities.length) {
            this.activityId = this.activities[0].id
            this.reload()
          }
        })
        .catch(() => {})
    },
    reload() {
      if (!this.activityId) {
        return
      }
      this.loadStats()
      this.loadList()
    },
    loadStats() {
      getCheckinStats(this.activityId)
        .then((data) => {
          this.stats = data || {}
        })
        .catch(() => {
          this.stats = {}
        })
    },
    loadList() {
      const params = {
        activityId: this.activityId,
        pageNum: this.page.current,
        pageSize: this.page.size,
        status: this.query.status === null ? undefined : this.query.status,
        keyword: this.query.keyword.trim() || undefined
      }
      this.loading = true
      pageCheckins(params)
        .then((data) => {
          this.rows = data.records || []
          this.page.total = data.total || 0
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    handleActivityChange() {
      this.page.current = 1
      this.query = { status: null, keyword: '' }
      this.reload()
    },
    handleSearch() {
      this.page.current = 1
      this.loadList()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadList()
    },
    openDialog() {
      this.range = this.stats.checkinOpened
        ? [this.stats.checkinStartTime, this.stats.checkinEndTime]
        : []
      this.dialogVisible = true
    },
    handleSave() {
      if (!this.range || this.range.length !== 2) {
        this.$message.warning('请选择签到开始与截止时间')
        return
      }
      this.saving = true
      openCheckin(this.activityId, { startTime: this.range[0], endTime: this.range[1] })
        .then(() => {
          this.$message.success('签到已开启')
          this.dialogVisible = false
          this.reload()
        })
        .catch(() => {})
        .finally(() => {
          this.saving = false
        })
    },
    handleClose() {
      this.$confirm('关闭后学生将无法继续签到，已签到记录会保留。确认关闭？', '关闭签到', {
        type: 'warning',
        confirmButtonText: '确认关闭',
        cancelButtonText: '取消'
      })
        .then(() => closeCheckin(this.activityId))
        .then(() => {
          this.$message.success('签到已关闭')
          this.reload()
        })
        .catch(() => {})
    },
    shortRange(start, end) {
      if (!start || !end) {
        return '—'
      }
      const fmt = (value) => (value ? value.substring(5, 16) : '')
      return `${fmt(start)} ~ ${fmt(end)}`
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

.filter__select {
  width: 150px;
}

.activity-select {
  width: 280px;
}

.filter__input {
  width: 220px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.stat-card {
  padding: 18px 20px;
}

.stat-card__label {
  font-size: 12.5px;
  color: $text-secondary;
}

.stat-card__value {
  margin-top: 8px;
  font-size: 26px;
  font-weight: 600;
  color: $text-main;
  letter-spacing: 0.5px;
}

.stat-card__value.is-success {
  color: $success;
}

.stat-card__value.is-warning {
  color: $warning;
}

.stat-card__value.is-primary {
  color: $primary;
}

.stat-card__hint {
  margin-top: 6px;
  font-size: 11.5px;
  color: $text-secondary;
}

.table-card {
  padding: 6px 18px 12px;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 14px 4px 10px;
}

.toolbar__tip {
  font-size: 12px;
  color: $text-secondary;
}

.cell-sub {
  font-size: 12px;
  color: $text-secondary;
}

.cell-time {
  font-size: 13px;
  color: #00806f;
}

.pager {
  display: flex;
  justify-content: center;
  padding: 18px 0 6px;
}
</style>

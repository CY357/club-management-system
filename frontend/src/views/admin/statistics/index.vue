<template>
  <div class="school-stats">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">全校统计</h1>
        <p class="page-header__desc">社团维度、活动维度与月度趋势的全校数据总览</p>
      </div>
      <div class="header-actions">
        <el-select v-model="months" size="small" class="months-select" @change="loadTrend">
          <el-option label="近 6 个月" :value="6" />
          <el-option label="近 12 个月" :value="12" />
          <el-option label="近 24 个月" :value="24" />
        </el-select>
        <el-button size="small" :loading="loading" @click="loadAll">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
    </div>

    <!-- 总览 -->
    <section class="stat-grid fade-up">
      <div class="app-card stat-card">
        <p class="stat-card__label">社团数量</p>
        <p class="stat-card__value">{{ overview.clubCount || 0 }}</p>
        <p class="stat-card__hint">已通过审核</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">活动数量</p>
        <p class="stat-card__value">{{ overview.activityCount || 0 }}</p>
        <p class="stat-card__hint">已发布 / 进行中 / 已结束</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">报名人次</p>
        <p class="stat-card__value">{{ overview.signupCount || 0 }}</p>
        <p class="stat-card__hint">不含已取消、已驳回</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">签到人次</p>
        <p class="stat-card__value is-success">{{ overview.checkinCount || 0 }}</p>
        <p class="stat-card__hint">应到 {{ overview.shouldAttend || 0 }} 人次</p>
      </div>
      <div class="app-card stat-card">
        <p class="stat-card__label">整体参与率</p>
        <p class="stat-card__value is-primary">{{ overview.participateRate || '0.00' }}%</p>
        <p class="stat-card__hint">签到 / 应到</p>
      </div>
    </section>

    <!-- 社团维度 -->
    <section class="chart-grid fade-up">
      <div class="app-card chart-card">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">各社团活动与报名</p>
            <p class="app-card__sub">柱状图：活动数量、报名与签到人次，折线为参与率</p>
          </div>
        </div>
        <div ref="clubBar" class="chart"></div>
      </div>

      <div class="app-card chart-card">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">社团报名人次占比</p>
            <p class="app-card__sub">饼图：各社团报名人次分布</p>
          </div>
        </div>
        <div ref="clubPie" class="chart"></div>
      </div>
    </section>

    <!-- 活动维度 -->
    <section class="chart-grid fade-up">
      <div class="app-card chart-card">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">活动报名 / 签到对比</p>
            <p class="app-card__sub">柱状图：报名与签到人数，折线为参与率</p>
          </div>
          <el-select
            v-model="clubId"
            size="small"
            class="club-select"
            clearable
            placeholder="全部社团"
            @change="loadActivities"
          >
            <el-option v-for="club in clubs" :key="club.id" :label="club.name" :value="club.id" />
          </el-select>
        </div>
        <div ref="activityBar" class="chart"></div>
      </div>

      <div class="app-card chart-card">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">活动签到人数占比</p>
            <p class="app-card__sub">饼图：各活动签到人数分布</p>
          </div>
        </div>
        <div ref="activityPie" class="chart"></div>
      </div>
    </section>

    <!-- 趋势 -->
    <section class="app-card chart-card chart-card--wide fade-up">
      <div class="app-card__header">
        <div>
          <p class="app-card__title">月度报名趋势</p>
          <p class="app-card__sub">最近 {{ months }} 个月全校报名人次</p>
        </div>
      </div>
      <div ref="trendChart" class="chart chart--tall"></div>
    </section>

    <!-- 社团明细 -->
    <section class="app-card table-card fade-up">
      <div class="app-card__header">
        <div>
          <p class="app-card__title">社团统计明细</p>
          <p class="app-card__sub">按报名人次倒序，最多展示 10 个社团</p>
        </div>
      </div>
      <el-table :data="clubRows" row-key="clubId" empty-text="暂无社团数据">
        <el-table-column label="社团" min-width="180">
          <template slot-scope="{ row }">{{ row.clubName }}</template>
        </el-table-column>
        <el-table-column label="活动数量" width="110" align="right">
          <template slot-scope="{ row }">{{ row.activityCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="报名人次" width="110" align="right">
          <template slot-scope="{ row }">{{ row.signupCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="签到人次" width="110" align="right">
          <template slot-scope="{ row }">{{ row.checkinCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="参与率" width="160" align="right">
          <template slot-scope="{ row }">
            <el-progress
              :percentage="Number(row.participateRate || 0)"
              :stroke-width="8"
              :color="rateColor(row.participateRate)"
            />
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { pageClubs } from '@/api/club'
import {
  getAdminOverview,
  getAdminClubStats,
  getAdminActivityStats,
  getAdminTrend
} from '@/api/statistics'

const AXIS_LABEL = { color: '#4e5969', fontSize: 11 }
const SPLIT_LINE = { lineStyle: { color: '#edf0f7' } }
const PALETTE = ['#3d5afe', '#00c2a8', '#ff7d00', '#7b61ff', '#f53f3f', '#00806f']

export default {
  name: 'AdminStatisticsPage',
  data() {
    return {
      loading: false,
      months: 12,
      overview: {},
      clubRows: [],
      clubs: [],
      clubId: null
    }
  },
  mounted() {
    this.loadClubs()
    this.loadAll()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    ;['clubBar', 'clubPie', 'activityBar', 'activityPie', 'trendChart'].forEach((key) => {
      if (this[key]) {
        this[key].dispose()
      }
    })
  },
  methods: {
    loadAll() {
      this.loadOverview()
      this.loadClubStats()
      this.loadActivities()
      this.loadTrend()
    },
    loadClubs() {
      pageClubs({ pageNum: 1, pageSize: 100 })
        .then((data) => {
          this.clubs = data.records || []
        })
        .catch(() => {})
    },
    loadOverview() {
      getAdminOverview()
        .then((data) => {
          this.overview = data || {}
        })
        .catch(() => {})
    },
    loadClubStats() {
      this.loading = true
      getAdminClubStats({ limit: 10 })
        .then((data) => {
          this.clubRows = (data && data.rows) || []
          this.renderClubBar(data)
          this.renderClubPie(data)
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    loadActivities() {
      getAdminActivityStats({ clubId: this.clubId || undefined, limit: 10 })
        .then((data) => {
          this.renderActivityBar(data)
          this.renderActivityPie(data)
        })
        .catch(() => {})
    },
    loadTrend() {
      getAdminTrend({ months: this.months })
        .then((data) => {
          this.renderTrend(data)
        })
        .catch(() => {})
    },
    buildBarOption(data, isRateSeriesLine = true) {
      const categories = (data && data.categories) || []
      const series = ((data && data.series) || []).map((item) => {
        const isRate = item.unit === '%'
        return {
          name: item.name,
          type: isRate && isRateSeriesLine ? 'line' : 'bar',
          yAxisIndex: isRate ? 1 : 0,
          smooth: true,
          barMaxWidth: 26,
          data: item.data,
          itemStyle: isRate ? { color: '#ff7d00' } : undefined
        }
      })
      return {
        tooltip: { trigger: 'axis' },
        legend: { top: 4, textStyle: AXIS_LABEL },
        grid: { left: 12, right: 16, bottom: 8, top: 44, containLabel: true },
        xAxis: {
          type: 'category',
          data: categories,
          axisLabel: { ...AXIS_LABEL, interval: 0, rotate: categories.length > 4 ? 24 : 0 }
        },
        yAxis: [
          { type: 'value', name: '数量', nameTextStyle: AXIS_LABEL, axisLabel: AXIS_LABEL, splitLine: SPLIT_LINE },
          { type: 'value', name: '%', max: 100, nameTextStyle: AXIS_LABEL, axisLabel: AXIS_LABEL, splitLine: { show: false } }
        ],
        series
      }
    },
    buildPieOption(data, unitText) {
      // 过滤 0 值，避免饼图出现无意义的空扇区与标签重叠
      const pie = ((data && data.pie) || []).filter((item) => Number(item.value) > 0)
      return {
        tooltip: { trigger: 'item', formatter: `{b}<br/>${unitText} {c}（{d}%）` },
        legend: { bottom: 0, textStyle: AXIS_LABEL },
        color: PALETTE,
        series: [
          {
            type: 'pie',
            radius: ['42%', '66%'],
            center: ['50%', '46%'],
            avoidLabelOverlap: true,
            itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
            label: { show: true, formatter: '{b}\n{c}' },
            data: pie
          }
        ]
      }
    },
    renderClubBar(data) {
      this.clubBar = this.clubBar || echarts.init(this.$refs.clubBar)
      this.clubBar.setOption(this.buildBarOption(data), true)
    },
    renderClubPie(data) {
      this.clubPie = this.clubPie || echarts.init(this.$refs.clubPie)
      this.clubPie.setOption(this.buildPieOption(data, '报名'), true)
    },
    renderActivityBar(data) {
      this.activityBar = this.activityBar || echarts.init(this.$refs.activityBar)
      this.activityBar.setOption(this.buildBarOption(data), true)
    },
    renderActivityPie(data) {
      this.activityPie = this.activityPie || echarts.init(this.$refs.activityPie)
      this.activityPie.setOption(this.buildPieOption(data, '签到'), true)
    },
    renderTrend(data) {
      this.trendChart = this.trendChart || echarts.init(this.$refs.trendChart)
      const categories = (data && data.categories) || []
      const series = ((data && data.series) || []).map((item) => ({
        name: item.name,
        type: 'bar',
        barMaxWidth: 22,
        data: item.data
      }))
      this.trendChart.setOption(
        {
          tooltip: { trigger: 'axis' },
          legend: { top: 4, textStyle: AXIS_LABEL },
          grid: { left: 12, right: 16, bottom: 8, top: 44, containLabel: true },
          xAxis: { type: 'category', data: categories, axisLabel: AXIS_LABEL },
          yAxis: [{ type: 'value', name: '人次', nameTextStyle: AXIS_LABEL, axisLabel: AXIS_LABEL, splitLine: SPLIT_LINE }],
          series
        },
        true
      )
    },
    handleResize() {
      ;['clubBar', 'clubPie', 'activityBar', 'activityPie', 'trendChart'].forEach((key) => {
        if (this[key]) {
          this[key].resize()
        }
      })
    },
    rateColor(rate) {
      const value = Number(rate || 0)
      if (value >= 80) return '#00b42a'
      if (value >= 50) return '#ff7d00'
      return '#f53f3f'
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

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.months-select {
  width: 120px;
}

.club-select {
  width: 150px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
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
}

.stat-card__value.is-success {
  color: $success;
}

.stat-card__value.is-primary {
  color: $primary;
}

.stat-card__hint {
  margin-top: 6px;
  font-size: 11.5px;
  color: $text-secondary;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.45fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.chart-card {
  padding: 4px 8px 12px;
}

.chart-card--wide {
  margin-bottom: 16px;
}

.chart {
  height: 300px;
}

.chart--tall {
  height: 280px;
}

.table-card {
  padding: 4px 18px 16px;
}

@media (max-width: 1100px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>

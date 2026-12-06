<template>
  <div class="stats-page">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">数据统计</h1>
        <p class="page-header__desc">本社团活动报名与签到情况，图表可直接用于答辩展示</p>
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

    <!-- 图表 -->
    <section class="chart-grid fade-up">
      <div class="app-card chart-card">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">活动报名 / 签到对比</p>
            <p class="app-card__sub">柱状图展示报名与签到人数，折线为参与率</p>
          </div>
        </div>
        <div ref="barChart" class="chart"></div>
      </div>

      <div class="app-card chart-card">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">签到人数占比</p>
            <p class="app-card__sub">饼图展示各活动签到人数分布</p>
          </div>
        </div>
        <div ref="pieChart" class="chart"></div>
      </div>
    </section>

    <section class="app-card chart-card chart-card--wide fade-up">
      <div class="app-card__header">
        <div>
          <p class="app-card__title">月度报名趋势</p>
          <p class="app-card__sub">按报名时间统计最近 {{ months }} 个月的报名人次</p>
        </div>
      </div>
      <div ref="trendChart" class="chart chart--tall"></div>
    </section>

    <!-- 参与率分布 -->
    <section class="app-card chart-card chart-card--wide fade-up">
      <div class="app-card__header">
        <div>
          <p class="app-card__title">活动参与率分布</p>
          <p class="app-card__sub">按参与率区间统计活动数量占比，快速定位低参与率活动</p>
        </div>
      </div>
      <div ref="rateChart" class="chart chart--tall"></div>
    </section>

    <!-- 明细 -->
    <section class="app-card table-card fade-up">
      <div class="app-card__header">
        <div>
          <p class="app-card__title">活动明细</p>
          <p class="app-card__sub">点击表头可查看具体数值</p>
        </div>
      </div>

      <el-table :data="rows" row-key="activityId" empty-text="暂无活动数据">
        <el-table-column label="活动" min-width="220">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.activityTitle }}</p>
            <p class="cell-sub">{{ row.statusText }}</p>
          </template>
        </el-table-column>
        <el-table-column label="报名人数" width="120" align="right">
          <template slot-scope="{ row }">{{ row.signupCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="应到人数" width="120" align="right">
          <template slot-scope="{ row }">{{ row.shouldAttend || 0 }}</template>
        </el-table-column>
        <el-table-column label="签到人数" width="120" align="right">
          <template slot-scope="{ row }">{{ row.checkinCount || 0 }}</template>
        </el-table-column>
        <el-table-column label="参与率" width="140" align="right">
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
import { getPresidentOverview, getPresidentActivityStats, getPresidentTrend } from '@/api/statistics'

const AXIS_LABEL = { color: '#4e5969', fontSize: 11 }
const SPLIT_LINE = { lineStyle: { color: '#edf0f7' } }

export default {
  name: 'PresidentStatisticsPage',
  data() {
    return {
      loading: false,
      months: 12,
      overview: {},
      rows: []
    }
  },
  mounted() {
    this.loadAll()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    ;[this.barChart, this.pieChart, this.trendChart, this.rateChart].forEach(
      (chart) => chart && chart.dispose()
    )
  },
  methods: {
    loadAll() {
      this.loadOverview()
      this.loadActivities()
      this.loadTrend()
    },
    loadOverview() {
      getPresidentOverview()
        .then((data) => {
          this.overview = data || {}
        })
        .catch(() => {})
    },
    loadActivities() {
      this.loading = true
      getPresidentActivityStats({ limit: 10 })
        .then((data) => {
          this.rows = (data && data.rows) || []
          this.renderBar(data)
          this.renderPie(data)
          this.renderRatePie()
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    loadTrend() {
      getPresidentTrend({ months: this.months })
        .then((data) => {
          this.renderTrend(data)
        })
        .catch(() => {})
    },
    renderBar(data) {
      if (!this.barChart) {
        this.barChart = echarts.init(this.$refs.barChart)
      }
      const categories = (data && data.categories) || []
      const series = ((data && data.series) || []).map((item) => {
        const isRate = item.unit === '%'
        return {
          name: item.name,
          type: isRate ? 'line' : 'bar',
          yAxisIndex: isRate ? 1 : 0,
          smooth: true,
          barMaxWidth: 26,
          data: item.data,
          itemStyle: isRate ? { color: '#ff7d00' } : undefined
        }
      })
      this.barChart.setOption(
        {
          tooltip: { trigger: 'axis' },
          legend: { top: 4, textStyle: AXIS_LABEL },
          grid: { left: 12, right: 16, bottom: 8, top: 44, containLabel: true },
          xAxis: {
            type: 'category',
            data: categories,
            axisLabel: { ...AXIS_LABEL, interval: 0, rotate: categories.length > 4 ? 24 : 0 }
          },
          yAxis: [
            { type: 'value', name: '人数', nameTextStyle: AXIS_LABEL, axisLabel: AXIS_LABEL, splitLine: SPLIT_LINE },
            {
              type: 'value',
              name: '%',
              max: 100,
              nameTextStyle: AXIS_LABEL,
              axisLabel: AXIS_LABEL,
              splitLine: { show: false }
            }
          ],
          series
        },
        true
      )
    },
    renderPie(data) {
      if (!this.pieChart) {
        this.pieChart = echarts.init(this.$refs.pieChart)
      }
      // 过滤 0 值，避免饼图出现无意义的空扇区与标签重叠
      const pie = ((data && data.pie) || []).filter((item) => Number(item.value) > 0)
      this.pieChart.setOption(
        {
          tooltip: { trigger: 'item', formatter: '{b}<br/>签到 {c} 人（{d}%）' },
          legend: { bottom: 0, textStyle: AXIS_LABEL },
          color: ['#3d5afe', '#00c2a8', '#ff7d00', '#7b61ff', '#f53f3f', '#00806f'],
          series: [
            {
              type: 'pie',
              radius: ['42%', '66%'],
              center: ['50%', '46%'],
              avoidLabelOverlap: true,
              itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
              label: { show: true, formatter: '{b}\n{c} 人' },
              data: pie
            }
          ]
        },
        true
      )
    },
    renderTrend(data) {
      if (!this.trendChart) {
        this.trendChart = echarts.init(this.$refs.trendChart)
      }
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
          yAxis: [
            { type: 'value', name: '人次', nameTextStyle: AXIS_LABEL, axisLabel: AXIS_LABEL, splitLine: SPLIT_LINE }
          ],
          series
        },
        true
      )
    },
    renderRatePie() {
      if (!this.rateChart) {
        this.rateChart = echarts.init(this.$refs.rateChart)
      }
      // 按参与率区间统计活动数量，比逐个活动的百分比更适合用饼图表达分布
      const buckets = [
        { name: '高参与率（≥80%）', value: 0, color: '#00b42a' },
        { name: '中参与率（50%~80%）', value: 0, color: '#ff7d00' },
        { name: '低参与率（<50%）', value: 0, color: '#f53f3f' }
      ]
      this.rows.forEach((row) => {
        const rate = Number(row.participateRate || 0)
        if (rate >= 80) {
          buckets[0].value += 1
        } else if (rate >= 50) {
          buckets[1].value += 1
        } else {
          buckets[2].value += 1
        }
      })
      const data = buckets
        .filter((item) => item.value > 0)
        .map((item) => ({ name: item.name, value: item.value, itemStyle: { color: item.color } }))

      this.rateChart.setOption(
        {
          tooltip: { trigger: 'item', formatter: '{b}<br/>{c} 个活动（{d}%）' },
          legend: { bottom: 0, textStyle: AXIS_LABEL },
          series: [
            {
              type: 'pie',
              radius: ['38%', '62%'],
              center: ['50%', '45%'],
              itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
              label: { show: true, formatter: '{b}\n{c} 个' },
              data: data.length ? data : [{ name: '暂无活动数据', value: 1, itemStyle: { color: '#e5e6eb' } }]
            }
          ]
        },
        true
      )
    },
    handleResize() {
      ;[this.barChart, this.pieChart, this.trendChart, this.rateChart].forEach(
        (chart) => chart && chart.resize()
      )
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

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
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

.cell-title {
  font-size: 14px;
  font-weight: 500;
  color: $text-main;
}

.cell-sub {
  margin-top: 3px;
  font-size: 12px;
  color: $text-secondary;
}

@media (max-width: 1100px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>

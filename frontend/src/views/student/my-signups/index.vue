<template>
  <div class="my-signups">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">我的报名</h1>
        <p class="page-header__desc">
          查看报名进度与签到状态；活动开启签到后，可在签到时间内完成签到
        </p>
      </div>
      <el-button size="small" :loading="loading" @click="loadList">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <!-- 筛选 -->
    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-input
          v-model="query.keyword"
          class="filter__input"
          placeholder="搜索活动标题 / 社团"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>

        <el-select v-model="query.status" class="filter__select" clearable placeholder="全部状态">
          <el-option
            v-for="opt in statusOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </section>

    <!-- 列表 -->
    <section class="app-card table-card fade-up">
      <el-table
        v-loading="loading"
        :data="rows"
        row-key="id"
        empty-text="还没有报名记录，先去活动广场看看吧"
      >
        <el-table-column label="活动" min-width="220">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.activityTitle }}</p>
            <p class="cell-sub">{{ row.clubName || '未知社团' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="活动时间" min-width="170">
          <template slot-scope="{ row }">
            <p class="cell-text">{{ row.startTime || '—' }}</p>
            <p class="cell-sub">{{ row.location || '地点待定' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="报名时间" width="170">
          <template slot-scope="{ row }">{{ row.createTime || '—' }}</template>
        </el-table-column>

        <el-table-column label="状态" width="110">
          <template slot-scope="{ row }">
            <el-tag size="small" :type="statusType(row.status)" effect="light">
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

        <el-table-column label="操作" width="190" fixed="right">
          <template slot-scope="{ row }">
            <el-button
              v-if="row.status === 1"
              type="success"
              size="mini"
              :loading="actingId === row.id"
              @click="handleCheckin(row)"
            >
              立即签到
            </el-button>
            <el-button
              v-if="row.cancelable"
              type="text"
              size="mini"
              :loading="actingId === row.id"
              @click="handleCancel(row)"
            >
              取消报名
            </el-button>
            <span v-if="!row.cancelable && row.status !== 1" class="cell-sub">—</span>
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
  </div>
</template>

<script>
import { pageMySignups, cancelSignup, checkinActivity } from '@/api/signup'

export default {
  name: 'MySignupsPage',
  data() {
    return {
      loading: false,
      actingId: null,
      rows: [],
      statusOptions: [
        { label: '待审核', value: 0 },
        { label: '已通过', value: 1 },
        { label: '已签到', value: 3 },
        { label: '已取消', value: 2 },
        { label: '已驳回', value: 4 }
      ],
      query: {
        keyword: '',
        status: null
      },
      page: { total: 0, current: 1, size: 10 }
    }
  },
  mounted() {
    this.loadList()
  },
  methods: {
    loadList() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        keyword: this.query.keyword.trim() || undefined,
        status: this.query.status === null ? undefined : this.query.status
      }
      this.loading = true
      pageMySignups(params)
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
      this.loadList()
    },
    handleReset() {
      this.query = { keyword: '', status: null }
      this.page.current = 1
      this.loadList()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadList()
    },
    handleCheckin(row) {
      this.actingId = row.id
      checkinActivity({ activityId: row.activityId })
        .then((data) => {
          this.$message.success(`签到成功，签到时间 ${data.signTime}`)
          this.loadList()
        })
        .catch(() => {})
        .finally(() => {
          this.actingId = null
        })
    },
    handleCancel(row) {
      this.$confirm(`确认取消「${row.activityTitle}」的报名吗？`, '取消报名', {
        type: 'warning',
        confirmButtonText: '确认取消',
        cancelButtonText: '再想想'
      })
        .then(() => {
          this.actingId = row.id
          return cancelSignup(row.id)
        })
        .then(() => {
          this.$message.success('已取消报名')
          this.loadList()
        })
        .catch(() => {})
        .finally(() => {
          this.actingId = null
        })
    },
    statusType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'success', 4: 'danger' }
      return map[status] || 'info'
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

.filter__input {
  width: 240px;
}

.filter__select {
  width: 160px;
}

.table-card {
  padding: 6px 18px 12px;
}

.cell-title {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 14px;
  font-weight: 500;
  color: $text-main;
}

.cell-text {
  font-size: 13px;
  color: $text-regular;
}

.cell-sub {
  margin-top: 4px;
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

<template>
  <div class="admin-signups">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">报名记录</h1>
        <p class="page-header__desc">全校社团活动的报名与签到记录，可按社团、状态与关键字筛选</p>
      </div>
      <el-button size="small" :loading="loading" @click="loadList">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-select
          v-model="query.clubId"
          class="filter__select filter__select--wide"
          clearable
          filterable
          placeholder="全部社团"
        >
          <el-option v-for="club in clubs" :key="club.id" :label="club.name" :value="club.id" />
        </el-select>

        <el-select v-model="query.status" class="filter__select" clearable placeholder="全部状态">
          <el-option
            v-for="opt in statusOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>

        <el-input
          v-model="query.keyword"
          class="filter__input"
          placeholder="活动标题 / 姓名 / 学号"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </section>

    <section class="app-card table-card fade-up">
      <el-table v-loading="loading" :data="rows" row-key="id" empty-text="暂无报名记录">
        <el-table-column label="报名人" min-width="170">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.realName }}</p>
            <p class="cell-sub">{{ row.studentNo || row.username }}</p>
          </template>
        </el-table-column>

        <el-table-column label="活动" min-width="220">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.activityTitle }}</p>
            <p class="cell-sub">{{ row.clubName || '未知社团' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="学院" min-width="140">
          <template slot-scope="{ row }">{{ row.college || '—' }}</template>
        </el-table-column>

        <el-table-column label="状态" width="110">
          <template slot-scope="{ row }">
            <el-tag size="small" :type="statusType(row.status)" effect="light">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="报名时间" width="170">
          <template slot-scope="{ row }">{{ row.createTime || '—' }}</template>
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
  </div>
</template>

<script>
import { pageClubs } from '@/api/club'
import { pageAllSignups } from '@/api/signup'

export default {
  name: 'AdminSignupsPage',
  data() {
    return {
      loading: false,
      rows: [],
      clubs: [],
      statusOptions: [
        { label: '待审核', value: 0 },
        { label: '已通过', value: 1 },
        { label: '已签到', value: 3 },
        { label: '已取消', value: 2 },
        { label: '已驳回', value: 4 }
      ],
      query: { clubId: null, status: null, keyword: '' },
      page: { total: 0, current: 1, size: 10 }
    }
  },
  mounted() {
    this.loadClubs()
    this.loadList()
  },
  methods: {
    loadClubs() {
      pageClubs({ pageNum: 1, pageSize: 100 })
        .then((data) => {
          this.clubs = data.records || []
        })
        .catch(() => {})
    },
    loadList() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        clubId: this.query.clubId || undefined,
        keyword: this.query.keyword.trim() || undefined,
        status: this.query.status === null ? undefined : this.query.status
      }
      this.loading = true
      pageAllSignups(params)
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
      this.query = { clubId: null, status: null, keyword: '' }
      this.page.current = 1
      this.loadList()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadList()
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

.filter__select {
  width: 150px;
}

.filter__select--wide {
  width: 200px;
}

.filter__input {
  width: 240px;
}

.table-card {
  padding: 6px 18px 12px;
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

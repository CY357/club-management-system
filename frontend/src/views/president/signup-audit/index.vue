<template>
  <div class="signup-audit">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">报名审核</h1>
        <p class="page-header__desc">
          选择活动后查看本社团报名名单，支持批量通过 / 拒绝，并可导出 Excel
        </p>
      </div>
      <el-button size="small" :loading="loading" @click="loadList">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <!-- 筛选 -->
    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-select
          v-model="query.activityId"
          class="filter__select filter__select--wide"
          placeholder="请选择活动"
          filterable
          @change="handleActivityChange"
        >
          <el-option v-for="act in activities" :key="act.id" :label="act.title" :value="act.id" />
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
          placeholder="姓名 / 学号 / 账号"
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

    <!-- 列表 -->
    <section class="app-card table-card fade-up">
      <div class="toolbar">
        <span class="toolbar__tip">
          已选 <b>{{ selectedIds.length }}</b> 条待审核报名
        </span>
        <div class="toolbar__actions">
          <el-button
            size="small"
            type="success"
            :disabled="!selectedIds.length"
            :loading="auditing"
            @click="handleAudit(true)"
          >
            批量通过
          </el-button>
          <el-button
            size="small"
            type="danger"
            plain
            :disabled="!selectedIds.length"
            :loading="auditing"
            @click="handleAudit(false)"
          >
            批量拒绝
          </el-button>
          <el-button size="small" :disabled="!query.activityId" @click="handleExport">
            <i class="el-icon-download"></i> 导出名单
          </el-button>
        </div>
      </div>

      <el-table
        ref="table"
        v-loading="loading"
        :data="rows"
        row-key="id"
        empty-text="该活动暂无报名记录"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="46" :selectable="canSelect" />

        <el-table-column label="报名人" min-width="180">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.realName }}</p>
            <p class="cell-sub">{{ row.studentNo || row.username }}</p>
          </template>
        </el-table-column>

        <el-table-column label="学院 / 班级" min-width="160">
          <template slot-scope="{ row }">{{ row.college || '—' }}</template>
        </el-table-column>

        <el-table-column label="联系方式" width="140">
          <template slot-scope="{ row }">{{ row.phone || '—' }}</template>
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

        <el-table-column label="审核意见" min-width="150">
          <template slot-scope="{ row }">
            <span class="cell-sub">{{ row.auditRemark || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="{ row }">
            <template v-if="row.status === 0">
              <el-button type="text" size="mini" @click="handleSingle(row, true)">通过</el-button>
              <el-button type="text" size="mini" class="danger-text" @click="handleSingle(row, false)">
                拒绝
              </el-button>
            </template>
            <span v-else class="cell-sub">已处理</span>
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
import { pageMyActivities } from '@/api/activity'
import { pagePresidentSignups, auditSignups, exportSignups } from '@/api/signup'

export default {
  name: 'PresidentSignupAuditPage',
  data() {
    return {
      loading: false,
      auditing: false,
      activities: [],
      rows: [],
      selectedIds: [],
      statusOptions: [
        { label: '待审核', value: 0 },
        { label: '已通过', value: 1 },
        { label: '已签到', value: 3 },
        { label: '已取消', value: 2 },
        { label: '已驳回', value: 4 }
      ],
      query: {
        activityId: null,
        status: null,
        keyword: ''
      },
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
            this.query.activityId = this.activities[0].id
            this.loadList()
          }
        })
        .catch(() => {})
    },
    loadList() {
      if (!this.query.activityId) {
        return
      }
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        activityId: this.query.activityId,
        keyword: this.query.keyword.trim() || undefined,
        status: this.query.status === null ? undefined : this.query.status
      }
      this.loading = true
      pagePresidentSignups(params)
        .then((data) => {
          this.rows = data.records || []
          this.page.total = data.total || 0
          this.selectedIds = []
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    handleActivityChange() {
      this.page.current = 1
      this.loadList()
    },
    handleSearch() {
      this.page.current = 1
      this.loadList()
    },
    handleReset() {
      this.query = { activityId: this.query.activityId, status: null, keyword: '' }
      this.page.current = 1
      this.loadList()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadList()
    },
    canSelect(row) {
      return row.status === 0
    },
    handleSelectionChange(rows) {
      this.selectedIds = rows.map((row) => row.id)
    },
    handleSingle(row, approved) {
      this.doAudit([row.id], approved)
    },
    handleAudit(approved) {
      if (!this.selectedIds.length) {
        return
      }
      this.doAudit(this.selectedIds.slice(), approved)
    },
    doAudit(signupIds, approved) {
      let remark = ''
      const run = () => {
        this.auditing = true
        auditSignups({ signupIds, approved, auditRemark: remark })
          .then((count) => {
            this.$message.success(
              approved ? `已通过 ${count} 条报名` : `已拒绝 ${count} 条报名，名额已归还`
            )
            this.loadList()
            this.refreshActivities()
          })
          .catch(() => {})
          .finally(() => {
            this.auditing = false
          })
      }

      if (approved) {
        this.$confirm(`确认通过选中的 ${signupIds.length} 条报名吗？`, '批量通过', {
          type: 'success',
          confirmButtonText: '确认通过',
          cancelButtonText: '取消'
        })
          .then(run)
          .catch(() => {})
        return
      }

      this.$prompt('请填写拒绝原因（学生可在我的报名中看到）', '批量拒绝', {
        confirmButtonText: '确认拒绝',
        cancelButtonText: '取消',
        inputPlaceholder: '例如：名额已满 / 不符合活动要求',
        inputValidator: (value) => (value && value.trim() ? true : '请填写拒绝原因')
      })
        .then(({ value }) => {
          remark = value.trim()
          run()
        })
        .catch(() => {})
    },
    refreshActivities() {
      pageMyActivities({ pageNum: 1, pageSize: 100 })
        .then((data) => {
          this.activities = data.records || []
        })
        .catch(() => {})
    },
    handleExport() {
      if (!this.query.activityId) {
        return
      }
      const params = {
        activityId: this.query.activityId,
        status: this.query.status === null ? undefined : this.query.status
      }
      exportSignups(params)
        .then((blob) => {
          const url = window.URL.createObjectURL(new Blob([blob]))
          const link = document.createElement('a')
          link.href = url
          link.download = `报名名单_${this.timestamp()}.xlsx`
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          window.URL.revokeObjectURL(url)
          this.$message.success('导出成功')
        })
        .catch(() => {})
    },
    timestamp() {
      const d = new Date()
      const pad = (n) => (n < 10 ? `0${n}` : `${n}`)
      return `${d.getFullYear()}${pad(d.getMonth() + 1)}${pad(d.getDate())}${pad(d.getHours())}${pad(d.getMinutes())}`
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
  width: 160px;
}

.filter__select--wide {
  width: 260px;
}

.filter__input {
  width: 220px;
}

.table-card {
  padding: 6px 18px 12px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 4px 10px;
}

.toolbar__tip {
  font-size: 13px;
  color: $text-regular;

  b {
    color: $primary;
  }
}

.toolbar__actions {
  display: flex;
  gap: 10px;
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

.danger-text {
  color: $danger !important;
}

.pager {
  display: flex;
  justify-content: center;
  padding: 18px 0 6px;
}
</style>

<template>
  <div class="act-audit">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">活动审核</h1>
        <p class="page-header__desc">审核社团提交的活动，通过后学生端即可看到并报名</p>
      </div>
      <el-button size="small" :loading="loading" @click="loadActivities">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-radio-group v-model="query.status" size="small" @change="handleSearch">
          <el-radio-button :label="1">待审核</el-radio-button>
          <el-radio-button :label="2">报名中</el-radio-button>
          <el-radio-button :label="6">已驳回</el-radio-button>
          <el-radio-button :label="''">全部</el-radio-button>
        </el-radio-group>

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

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <span class="filter__count">共 {{ page.total }} 条</span>
      </div>
    </section>

    <section class="app-card table-card fade-up">
      <el-table v-loading="loading" :data="rows" row-key="id" empty-text="暂无待处理的活动">
        <el-table-column label="活动" min-width="220">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.title }}</p>
            <p class="cell-sub"><i class="el-icon-office-building"></i>{{ row.clubName || '—' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="报名时间" min-width="170">
          <template slot-scope="{ row }">
            <p class="cell-sub">{{ short(row.signupStartTime) }}</p>
            <p class="cell-sub">至 {{ short(row.signupEndTime) }}</p>
          </template>
        </el-table-column>

        <el-table-column label="活动时间" min-width="170">
          <template slot-scope="{ row }">
            <p class="cell-sub">{{ short(row.startTime) }}</p>
            <p class="cell-sub">至 {{ short(row.endTime) }}</p>
          </template>
        </el-table-column>

        <el-table-column label="名额" width="100">
          <template slot-scope="{ row }">
            <span>{{ row.maxParticipants > 0 ? row.maxParticipants + ' 人' : '不限' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template slot-scope="{ row }">
            <span class="status-tag" :class="'st-' + row.status">{{ row.statusText }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="190" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="mini" @click="openDetail(row)">详情</el-button>
            <template v-if="row.status === 1">
              <el-button type="text" size="mini" class="btn-success" @click="handleApprove(row)">通过</el-button>
              <el-button type="text" size="mini" class="btn-danger" @click="handleReject(row)">驳回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-card__footer">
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

    <!-- 详情 -->
    <el-dialog title="活动审核详情" :visible.sync="detailVisible" width="640px">
      <template v-if="detail">
        <div class="detail-head">
          <div>
            <p class="detail-head__title">{{ detail.title }}</p>
            <p class="detail-head__sub">{{ detail.clubName }} · {{ detail.location }}</p>
          </div>
          <span class="status-tag" :class="'st-' + detail.status">{{ detail.statusText }}</span>
        </div>

        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="报名时间" :span="2">
            {{ detail.signupStartTime }} ~ {{ detail.signupEndTime }}
          </el-descriptions-item>
          <el-descriptions-item label="活动时间" :span="2">
            {{ detail.startTime }} ~ {{ detail.endTime }}
          </el-descriptions-item>
          <el-descriptions-item label="报名名额">
            {{ detail.maxParticipants > 0 ? '限 ' + detail.maxParticipants + ' 人' : '不限' }}
          </el-descriptions-item>
          <el-descriptions-item label="报名审核">
            {{ detail.needAudit === 1 ? '需社长审核' : '报名即通过' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-content">
          <p class="detail-content__label">活动详情</p>
          <p class="detail-content__text">{{ detail.content }}</p>
        </div>

        <div v-if="detail.rejectReason" class="detail-warn">
          <i class="el-icon-warning-outline"></i>上次驳回原因：{{ detail.rejectReason }}
        </div>
      </template>

      <div slot="footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
        <template v-if="detail && detail.status === 1">
          <el-button class="btn-danger-plain" @click="handleReject(detail)">驳 回</el-button>
          <el-button type="primary" @click="handleApprove(detail)">通过并发布</el-button>
        </template>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { pageAdminActivities, auditActivity } from '@/api/activity'
import { pageAdminClubs } from '@/api/club'

export default {
  name: 'ActivityAuditPage',
  data() {
    return {
      loading: false,
      rows: [],
      clubs: [],
      query: { keyword: '', clubId: null, status: 1 },
      page: { total: 0, current: 1, size: 10 },
      detailVisible: false,
      detail: null
    }
  },
  mounted() {
    this.loadClubs()
    this.loadActivities()
  },
  methods: {
    loadClubs() {
      pageAdminClubs({ pageNum: 1, pageSize: 100, status: 1 })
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
        status: this.query.status === '' ? undefined : this.query.status
      }
      this.loading = true
      pageAdminActivities(params)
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
    handlePageChange(current) {
      this.page.current = current
      this.loadActivities()
    },
    openDetail(row) {
      this.detail = row
      this.detailVisible = true
    },
    handleApprove(row) {
      this.$confirm(
        `通过后「${row.title}」将立即在学生端展示并开放报名，确定通过吗？`,
        '通过活动审核',
        { type: 'warning', confirmButtonText: '确定通过', cancelButtonText: '取消' }
      )
        .then(() => auditActivity(row.id, { approved: true }))
        .then(() => {
          this.$message.success('活动已通过审核并发布')
          this.detailVisible = false
          this.loadActivities()
        })
        .catch(() => {})
    },
    handleReject(row) {
      this.$prompt('请输入驳回原因，社团负责人可看到该说明并修改后重新提交', '驳回活动', {
        confirmButtonText: '确定驳回',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '例如：活动详情过于简单，请补充评奖与版权说明',
        inputValidator: (value) => (value && value.trim() ? true : '请填写驳回原因')
      })
        .then(({ value }) => auditActivity(row.id, { approved: false, reason: value.trim() }))
        .then(() => {
          this.$message.success('已驳回该活动')
          this.detailVisible = false
          this.loadActivities()
        })
        .catch(() => {})
    },
    short(value) {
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
  margin-bottom: 16px;
  padding: 16px 22px;
}

.filter__row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.filter__input {
  width: 220px;
}

.filter__select {
  width: 170px;
}

.filter__count {
  margin-left: auto;
  font-size: 12.5px;
  color: $text-secondary;
}

.table-card {
  padding: 6px 0 16px;

  ::v-deep th {
    background: #f7f8fc;
    color: $text-regular;
    font-weight: 500;
  }
}

.cell-title {
  font-size: 13.5px;
  font-weight: 500;
  color: $text-main;
}

.cell-sub {
  margin-top: 3px;
  font-size: 12px;
  color: $text-secondary;

  i {
    margin-right: 3px;
  }
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 500;
}

.status-tag.st-1 {
  color: #b25c00;
  background: rgba(255, 125, 0, 0.14);
}

.status-tag.st-2 {
  color: #00806f;
  background: rgba(0, 194, 168, 0.14);
}

.status-tag.st-3 {
  color: #1f5fd6;
  background: rgba(61, 90, 254, 0.12);
}

.status-tag.st-4 {
  color: $text-secondary;
  background: #f0f2f7;
}

.status-tag.st-6 {
  color: $danger;
  background: rgba(245, 63, 63, 0.1);
}

.btn-success {
  color: $success;
}

.btn-danger {
  color: $danger;
}

.btn-danger-plain {
  color: $danger;
  border-color: rgba(245, 63, 63, 0.4);
}

.table-card__footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 22px 0;
}

.detail-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 14px;
}

.detail-head__title {
  font-size: 16px;
  font-weight: 600;
  color: $text-main;
}

.detail-head__sub {
  margin-top: 4px;
  font-size: 12.5px;
  color: $text-secondary;
}

.detail-content {
  margin-top: 14px;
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

.detail-warn {
  margin-top: 12px;
  padding: 10px 14px;
  border-radius: 10px;
  background: rgba(245, 63, 63, 0.08);
  color: $danger;
  font-size: 12.5px;
}
</style>

<template>
  <div class="club-audit">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">社团审核</h1>
        <p class="page-header__desc">审核学生提交的社团创建申请，通过后申请人自动升级为社团负责人</p>
      </div>
      <el-button size="small" :loading="loading" @click="loadClubs">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-radio-group v-model="query.status" size="small" @change="handleSearch">
          <el-radio-button :label="0">待审核</el-radio-button>
          <el-radio-button :label="1">已通过</el-radio-button>
          <el-radio-button :label="2">已驳回</el-radio-button>
          <el-radio-button :label="''">全部</el-radio-button>
        </el-radio-group>

        <el-input
          v-model="query.keyword"
          class="filter__input"
          placeholder="搜索社团名称 / 负责人"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <span class="filter__count">共 {{ page.total }} 条</span>
      </div>
    </section>

    <section class="app-card table-card fade-up">
      <el-table v-loading="loading" :data="rows" row-key="id" empty-text="暂无社团申请">
        <el-table-column label="社团" min-width="200">
          <template slot-scope="{ row }">
            <div class="cell-club">
              <span class="cell-club__logo">{{ (row.name || '社').charAt(0) }}</span>
              <div>
                <p class="cell-title">{{ row.name }}</p>
                <p class="cell-sub">{{ row.category || '综合' }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="申请人" min-width="150">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.presidentName || '—' }}</p>
            <p class="cell-sub">{{ row.presidentUsername || '—' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="简介" min-width="240">
          <template slot-scope="{ row }">
            <p class="cell-intro">{{ row.intro || '—' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template slot-scope="{ row }">
            <span class="status-tag" :class="'st-' + row.status">{{ row.statusText }}</span>
          </template>
        </el-table-column>

        <el-table-column label="提交时间" width="170">
          <template slot-scope="{ row }">
            <span class="cell-sub">{{ row.createTime || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="190" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="mini" @click="openDetail(row)">详情</el-button>
            <template v-if="row.status === 0">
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
    <el-dialog title="社团申请详情" :visible.sync="detailVisible" width="560px">
      <template v-if="detail">
        <div class="detail-head">
          <span class="cell-club__logo cell-club__logo--lg">{{ (detail.name || '社').charAt(0) }}</span>
          <div>
            <p class="detail-head__name">{{ detail.name }}</p>
            <p class="detail-head__meta">
              {{ detail.category || '综合' }} · 申请人 {{ detail.presidentName }}
              <template v-if="detail.presidentUsername">（{{ detail.presidentUsername }}）</template>
            </p>
          </div>
          <span class="status-tag" :class="'st-' + detail.status">{{ detail.statusText }}</span>
        </div>

        <p class="detail-intro">{{ detail.intro || '暂无简介' }}</p>

        <div v-if="detail.rejectReason" class="detail-warn">
          <i class="el-icon-warning-outline"></i>驳回原因：{{ detail.rejectReason }}
        </div>

        <p class="detail-time">提交时间：{{ detail.createTime }}</p>
      </template>

      <div slot="footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
        <template v-if="detail && detail.status === 0">
          <el-button class="btn-danger-plain" @click="handleReject(detail)">驳 回</el-button>
          <el-button type="primary" @click="handleApprove(detail)">通过审核</el-button>
        </template>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { pageAdminClubs, auditClub } from '@/api/club'

export default {
  name: 'ClubAuditPage',
  data() {
    return {
      loading: false,
      rows: [],
      query: { keyword: '', status: 0 },
      page: { total: 0, current: 1, size: 10 },
      detailVisible: false,
      detail: null
    }
  },
  mounted() {
    this.loadClubs()
  },
  methods: {
    loadClubs() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        keyword: this.query.keyword.trim() || undefined,
        status: this.query.status === '' ? undefined : this.query.status
      }
      this.loading = true
      pageAdminClubs(params)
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
      this.loadClubs()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadClubs()
    },
    openDetail(row) {
      this.detail = row
      this.detailVisible = true
    },
    handleApprove(row) {
      this.$confirm(
        `通过后「${row.presidentName}」将自动成为「${row.name}」的社团负责人，确定通过吗？`,
        '通过审核',
        { type: 'warning', confirmButtonText: '确定通过', cancelButtonText: '取消' }
      )
        .then(() => auditClub(row.id, { approved: true }))
        .then(() => {
          this.$message.success('社团已通过审核')
          this.detailVisible = false
          this.loadClubs()
        })
        .catch(() => {})
    },
    handleReject(row) {
      this.$prompt('请输入驳回原因，申请人可看到该说明', '驳回社团申请', {
        confirmButtonText: '确定驳回',
        cancelButtonText: '取消',
        inputType: 'textarea',
        inputPlaceholder: '例如：社团名称与已有组织重复，请调整后重新申请',
        inputValidator: (value) => (value && value.trim() ? true : '请填写驳回原因')
      })
        .then(({ value }) => auditClub(row.id, { approved: false, reason: value.trim() }))
        .then(() => {
          this.$message.success('已驳回该社团申请')
          this.detailVisible = false
          this.loadClubs()
        })
        .catch(() => {})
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
  width: 230px;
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

.cell-club {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cell-club__logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 10px;
  background: linear-gradient(135deg, $primary, $accent);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
}

.cell-club__logo--lg {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  font-size: 20px;
}

.cell-title {
  font-size: 13px;
  font-weight: 500;
  color: $text-main;
}

.cell-sub {
  margin-top: 3px;
  font-size: 11.5px;
  color: $text-secondary;
}

.cell-intro {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  font-size: 12px;
  line-height: 1.6;
  color: $text-regular;
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 500;
}

.status-tag.st-0 {
  color: #b25c00;
  background: rgba(255, 125, 0, 0.14);
}

.status-tag.st-1 {
  color: #00806f;
  background: rgba(0, 194, 168, 0.14);
}

.status-tag.st-2 {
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

/* ---------- 详情 ---------- */
.detail-head {
  display: flex;
  align-items: center;
  gap: 14px;
}

.detail-head__name {
  font-size: 16px;
  font-weight: 600;
  color: $text-main;
}

.detail-head__meta {
  margin-top: 4px;
  font-size: 12.5px;
  color: $text-secondary;
}

.detail-head .status-tag {
  margin-left: auto;
}

.detail-intro {
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 10px;
  background: #f7f8fc;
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

.detail-time {
  margin-top: 12px;
  font-size: 12px;
  color: $text-secondary;
}
</style>

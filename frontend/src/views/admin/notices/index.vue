<template>
  <div class="admin-notices">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">公告管理</h1>
        <p class="page-header__desc">发布系统公告，可按角色可见范围推送，支持编辑与上下线</p>
      </div>
      <div class="header-actions">
        <el-button size="small" :loading="loading" @click="loadList">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
        <el-button type="primary" size="small" @click="openCreate">
          <i class="el-icon-plus"></i> 发布公告
        </el-button>
      </div>
    </div>

    <section class="app-card filter fade-up">
      <div class="filter__row">
        <el-input
          v-model="query.keyword"
          class="filter__input"
          placeholder="搜索标题 / 内容"
          clearable
          @keyup.enter.native="handleSearch"
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>

        <el-select v-model="query.targetRole" class="filter__select" clearable placeholder="全部范围">
          <el-option
            v-for="opt in targetOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>

        <el-select v-model="query.status" class="filter__select" clearable placeholder="全部状态">
          <el-option label="已发布" :value="1" />
          <el-option label="已下线" :value="0" />
        </el-select>

        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </section>

    <section class="app-card table-card fade-up">
      <el-table v-loading="loading" :data="rows" row-key="id" empty-text="暂无公告，点击右上角发布">
        <el-table-column label="标题" min-width="220">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.title }}</p>
            <p class="cell-sub">{{ row.content }}</p>
          </template>
        </el-table-column>

        <el-table-column label="可见范围" width="130">
          <template slot-scope="{ row }">
            <el-tag size="small" effect="plain">{{ row.targetRoleText }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="110">
          <template slot-scope="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'" effect="light">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="发布人" width="120">
          <template slot-scope="{ row }">{{ row.publisherName || '—' }}</template>
        </el-table-column>

        <el-table-column label="发布时间" width="170">
          <template slot-scope="{ row }">{{ row.createTime || '—' }}</template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="mini" @click="openEdit(row)">编辑</el-button>
            <el-button type="text" size="mini" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '下线' : '上线' }}
            </el-button>
            <el-button type="text" size="mini" class="danger-text" @click="handleDelete(row)">
              删除
            </el-button>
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

    <!-- 新增 / 编辑 -->
    <el-dialog
      :title="form.id ? '编辑公告' : '发布公告'"
      :visible.sync="dialogVisible"
      width="620px"
      @closed="resetForm"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="请输入公告标题" />
        </el-form-item>

        <el-form-item label="可见范围" prop="targetRole">
          <el-radio-group v-model="form.targetRole">
            <el-radio-button v-for="opt in targetOptions" :key="opt.value" :label="opt.value">
              {{ opt.label }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="7"
            maxlength="2000"
            show-word-limit
            placeholder="请输入公告正文，支持换行"
          />
        </el-form-item>

        <el-form-item label="立即发布">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
          <span class="form-tip">关闭后公告保存为已下线，可在列表中随时上线</span>
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保 存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  pageAdminNotices,
  createNotice,
  updateNotice,
  updateNoticeStatus,
  deleteNotice
} from '@/api/notice'

export default {
  name: 'AdminNoticesPage',
  data() {
    return {
      loading: false,
      submitting: false,
      rows: [],
      dialogVisible: false,
      targetOptions: [
        { label: '全体成员', value: 'ALL' },
        { label: '仅学生', value: 'STUDENT' },
        { label: '仅社长', value: 'PRESIDENT' }
      ],
      query: { keyword: '', targetRole: '', status: null },
      page: { total: 0, current: 1, size: 10 },
      form: { id: null, title: '', content: '', targetRole: 'ALL', status: 1 },
      rules: {
        title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
        content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
        targetRole: [{ required: true, message: '请选择可见范围', trigger: 'change' }]
      }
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
        targetRole: this.query.targetRole || undefined,
        status: this.query.status === null ? undefined : this.query.status
      }
      this.loading = true
      pageAdminNotices(params)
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
      this.query = { keyword: '', targetRole: '', status: null }
      this.page.current = 1
      this.loadList()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadList()
    },
    openCreate() {
      this.form = { id: null, title: '', content: '', targetRole: 'ALL', status: 1 }
      this.dialogVisible = true
    },
    openEdit(row) {
      this.form = {
        id: row.id,
        title: row.title,
        content: row.content,
        targetRole: row.targetRole || 'ALL',
        status: row.status === 1 ? 1 : 0
      }
      this.dialogVisible = true
    },
    resetForm() {
      if (this.$refs.form) {
        this.$refs.form.clearValidate()
      }
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) {
          return
        }
        const payload = {
          title: this.form.title.trim(),
          content: this.form.content.trim(),
          targetRole: this.form.targetRole,
          status: this.form.status
        }
        this.submitting = true
        const action = this.form.id
          ? updateNotice(this.form.id, payload)
          : createNotice(payload)
        action
          .then(() => {
            this.$message.success(this.form.id ? '公告已更新' : '公告已发布')
            this.dialogVisible = false
            this.loadList()
          })
          .catch(() => {})
          .finally(() => {
            this.submitting = false
          })
      })
    },
    handleToggleStatus(row) {
      const next = row.status === 1 ? 0 : 1
      const action = next === 1 ? '上线' : '下线'
      this.$confirm(`确认${action}公告「${row.title}」吗？`, `${action}公告`, {
        type: 'warning',
        confirmButtonText: `确认${action}`,
        cancelButtonText: '取消'
      })
        .then(() => updateNoticeStatus(row.id, next))
        .then(() => {
          this.$message.success(`公告已${action}`)
          this.loadList()
        })
        .catch(() => {})
    },
    handleDelete(row) {
      this.$confirm(`删除后不可恢复，确认删除公告「${row.title}」吗？`, '删除公告', {
        type: 'warning',
        confirmButtonText: '确认删除',
        cancelButtonText: '取消'
      })
        .then(() => deleteNotice(row.id))
        .then(() => {
          this.$message.success('公告已删除')
          this.loadList()
        })
        .catch(() => {})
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
  gap: 10px;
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
  width: 140px;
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
  display: -webkit-box;
  margin-top: 3px;
  overflow: hidden;
  font-size: 12px;
  color: $text-secondary;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.danger-text {
  color: $danger !important;
}

.form-tip {
  margin-left: 10px;
  font-size: 12px;
  color: $text-secondary;
}

.pager {
  display: flex;
  justify-content: center;
  padding: 18px 0 6px;
}
</style>

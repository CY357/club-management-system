<template>
  <div class="act-manage">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">活动管理</h1>
        <p class="page-header__desc">发布活动、设置报名时间与人数上限，提交管理员审核通过后学生即可报名</p>
      </div>
      <el-button type="primary" size="small" @click="openCreate">
        <i class="el-icon-plus"></i> 发布活动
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
        <el-select v-model="query.status" class="filter__select" clearable placeholder="全部状态">
          <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <span class="filter__count">共 {{ page.total }} 个活动</span>
      </div>
    </section>

    <!-- 列表 -->
    <section class="app-card table-card fade-up">
      <el-table v-loading="loading" :data="rows" row-key="id" empty-text="还没有活动，点击右上角发布活动">
        <el-table-column label="活动" min-width="220">
          <template slot-scope="{ row }">
            <p class="cell-title">{{ row.title }}</p>
            <p class="cell-sub"><i class="el-icon-location-outline"></i>{{ row.location }}</p>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template slot-scope="{ row }">
            <span class="status-tag" :class="'st-' + row.status">{{ row.statusText }}</span>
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

        <el-table-column label="名额" width="110">
          <template slot-scope="{ row }">
            <span class="cell-strong">{{ row.currentParticipants || 0 }}</span>
            <span class="cell-sub"> / {{ row.maxParticipants > 0 ? row.maxParticipants : '不限' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="240" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="mini" @click="openDetail(row)">详情</el-button>
            <el-button v-if="editable(row.status)" type="text" size="mini" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="submittable(row.status)" type="text" size="mini" @click="handleSubmit(row)">提交审核</el-button>
            <el-button v-if="offlineable(row.status)" type="text" size="mini" class="btn-danger" @click="handleOffline(row)">
              下架
            </el-button>
            <el-button v-if="deletable(row.status)" type="text" size="mini" class="btn-danger" @click="handleDelete(row)">
              删除
            </el-button>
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

    <!-- 发布 / 编辑 -->
    <el-dialog
      :title="editing ? '编辑活动' : '发布活动'"
      :visible.sync="formVisible"
      width="720px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" maxlength="120" placeholder="一句话说明活动主题" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="form.location" maxlength="150" placeholder="如：东区篮球场" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="封面地址">
              <el-input v-model="form.cover" maxlength="255" placeholder="选填，图片链接" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="报名开始" prop="signupStartTime">
              <el-date-picker
                v-model="form.signupStartTime"
                type="datetime"
                class="full"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择时间"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报名截止" prop="signupEndTime">
              <el-date-picker
                v-model="form.signupEndTime"
                type="datetime"
                class="full"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择时间"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动开始" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                class="full"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择时间"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动结束" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                class="full"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="选择时间"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="人数上限" prop="maxParticipants">
              <el-input-number v-model="form.maxParticipants" :min="0" :max="10000" :step="10" />
              <span class="form-hint">0 表示不限名额</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报名审核">
              <el-switch v-model="form.needAudit" :active-value="1" :inactive-value="0" active-text="需社长审核" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="活动详情" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="5"
            maxlength="5000"
            show-word-limit
            placeholder="活动流程、参与要求、奖品设置等"
          />
        </el-form-item>
      </el-form>

      <div class="dialog-tip">
        <i class="el-icon-info"></i>
        <span>报名截止时间不得晚于活动开始时间；提交审核后由管理员审核，通过后学生即可看到并报名。</span>
      </div>

      <div slot="footer">
        <el-button @click="formVisible = false">取 消</el-button>
        <el-button v-if="editing" type="primary" :loading="saving" @click="save(false)">保存修改</el-button>
        <template v-else>
          <el-button :loading="saving" @click="save(false)">保存草稿</el-button>
          <el-button type="primary" :loading="saving" @click="save(true)">提交审核</el-button>
        </template>
      </div>
    </el-dialog>

    <!-- 详情 -->
    <el-dialog title="活动详情" :visible.sync="detailVisible" width="620px">
      <template v-if="detail">
        <div class="detail-head">
          <div>
            <p class="detail-head__title">{{ detail.title }}</p>
            <p class="detail-head__sub">{{ detail.location }} · 名额 {{ detail.maxParticipants > 0 ? detail.maxParticipants + ' 人' : '不限' }}</p>
          </div>
          <span class="status-tag" :class="'st-' + detail.status">{{ detail.statusText }}</span>
        </div>

        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="报名时间">{{ detail.signupStartTime }} ~ {{ detail.signupEndTime }}</el-descriptions-item>
          <el-descriptions-item label="活动时间">{{ detail.startTime }} ~ {{ detail.endTime }}</el-descriptions-item>
          <el-descriptions-item label="已报名">{{ detail.currentParticipants || 0 }} 人</el-descriptions-item>
          <el-descriptions-item v-if="detail.rejectReason" label="驳回原因">
            <span class="text-danger">{{ detail.rejectReason }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-content">
          <p class="detail-content__label">活动详情</p>
          <p class="detail-content__text">{{ detail.content }}</p>
        </div>
      </template>
      <div slot="footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  pageMyActivities,
  getMyActivity,
  createActivity,
  updateActivity,
  submitActivity,
  offlineActivity,
  deleteActivity
} from '@/api/activity'

const pad = (n) => (n < 10 ? '0' + n : '' + n)

function formatDateTime(date) {
  return (
    date.getFullYear() +
    '-' + pad(date.getMonth() + 1) +
    '-' + pad(date.getDate()) +
    ' ' + pad(date.getHours()) +
    ':' + pad(date.getMinutes()) +
    ':' + pad(date.getSeconds())
  )
}

export default {
  name: 'PresidentActivityPage',
  data() {
    return {
      loading: false,
      saving: false,
      rows: [],
      statusOptions: [
        { label: '草稿', value: 0 },
        { label: '待审核', value: 1 },
        { label: '报名中', value: 2 },
        { label: '进行中', value: 3 },
        { label: '已结束', value: 4 },
        { label: '已下架', value: 5 },
        { label: '已驳回', value: 6 }
      ],
      query: { keyword: '', status: '' },
      page: { total: 0, current: 1, size: 10 },
      formVisible: false,
      editing: false,
      editingId: null,
      form: this.emptyForm(),
      rules: {
        title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
        location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
        content: [{ required: true, message: '请填写活动详情', trigger: 'blur' }],
        signupStartTime: [{ required: true, message: '请选择报名开始时间', trigger: 'change' }],
        signupEndTime: [{ required: true, message: '请选择报名截止时间', trigger: 'change' }],
        startTime: [{ required: true, message: '请选择活动开始时间', trigger: 'change' }],
        endTime: [{ required: true, message: '请选择活动结束时间', trigger: 'change' }],
        maxParticipants: [{ required: true, message: '请设置人数上限', trigger: 'blur' }]
      },
      detailVisible: false,
      detail: null
    }
  },
  mounted() {
    this.loadActivities()
  },
  methods: {
    emptyForm() {
      const now = new Date()
      const day = 24 * 3600 * 1000
      return {
        title: '',
        cover: '',
        content: '',
        location: '',
        signupStartTime: formatDateTime(now),
        signupEndTime: formatDateTime(new Date(now.getTime() + 3 * day)),
        startTime: formatDateTime(new Date(now.getTime() + 4 * day)),
        endTime: formatDateTime(new Date(now.getTime() + 4 * day + 2 * 3600 * 1000)),
        maxParticipants: 50,
        needAudit: 0
      }
    },
    loadActivities() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        keyword: this.query.keyword.trim() || undefined,
        status: this.query.status === '' ? undefined : this.query.status
      }
      this.loading = true
      pageMyActivities(params)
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
      this.query = { keyword: '', status: '' }
      this.page.current = 1
      this.loadActivities()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadActivities()
    },
    editable(status) {
      return [0, 5, 6].indexOf(status) > -1
    },
    submittable(status) {
      return [0, 5, 6].indexOf(status) > -1
    },
    offlineable(status) {
      return [2, 3].indexOf(status) > -1
    },
    deletable(status) {
      return [0, 6].indexOf(status) > -1
    },
    openCreate() {
      this.editing = false
      this.editingId = null
      this.form = this.emptyForm()
      this.formVisible = true
      this.$nextTick(() => {
        if (this.$refs.form) this.$refs.form.clearValidate()
      })
    },
    openEdit(row) {
      getMyActivity(row.id)
        .then((data) => {
          this.editing = true
          this.editingId = data.id
          this.form = {
            title: data.title,
            cover: data.cover || '',
            content: data.content,
            location: data.location,
            signupStartTime: data.signupStartTime,
            signupEndTime: data.signupEndTime,
            startTime: data.startTime,
            endTime: data.endTime,
            maxParticipants: data.maxParticipants,
            needAudit: data.needAudit || 0
          }
          this.formVisible = true
          this.$nextTick(() => {
            if (this.$refs.form) this.$refs.form.clearValidate()
          })
        })
        .catch(() => {})
    },
    resetForm() {
      this.form = this.emptyForm()
      if (this.$refs.form) this.$refs.form.clearValidate()
    },
    save(submit) {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        if (!this.checkTime()) return

        const payload = { ...this.form, submit }
        this.saving = true
        const request = this.editing ? updateActivity(this.editingId, payload) : createActivity(payload)
        request
          .then(() => {
            this.$message.success(this.editing ? '活动已更新' : submit ? '活动已提交审核' : '草稿已保存')
            this.formVisible = false
            this.loadActivities()
          })
          .catch(() => {})
          .finally(() => {
            this.saving = false
          })
      })
    },
    checkTime() {
      const { signupStartTime, signupEndTime, startTime, endTime } = this.form
      if (signupStartTime >= signupEndTime) {
        this.$message.warning('报名开始时间必须早于报名截止时间')
        return false
      }
      if (signupEndTime > startTime) {
        this.$message.warning('报名截止时间不能晚于活动开始时间')
        return false
      }
      if (startTime >= endTime) {
        this.$message.warning('活动开始时间必须早于活动结束时间')
        return false
      }
      return true
    },
    openDetail(row) {
      getMyActivity(row.id)
        .then((data) => {
          this.detail = data
          this.detailVisible = true
        })
        .catch(() => {})
    },
    handleSubmit(row) {
      this.$confirm(`确定将「${row.title}」提交管理员审核吗？`, '提交审核', {
        type: 'info',
        confirmButtonText: '确定提交',
        cancelButtonText: '取消'
      })
        .then(() => submitActivity(row.id))
        .then(() => {
          this.$message.success('已提交审核，请等待管理员处理')
          this.loadActivities()
        })
        .catch(() => {})
    },
    handleOffline(row) {
      this.$confirm(`下架后学生将无法看到「${row.title}」，确定继续吗？`, '下架活动', {
        type: 'warning',
        confirmButtonText: '确定下架',
        cancelButtonText: '取消'
      })
        .then(() => offlineActivity(row.id))
        .then(() => {
          this.$message.success('活动已下架')
          this.loadActivities()
        })
        .catch(() => {})
    },
    handleDelete(row) {
      this.$confirm(`删除后不可恢复，确定删除「${row.title}」吗？`, '删除活动', {
        type: 'error',
        confirmButtonText: '确定删除',
        cancelButtonText: '取消'
      })
        .then(() => deleteActivity(row.id))
        .then(() => {
          this.$message.success('活动已删除')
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
  width: 240px;
}

.filter__select {
  width: 150px;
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

.cell-strong {
  font-size: 13.5px;
  font-weight: 600;
  color: $primary;
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 500;
}

.status-tag.st-0 {
  color: $text-regular;
  background: #eef1f7;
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

.status-tag.st-5 {
  color: $danger;
  background: rgba(245, 63, 63, 0.1);
}

.status-tag.st-6 {
  color: $danger;
  background: rgba(245, 63, 63, 0.1);
}

.btn-danger {
  color: $danger;
}

.table-card__footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 22px 0;
}

.full {
  width: 100%;
}

.form-hint {
  margin-left: 10px;
  font-size: 12px;
  color: $text-secondary;
}

.dialog-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 8px;
  background: rgba(61, 90, 254, 0.07);
  color: $primary-dark;
  font-size: 12px;
  line-height: 1.6;
}

/* ---------- 详情 ---------- */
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

.text-danger {
  color: $danger;
}
</style>

<template>
  <div class="user-admin">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">用户管理</h1>
        <p class="page-header__desc">
          维护全校账号信息，为社团开通负责人身份并绑定对应社团；账号状态变更后立即生效
        </p>
      </div>
      <el-button size="small" :loading="loading" @click="loadUsers">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <!-- 筛选 -->
    <section class="app-card filter fade-up">
      <el-form :inline="true" class="filter__form" @submit.native.prevent>
        <el-form-item label="关键字">
          <el-input
            v-model="query.keyword"
            class="filter__input"
            placeholder="账号 / 姓名 / 学号"
            clearable
            @keyup.enter.native="handleSearch"
            @clear="handleSearch"
          >
            <i slot="prefix" class="el-icon-search"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" class="filter__select" clearable placeholder="全部角色">
            <el-option label="学生" value="STUDENT" />
            <el-option label="社团负责人" value="PRESIDENT" />
            <el-option label="系统管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" class="filter__select" clearable placeholder="全部状态">
            <el-option label="正常" :value="1" />
            <el-option label="已禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <!-- 列表 -->
    <section class="app-card table-card fade-up">
      <div class="app-card__header">
        <div>
          <p class="app-card__title">账号列表</p>
          <p class="app-card__sub">共 {{ page.total }} 个账号，当前第 {{ page.current }} 页</p>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="rows"
        class="table"
        row-key="id"
        empty-text="暂无符合条件的账号"
      >
        <el-table-column label="账号 / 姓名" min-width="140">
          <template slot-scope="{ row }">
            <div class="cell-user">
              <span class="cell-user__avatar">{{ (row.realName || row.username || '?').charAt(0) }}</span>
              <div class="cell-user__text">
                <p class="cell-user__name">{{ row.realName || '未填写' }}</p>
                <p class="cell-user__account">{{ row.username }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="角色" width="110">
          <template slot-scope="{ row }">
            <span class="role-tag" :class="'role-tag--' + row.role">{{ row.roleName }}</span>
          </template>
        </el-table-column>

        <el-table-column label="所属社团" min-width="110">
          <template slot-scope="{ row }">
            <span v-if="row.clubName">{{ row.clubName }}</span>
            <span v-else class="cell-muted">—</span>
          </template>
        </el-table-column>

        <el-table-column prop="studentNo" label="学号 / 工号" min-width="110">
          <template slot-scope="{ row }">
            <span v-if="row.studentNo">{{ row.studentNo }}</span>
            <span v-else class="cell-muted">—</span>
          </template>
        </el-table-column>

        <el-table-column label="学院 / 专业" min-width="170">
          <template slot-scope="{ row }">
            <p class="cell-text">{{ row.college || '未填写' }}</p>
            <p class="cell-text cell-muted">{{ row.major || '—' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="联系方式" min-width="150">
          <template slot-scope="{ row }">
            <p class="cell-text">{{ row.phone || '—' }}</p>
            <p class="cell-text cell-muted cell-ellipsis" :title="row.email">{{ row.email || '—' }}</p>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="90">
          <template slot-scope="{ row }">
            <span class="status-tag" :class="row.status === 1 ? 'is-normal' : 'is-disabled'">
              {{ row.statusText }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="215" fixed="right">
          <template slot-scope="{ row }">
            <template v-if="row.role === 'ADMIN'">
              <span class="cell-muted">系统账号</span>
            </template>
            <template v-else>
              <el-button type="text" size="mini" @click="openAssignDialog(row)">
                {{ row.role === 'PRESIDENT' ? '更换社团' : '分配社团' }}
              </el-button>
              <el-button
                v-if="row.role === 'PRESIDENT'"
                type="text"
                size="mini"
                class="btn-danger"
                @click="handleRevoke(row)"
              >
                撤销负责人
              </el-button>
              <el-button
                type="text"
                size="mini"
                :class="{ 'btn-danger': row.status === 1 }"
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-card__footer">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="page.total"
          :current-page="page.current"
          :page-size="page.size"
          :page-sizes="[10, 20, 50, 100]"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <!-- 分配负责人 -->
    <el-dialog
      title="分配社团负责人"
      :visible.sync="assignVisible"
      width="480px"
      :close-on-click-modal="false"
    >
      <div v-if="currentUser" class="assign-user">
        <span class="cell-user__avatar">{{ (currentUser.realName || currentUser.username).charAt(0) }}</span>
        <div>
          <p class="assign-user__name">{{ currentUser.realName }}</p>
          <p class="assign-user__meta">
            {{ currentUser.username }} · {{ currentUser.college || '未填写学院' }}
          </p>
        </div>
        <span v-if="currentUser.role === 'PRESIDENT'" class="role-tag role-tag--PRESIDENT">
          当前：{{ currentUser.clubName || '已绑定社团' }}
        </span>
      </div>

      <el-form label-width="90px" class="assign-form">
        <el-form-item label="选择社团" required>
          <el-select
            v-model="assignClubId"
            class="assign-form__select"
            placeholder="请选择要绑定的社团"
            filterable
            :loading="clubLoading"
          >
            <el-option
              v-for="club in clubs"
              :key="club.id"
              :label="club.name"
              :value="club.id"
              :disabled="isClubOccupied(club)"
            >
              <span>{{ club.name }}</span>
              <span class="option-extra">
                {{ club.presidentName ? '已绑定：' + club.presidentName : '未绑定' }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>

      <div class="dialog-tip">
        <i class="el-icon-info"></i>
        <span>仅显示已通过审核的社团；一个社团只能有一位负责人，绑定后该账号角色将变为「社团负责人」。</span>
      </div>

      <div slot="footer">
        <el-button @click="assignVisible = false">取 消</el-button>
        <el-button type="primary" :loading="assigning" @click="submitAssign">确认绑定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  pageUsers,
  assignPresident,
  revokePresident,
  updateUserStatus,
  getClubOptions
} from '@/api/admin'

export default {
  name: 'UserManagePage',
  data() {
    return {
      loading: false,
      rows: [],
      query: {
        keyword: '',
        role: '',
        status: ''
      },
      page: {
        total: 0,
        current: 1,
        size: 10
      },
      clubs: [],
      clubLoading: false,
      assignVisible: false,
      assigning: false,
      assignClubId: null,
      currentUser: null
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    loadUsers() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        keyword: this.query.keyword.trim(),
        role: this.query.role || undefined,
        status: this.query.status === '' || this.query.status === null ? undefined : this.query.status
      }
      this.loading = true
      pageUsers(params)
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
      this.loadUsers()
    },
    handleReset() {
      this.query = { keyword: '', role: '', status: '' }
      this.page.current = 1
      this.loadUsers()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadUsers()
    },
    handleSizeChange(size) {
      this.page.size = size
      this.page.current = 1
      this.loadUsers()
    },
    loadClubs() {
      if (this.clubs.length) {
        return
      }
      this.clubLoading = true
      getClubOptions()
        .then((data) => {
          this.clubs = data || []
        })
        .catch(() => {})
        .finally(() => {
          this.clubLoading = false
        })
    },
    openAssignDialog(row) {
      this.currentUser = row
      this.assignClubId = row.role === 'PRESIDENT' ? row.clubId : null
      this.assignVisible = true
      this.loadClubs()
    },
    isClubOccupied(club) {
      return !!club.presidentId && (!this.currentUser || club.presidentId !== this.currentUser.id)
    },
    submitAssign() {
      if (!this.assignClubId) {
        this.$message.warning('请选择要绑定的社团')
        return
      }
      this.assigning = true
      assignPresident(this.currentUser.id, this.assignClubId)
        .then(() => {
          this.$message.success('已为该账号分配社团负责人身份')
          this.assignVisible = false
          // 社团下拉中的负责人信息已变化，清空缓存重新拉取
          this.clubs = []
          this.loadUsers()
        })
        .catch(() => {})
        .finally(() => {
          this.assigning = false
        })
    },
    handleRevoke(row) {
      this.$confirm(
        `确定撤销「${row.realName}」在「${row.clubName || '当前社团'}」的负责人身份吗？撤销后该账号将降级为学生。`,
        '撤销负责人',
        { type: 'warning', confirmButtonText: '确定撤销', cancelButtonText: '取消' }
      )
        .then(() => revokePresident(row.id))
        .then(() => {
          this.$message.success('已撤销负责人身份')
          this.clubs = []
          this.loadUsers()
        })
        .catch(() => {})
    },
    handleToggleStatus(row) {
      const nextStatus = row.status === 1 ? 0 : 1
      const action = nextStatus === 1 ? '启用' : '禁用'
      this.$confirm(
        `确定${action}账号「${row.username}」吗？${nextStatus === 0 ? '禁用后该账号将无法登录，已登录的 Token 立即失效。' : ''}`,
        `${action}账号`,
        { type: 'warning', confirmButtonText: `确定${action}`, cancelButtonText: '取消' }
      )
        .then(() => updateUserStatus(row.id, nextStatus))
        .then(() => {
          this.$message.success(`账号已${action}`)
          this.loadUsers()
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

/* ---------- 筛选 ---------- */
.filter {
  margin-bottom: 16px;
  padding: 18px 24px 2px;
}

.filter__form ::v-deep .el-form-item {
  margin-bottom: 16px;
}

.filter__input {
  width: 220px;
}

.filter__select {
  width: 150px;
}

/* ---------- 表格 ---------- */
.table-card {
  padding-bottom: 18px;
}

.table {
  width: 100%;
  margin-top: 14px;

  &::before {
    display: none;
  }

  ::v-deep th {
    background: #f7f8fc;
    color: $text-regular;
    font-weight: 500;
  }

  ::v-deep td {
    border-bottom: 1px solid $border-light;
  }
}

.cell-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cell-user__avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, $primary, $accent);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}

.cell-user__name {
  font-size: 13px;
  font-weight: 500;
  color: $text-main;
}

.cell-user__account {
  margin-top: 2px;
  font-size: 11.5px;
  color: $text-secondary;
}

.cell-text {
  font-size: 12.5px;
  line-height: 1.6;
}

.cell-muted {
  color: $text-secondary;
  font-size: 12.5px;
}

.cell-ellipsis {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.role-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
}

.role-tag--STUDENT {
  color: $primary;
  background: rgba(61, 90, 254, 0.1);
}

.role-tag--PRESIDENT {
  color: #00806f;
  background: rgba(0, 194, 168, 0.14);
}

.role-tag--ADMIN {
  color: #b25c00;
  background: rgba(255, 125, 0, 0.14);
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;

  &::before {
    content: '';
    width: 6px;
    height: 6px;
    border-radius: 50%;
  }
}

.status-tag.is-normal {
  color: $success;

  &::before {
    background: $success;
  }
}

.status-tag.is-disabled {
  color: $text-secondary;

  &::before {
    background: #c9ced8;
  }
}

.btn-danger {
  color: $danger;
}

.table-card__footer {
  display: flex;
  justify-content: flex-end;
  padding: 16px 24px 0;
}

/* ---------- 分配对话框 ---------- */
.assign-user {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f7f8fc;
}

.assign-user__name {
  font-size: 14px;
  font-weight: 600;
  color: $text-main;
}

.assign-user__meta {
  margin-top: 3px;
  font-size: 12px;
  color: $text-secondary;
}

.assign-user .role-tag {
  margin-left: auto;
}

.assign-form__select {
  width: 100%;
}

.option-extra {
  float: right;
  margin-left: 16px;
  color: $text-secondary;
  font-size: 12px;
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
</style>

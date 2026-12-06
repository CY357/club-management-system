<template>
  <div class="club-list">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">社团一览</h1>
        <p class="page-header__desc">查看全校已通过审核的社团，也可以申请创建自己的社团</p>
      </div>
      <el-button v-if="isStudent" type="primary" size="small" @click="openApplyDialog">
        <i class="el-icon-plus"></i> 申请创建社团
      </el-button>
    </div>

    <!-- 我的申请进度 -->
    <section v-if="myClub" class="app-card my-club fade-up">
      <div class="my-club__main">
        <span class="my-club__badge"><i class="el-icon-office-building"></i></span>
        <div>
          <p class="my-club__title">
            {{ myClub.name }}
            <span class="status-tag" :class="statusClass(myClub.status)">{{ myClub.statusText }}</span>
          </p>
          <p class="my-club__sub">
            {{ myClub.category }} · 负责人 {{ myClub.presidentName || '—' }} ·
            提交于 {{ myClub.createTime }}
          </p>
          <p v-if="myClub.status === 2 && myClub.rejectReason" class="my-club__reason">
            <i class="el-icon-warning-outline"></i>驳回原因：{{ myClub.rejectReason }}
          </p>
          <p v-else-if="myClub.status === 0" class="my-club__reason">
            <i class="el-icon-time"></i>申请已提交，等待管理员审核
          </p>
        </div>
      </div>
      <el-button v-if="myClub.status === 2" size="small" @click="openApplyDialog">重新申请</el-button>
    </section>

    <!-- 筛选 -->
    <section class="app-card filter fade-up">
      <div class="filter__row">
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
        <el-select v-model="query.category" class="filter__select" clearable placeholder="全部类别">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <span class="filter__count">共 {{ page.total }} 个社团</span>
      </div>
    </section>

    <!-- 社团卡片 -->
    <div v-loading="loading" class="grid">
      <article v-for="club in rows" :key="club.id" class="app-card club-card fade-up" @click="openDetail(club)">
        <div class="club-card__head">
          <span class="club-card__logo">{{ (club.name || '社').charAt(0) }}</span>
          <div class="club-card__title-wrap">
            <p class="club-card__name">{{ club.name }}</p>
            <p class="club-card__category">{{ club.category || '综合' }}</p>
          </div>
        </div>
        <p class="club-card__intro">{{ club.intro || '暂无简介' }}</p>
        <div class="club-card__foot">
          <span><i class="el-icon-user"></i>{{ club.presidentName || '—' }}</span>
          <span><i class="el-icon-s-custom"></i>{{ club.memberCount || 0 }} 人</span>
        </div>
      </article>

      <el-empty v-if="!loading && !rows.length" class="grid__empty" description="暂无社团" />
    </div>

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

    <!-- 详情 -->
    <el-dialog title="社团详情" :visible.sync="detailVisible" width="560px">
      <template v-if="detail">
        <div class="detail-head">
          <span class="club-card__logo club-card__logo--lg">{{ (detail.name || '社').charAt(0) }}</span>
          <div>
            <p class="detail-head__name">{{ detail.name }}</p>
            <p class="detail-head__meta">{{ detail.category || '综合' }} · 负责人 {{ detail.presidentName || '—' }}</p>
          </div>
        </div>
        <p class="detail-intro">{{ detail.intro || '暂无简介' }}</p>
        <div class="detail-meta">
          <span><i class="el-icon-s-custom"></i>成员 {{ detail.memberCount || 0 }} 人</span>
          <span><i class="el-icon-time"></i>成立于 {{ detail.createTime }}</span>
        </div>
      </template>
      <div slot="footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 申请创建社团 -->
    <el-dialog
      title="申请创建社团"
      :visible.sync="applyVisible"
      width="520px"
      :close-on-click-modal="false"
      @closed="resetApplyForm"
    >
      <el-form ref="applyForm" :model="applyForm" :rules="applyRules" label-width="82px">
        <el-form-item label="社团名称" prop="name">
          <el-input v-model="applyForm.name" placeholder="2-50 个字符，全校唯一" maxlength="50" />
        </el-form-item>
        <el-form-item label="社团类别" prop="category">
          <el-select v-model="applyForm.category" placeholder="请选择类别" class="full">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="社团简介" prop="intro">
          <el-input
            v-model="applyForm.intro"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            placeholder="介绍社团宗旨、主要活动与招新方向"
          />
        </el-form-item>
        <el-form-item label="Logo 地址">
          <el-input v-model="applyForm.logo" placeholder="选填，图片链接" maxlength="255" />
        </el-form-item>
      </el-form>

      <div class="dialog-tip">
        <i class="el-icon-info"></i>
        <span>提交后进入待审核状态，管理员通过后您将自动成为该社团负责人。</span>
      </div>

      <div slot="footer">
        <el-button @click="applyVisible = false">取 消</el-button>
        <el-button type="primary" :loading="applying" @click="submitApply">提交申请</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { pageClubs, getMyClub, applyClub } from '@/api/club'

const CLUB_STATUS_CLASS = { 0: 'is-pending', 1: 'is-approved', 2: 'is-rejected' }

export default {
  name: 'ClubListPage',
  data() {
    return {
      loading: false,
      rows: [],
      myClub: null,
      categories: ['学术人文', '体育运动', '文艺兴趣', '志愿公益', '科技创新'],
      query: { keyword: '', category: '' },
      page: { total: 0, current: 1, size: 8 },
      detailVisible: false,
      detail: null,
      applyVisible: false,
      applying: false,
      applyForm: { name: '', category: '', intro: '', logo: '' },
      applyRules: {
        name: [
          { required: true, message: '请输入社团名称', trigger: 'blur' },
          { min: 2, max: 50, message: '社团名称长度为 2-50 个字符', trigger: 'blur' }
        ],
        category: [{ required: true, message: '请选择社团类别', trigger: 'change' }],
        intro: [
          { required: true, message: '请填写社团简介', trigger: 'blur' },
          { max: 1000, message: '简介不能超过 1000 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    isStudent() {
      return this.$store.getters['user/role'] === 'STUDENT'
    }
  },
  mounted() {
    this.loadClubs()
    this.loadMyClub()
  },
  methods: {
    loadClubs() {
      const params = {
        pageNum: this.page.current,
        pageSize: this.page.size,
        keyword: this.query.keyword.trim() || undefined,
        category: this.query.category || undefined
      }
      this.loading = true
      pageClubs(params)
        .then((data) => {
          this.rows = data.records || []
          this.page.total = data.total || 0
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    loadMyClub() {
      getMyClub()
        .then((data) => {
          this.myClub = data || null
        })
        .catch(() => {
          this.myClub = null
        })
    },
    handleSearch() {
      this.page.current = 1
      this.loadClubs()
    },
    handleReset() {
      this.query = { keyword: '', category: '' }
      this.page.current = 1
      this.loadClubs()
    },
    handlePageChange(current) {
      this.page.current = current
      this.loadClubs()
    },
    openDetail(club) {
      this.detail = club
      this.detailVisible = true
    },
    statusClass(status) {
      return CLUB_STATUS_CLASS[status] || 'is-pending'
    },
    openApplyDialog() {
      this.applyVisible = true
      this.$nextTick(() => {
        if (this.$refs.applyForm) {
          this.$refs.applyForm.clearValidate()
        }
      })
    },
    resetApplyForm() {
      this.applyForm = { name: '', category: '', intro: '', logo: '' }
      if (this.$refs.applyForm) {
        this.$refs.applyForm.clearValidate()
      }
    },
    submitApply() {
      this.$refs.applyForm.validate((valid) => {
        if (!valid) return
        this.applying = true
        applyClub({ ...this.applyForm })
          .then(() => {
            this.$message.success('社团创建申请已提交，请等待管理员审核')
            this.applyVisible = false
            this.loadMyClub()
          })
          .catch(() => {})
          .finally(() => {
            this.applying = false
          })
      })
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

/* ---------- 我的申请 ---------- */
.my-club {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 16px 22px;
}

.my-club__main {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.my-club__badge {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 12px;
  background: rgba(61, 90, 254, 0.1);
  color: $primary;
  font-size: 18px;
}

.my-club__title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 600;
  color: $text-main;
}

.my-club__sub {
  margin-top: 5px;
  font-size: 12.5px;
  color: $text-secondary;
}

.my-club__reason {
  margin-top: 7px;
  font-size: 12.5px;
  color: $warning;
}

.status-tag {
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 500;
}

.status-tag.is-pending {
  color: #b25c00;
  background: rgba(255, 125, 0, 0.14);
}

.status-tag.is-approved {
  color: #00806f;
  background: rgba(0, 194, 168, 0.14);
}

.status-tag.is-rejected {
  color: $danger;
  background: rgba(245, 63, 63, 0.12);
}

/* ---------- 筛选 ---------- */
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
  width: 170px;
}

.filter__count {
  margin-left: auto;
  font-size: 12.5px;
  color: $text-secondary;
}

/* ---------- 卡片 ---------- */
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  min-height: 100px;
}

.grid__empty {
  grid-column: 1 / -1;
}

.club-card {
  padding: 18px 20px;
  cursor: pointer;
  transition: transform 0.22s $ease, box-shadow 0.22s $ease;

  &:hover {
    transform: translateY(-3px);
    box-shadow: $shadow-hover;
  }
}

.club-card__head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.club-card__logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  flex-shrink: 0;
  border-radius: 12px;
  background: linear-gradient(135deg, $primary, $accent);
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.club-card__logo--lg {
  width: 54px;
  height: 54px;
  border-radius: 14px;
  font-size: 22px;
}

.club-card__name {
  font-size: 15px;
  font-weight: 600;
  color: $text-main;
}

.club-card__category {
  margin-top: 4px;
  font-size: 12px;
  color: $text-secondary;
}

.club-card__intro {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  margin-top: 14px;
  min-height: 40px;
  font-size: 12.5px;
  line-height: 1.7;
  color: $text-regular;
}

.club-card__foot {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px dashed $border-base;
  font-size: 12px;
  color: $text-secondary;

  i {
    margin-right: 4px;
    color: $primary;
  }
}

.pager {
  display: flex;
  justify-content: center;
  padding: 22px 0 4px;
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

.detail-meta {
  display: flex;
  gap: 20px;
  margin-top: 14px;
  font-size: 12.5px;
  color: $text-secondary;

  i {
    margin-right: 4px;
    color: $primary;
  }
}

.full {
  width: 100%;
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

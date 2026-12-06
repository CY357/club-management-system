<template>
  <div class="club-info">
    <div class="page-header">
      <div>
        <h1 class="page-header__title">社团信息</h1>
        <p class="page-header__desc">维护本社团的名称、类别与简介，修改后立即对学生端生效</p>
      </div>
      <el-button size="small" :loading="loading" @click="loadClub">
        <i class="el-icon-refresh"></i> 刷新
      </el-button>
    </div>

    <el-empty v-if="!loading && !club" description="您还没有绑定社团，请联系管理员分配" />

    <div v-else-if="club" v-loading="loading" class="grid">
      <!-- 概况 -->
      <section class="app-card overview fade-up">
        <div class="overview__cover"></div>
        <span class="overview__logo">{{ (form.name || club.name || '社').charAt(0) }}</span>
        <p class="overview__name">{{ club.name }}</p>
        <span class="status-tag" :class="statusClass(club.status)">{{ club.statusText }}</span>

        <div class="overview__meta">
          <p><i class="el-icon-collection-tag"></i><span>社团类别</span><b>{{ club.category || '—' }}</b></p>
          <p><i class="el-icon-user"></i><span>负责人</span><b>{{ club.presidentName || '—' }}</b></p>
          <p><i class="el-icon-s-custom"></i><span>成员数</span><b>{{ club.memberCount || 0 }} 人</b></p>
          <p><i class="el-icon-time"></i><span>成立时间</span><b>{{ club.createTime || '—' }}</b></p>
        </div>

        <div v-if="club.rejectReason" class="overview__warn">
          <i class="el-icon-warning-outline"></i>
          <span>审核意见：{{ club.rejectReason }}</span>
        </div>
      </section>

      <!-- 编辑 -->
      <section class="app-card editor fade-up">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">编辑社团信息</p>
            <p class="app-card__sub">社团名称全校唯一，修改后活动列表中的社团名同步更新</p>
          </div>
          <el-button type="primary" size="small" :loading="saving" @click="submit">
            <i class="el-icon-check"></i> 保存修改
          </el-button>
        </div>

        <el-form ref="form" :model="form" :rules="rules" label-width="86px" class="editor__form">
          <el-form-item label="社团名称" prop="name">
            <el-input v-model="form.name" maxlength="50" placeholder="2-50 个字符" />
          </el-form-item>
          <el-form-item label="社团类别" prop="category">
            <el-select v-model="form.category" class="full" placeholder="请选择类别">
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
          <el-form-item label="社团简介" prop="intro">
            <el-input
              v-model="form.intro"
              type="textarea"
              :rows="7"
              maxlength="1000"
              show-word-limit
              placeholder="介绍社团宗旨、品牌活动与招新方向"
            />
          </el-form-item>
          <el-form-item label="Logo 地址">
            <el-input v-model="form.logo" maxlength="255" placeholder="选填，图片链接" />
          </el-form-item>
        </el-form>

        <div class="editor__tip">
          <i class="el-icon-info"></i>
          <span>社团状态与负责人由管理员统一管理，如信息有误请联系管理员处理。</span>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import { getPresidentClub, updatePresidentClub } from '@/api/club'

export default {
  name: 'PresidentClubPage',
  data() {
    return {
      loading: false,
      saving: false,
      club: null,
      categories: ['学术人文', '体育运动', '文艺兴趣', '志愿公益', '科技创新'],
      form: { name: '', category: '', intro: '', logo: '' },
      rules: {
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
  mounted() {
    this.loadClub()
  },
  methods: {
    loadClub() {
      this.loading = true
      getPresidentClub()
        .then((data) => {
          this.club = data || null
          if (data) {
            this.form = {
              name: data.name || '',
              category: data.category || '',
              intro: data.intro || '',
              logo: data.logo || ''
            }
          }
        })
        .catch(() => {
          this.club = null
        })
        .finally(() => {
          this.loading = false
        })
    },
    submit() {
      this.$refs.form.validate((valid) => {
        if (!valid) return
        this.saving = true
        updatePresidentClub({ ...this.form })
          .then(() => {
            this.$message.success('社团信息已更新')
            this.loadClub()
          })
          .catch(() => {})
          .finally(() => {
            this.saving = false
          })
      })
    },
    statusClass(status) {
      return { 0: 'is-pending', 1: 'is-approved', 2: 'is-rejected' }[status] || 'is-pending'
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

.grid {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
  align-items: start;
}

/* ---------- 概况卡 ---------- */
.overview {
  position: relative;
  overflow: hidden;
  padding: 0 22px 22px;
  text-align: center;
}

.overview__cover {
  height: 92px;
  margin: 0 -22px;
  background: linear-gradient(120deg, #16224a, #00a48f);
}

.overview__logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 72px;
  margin: -36px auto 0;
  border-radius: 50%;
  border: 4px solid #fff;
  background: linear-gradient(135deg, $primary, $accent);
  color: #fff;
  font-size: 26px;
  font-weight: 600;
  box-shadow: 0 10px 22px rgba(61, 90, 254, 0.24);
}

.overview__name {
  margin-top: 12px;
  font-size: 17px;
  font-weight: 600;
  color: $text-main;
}

.status-tag {
  display: inline-block;
  margin-top: 8px;
  padding: 3px 12px;
  border-radius: 999px;
  font-size: 12px;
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

.overview__meta {
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px dashed $border-base;
  text-align: left;

  p {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 7px 0;
    font-size: 12.5px;
    color: $text-secondary;

    i {
      width: 16px;
      color: $primary;
    }

    b {
      margin-left: auto;
      font-weight: 500;
      color: $text-main;
    }
  }
}

.overview__warn {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 16px;
  padding: 11px 14px;
  border-radius: 10px;
  background: rgba(255, 125, 0, 0.08);
  color: #b25c00;
  font-size: 12px;
  line-height: 1.6;
  text-align: left;
}

/* ---------- 编辑卡 ---------- */
.editor {
  padding-bottom: 20px;
}

.editor__form {
  margin: 18px 24px 0;
}

.full {
  width: 100%;
}

.editor__tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 4px 24px 0;
  padding: 11px 14px;
  border-radius: 10px;
  background: rgba(61, 90, 254, 0.07);
  color: $primary-dark;
  font-size: 12px;
}

@media (max-width: 992px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>

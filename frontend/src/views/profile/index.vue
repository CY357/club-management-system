<template>
  <div class="profile">
    <div class="page-header">
      <h1 class="page-header__title">个人中心</h1>
      <p class="page-header__desc">查看账号资料并维护登录密码，账号密码由 BCrypt 加密存储</p>
    </div>

    <div class="profile__grid">
      <!-- 左侧身份卡 -->
      <section class="app-card identity fade-up">
        <div class="identity__cover"></div>
        <div class="identity__avatar">{{ avatarText }}</div>
        <p class="identity__name">{{ profile.realName || '未命名用户' }}</p>
        <span class="identity__role" :style="roleStyle">{{ roleName }}</span>

        <div class="identity__meta">
          <p>
            <i class="el-icon-user"></i>
            <span>登录账号</span>
            <b>{{ profile.username || '-' }}</b>
          </p>
          <p>
            <i class="el-icon-postcard"></i>
            <span>学号 / 工号</span>
            <b>{{ profile.studentNo || '未填写' }}</b>
          </p>
          <p>
            <i class="el-icon-office-building"></i>
            <span>所属组织</span>
            <b>{{ orgText }}</b>
          </p>
          <p>
            <i class="el-icon-time"></i>
            <span>注册时间</span>
            <b>{{ profile.createTime || '-' }}</b>
          </p>
        </div>

        <div class="identity__footer">
          <p class="identity__hint">姓名、性别、学院等基础信息可在右侧「编辑资料」中自行维护</p>
        </div>
      </section>

      <!-- 右侧资料详情 -->
      <section class="app-card detail fade-up">
        <div class="app-card__header">
          <div>
            <p class="app-card__title">账号信息</p>
            <p class="app-card__sub">以下信息用于活动报名与签到核验，请确保真实有效</p>
          </div>
          <div class="detail__actions">
            <el-button size="small" @click="openProfileDialog">
              <i class="el-icon-edit"></i> 编辑资料
            </el-button>
            <el-button type="primary" size="small" @click="openPasswordDialog">
              <i class="el-icon-lock"></i> 修改密码
            </el-button>
          </div>
        </div>

        <el-descriptions class="detail__desc" :column="2" border>
          <el-descriptions-item label="真实姓名">{{ profile.realName || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ profile.genderText || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="学院">{{ profile.college || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ profile.major || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ profile.className || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ roleName }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ profile.phone || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ profile.email || '未填写' }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail__notice">
          <i class="el-icon-info"></i>
          <span>登录账号、学号与角色由管理员统一管理，不可自行修改；其余资料可随时编辑。</span>
        </div>
      </section>
    </div>

    <!-- 修改密码 -->
    <el-dialog
      title="修改登录密码"
      :visible.sync="passwordVisible"
      width="420px"
      :close-on-click-modal="false"
      @closed="resetPasswordForm"
    >
      <el-form ref="passwordForm" :model="passwordForm" :rules="passwordRules" label-width="84px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="6-32 位字符" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>

      <div class="dialog-tip">
        <i class="el-icon-warning-outline"></i>
        <span>修改成功后需要重新登录，当前登录状态立即失效。</span>
      </div>

      <div slot="footer">
        <el-button @click="passwordVisible = false">取 消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitPassword">确认修改</el-button>
      </div>
    </el-dialog>

    <!-- 编辑资料 -->
    <el-dialog
      title="编辑个人资料"
      :visible.sync="profileVisible"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetProfileForm"
    >
      <el-form ref="profileForm" :model="profileForm" :rules="profileRules" label-width="82px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="profileForm.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
                <el-radio :label="0">保密</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="11 位手机号" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="用于接收活动通知" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学院" prop="college">
              <el-input v-model="profileForm.college" placeholder="所在学院" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="profileForm.major" placeholder="所学专业" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级" prop="className">
              <el-input v-model="profileForm.className" placeholder="所在班级" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="登录账号">
              <el-input :value="profile.username" disabled />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div class="dialog-tip dialog-tip--info">
        <i class="el-icon-info"></i>
        <span>登录账号、学号与角色不支持自行修改，如需变更请联系系统管理员。</span>
      </div>

      <div slot="footer">
        <el-button @click="profileVisible = false">取 消</el-button>
        <el-button type="primary" :loading="profileSubmitting" @click="submitProfile">保存资料</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { updatePassword } from '@/api/auth'
import { getRoleMeta } from '@/config/menu'

export default {
  name: 'ProfilePage',
  data() {
    const validateConfirm = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请再次输入新密码'))
      } else if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    return {
      profile: {},
      profileVisible: false,
      profileSubmitting: false,
      profileForm: {
        realName: '',
        gender: 0,
        phone: '',
        email: '',
        college: '',
        major: '',
        className: ''
      },
      profileRules: {
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' },
          { min: 2, max: 20, message: '姓名长度为 2-20 个字符', trigger: 'blur' }
        ],
        phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
        email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }]
      },
      passwordVisible: false,
      submitting: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, max: 32, message: '密码长度为 6-32 位', trigger: 'blur' }
        ],
        confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
      }
    }
  },
  computed: {
    roleName() {
      return this.$store.getters['user/roleName']
    },
    roleStyle() {
      const meta = getRoleMeta(this.$store.getters['user/role'])
      return { color: meta.color, background: meta.bg }
    },
    avatarText() {
      const name = this.profile.realName || this.$store.getters['user/realName'] || ''
      return name ? name.charAt(0) : 'U'
    },
    orgText() {
      if (this.profile.role === 'ADMIN') return '信息中心'
      if (this.profile.role === 'PRESIDENT') return '社团负责人'
      return this.profile.college || '在校学生'
    }
  },
  mounted() {
    this.loadProfile()
    if (this.$route.query.action === 'password') {
      this.$nextTick(() => {
        this.passwordVisible = true
      })
    }
  },
  methods: {
    loadProfile() {
      this.$store
        .dispatch('user/fetchProfile')
        .then((data) => {
          this.profile = data || {}
        })
        .catch(() => {
          this.profile = this.$store.getters['user/userInfo'] || {}
        })
    },
    openProfileDialog() {
      this.profileForm = {
        realName: this.profile.realName || '',
        gender: typeof this.profile.gender === 'number' ? this.profile.gender : 0,
        phone: this.profile.phone || '',
        email: this.profile.email || '',
        college: this.profile.college || '',
        major: this.profile.major || '',
        className: this.profile.className || ''
      }
      this.profileVisible = true
      this.$nextTick(() => {
        if (this.$refs.profileForm) {
          this.$refs.profileForm.clearValidate()
        }
      })
    },
    resetProfileForm() {
      if (this.$refs.profileForm) {
        this.$refs.profileForm.clearValidate()
      }
    },
    submitProfile() {
      this.$refs.profileForm.validate((valid) => {
        if (!valid) {
          return
        }
        this.profileSubmitting = true
        this.$store
          .dispatch('user/updateProfile', { ...this.profileForm })
          .then((data) => {
            this.profile = data || {}
            this.profileVisible = false
            this.$message.success('个人资料已更新')
          })
          .catch(() => {})
          .finally(() => {
            this.profileSubmitting = false
          })
      })
    },
    openPasswordDialog() {
      this.passwordVisible = true
    },
    resetPasswordForm() {
      this.$refs.passwordForm.clearValidate()
      this.passwordForm = { oldPassword: '', newPassword: '', confirmPassword: '' }
    },
    submitPassword() {
      this.$refs.passwordForm.validate((valid) => {
        if (!valid) {
          return
        }
        this.submitting = true
        updatePassword({
          oldPassword: this.passwordForm.oldPassword,
          newPassword: this.passwordForm.newPassword
        })
          .then(() => {
            this.$message.success('密码修改成功，请使用新密码重新登录')
            this.passwordVisible = false
            return this.$store.dispatch('user/resetState')
          })
          .then(() => {
            this.$router.replace('/login')
          })
          .catch(() => {})
          .finally(() => {
            this.submitting = false
          })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.profile__grid {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
  align-items: start;
}

/* ---------- 身份卡 ---------- */
.identity {
  position: relative;
  overflow: hidden;
  padding: 0 22px 22px;
  text-align: center;
}

.identity__cover {
  height: 92px;
  margin: 0 -22px;
  background: linear-gradient(120deg, #16224a, #3d5afe);
}

.identity__avatar {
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

.identity__name {
  margin-top: 12px;
  font-size: 17px;
  font-weight: 600;
  color: $text-main;
}

.identity__role {
  display: inline-block;
  margin-top: 8px;
  padding: 3px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
}

.identity__meta {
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

.identity__footer {
  margin-top: 16px;
  padding: 12px 14px;
  border-radius: 10px;
  background: rgba(61, 90, 254, 0.05);
  text-align: left;
}

.identity__hint {
  font-size: 11.5px;
  line-height: 1.7;
  color: $text-regular;
}

/* ---------- 资料详情 ---------- */
.detail {
  padding-bottom: 22px;
}

.detail__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail__desc {
  margin: 18px 24px 0;
}

.detail__desc ::v-deep .el-descriptions__label {
  width: 96px;
  color: $text-regular;
  background: #f7f8fc !important;
  font-weight: 500;
}

.detail__desc ::v-deep .el-descriptions__body {
  background: #fff;
}

.detail__notice {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 18px 24px 0;
  padding: 11px 14px;
  border-radius: 10px;
  background: rgba(0, 194, 168, 0.07);
  color: #00796b;
  font-size: 12px;
}

.dialog-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 8px;
  background: rgba(255, 125, 0, 0.08);
  color: #b25c00;
  font-size: 12px;
}

.dialog-tip--info {
  background: rgba(61, 90, 254, 0.07);
  color: $primary-dark;
}

@media (max-width: 992px) {
  .profile__grid {
    grid-template-columns: 1fr;
  }
}
</style>

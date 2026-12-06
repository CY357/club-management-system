<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <section class="brand-side">
      <div class="glow glow--1"></div>
      <div class="glow glow--2"></div>
      <div class="grid-mask"></div>

      <div class="brand-inner">
        <div class="brand-top">
          <div class="brand-mark"><i class="el-icon-connection"></i></div>
          <span class="brand-title">高校社团活动报名管理系统</span>
        </div>

        <div class="brand-hero">
          <p class="hero-eyebrow">CAMPUS CLUB PLATFORM</p>
          <h1 class="hero-title">
            让每一场社团活动<br />
            都被认真组织与<span class="hero-accent">记录</span>
          </h1>
          <p class="hero-desc">
            覆盖活动发布、在线报名、资质审核、现场签到与数据统计的全流程管理平台，
            让学生参与更便捷，让社团管理更高效。
          </p>

          <ul class="hero-points">
            <li v-for="point in highlights" :key="point.title">
              <span class="point-icon"><i :class="point.icon"></i></span>
              <div class="point-body">
                <p class="point-title">{{ point.title }}</p>
                <p class="point-desc">{{ point.desc }}</p>
              </div>
            </li>
          </ul>
        </div>

        <p class="brand-footer">© 2024 高校社团活动报名管理系统 · 毕业设计作品</p>
      </div>
    </section>

    <!-- 右侧登录表单 -->
    <section class="form-side">
      <div class="login-card">
        <div class="card-head">
          <p class="card-eyebrow">WELCOME BACK</p>
          <h2 class="card-title">欢迎回来</h2>
          <p class="card-desc">请使用学号或工号登录，进入你的社团工作台</p>
        </div>

        <el-form
          ref="loginForm"
          :model="form"
          :rules="rules"
          class="login-form"
          @submit.native.prevent="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model.trim="form.username"
              placeholder="请输入学号 / 工号"
              prefix-icon="el-icon-user"
              clearable
              @keyup.enter.native="handleLogin"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入登录密码"
              prefix-icon="el-icon-lock"
              @keyup.enter.native="handleLogin"
            >
              <i
                slot="suffix"
                class="pwd-toggle"
                :class="showPassword ? 'el-icon-view' : 'el-icon-lock'"
                @click="showPassword = !showPassword"
              ></i>
            </el-input>
          </el-form-item>

          <div class="form-extra">
            <el-checkbox v-model="rememberAccount">记住账号</el-checkbox>
            <span class="link-muted" @click="forgotTip">忘记密码？</span>
          </div>

          <button
            type="button"
            class="login-btn"
            :disabled="loading"
            @click="handleLogin"
          >
            <i v-if="loading" class="el-icon-loading"></i>
            <span>{{ loading ? '正在登录…' : '进入工作台' }}</span>
          </button>
        </el-form>

        <div class="demo-block">
          <div class="demo-head">
            <span class="demo-line"></span>
            <span class="demo-text">演示账号（初始密码 123456）</span>
            <span class="demo-line"></span>
          </div>
          <div class="demo-btns">
            <button
              v-for="account in demoAccounts"
              :key="account.username"
              type="button"
              class="demo-btn"
              @click="fillAccount(account)"
            >
              <i :class="account.icon"></i>
              <span>{{ account.label }}</span>
            </button>
          </div>
          <p class="demo-hint">点击上方按钮即可自动填充对应角色的演示账号</p>
        </div>

        <p class="register-tip">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </p>
      </div>
    </section>
  </div>
</template>

<script>
const REMEMBER_KEY = 'club_signup_remember'

const DEMO_PASSWORD = '123456'

export default {
  name: 'LoginPage',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [{ required: true, message: '请输入学号或工号', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入登录密码', trigger: 'blur' },
          { min: 6, max: 32, message: '密码长度为 6-32 位', trigger: 'blur' }
        ]
      },
      loading: false,
      showPassword: false,
      rememberAccount: false,
      demoAccounts: [
        { label: '管理员', username: 'admin', icon: 'el-icon-s-custom' },
        { label: '社团负责人', username: 'president1', icon: 'el-icon-office-building' },
        { label: '学生', username: 'student1', icon: 'el-icon-user' }
      ],
      highlights: [
        {
          title: '活动发布与在线报名',
          desc: '社长在线发布活动，学生学习一键报名，名额实时同步',
          icon: 'el-icon-date'
        },
        {
          title: '报名审核与现场签到',
          desc: '支持报名资质审核、签到核销，准确掌握实际到场情况',
          icon: 'el-icon-circle-check'
        },
        {
          title: '数据统计与名单导出',
          desc: '按活动、社团、时间维度统计参与率，一键导出报名名单',
          icon: 'el-icon-data-analysis'
        }
      ]
    }
  },
  created() {
    // 注册成功后带回账号，直接回填
    const fromRegister = this.$route.query.username
    if (fromRegister) {
      this.form.username = fromRegister
      return
    }
    const remembered = window.localStorage.getItem(REMEMBER_KEY)
    if (remembered) {
      this.form.username = remembered
      this.rememberAccount = true
    }
  },
  methods: {
    fillAccount(account) {
      this.form.username = account.username
      this.form.password = DEMO_PASSWORD
      this.showPassword = false
    },
    forgotTip() {
      this.$message.info('请联系所在学院管理员重置密码')
    },
    handleLogin() {
      this.$refs.loginForm.validate((valid) => {
        if (!valid) {
          return
        }
        this.loading = true
        this.$store
          .dispatch('user/login', this.form)
          .then(() => {
            if (this.rememberAccount) {
              window.localStorage.setItem(REMEMBER_KEY, this.form.username)
            } else {
              window.localStorage.removeItem(REMEMBER_KEY)
            }
            this.$message.success('登录成功，欢迎回来')
            const redirect = this.$route.query.redirect
            this.$router.replace(redirect || '/dashboard')
          })
          .catch(() => {})
          .finally(() => {
            this.loading = false
          })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #fff;
}

/* ---------- 左侧品牌区 ---------- */
.brand-side {
  position: relative;
  width: 55%;
  overflow: hidden;
  display: flex;
  background: linear-gradient(135deg, #0b1428 0%, #16224a 48%, #1f3168 100%);
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.55;
  animation: float-slow 14s $ease infinite;
}

.glow--1 {
  top: -120px;
  right: -60px;
  width: 420px;
  height: 420px;
  background: radial-gradient(circle, rgba(61, 90, 254, 0.85), transparent 68%);
}

.glow--2 {
  bottom: -140px;
  left: -100px;
  width: 460px;
  height: 460px;
  background: radial-gradient(circle, rgba(0, 194, 168, 0.55), transparent 70%);
  animation-delay: -6s;
}

.grid-mask {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(255, 255, 255, 0.045) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.045) 1px, transparent 1px);
  background-size: 46px 46px;
  mask-image: radial-gradient(circle at 30% 30%, #000 0%, transparent 78%);
  -webkit-mask-image: radial-gradient(circle at 30% 30%, #000 0%, transparent 78%);
}

.brand-inner {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  width: 100%;
  padding: 46px 56px 34px;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: linear-gradient(135deg, $primary, $primary-light);
  color: #fff;
  font-size: 19px;
  box-shadow: 0 10px 22px rgba(61, 90, 254, 0.45);
}

.brand-title {
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.88);
}

.brand-hero {
  max-width: 560px;
  padding: 12px 0;
}

.hero-eyebrow {
  font-size: 11px;
  letter-spacing: 4px;
  color: rgba(0, 194, 168, 0.9);
  margin-bottom: 18px;
}

.hero-title {
  font-size: 38px;
  font-weight: 600;
  line-height: 1.42;
  letter-spacing: 0.6px;
  color: #fff;
}

.hero-accent {
  background: linear-gradient(120deg, #7d95ff, $accent);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-desc {
  margin-top: 18px;
  max-width: 480px;
  font-size: 13.5px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.6);
}

.hero-points {
  margin-top: 34px;
  display: grid;
  gap: 12px;
  max-width: 480px;
}

.hero-points li {
  display: flex;
  align-items: flex-start;
  gap: 13px;
  padding: 13px 16px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(6px);
  transition: transform 0.22s $ease, background 0.22s $ease;

  &:hover {
    transform: translateX(4px);
    background: rgba(255, 255, 255, 0.09);
  }
}

.point-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 9px;
  background: rgba(61, 90, 254, 0.22);
  color: #a9b8ff;
  font-size: 15px;
}

.point-title {
  font-size: 13.5px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.92);
}

.point-desc {
  margin-top: 3px;
  font-size: 12px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.45);
}

.brand-footer {
  font-size: 11.5px;
  letter-spacing: 0.6px;
  color: rgba(255, 255, 255, 0.3);
}

/* ---------- 右侧表单区 ---------- */
.form-side {
  position: relative;
  width: 45%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 32px;
  background: #fff;
}

.login-card {
  width: 100%;
  max-width: 392px;
  animation: fade-up 0.45s $ease both;
}

.card-eyebrow {
  font-size: 11px;
  letter-spacing: 3px;
  color: $primary;
  font-weight: 500;
}

.card-title {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 600;
  letter-spacing: 0.5px;
  color: $text-main;
}

.card-desc {
  margin-top: 8px;
  font-size: 13px;
  color: $text-regular;
}

.login-form {
  margin-top: 30px;
}

.login-form ::v-deep .el-form-item {
  margin-bottom: 18px;
}

.login-form ::v-deep .el-input__inner {
  height: 46px;
  line-height: 46px;
  padding-left: 40px;
  border-radius: 10px;
  background: #f7f8fc;
  border-color: #eaeef7;
  font-size: 13.5px;

  &:focus {
    background: #fff;
    border-color: $primary;
    box-shadow: 0 0 0 3px rgba(61, 90, 254, 0.12);
  }
}

.login-form ::v-deep .el-input__prefix {
  left: 12px;
  color: $text-secondary;
}

.pwd-toggle {
  cursor: pointer;
  color: $text-secondary;
  font-size: 15px;

  &:hover {
    color: $primary;
  }
}

.form-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.form-extra ::v-deep .el-checkbox__label {
  font-size: 12.5px;
  color: $text-regular;
}

.link-muted {
  font-size: 12.5px;
  color: $text-secondary;
  cursor: pointer;

  &:hover {
    color: $primary;
  }
}

.login-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 48px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, $primary, $primary-light);
  color: #fff;
  font-family: inherit;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 1px;
  cursor: pointer;
  box-shadow: 0 12px 26px rgba(61, 90, 254, 0.28);
  transition: transform 0.2s $ease, box-shadow 0.2s $ease, opacity 0.2s $ease;

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 18px 34px rgba(61, 90, 254, 0.34);
  }

  &:active:not(:disabled) {
    transform: translateY(0);
  }

  &:disabled {
    cursor: not-allowed;
    opacity: 0.8;
  }
}

/* ---------- 演示账号 ---------- */
.demo-block {
  margin-top: 30px;
}

.demo-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.demo-line {
  flex: 1;
  height: 1px;
  background: $border-light;
}

.demo-text {
  font-size: 11.5px;
  color: $text-secondary;
  white-space: nowrap;
}

.demo-btns {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 14px;
}

.demo-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 38px;
  border: 1px solid $border-base;
  border-radius: 10px;
  background: #fff;
  color: $text-regular;
  font-family: inherit;
  font-size: 12.5px;
  cursor: pointer;
  transition: all 0.18s $ease;

  &:hover {
    border-color: rgba(61, 90, 254, 0.5);
    color: $primary;
    background: rgba(61, 90, 254, 0.05);
  }
}

.demo-hint {
  margin-top: 12px;
  font-size: 11.5px;
  text-align: center;
  color: $text-secondary;
}

.register-tip {
  margin-top: 20px;
  font-size: 12.5px;
  text-align: center;
  color: $text-secondary;

  a {
    color: $primary;
    font-weight: 500;

    &:hover {
      text-decoration: underline;
    }
  }
}

/* ---------- 响应式 ---------- */
@media (max-width: 992px) {
  .login-page {
    flex-direction: column;
    background: linear-gradient(135deg, #0b1428, #1f3168);
  }

  .brand-side {
    width: 100%;
    min-height: auto;
  }

  .brand-inner {
    padding: 28px 26px 8px;
    gap: 18px;
  }

  .brand-hero {
    display: none;
  }

  .brand-footer {
    display: none;
  }

  .form-side {
    width: 100%;
    border-radius: 22px 22px 0 0;
    padding: 32px 22px 48px;
  }
}
</style>

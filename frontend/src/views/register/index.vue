<template>
  <div class="register-page">
    <div class="register-card">
      <div class="card-head">
        <div class="brand-mark"><i class="el-icon-connection"></i></div>
        <div>
          <h2 class="card-title">创建学生账号</h2>
          <p class="card-desc">
            注册后可浏览社团活动并在线报名；社团负责人账号需由管理员在后台开通。
          </p>
        </div>
      </div>

      <el-form
        ref="registerForm"
        :model="form"
        :rules="rules"
        label-width="88px"
        class="register-form"
        @submit.native.prevent="handleRegister"
      >
        <el-form-item label="学号" prop="username">
          <el-input v-model.trim="form.username" placeholder="学号即登录账号，6-20 位数字或字母" clearable />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model.trim="form.realName" placeholder="请输入真实姓名" clearable />
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-input v-model.trim="form.college" placeholder="如：计算机学院" clearable />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model.trim="form.major" placeholder="如：软件工程（选填）" clearable />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model.trim="form.phone" placeholder="用于接收活动通知（选填）" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="6-32 位，建议字母与数字组合" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>

        <el-form-item prop="agree" class="agree-item" label-width="0">
          <el-checkbox v-model="form.agree">我已阅读并同意《账号使用规范》</el-checkbox>
        </el-form-item>

        <button type="button" class="submit-btn" :disabled="loading" @click="handleRegister">
          <i v-if="loading" class="el-icon-loading"></i>
          <span>{{ loading ? '正在提交…' : '注 册' }}</span>
        </button>

        <p class="back-link">
          已有账号？<router-link to="/login">返回登录</router-link>
        </p>
      </el-form>
    </div>
  </div>
</template>

<script>
import { register } from '@/api/auth'

export default {
  name: 'RegisterPage',
  data() {
    const validateConfirm = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请再次输入密码'))
      } else if (value !== this.form.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    const validateAgree = (rule, value, callback) => {
      if (value) {
        callback()
      } else {
        callback(new Error('请先阅读并同意账号使用规范'))
      }
    }

    return {
      loading: false,
      form: {
        username: '',
        realName: '',
        college: '',
        major: '',
        phone: '',
        password: '',
        confirmPassword: '',
        agree: false
      },
      rules: {
        username: [
          { required: true, message: '请输入学号', trigger: 'blur' },
          { pattern: /^[0-9A-Za-z]{6,20}$/, message: '学号为 6-20 位数字或字母', trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' },
          { max: 20, message: '姓名不超过 20 个字符', trigger: 'blur' }
        ],
        college: [{ required: true, message: '请输入所在学院', trigger: 'blur' }],
        phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 32, message: '密码长度为 6-32 位', trigger: 'blur' }
        ],
        confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
        agree: [{ validator: validateAgree, trigger: 'change' }]
      }
    }
  },
  methods: {
    handleRegister() {
      this.$refs.registerForm.validate((valid) => {
        if (!valid) {
          return
        }
        this.loading = true
        register({
          username: this.form.username,
          realName: this.form.realName,
          college: this.form.college,
          major: this.form.major,
          phone: this.form.phone,
          password: this.form.password
        })
          .then(() => {
            this.$message.success('注册成功，请使用新账号登录')
            this.$router.replace({ path: '/login', query: { username: this.form.username } })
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
.register-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32px 20px;
  background: radial-gradient(circle at 12% 12%, rgba(61, 90, 254, 0.12), transparent 55%),
    radial-gradient(circle at 88% 88%, rgba(0, 194, 168, 0.12), transparent 55%), $bg-page;
}

.register-card {
  width: 100%;
  max-width: 520px;
  padding: 32px 34px 26px;
  border-radius: $radius-lg;
  background: #fff;
  box-shadow: 0 24px 60px rgba(16, 26, 51, 0.1);
  animation: fade-up 0.4s $ease both;
}

.card-head {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  margin-bottom: 24px;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  border-radius: 11px;
  background: linear-gradient(135deg, $primary, $primary-light);
  color: #fff;
  font-size: 19px;
  box-shadow: 0 10px 22px rgba(61, 90, 254, 0.35);
}

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: $text-main;
}

.card-desc {
  margin-top: 6px;
  font-size: 12.5px;
  line-height: 1.7;
  color: $text-regular;
}

.register-form ::v-deep .el-form-item {
  margin-bottom: 16px;
}

.register-form ::v-deep .el-form-item__label {
  font-size: 13px;
  color: $text-regular;
}

.register-form ::v-deep .el-input__inner {
  height: 42px;
  line-height: 42px;
  border-radius: 8px;
  background: #f7f8fc;
  border-color: #eaeef7;

  &:focus {
    background: #fff;
    border-color: $primary;
    box-shadow: 0 0 0 3px rgba(61, 90, 254, 0.1);
  }
}

.agree-item ::v-deep .el-checkbox__label {
  font-size: 12.5px;
  color: $text-regular;
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 46px;
  margin-top: 4px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, $primary, $primary-light);
  color: #fff;
  font-family: inherit;
  font-size: 15px;
  letter-spacing: 1px;
  cursor: pointer;
  box-shadow: 0 12px 26px rgba(61, 90, 254, 0.26);
  transition: transform 0.2s $ease, box-shadow 0.2s $ease, opacity 0.2s $ease;

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 18px 34px rgba(61, 90, 254, 0.32);
  }

  &:disabled {
    cursor: not-allowed;
    opacity: 0.8;
  }
}

.back-link {
  margin-top: 14px;
  font-size: 12.5px;
  text-align: center;
  color: $text-secondary;

  a {
    color: $primary;
    font-weight: 500;
  }
}
</style>

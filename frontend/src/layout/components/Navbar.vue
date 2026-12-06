<template>
  <header class="navbar">
    <div class="navbar__left">
      <button
        type="button"
        class="icon-btn"
        :title="collapsed ? '展开菜单' : '收起菜单'"
        @click="$emit('toggle')"
      >
        <i :class="collapsed ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
      </button>

      <div class="crumb">
        <span class="crumb__home">首页</span>
        <i class="el-icon-arrow-right crumb__sep"></i>
        <span class="crumb__current">{{ currentTitle }}</span>
      </div>
    </div>

    <div class="navbar__right">
      <span class="role-pill" :style="roleStyle">
        <i class="el-icon-user-solid"></i>
        {{ roleLabel }}
      </span>

      <el-tooltip content="消息通知（公告模块开发后开放）" placement="bottom" :open-delay="200">
        <button type="button" class="icon-btn" @click="notifyNotice">
          <i class="el-icon-bell"></i>
          <span class="dot"></span>
        </button>
      </el-tooltip>

      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-chip">
          <span class="avatar">{{ avatarText }}</span>
          <span class="user-chip__name">{{ realName }}</span>
          <i class="el-icon-arrow-down user-chip__arrow"></i>
        </div>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="profile">
            <i class="el-icon-user"></i> 个人中心
          </el-dropdown-item>
          <el-dropdown-item command="password">
            <i class="el-icon-lock"></i> 修改密码
          </el-dropdown-item>
          <el-dropdown-item command="logout" divided>
            <i class="el-icon-switch-button"></i> 退出登录
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
  </header>
</template>

<script>
import { getRoleMeta } from '@/config/menu'

export default {
  name: 'AppNavbar',
  props: {
    collapsed: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    currentTitle() {
      return (this.$route.meta && this.$route.meta.title) || '工作台'
    },
    realName() {
      return this.$store.getters['user/realName']
    },
    roleLabel() {
      return this.$store.getters['user/roleName']
    },
    roleStyle() {
      const meta = getRoleMeta(this.$store.getters['user/role'])
      return {
        color: meta.color,
        background: meta.bg
      }
    },
    avatarText() {
      const name = this.realName || ''
      return name ? name.charAt(0) : 'U'
    }
  },
  methods: {
    notifyNotice() {
      this.$message.info('公告与消息提醒将在公告模块开发后开放')
    },
    handleCommand(command) {
      if (command === 'profile') {
        this.$router.push('/profile')
        return
      }
      if (command === 'password') {
        this.$router.push({ path: '/profile', query: { action: 'password' } })
        return
      }
      if (command === 'logout') {
        this.handleLogout()
      }
    },
    handleLogout() {
      this.$confirm('确定要退出当前账号吗？', '退出登录', {
        confirmButtonText: '退出',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => this.$store.dispatch('user/logout'))
        .then(() => {
          this.$message.success('已安全退出')
          this.$router.replace('/login')
        })
        .catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 15;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: $navbar-height;
  padding: 0 24px 0 16px;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(227, 232, 243, 0.8);
}

.navbar__left,
.navbar__right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.icon-btn {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: $text-regular;
  font-size: 17px;
  cursor: pointer;
  transition: background 0.18s $ease, color 0.18s $ease;

  &:hover {
    background: rgba(61, 90, 254, 0.08);
    color: $primary;
  }

  .dot {
    position: absolute;
    top: 8px;
    right: 9px;
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: $danger;
    box-shadow: 0 0 0 2px #fff;
  }
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: $text-secondary;
}

.crumb__sep {
  font-size: 11px;
  color: $text-secondary;
}

.crumb__current {
  color: $text-main;
  font-weight: 500;
}

.role-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0.3px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.18s $ease;

  &:hover {
    background: rgba(16, 26, 51, 0.05);
  }
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: linear-gradient(135deg, $primary, $accent);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}

.user-chip__name {
  font-size: 13px;
  color: $text-main;
}

.user-chip__arrow {
  font-size: 11px;
  color: $text-secondary;
}

@media (max-width: 768px) {
  .crumb {
    display: none;
  }

  .role-pill {
    display: none;
  }
}
</style>

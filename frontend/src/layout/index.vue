<template>
  <div class="app-layout">
    <app-sidebar :collapsed="collapsed" />

    <div class="app-body" :class="{ 'is-collapsed': collapsed }">
      <app-navbar :collapsed="collapsed" @toggle="toggleSidebar" />
      <app-main />
    </div>
  </div>
</template>

<script>
import AppSidebar from './components/Sidebar.vue'
import AppNavbar from './components/Navbar.vue'
import AppMain from './components/AppMain.vue'

export default {
  name: 'AppLayout',
  components: { AppSidebar, AppNavbar, AppMain },
  data() {
    return {
      /** 侧边栏折叠状态：小屏默认折叠，保证内容区宽度 */
      collapsed: window.innerWidth < 1280
    }
  },
  created() {
    // 进入主框架时同步一次最新资料：Token 失效会由 Axios 拦截器统一跳转登录页
    this.$store.dispatch('user/fetchProfile').catch(() => {})
  },
  methods: {
    toggleSidebar() {
      this.collapsed = !this.collapsed
    }
  }
}
</script>

<style lang="scss" scoped>
.app-layout {
  min-height: 100vh;
  background: $bg-page;
}

.app-body {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  margin-left: $sidebar-width;
  transition: margin-left 0.22s $ease;
}

.app-body.is-collapsed {
  margin-left: $sidebar-width-collapsed;
}

@media (max-width: 768px) {
  .app-body {
    margin-left: $sidebar-width-collapsed;
  }
}
</style>

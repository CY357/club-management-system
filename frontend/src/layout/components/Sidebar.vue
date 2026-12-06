<template>
  <aside class="sidebar" :class="{ 'is-collapsed': collapsed }">
    <!-- 品牌区 -->
    <div class="sidebar__brand">
      <div class="brand-logo">
        <i class="el-icon-connection"></i>
      </div>
      <div v-show="!collapsed" class="brand-text">
        <p class="brand-name">社团活动</p>
        <p class="brand-sub">报名管理平台</p>
      </div>
    </div>

    <!-- 角色菜单 -->
    <nav class="sidebar__menu">
      <div v-for="group in menus" :key="group.title" class="menu-group">
        <p v-show="!collapsed" class="menu-group__title">{{ group.title }}</p>

        <template v-for="item in group.items">
          <router-link
            v-if="item.enabled"
            :key="item.path"
            :to="item.path"
            class="menu-item"
            :class="{ 'is-active': isActive(item.path) }"
          >
            <i :class="item.icon" class="menu-item__icon"></i>
            <span v-show="!collapsed" class="menu-item__text">{{ item.title }}</span>
          </router-link>

          <button
            v-else
            :key="item.path"
            type="button"
            class="menu-item is-disabled"
            @click="notifySoon(item)"
          >
            <i :class="item.icon" class="menu-item__icon"></i>
            <span v-show="!collapsed" class="menu-item__text">{{ item.title }}</span>
            <span v-show="!collapsed" class="menu-item__badge">即将上线</span>
          </button>
        </template>
      </div>
    </nav>

    <!-- 底部信息 -->
    <div v-show="!collapsed" class="sidebar__footer">
      <p class="footer-role">{{ roleName }} · 当前视图</p>
      <p class="footer-version">v1.0.0 第一阶段</p>
    </div>
  </aside>
</template>

<script>
import { getMenusByRole } from '@/config/menu'

export default {
  name: 'AppSidebar',
  props: {
    collapsed: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    role() {
      return this.$store.getters['user/role']
    },
    roleName() {
      return this.$store.getters['user/roleName']
    },
    menus() {
      return getMenusByRole(this.role)
    }
  },
  methods: {
    isActive(path) {
      return this.$route.path === path || this.$route.path.indexOf(path + '/') === 0
    },
    notifySoon(item) {
      this.$message({
        type: 'info',
        message: `「${item.title}」属于${item.phase || '后续模块'}，将在下一阶段开放`,
        duration: 2200
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 20;
  display: flex;
  flex-direction: column;
  width: $sidebar-width;
  background: linear-gradient(180deg, $sidebar-bg 0%, $sidebar-bg-deep 100%);
  transition: width 0.22s $ease;
  overflow: hidden;
}

.sidebar.is-collapsed {
  width: $sidebar-width-collapsed;
}

/* 品牌区 */
.sidebar__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: $navbar-height;
  padding: 0 18px;
  flex-shrink: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  border-radius: 10px;
  background: linear-gradient(135deg, $primary, $primary-light);
  color: #fff;
  font-size: 18px;
  box-shadow: 0 6px 14px rgba(61, 90, 254, 0.4);
}

.brand-text {
  overflow: hidden;
  white-space: nowrap;
}

.brand-name {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 0.5px;
}

.brand-sub {
  margin-top: 2px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
  letter-spacing: 1px;
}

/* 菜单 */
.sidebar__menu {
  flex: 1;
  padding: 14px 12px;
  overflow-y: auto;

  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.14);
  }
}

.menu-group {
  margin-bottom: 14px;
}

.menu-group__title {
  padding: 0 10px 8px;
  font-size: 11px;
  letter-spacing: 1.4px;
  color: rgba(255, 255, 255, 0.32);
  text-transform: uppercase;
}

.menu-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  height: 42px;
  margin-bottom: 4px;
  padding: 0 12px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: rgba(255, 255, 255, 0.66);
  font-family: inherit;
  font-size: 13.5px;
  text-align: left;
  text-decoration: none;
  cursor: pointer;
  transition: background 0.18s $ease, color 0.18s $ease;

  &:hover {
    background: rgba(255, 255, 255, 0.07);
    color: #fff;
  }

  &.is-active {
    background: linear-gradient(90deg, rgba(61, 90, 254, 0.92) 0%, rgba(92, 124, 250, 0.45) 100%);
    color: #fff;
    box-shadow: 0 8px 18px rgba(61, 90, 254, 0.28);

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 11px;
      bottom: 11px;
      width: 3px;
      border-radius: 0 3px 3px 0;
      background: $accent;
    }
  }

  &.is-disabled {
    color: rgba(255, 255, 255, 0.36);
    cursor: not-allowed;

    &:hover {
      background: rgba(255, 255, 255, 0.04);
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.menu-item__icon {
  width: 18px;
  font-size: 16px;
  text-align: center;
  flex-shrink: 0;
}

.menu-item__text {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.menu-item__badge {
  flex-shrink: 0;
  padding: 1px 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  font-size: 10px;
  color: rgba(255, 255, 255, 0.42);
}

/* 底部 */
.sidebar__footer {
  padding: 14px 20px 18px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  white-space: nowrap;
}

.footer-role {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.55);
}

.footer-version {
  margin-top: 4px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.28);
}
</style>

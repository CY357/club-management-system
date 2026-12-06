<template>
  <div v-loading="loading" class="settings-page">
    <div class="page-header page-header--flex">
      <div>
        <h1 class="page-header__title">系统配置</h1>
        <p class="page-header__desc">
          修改后立即生效（后端自动刷新内存缓存，无需重启服务）；高危配置保存前需二次确认
        </p>
      </div>
      <div class="header-actions">
        <el-button size="small" :loading="refreshing" @click="handleRefreshCache">
          <i class="el-icon-refresh"></i> 刷新缓存
        </el-button>
        <el-button size="small" :loading="loading" @click="loadAll">
          重新加载
        </el-button>
      </div>
    </div>

    <section class="app-card tabs-card fade-up">
      <el-tabs v-model="activeGroup" @tab-click="handleTabClick">
        <el-tab-pane
          v-for="group in groups"
          :key="group.groupCode"
          :label="group.groupName"
          :name="group.groupCode"
        >
          <el-form class="config-form" label-width="200px" label-position="right">
            <el-form-item
              v-for="item in group.items"
              :key="item.configKey"
              :label="item.configName"
            >
              <div class="control-row">
                <!-- 开关：值统一存字符串 1 / 0 -->
                <el-switch
                  v-if="item.valueType === 'SWITCH'"
                  v-model="item.configValue"
                  active-value="1"
                  inactive-value="0"
                  active-text="开启"
                  inactive-text="关闭"
                />

                <!-- 数值：范围由后端元数据下发，输入框自带边界限制 -->
                <el-input-number
                  v-else-if="item.valueType === 'NUMBER'"
                  v-model="numericValues[item.configKey]"
                  class="control-number"
                  :min="item.min"
                  :max="item.max"
                  :precision="0"
                  controls-position="right"
                />

                <!-- 下拉 -->
                <el-select
                  v-else-if="item.valueType === 'SELECT'"
                  v-model="item.configValue"
                  class="control-select"
                >
                  <el-option v-for="opt in item.options || []" :key="opt" :label="opt" :value="opt" />
                </el-select>

                <!-- 文本 / 列表 -->
                <el-input
                  v-else
                  v-model="item.configValue"
                  class="control-text"
                  :placeholder="item.defaultValue ? '默认值：' + item.defaultValue : '请输入配置值'"
                />

                <span v-if="item.unit && item.valueType === 'NUMBER'" class="unit">{{ item.unit }}</span>
                <el-tag v-if="item.danger" size="mini" type="danger" effect="plain" class="danger-tag">
                  高危
                </el-tag>
                <span class="config-key">{{ item.configKey }}</span>
              </div>
              <p v-if="item.description" class="item-desc">{{ item.description }}</p>
            </el-form-item>

            <el-empty v-if="!group.items.length" description="该分组暂无配置项" />
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="tabs-footer">
        <span class="footer-tip">
          当前分组：{{ activeGroupName }}，仅保存当前分组内的配置项
        </span>
        <div class="footer-actions">
          <el-button @click="handleResetGroup">恢复本页取值</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { getConfigGroups, getConfigGroup, updateConfigGroup, refreshConfigCache } from '@/api/config'

export default {
  name: 'AdminSettingsPage',
  data() {
    return {
      loading: false,
      saving: false,
      refreshing: false,
      activeGroup: 'system',
      groups: [],
      // 数值型配置需要 number 类型的 v-model，单独维护一份映射，提交时再转回字符串
      numericValues: {}
    }
  },
  computed: {
    currentGroup() {
      return this.groups.find((group) => group.groupCode === this.activeGroup) || { items: [] }
    },
    activeGroupName() {
      return this.currentGroup.groupName || '—'
    }
  },
  mounted() {
    this.loadAll()
  },
  methods: {
    loadAll() {
      this.loading = true
      getConfigGroups()
        .then((data) => {
          this.groups = (data || []).map((group) => ({
            ...group,
            items: (group.items || []).map((item) => ({
              ...item,
              // 记录原始值，用于判断哪些配置被改动（尤其是高危项）
              originValue: item.configValue
            }))
          }))
          this.syncNumericValues()
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    loadGroup(groupCode) {
      this.loading = true
      getConfigGroup(groupCode)
        .then((group) => {
          const index = this.groups.findIndex((item) => item.groupCode === group.groupCode)
          const next = {
            ...group,
            items: (group.items || []).map((item) => ({ ...item, originValue: item.configValue }))
          }
          if (index > -1) {
            this.$set(this.groups, index, next)
          } else {
            this.groups.push(next)
          }
          this.syncNumericValues()
        })
        .catch(() => {})
        .finally(() => {
          this.loading = false
        })
    },
    syncNumericValues() {
      const values = {}
      this.groups.forEach((group) => {
        (group.items || []).forEach((item) => {
          if (item.valueType === 'NUMBER') {
            const parsed = Number(item.configValue)
            values[item.configKey] = Number.isNaN(parsed) ? undefined : parsed
          }
        })
      })
      this.numericValues = values
    },
    handleTabClick() {
      // 切换分组时按需拉取该分组最新值，避免多个管理员同时修改时看到旧数据
      this.loadGroup(this.activeGroup)
    },
    handleResetGroup() {
      // 放弃本次编辑，回滚为加载时的原始值
      this.currentGroup.items.forEach((item) => {
        item.configValue = item.originValue
        if (item.valueType === 'NUMBER') {
          this.$set(this.numericValues, item.configKey, Number(item.originValue))
        }
      })
      this.$message.info('已恢复为本页加载时的取值')
    },
    handleRefreshCache() {
      this.refreshing = true
      refreshConfigCache()
        .then(() => {
          this.$message.success('后端配置缓存已刷新')
          this.loadGroup(this.activeGroup)
        })
        .catch(() => {})
        .finally(() => {
          this.refreshing = false
        })
    },
    /**
     * 表单提交前校验：数值范围必须合法（el-input-number 已有边界，这里再兜一层，防止清空后提交）
     */
    validateItems() {
      for (const item of this.currentGroup.items) {
        if (item.valueType === 'NUMBER') {
          const value = this.numericValues[item.configKey]
          if (value === undefined || value === null || Number.isNaN(value)) {
            this.$message.warning(`请填写「${item.configName}」`)
            return false
          }
          if (item.min !== null && item.min !== undefined && value < item.min) {
            this.$message.warning(`「${item.configName}」不能小于 ${item.min}`)
            return false
          }
          if (item.max !== null && item.max !== undefined && value > item.max) {
            this.$message.warning(`「${item.configName}」不能大于 ${item.max}`)
            return false
          }
        }
        if (item.valueType !== 'SWITCH' && (item.configValue === null || item.configValue === undefined || String(item.configValue).trim() === '')) {
          this.$message.warning(`「${item.configName}」不能为空`)
          return false
        }
      }
      return true
    },
    handleSave() {
      if (!this.currentGroup.items.length) {
        return
      }
      if (!this.validateItems()) {
        return
      }

      // 找出被修改的高危配置项，例如「系统维护模式」
      const changedDanger = this.currentGroup.items.filter(
        (item) => item.danger && String(this.numericValueOf(item)) !== String(item.originValue)
      )

      if (changedDanger.length) {
        const lines = changedDanger
          .map((item) => `${item.configName}：${item.originValue} → ${this.numericValueOf(item)}`)
          .join('\n')
        this.$confirm(`高危配置将被修改，确认继续吗？\n${lines}`, '高危配置确认', {
          type: 'warning',
          confirmButtonText: '确认修改',
          cancelButtonText: '取消',
          dangerouslyUseHTMLString: false
        })
          .then(() => this.submit())
          .catch(() => {})
        return
      }

      this.submit()
    },
    numericValueOf(item) {
      return item.valueType === 'NUMBER' ? this.numericValues[item.configKey] : item.configValue
    },
    submit() {
      const items = this.currentGroup.items.map((item) => ({
        configKey: item.configKey,
        configValue:
          item.valueType === 'NUMBER'
            ? String(this.numericValues[item.configKey])
            : String(item.configValue)
      }))

      this.saving = true
      updateConfigGroup(this.activeGroup, items)
        .then((changed) => {
          this.$message.success(
            changed > 0 ? `配置已保存，${changed} 项已生效` : '配置未发生变化'
          )
          this.loadGroup(this.activeGroup)
        })
        .catch(() => {})
        .finally(() => {
          this.saving = false
        })
    }
  }
}
</script>

<style lang="scss" scoped>
.page-header--flex {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.tabs-card {
  padding: 8px 22px 0;
}

.config-form {
  padding: 8px 0 4px;
}

.control-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.control-number {
  width: 180px;
}

.control-select {
  width: 220px;
}

.control-text {
  width: 360px;
}

.unit {
  font-size: 12.5px;
  color: $text-secondary;
}

.danger-tag {
  margin-left: 2px;
}

.config-key {
  font-size: 11.5px;
  color: #c9cdd4;
}

.item-desc {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.6;
  color: $text-secondary;
}

.tabs-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 4px 18px;
  border-top: 1px dashed $border-light;
}

.footer-tip {
  font-size: 12.5px;
  color: $text-secondary;
}

.footer-actions {
  display: flex;
  gap: 10px;
}

@media (max-width: 900px) {
  .control-text {
    width: 100%;
  }
}
</style>

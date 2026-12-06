<template>
  <main class="app-main">
    <transition name="route-fade" mode="out-in">
      <router-view :key="$route.fullPath" />
    </transition>
  </main>
</template>

<script>
export default {
  name: 'AppMain'
}
</script>

<style lang="scss" scoped>
.app-main {
  flex: 1;
  padding: 24px;
  min-width: 0;
}

@media (max-width: 768px) {
  .app-main {
    padding: 16px;
  }
}
</style>

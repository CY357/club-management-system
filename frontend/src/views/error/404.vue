<template>
  <div class="not-found">
    <div class="not-found__card">
      <p class="code">404</p>
      <h2 class="title">页面走丢了</h2>
      <p class="desc">你访问的页面不存在，或当前账号没有查看该页面的权限。</p>
      <div class="actions">
        <button type="button" class="btn btn--primary" @click="goHome">返回工作台</button>
        <button type="button" class="btn" @click="goBack">返回上一页</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NotFoundPage',
  methods: {
    goHome() {
      this.$router.replace('/dashboard')
    },
    goBack() {
      if (window.history.length > 1) {
        this.$router.back()
      } else {
        this.$router.replace('/dashboard')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
  background: radial-gradient(circle at 20% 20%, rgba(61, 90, 254, 0.12), transparent 55%),
    radial-gradient(circle at 80% 80%, rgba(0, 194, 168, 0.12), transparent 55%), $bg-page;
}

.not-found__card {
  width: 100%;
  max-width: 460px;
  padding: 44px 40px 40px;
  border-radius: $radius-lg;
  background: #fff;
  box-shadow: 0 24px 60px rgba(16, 26, 51, 0.1);
  text-align: center;
  animation: fade-up 0.4s $ease both;
}

.code {
  font-size: 78px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: 4px;
  background: linear-gradient(120deg, $primary, $accent);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.title {
  margin-top: 16px;
  font-size: 20px;
  font-weight: 600;
  color: $text-main;
}

.desc {
  margin-top: 10px;
  font-size: 13px;
  line-height: 1.8;
  color: $text-regular;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 28px;
}

.btn {
  height: 40px;
  padding: 0 22px;
  border: 1px solid $border-base;
  border-radius: 10px;
  background: #fff;
  color: $text-regular;
  font-family: inherit;
  font-size: 13.5px;
  cursor: pointer;
  transition: all 0.18s $ease;

  &:hover {
    border-color: rgba(61, 90, 254, 0.45);
    color: $primary;
  }
}

.btn--primary {
  border: none;
  background: linear-gradient(135deg, $primary, $primary-light);
  color: #fff;
  box-shadow: 0 10px 22px rgba(61, 90, 254, 0.26);

  &:hover {
    color: #fff;
    transform: translateY(-1px);
  }
}
</style>

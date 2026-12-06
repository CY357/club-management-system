const path = require('path')

/**
 * Vue CLI 5 配置
 * 开发端口 8081，/api 代理到后端 8080（后端接口本身带 /api 前缀，故不做 pathRewrite）
 */
module.exports = {
  publicPath: '/',
  outputDir: 'dist',
  assetsDir: 'static',
  lintOnSave: false,
  productionSourceMap: false,
  devServer: {
    port: 8081,
    open: false,
    // history 路由模式：直接访问/刷新 /admin/settings 这类深层路由时回退到 index.html
    // （生产环境需由 Nginx 配置 try_files $uri $uri/ /index.html）
    historyApiFallback: {
      disableDotRule: true
    },
    client: {
      overlay: {
        warnings: false,
        errors: true
      }
    },
    proxy: {
      '/api': {
        target: process.env.VUE_APP_PROXY_TARGET || 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  configureWebpack: {
    name: '高校社团活动报名管理系统',
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    },
    performance: {
      hints: false
    }
  },
  css: {
    loaderOptions: {
      scss: {
        // 全局注入设计变量，组件内可直接使用 $primary 等变量
        additionalData: '@use "~@/styles/variables.scss" as *;'
      }
    }
  }
}

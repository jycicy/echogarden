export default defineNuxtConfig({
  compatibilityDate: '2024-11-01',
  devtools: { enabled: true },
  modules: ['@nuxtjs/tailwindcss', '@nuxtjs/color-mode'],
  css: [
    '~/assets/css/main.css',
    'katex/dist/katex.min.css'
  ],
  colorMode: {
    classSuffix: ''
  },
  app: {
    head: {
      title: 'EchoGarden',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: '一个关于代码、设计和生活碎片的个人花园' }
      ],
      link: [
        { rel: 'preconnect', href: 'https://fonts.googleapis.com' },
        { rel: 'preconnect', href: 'https://fonts.gstatic.com', crossorigin: '' },
        { rel: 'stylesheet', href: 'https://fonts.googleapis.com/css2?family=Source+Serif+4:ital,opsz,wght@0,8..60,300;0,8..60,400;0,8..60,600;0,8..60,700;1,8..60,400&family=Noto+Serif+SC:wght@400;600;700&family=Inter:wght@400;500;600&family=JetBrains+Mono:wght@400;500&display=swap' }
      ]
    }
  },
  nitro: {
    devProxy: {
      '/api/images': {
        target: 'http://localhost:8080/api/images',
        changeOrigin: true
      },
      '/api/articles': {
        target: 'http://localhost:8080/api/articles',
        changeOrigin: true
      },
      '/api/chat': {
        target: 'http://localhost:8080/api/chat',
        changeOrigin: true
      },
      '/api/site': {
        target: 'http://localhost:8080/api/site',
        changeOrigin: true
      },
      '/api/admin': {
        target: 'http://localhost:8080/api/admin',
        changeOrigin: true
      },
      '/api/sync': {
        target: 'http://localhost:8080/api/sync',
        changeOrigin: true
      }
    }
  },
  runtimeConfig: {
    public: {
      apiBase: '/api'
    }
  }
})

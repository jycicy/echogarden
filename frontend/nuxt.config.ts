export default defineNuxtConfig({
  compatibilityDate: '2024-11-01',
  devtools: { enabled: process.env.NODE_ENV !== 'production' },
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
      // No webfont dependency: system font stack only (see main.css /
      // tailwind.config.ts), so first paint never waits on Google Fonts.
      link: [
        { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico', sizes: '48x48' },
        { rel: 'icon', type: 'image/svg+xml', href: '/favicon.svg' },
        { rel: 'apple-touch-icon', sizes: '180x180', href: '/apple-touch-icon.png' }
      ]
    }
  },
  routeRules: {
    '/api/**': {
      proxy: 'http://127.0.0.1:8080/api/**'
    }
  },
  runtimeConfig: {
    public: {
      apiBase: '/api'
    }
  }
})

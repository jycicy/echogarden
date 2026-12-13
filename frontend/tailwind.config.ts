import type { Config } from 'tailwindcss'

export default <Config>{
  darkMode: 'class',
  content: [
    './components/**/*.{js,vue,ts}',
    './layouts/**/*.vue',
    './pages/**/*.vue',
    './plugins/**/*.{js,ts}',
    './app.vue'
  ],
  theme: {
    extend: {
      colors: {
        bg: {
          DEFAULT: '#FAF8F5',
          elevated: '#FFFFFF',
          dark: '#141210',
          'dark-elevated': '#1E1C19'
        },
        txt: {
          DEFAULT: '#1A1613',
          secondary: '#7A7168',
          muted: '#B5A99A',
          'dark': '#F0ECE6',
          'dark-secondary': '#A89E91',
          'dark-muted': '#6B6058'
        },
        accent: {
          DEFAULT: '#5B7553',
          hover: '#4A6043',
          light: '#EDF2EB',
          dark: '#7A9A70',
          'dark-hover': '#8BAA82'
        },
        border: {
          DEFAULT: '#E8E2DA',
          dark: '#2A2723'
        }
      },
      boxShadow: {
        xs: '0 1px 2px 0 rgb(0 0 0 / 0.05)'
      },
      fontSize: {
        '3.5xl': ['2rem', { lineHeight: '2.35rem' }]
      },
      fontFamily: {
        // 系统字体栈（苹果 SF/苹方、Windows Segoe UI/雅黑、Android Noto Sans SC
        // 均为系统自带），不依赖 Google Fonts，国内加载不阻塞首屏
        sans: [
          'system-ui',
          '-apple-system',
          'BlinkMacSystemFont',
          '"Segoe UI"',
          '"PingFang SC"',
          '"Hiragino Sans GB"',
          '"Microsoft YaHei"',
          '"Noto Sans SC"',
          'sans-serif'
        ],
        // 历史类名兜底，不再渲染宋体
        serif: [
          'system-ui',
          '-apple-system',
          'BlinkMacSystemFont',
          '"Segoe UI"',
          '"PingFang SC"',
          '"Microsoft YaHei"',
          '"Noto Sans SC"',
          'sans-serif'
        ],
        mono: ['ui-monospace', 'SFMono-Regular', 'Menlo', 'Consolas', '"Liberation Mono"', 'monospace']
      }
    }
  },
  plugins: []
}

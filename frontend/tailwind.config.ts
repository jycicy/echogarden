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
        // 苹果 / Google 式高级简约无衬线：英文优先 Inter，中文落到苹方 / Noto Sans SC / 雅黑
        sans: [
          'Inter',
          '-apple-system',
          'BlinkMacSystemFont',
          '"SF Pro Text"',
          '"SF Pro Display"',
          '"PingFang SC"',
          '"Hiragino Sans GB"',
          '"Noto Sans SC"',
          '"Microsoft YaHei"',
          'sans-serif'
        ],
        // 历史类名兜底，不再渲染宋体
        serif: [
          'Inter',
          '-apple-system',
          'BlinkMacSystemFont',
          '"SF Pro Text"',
          '"PingFang SC"',
          '"Noto Sans SC"',
          '"Microsoft YaHei"',
          'sans-serif'
        ],
        mono: ['"SF Mono"', '"JetBrains Mono"', '"Fira Code"', 'monospace']
      }
    }
  },
  plugins: []
}

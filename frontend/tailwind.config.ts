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
          DEFAULT: '#F7F6F3',
          elevated: '#FFFFFF',
          dark: '#0C0C0E',
          'dark-elevated': '#16161A'
        },
        txt: {
          DEFAULT: '#141413',
          secondary: '#66645E',
          muted: '#9A968E',
          'dark': '#DFDDD7',
          'dark-secondary': '#A19E97',
          'dark-muted': '#6D6A64'
        },
        accent: {
          DEFAULT: '#334155',
          hover: '#1E293B',
          light: '#F1F5F9',
          dark: '#94A3B8',
          'dark-hover': '#CBD5E1'
        },
        border: {
          DEFAULT: '#E6E3DC',
          dark: '#25252C'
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

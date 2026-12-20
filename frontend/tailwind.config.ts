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
        // 本地自托管 Inter Variable + Noto Sans SC Variable (unicode-range 按需分片)，不依赖外部 CDN
        sans: [
          '"Inter Variable"',
          '"Inter"',
          '"Noto Sans SC Variable"',
          '"Noto Sans SC"',
          '"PingFang SC"',
          '"Hiragino Sans GB"',
          '"Microsoft YaHei"',
          'sans-serif'
        ],
        // 历史类名兜底，统一为无衬线
        serif: [
          '"Inter Variable"',
          '"Inter"',
          '"Noto Sans SC Variable"',
          '"Noto Sans SC"',
          '"PingFang SC"',
          '"Microsoft YaHei"',
          'sans-serif'
        ],
        mono: [
          'SFMono-Regular',
          'Menlo',
          'Consolas',
          'ui-monospace',
          '"Liberation Mono"',
          'monospace'
        ]
      }
    }
  },
  plugins: []
}

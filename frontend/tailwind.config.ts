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
        serif: ['"Source Serif 4"', 'Georgia', '"Noto Serif SC"', 'serif'],
        sans: [
          '-apple-system',
          'BlinkMacSystemFont',
          '"SF Pro Text"',
          '"SF Pro Display"',
          '"Microsoft YaHei"',
          '"Noto Sans SC"',
          '"Hiragino Sans GB"',
          'Inter',
          'sans-serif'
        ],
        mono: ['"SF Mono"', '"JetBrains Mono"', '"Fira Code"', 'monospace']
      }
    }
  },
  plugins: []
}

/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: [],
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
      fontFamily: {
        serif: ['"Source Serif 4"', 'Georgia', '"Noto Serif SC"', 'serif'],
        sans: ['Inter', '"Inter"', 'system-ui', 'sans-serif'],
        mono: ['"JetBrains Mono"', '"Fira Code"', 'monospace']
      },
      typography: {
        DEFAULT: {
          css: {
            '--tw-prose-body': '#1A1613',
            '--tw-prose-headings': '#1A1613',
            '--tw-prose-links': '#5B7553',
            '--tw-prose-bold': '#1A1613',
            '--tw-prose-code': '#1A1613',
            '--tw-prose-quotes': '#7A7168',
            '--tw-prose-quote-borders': '#5B7553'
          }
        }
      }
    }
  },
  plugins: []
}

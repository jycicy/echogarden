export function useThemeToggle() {
  const colorMode = useColorMode()
  const isDark = computed(() => colorMode.value === 'dark')

  const applyThemeSync = (nextTheme: 'light' | 'dark') => {
    const dark = nextTheme === 'dark'
    colorMode.preference = nextTheme
    if (dark) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
    // Synchronously repaint all live Canvas scenes BEFORE View Transition takes its snapshot
    window.dispatchEvent(new CustomEvent('echogarden:theme-sync', { detail: { dark } }))
  }

  const toggleTheme = (event?: MouseEvent) => {
    const nextTheme: 'light' | 'dark' =
      (colorMode.value === 'dark' || (import.meta.client && document.documentElement.classList.contains('dark')))
        ? 'light'
        : 'dark'

    const isAppearanceTransition =
      typeof document !== 'undefined' &&
      'startViewTransition' in document &&
      !window.matchMedia('(prefers-reduced-motion: reduce)').matches

    if (!isAppearanceTransition || !event) {
      if (import.meta.client) applyThemeSync(nextTheme)
      else colorMode.preference = nextTheme
      return
    }

    const x = event.clientX
    const y = event.clientY
    const endRadius = Math.hypot(
      Math.max(x, window.innerWidth - x),
      Math.max(y, window.innerHeight - y)
    )

    // @ts-ignore
    const transition = document.startViewTransition(async () => {
      // Freeze CSS transitions during the 1-frame snapshot capture so navbar/cards capture final theme cleanly
      document.documentElement.classList.add('theme-switching')
      applyThemeSync(nextTheme)
      await nextTick()
      // Force style flush so ::view-transition-new(root) captures final colors & freshly painted canvases
      void document.documentElement.offsetHeight
    })

    transition.ready.then(() => {
      document.documentElement.classList.remove('theme-switching')
      const clipPath = [
        `circle(0px at ${x}px ${y}px)`,
        `circle(${endRadius}px at ${x}px ${y}px)`
      ]

      document.documentElement.animate(
        { clipPath },
        {
          duration: 1050,
          easing: 'cubic-bezier(0.32, 0.08, 0.24, 1)',
          pseudoElement: '::view-transition-new(root)'
        }
      )
    }).catch(() => {
      document.documentElement.classList.remove('theme-switching')
    })

    transition.finished.finally(() => {
      document.documentElement.classList.remove('theme-switching')
      window.dispatchEvent(new CustomEvent('echogarden:theme-sync', { detail: { dark: nextTheme === 'dark' } }))
    })
  }

  return {
    isDark,
    toggleTheme
  }
}

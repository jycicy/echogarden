export function useThemeToggle() {
  const colorMode = useColorMode()
  const isDark = computed(() => colorMode.value === 'dark')

  const toggleTheme = (event?: MouseEvent) => {
    const isAppearanceTransition =
      typeof document !== 'undefined' &&
      'startViewTransition' in document &&
      !window.matchMedia('(prefers-reduced-motion: reduce)').matches

    if (!isAppearanceTransition || !event) {
      colorMode.preference = colorMode.value === 'dark' ? 'light' : 'dark'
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
      const nextTheme = colorMode.value === 'dark' ? 'light' : 'dark'
      colorMode.preference = nextTheme
      
      // Explicitly sync class on <html> to ensure the snapshot captures the state synchronously
      if (nextTheme === 'dark') {
        document.documentElement.classList.add('dark')
      } else {
        document.documentElement.classList.remove('dark')
      }
      
      await nextTick()
    })

    transition.ready.then(() => {
      const clipPath = [
        `circle(0px at ${x}px ${y}px)`,
        `circle(${endRadius}px at ${x}px ${y}px)`
      ]

      // In both directions, the new theme wave cleanly expands from the button outwards
      document.documentElement.animate(
        {
          clipPath
        },
        {
          duration: 1050,
          easing: 'cubic-bezier(0.32, 0.08, 0.24, 1)',
          pseudoElement: '::view-transition-new(root)'
        }
      )
    })
  }

  return {
    isDark,
    toggleTheme
  }
}

export function useReducedMotion() {
  const prefersReducedMotion = ref(false)
  let mediaQuery: MediaQueryList | null = null

  const update = () => {
    prefersReducedMotion.value = Boolean(mediaQuery?.matches)
  }

  onMounted(() => {
    mediaQuery = window.matchMedia('(prefers-reduced-motion: reduce)')
    update()
    mediaQuery.addEventListener?.('change', update)
  })

  onBeforeUnmount(() => {
    mediaQuery?.removeEventListener?.('change', update)
  })

  const scrollBehavior = computed<ScrollBehavior>(() =>
    prefersReducedMotion.value ? 'auto' : 'smooth'
  )

  return { prefersReducedMotion, scrollBehavior }
}

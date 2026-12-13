export default defineNuxtPlugin((nuxtApp) => {
  const isClient = import.meta.client
  if (isClient) {
    document.documentElement.classList.add('js-scroll-reveal')
  }
  const reducedMotion = isClient
    ? window.matchMedia('(prefers-reduced-motion: reduce)')
    : { matches: true }

  nuxtApp.vueApp.directive('scroll-reveal', {
    // SSR renders content visible; the client directive takes over after mount.
    getSSRProps() {
      return {}
    },
    mounted(el: HTMLElement, binding: { value?: number }) {
      const delay = typeof binding.value === 'number' ? binding.value : 0
      el.style.setProperty('--reveal-delay', `${Math.min(Math.max(delay, 0), 280)}ms`)
      el.classList.add('scroll-reveal')

      if (reducedMotion.matches || !('IntersectionObserver' in window)) {
        el.classList.add('is-revealed')
        return
      }

      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              entry.target.classList.add('is-revealed')
              observer.unobserve(entry.target)
            }
          }
        },
        { threshold: 0.12, rootMargin: '0px 0px -8% 0px' }
      )

      ;(el as HTMLElement & { __scrollRevealObserver?: IntersectionObserver }).__scrollRevealObserver = observer
      observer.observe(el)
    },
    unmounted(el: HTMLElement) {
      ;(el as HTMLElement & { __scrollRevealObserver?: IntersectionObserver }).__scrollRevealObserver?.disconnect()
    }
  })
})

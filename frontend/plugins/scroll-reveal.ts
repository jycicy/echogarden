export default defineNuxtPlugin((nuxtApp) => {
  const isClient = import.meta.client
  if (isClient) {
    document.documentElement.classList.add('js-scroll-reveal')
  }
  const reducedMotion = isClient
    ? window.matchMedia('(prefers-reduced-motion: reduce)')
    : { matches: true }

  // Single shared IntersectionObserver across all v-scroll-reveal elements.
  let sharedObserver: IntersectionObserver | null = null
  const getObserver = () => {
    if (!isClient || !('IntersectionObserver' in window)) return null
    if (!sharedObserver) {
      sharedObserver = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              entry.target.classList.add('is-revealed')
              sharedObserver?.unobserve(entry.target)
            }
          }
        },
        { threshold: 0.12, rootMargin: '0px 0px -8% 0px' }
      )
    }
    return sharedObserver
  }

  nuxtApp.vueApp.directive('scroll-reveal', {
    getSSRProps() {
      return {}
    },
    mounted(el: HTMLElement, binding: { value?: number }) {
      const delay = typeof binding.value === 'number' ? binding.value : 0
      el.style.setProperty('--reveal-delay', `${Math.min(Math.max(delay, 0), 280)}ms`)
      el.classList.add('scroll-reveal')

      const observer = getObserver()
      if (reducedMotion.matches || !observer) {
        el.classList.add('is-revealed')
        return
      }
      observer.observe(el)
    },
    unmounted(el: HTMLElement) {
      sharedObserver?.unobserve(el)
    }
  })
})

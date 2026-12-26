<template>
  <div>
    <!-- Apple Liquid Glass Floating Navigation Capsule -->
    <header class="fixed top-4 left-0 right-0 z-50 flex justify-center px-3 sm:px-4 pointer-events-none">
      <nav
        ref="navRef"
        class="liquid-glass-nav pointer-events-auto relative w-full max-w-6xl h-14 rounded-full px-3.5 sm:px-5 flex items-center justify-between gap-2"
        :class="{ 'is-scrolled': isScrolled }"
        @pointermove="handleNavPointerMove"
        @pointerleave="handleNavPointerLeave"
      >
        <!-- Clipped Optical Shell (keeps <nav> overflow-visible for dropdown popovers) -->
        <span class="liquid-glass-nav__optics pointer-events-none absolute inset-0 rounded-full overflow-hidden" aria-hidden="true">
          <span class="liquid-glass-nav__meniscus absolute inset-0 rounded-full"></span>
          <span class="liquid-glass-nav__caustic absolute inset-0 rounded-full"></span>
          <span class="liquid-glass-nav__rim absolute inset-0 rounded-full"></span>
        </span>

        <!-- Logo -->
        <NuxtLink to="/" class="relative z-10 flex items-center gap-2.5 group shrink-0 focus:outline-none" aria-label="EchoGarden 首页">
          <BrandMark :size="30" interactive />
          <div class="font-sans text-[15.5px] tracking-[-0.024em] flex items-baseline select-none">
            <span class="font-semibold text-txt dark:text-txt-dark">Echo</span><span class="font-normal text-txt-secondary dark:text-txt-dark-secondary group-hover:text-txt dark:group-hover:text-txt-dark transition-colors duration-200">Garden</span>
          </div>
        </NuxtLink>

        <!-- Desktop Center Nav Links (Recessed Liquid Glass Channel) -->
        <div class="relative z-10 hidden lg:flex items-center gap-0.5 liquid-tray p-1 rounded-full">
          <NuxtLink
            to="/"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/' ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            首页
          </NuxtLink>
          <NuxtLink
            to="/channel/dev"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/channel/dev' ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            开发调优
          </NuxtLink>
          <NuxtLink
            to="/channel/algo"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/channel/algo' ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            算法
          </NuxtLink>
          <NuxtLink
            to="/acg"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path.startsWith('/acg') ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            二次元
          </NuxtLink>

          <!-- Social Dropdown: 谈天说地 & 留言板 (Always-mounted GPU-composited Liquid Glass popover) -->
          <div class="relative" @mouseenter="handleSocialEnter" @mouseleave="handleSocialLeave" @focusin="handleSocialFocusIn" @focusout="handleSocialFocusOut" @keydown.esc.stop.prevent="closeSocialMenu">
            <button
              ref="socialMenuButtonRef"
              type="button"
              aria-haspopup="true"
              :aria-expanded="socialMenuOpen"
              aria-controls="social-menu"
              @click="toggleSocialMenu"
              class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast flex items-center gap-1 whitespace-nowrap cursor-pointer"
              :class="(route.path === '/moments' || route.path === '/guestbook') ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
            >
              <span>茶室·留言</span>
              <svg class="w-3 h-3 transition-transform duration-300 ease-[cubic-bezier(0.2,0.9,0.25,1)]" :class="{ 'rotate-180': socialMenuOpen }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><polyline points="6 9 12 15 18 9"/></svg>
            </button>

            <!-- Outer wrapper isolates horizontal centering from GPU transform -->
            <div
              class="absolute left-1/2 -translate-x-1/2 top-full pt-3 w-56 z-50"
              :class="socialMenuOpen ? 'pointer-events-auto' : 'pointer-events-none'"
            >
              <div
                id="social-menu"
                :aria-hidden="!socialMenuOpen"
                :class="{ 'is-open': socialMenuOpen }"
                @mouseleave="socialHoverIdx = -1"
                class="social-popover-card liquid-glass-popover rounded-2xl p-1.5"
              >
                <div class="relative flex flex-col">
                  <!-- Stripe / Linear style sliding hover highlight pill -->
                  <div
                    aria-hidden="true"
                    class="social-popover-indicator absolute inset-x-0 top-0 h-1/2 rounded-xl bg-white/65 dark:bg-white/[0.1] shadow-[inset_0_1px_0_rgba(255,255,255,0.8)] dark:shadow-[inset_0_1px_0_rgba(255,255,255,0.12)] pointer-events-none"
                    :style="{
                      opacity: socialHoverIdx >= 0 ? 1 : 0,
                      transform: `translate3d(0, ${Math.max(socialHoverIdx, 0) * 100}%, 0)`
                    }"
                  ></div>

                  <NuxtLink
                    to="/moments"
                    :tabindex="socialMenuOpen ? 0 : -1"
                    @mouseenter="socialHoverIdx = 0"
                    @focus="socialHoverIdx = 0"
                    @click="closeSocialMenuImmediate"
                    class="relative z-10 px-2.5 py-2.5 rounded-xl flex items-center gap-3 transition-colors text-txt dark:text-txt-dark"
                  >
                    <span class="w-8 h-8 rounded-lg flex items-center justify-center shrink-0 border border-white/70 dark:border-white/[0.1] bg-white/65 dark:bg-white/[0.06] shadow-[inset_0_1px_0_rgba(255,255,255,0.85)] dark:shadow-none text-txt-secondary dark:text-txt-dark-secondary">
                      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M17 8h1a4 4 0 1 1 0 8h-1" />
                        <path d="M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4Z" />
                        <line x1="6" y1="2" x2="6" y2="4" />
                        <line x1="10" y1="2" x2="10" y2="4" />
                        <line x1="14" y1="2" x2="14" y2="4" />
                      </svg>
                    </span>
                    <span class="flex flex-col min-w-0 leading-tight">
                      <span class="text-xs font-semibold flex items-center gap-1.5">
                        <span>谈天说地</span>
                        <span v-if="route.path === '/moments'" class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
                      </span>
                      <span class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-0.5 truncate">碎片与日常</span>
                    </span>
                  </NuxtLink>

                  <NuxtLink
                    to="/guestbook"
                    :tabindex="socialMenuOpen ? 0 : -1"
                    @mouseenter="socialHoverIdx = 1"
                    @focus="socialHoverIdx = 1"
                    @click="closeSocialMenuImmediate"
                    class="relative z-10 px-2.5 py-2.5 rounded-xl flex items-center gap-3 transition-colors text-txt dark:text-txt-dark"
                  >
                    <span class="w-8 h-8 rounded-lg flex items-center justify-center shrink-0 border border-white/70 dark:border-white/[0.1] bg-white/65 dark:bg-white/[0.06] shadow-[inset_0_1px_0_rgba(255,255,255,0.85)] dark:shadow-none text-txt-secondary dark:text-txt-dark-secondary">
                      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                      </svg>
                    </span>
                    <span class="flex flex-col min-w-0 leading-tight">
                      <span class="text-xs font-semibold flex items-center gap-1.5">
                        <span>留言板</span>
                        <span v-if="route.path === '/guestbook'" class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
                      </span>
                      <span class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-0.5 truncate">回声漫游墙</span>
                    </span>
                  </NuxtLink>
                </div>
              </div>
            </div>
          </div>

          <NuxtLink
            to="/chat"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full flex items-center gap-1.5 apple-spring-fast whitespace-nowrap"
            :class="route.path === '/chat' ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] opacity-75"></span>
            <span>AI</span>
          </NuxtLink>

          <NuxtLink
            to="/about"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/about' ? 'liquid-pill-active text-txt dark:text-txt-dark font-semibold' : 'liquid-pill-idle text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            关于我
          </NuxtLink>
        </div>

        <!-- Right: Command Palette, Theme Toggle, Auth, Mobile Menu -->
        <div class="relative z-10 flex items-center gap-1.5 sm:gap-2 shrink-0">
          <!-- Global Command Palette Trigger (⌘K / Ctrl K) -->
          <button
            type="button"
            @click="openCommandPalette"
            class="liquid-control h-8 px-2.5 rounded-full text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark inline-flex items-center gap-1.5 apple-spring-fast cursor-pointer"
            aria-label="打开全局搜索与命令面板"
            title="全局搜索与命令面板 (Ctrl/⌘ + K)"
          >
            <svg class="w-3.5 h-3.5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <circle cx="11" cy="11" r="8" />
              <line x1="21" y1="21" x2="16.65" y2="16.65" />
            </svg>
            <span class="hidden md:inline text-[11px] font-medium">搜索</span>
            <kbd class="hidden md:inline-flex kbd-cap !h-[1.1rem] !text-[9.5px] !px-1">{{ shortcutHint }}</kbd>
          </button>

          <!-- Dark mode toggle -->
          <button type="button"
            @click="toggleTheme($event)"
            class="liquid-icon-btn w-8 h-8 flex items-center justify-center rounded-full apple-spring-fast text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
            aria-label="Toggle dark mode"
            title="切换明暗主题"
          >
            <svg v-if="isDark" class="w-4 h-4 transform rotate-0 hover:rotate-45 transition-transform duration-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
            <svg v-else class="w-4 h-4 transform rotate-0 hover:-rotate-12 transition-transform duration-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>

          <!-- Auth Section -->
          <div v-if="isAuthenticated" class="relative" ref="userMenuRef">
            <button type="button"
              aria-haspopup="true"
              :aria-expanded="userMenuOpen"
              @click="userMenuOpen = !userMenuOpen"
              class="liquid-control flex items-center gap-2 pl-1.5 pr-2.5 py-1 rounded-full apple-spring-fast cursor-pointer"
            >
              <img
                :src="user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')"
                :alt="user?.displayName"
                class="w-6 h-6 rounded-full object-cover ring-1 ring-black/10 dark:ring-white/20"
                :class="{ 'pixel-crisp': (user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')).startsWith('/avatars/pixel-') }"
              />
              <span class="hidden sm:inline text-xs font-medium text-txt dark:text-txt-dark max-w-[80px] truncate">
                {{ user?.displayName || user?.username }}
              </span>
              <span v-if="isAdmin" class="hidden md:inline px-1.5 py-0.5 rounded text-[9px] font-mono bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold leading-none">ADMIN</span>
            </button>

            <div
              class="absolute right-0 top-full pt-3 w-48 z-50"
              :class="userMenuOpen ? 'pointer-events-auto' : 'pointer-events-none'"
            >
              <div
                :aria-hidden="!userMenuOpen"
                :class="{ 'is-open': userMenuOpen }"
                class="user-popover-card liquid-glass-popover rounded-2xl p-1.5 flex flex-col gap-0.5"
              >
                <div class="px-3 py-2 border-b border-black/[0.06] dark:border-white/[0.08] mb-0.5">
                  <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ user?.displayName }}</p>
                  <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">@{{ user?.username }}</p>
                </div>
                <NuxtLink
                  v-if="isAdmin"
                  to="/admin"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs font-semibold text-txt dark:text-txt-dark hover:bg-white/60 dark:hover:bg-white/[0.09] transition-colors flex items-center justify-between"
                >
                  <span>进入 EchoStudio 后台</span>
                  <span>→</span>
                </NuxtLink>
                <NuxtLink
                  to="/profile"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs text-txt dark:text-txt-dark hover:bg-white/60 dark:hover:bg-white/[0.08] transition-colors"
                >
                  个人资料设置
                </NuxtLink>
                <button
                  type="button"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="$emit('open-sponsor'); userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs text-left text-txt dark:text-txt-dark hover:bg-white/60 dark:hover:bg-white/[0.08] transition-colors cursor-pointer"
                >
                  赞赏博主
                </button>
                <button
                  type="button"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="handleLogout"
                  class="px-3 py-2 rounded-xl text-xs text-left text-red-500 hover:bg-red-500/10 transition-colors cursor-pointer"
                >
                  退出登录
                </button>
              </div>
            </div>
          </div>

          <div v-else class="flex items-center gap-1.5 pl-1.5 border-l border-black/[0.08] dark:border-white/[0.12]">
            <NuxtLink
              to="/login"
              class="liquid-icon-btn px-3 py-1.5 rounded-full text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast"
            >
              登录
            </NuxtLink>
            <NuxtLink
              to="/register"
              class="liquid-cta-btn hidden sm:inline-flex items-center justify-center px-3.5 py-1.5 rounded-full text-xs font-semibold active:scale-95 apple-spring-fast"
            >
              注册
            </NuxtLink>
          </div>

          <!-- Mobile Hamburger -->
          <button
            ref="mobileMenuButtonRef"
            type="button"
            @click="toggleMobileMenu"
            class="liquid-icon-btn lg:hidden w-8 h-8 flex items-center justify-center rounded-full text-txt-secondary dark:text-txt-dark-secondary cursor-pointer"
            :aria-label="mobileMenuOpen ? '关闭导航菜单' : '打开导航菜单'"
            :aria-expanded="mobileMenuOpen"
            aria-controls="mobile-menu"
          >
            <svg v-if="mobileMenuOpen" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
            <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg>
          </button>
        </div>
      </nav>
    </header>

    <!-- Mobile Dropdown Sheet -->
    <div
      v-if="mobileMenuOpen"
      class="fixed inset-0 z-30 bg-black/20 backdrop-blur-[2px] lg:hidden"
      aria-hidden="true"
      @click="closeMobileMenu"
    ></div>
    <Transition name="dropdown-fade">
      <div
        v-if="mobileMenuOpen"
        id="mobile-menu"
        ref="mobileMenuRef"
        class="fixed inset-x-4 top-20 z-40 lg:hidden rounded-3xl liquid-glass-popover p-4"
        @keydown.esc.stop.prevent="closeMobileMenu"
      >
        <div class="grid grid-cols-2 gap-2">
          <NuxtLink
            v-for="item in mobileLinks"
            :key="item.to"
            :to="item.to"
            @click="mobileMenuOpen = false"
            class="px-4 py-2.5 rounded-2xl text-xs font-medium flex items-center justify-between transition-colors"
            :class="isMobileLinkActive(item.to) ? 'bg-[#141413] text-[#FAF9F7] dark:bg-[#F4F3EF] dark:text-[#111113] font-semibold shadow-sm' : 'bg-white/45 dark:bg-white/[0.05] border border-white/50 dark:border-white/[0.08] text-txt dark:text-txt-dark'"
          >
            <span>{{ item.label }}</span>
            <span class="text-[10px] font-mono opacity-60">{{ item.tag }}</span>
          </NuxtLink>
        </div>
      </div>
    </Transition>

    <!-- Global Login / Register Modal -->
    <AuthModal />
  </div>
</template>

<script setup>
defineEmits(['open-sponsor'])
const route = useRoute()
const { isDark, toggleTheme } = useThemeToggle()
const { user, isAuthenticated, isAdmin, fetchMe, logout } = useAuth()
const { open: openCommandPalette } = useCommandPalette()
const { prefersReducedMotion } = useReducedMotion()

const isScrolled = ref(false)
const shortcutHint = ref('⌘K')
const socialMenuOpen = ref(false)
const socialHoverIdx = ref(-1)
const userMenuOpen = ref(false)
const mobileMenuOpen = ref(false)
const navRef = ref(null)
const userMenuRef = ref(null)
const socialMenuButtonRef = ref(null)
const mobileMenuButtonRef = ref(null)
const mobileMenuRef = ref(null)
let socialCloseTimer = null

// Imperative Liquid Glass cursor-tracking caustic sheen (0 Vue re-renders, cached rect)
let cachedNavRect = null
let cachedNavRectTs = 0
let navGlintRaf = 0
let pendingNavX = 0
let pendingNavY = 0

function handleNavPointerMove(e) {
  if (prefersReducedMotion.value || e.pointerType === 'touch' || !navRef.value) return
  const now = performance.now()
  if (!cachedNavRect || now - cachedNavRectTs > 300) {
    cachedNavRect = navRef.value.getBoundingClientRect()
    cachedNavRectTs = now
  }
  pendingNavX = e.clientX - cachedNavRect.left
  pendingNavY = e.clientY - cachedNavRect.top
  if (!navGlintRaf) {
    navGlintRaf = window.requestAnimationFrame(() => {
      navGlintRaf = 0
      const el = navRef.value
      if (!el) return
      el.style.setProperty('--nav-mx', `${pendingNavX.toFixed(0)}px`)
      el.style.setProperty('--nav-my', `${pendingNavY.toFixed(0)}px`)
      el.style.setProperty('--nav-glint', '1')
    })
  }
}

function handleNavPointerLeave() {
  cachedNavRect = null
  if (navRef.value) {
    navRef.value.style.setProperty('--nav-glint', '0')
  }
}

const mobileLinks = [
  { label: '首页', tag: 'Home', to: '/' },
  { label: '开发调优', tag: 'Dev', to: '/channel/dev' },
  { label: '算法笔记', tag: 'Algo', to: '/channel/algo' },
  { label: '二次元', tag: 'ACG', to: '/acg' },
  { label: '谈天说地', tag: 'Talk', to: '/moments' },
  { label: '留言板', tag: 'Wall', to: '/guestbook' },
  { label: 'AI 导师', tag: 'AI', to: '/chat' },
  { label: '关于我', tag: 'About', to: '/about' }
]

function isMobileLinkActive(to) {
  return to === '/' ? route.path === '/' : route.path.startsWith(to)
}

watch(() => route.fullPath, () => {
  mobileMenuOpen.value = false
  userMenuOpen.value = false
  closeSocialMenuImmediate()
})

function handleNavbarScroll() {
  isScrolled.value = window.scrollY > 24
}

onMounted(() => {
  fetchMe()
  if (import.meta.client) {
    const isApple = /Mac|iPhone|iPad|iPod/i.test(navigator.platform || navigator.userAgent || '')
    shortcutHint.value = isApple ? '⌘K' : 'Ctrl K'
    handleNavbarScroll()
    window.addEventListener('scroll', handleNavbarScroll, { passive: true })
    window.addEventListener('click', handleOutsideClick)
    window.addEventListener('keydown', handleGlobalKeydown)
  }
})

onBeforeUnmount(() => {
  clearSocialTimers()
  if (navGlintRaf) window.cancelAnimationFrame(navGlintRaf)
  if (import.meta.client) {
    window.removeEventListener('scroll', handleNavbarScroll)
    window.removeEventListener('click', handleOutsideClick)
    window.removeEventListener('keydown', handleGlobalKeydown)
  }
})

function clearSocialTimers() {
  if (socialCloseTimer) {
    clearTimeout(socialCloseTimer)
    socialCloseTimer = null
  }
}

function handleSocialEnter() {
  clearSocialTimers()
  socialMenuOpen.value = true
}

function handleSocialLeave() {
  clearSocialTimers()
  socialHoverIdx.value = -1
  socialCloseTimer = setTimeout(() => {
    socialMenuOpen.value = false
    socialCloseTimer = null
  }, 180)
}

function toggleSocialMenu() {
  clearSocialTimers()
  socialMenuOpen.value = !socialMenuOpen.value
  if (!socialMenuOpen.value) {
    socialHoverIdx.value = -1
  }
}

function handleSocialFocusIn() {
  clearSocialTimers()
  socialMenuOpen.value = true
}

function closeSocialMenuImmediate() {
  clearSocialTimers()
  socialHoverIdx.value = -1
  socialMenuOpen.value = false
}

function handleSocialFocusOut(event) {
  if (!event.currentTarget.contains(event.relatedTarget)) {
    clearSocialTimers()
    socialHoverIdx.value = -1
    socialMenuOpen.value = false
  }
}

function closeSocialMenu() {
  clearSocialTimers()
  socialHoverIdx.value = -1
  socialMenuOpen.value = false
  socialMenuButtonRef.value?.focus()
}

async function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value
  if (mobileMenuOpen.value) {
    await nextTick()
    mobileMenuRef.value?.querySelector('a')?.focus()
  }
}

function closeMobileMenu() {
  mobileMenuOpen.value = false
  mobileMenuButtonRef.value?.focus()
}

function handleGlobalKeydown(event) {
  if (event.key !== 'Escape') return
  if (mobileMenuOpen.value) closeMobileMenu()
  else if (socialMenuOpen.value) closeSocialMenu()
  else if (userMenuOpen.value) userMenuOpen.value = false
}

function handleOutsideClick(e) {
  if (userMenuRef.value && !userMenuRef.value.contains(e.target)) {
    userMenuOpen.value = false
  }
}

function handleLogout() {
  userMenuOpen.value = false
  logout()
}
</script>

<style>
/* ==========================================================================
   APPLE LIQUID GLASS OPTICAL NAVIGATION CAPSULE (Unscoped so .dark cascades cleanly)
   Calibrated for both Light (#F7F6F3) & Dark (#0C0C0E)
   ========================================================================== */
.liquid-glass-nav {
  --nav-mx: 50%;
  --nav-my: 50%;
  --nav-glint: 0;
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.72) 0%,
    rgba(255, 255, 255, 0.44) 50%,
    rgba(255, 255, 255, 0.58) 100%
  );
  backdrop-filter: blur(18px) saturate(200%) brightness(1.03);
  -webkit-backdrop-filter: blur(18px) saturate(200%) brightness(1.03);
  border: 1px solid rgba(20, 20, 19, 0.09);
  box-shadow:
    0 12px 32px -12px rgba(20, 20, 19, 0.14),
    0 2px 6px -1px rgba(20, 20, 19, 0.05),
    inset 0 1.5px 0 rgba(255, 255, 255, 0.98),
    inset 0 -1.5px 2px rgba(255, 255, 255, 0.55),
    inset 0 0 0 1px rgba(255, 255, 255, 0.52);
  transition:
    background 0.38s cubic-bezier(0.16, 1, 0.3, 1),
    box-shadow 0.38s cubic-bezier(0.16, 1, 0.3, 1),
    border-color 0.38s cubic-bezier(0.16, 1, 0.3, 1);
}

.liquid-glass-nav.is-scrolled {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.84) 0%,
    rgba(255, 255, 255, 0.62) 50%,
    rgba(255, 255, 255, 0.74) 100%
  );
  border-color: rgba(20, 20, 19, 0.12);
  box-shadow:
    0 20px 48px -14px rgba(20, 20, 19, 0.19),
    0 4px 12px -2px rgba(20, 20, 19, 0.07),
    inset 0 1.5px 0 rgba(255, 255, 255, 1),
    inset 0 -1.5px 3px rgba(255, 255, 255, 0.62),
    inset 0 0 0 1px rgba(255, 255, 255, 0.65);
}

.dark .liquid-glass-nav {
  background: linear-gradient(
    180deg,
    rgba(36, 36, 44, 0.62) 0%,
    rgba(16, 16, 22, 0.48) 52%,
    rgba(24, 24, 32, 0.56) 100%
  );
  backdrop-filter: blur(18px) saturate(190%) brightness(1.06);
  -webkit-backdrop-filter: blur(18px) saturate(190%) brightness(1.06);
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow:
    0 16px 40px -12px rgba(0, 0, 0, 0.68),
    0 2px 8px -2px rgba(0, 0, 0, 0.45),
    0 0 0 0.5px rgba(0, 0, 0, 0.55),
    inset 0 1.5px 0 rgba(255, 255, 255, 0.24),
    inset 0 -1px 2px rgba(255, 255, 255, 0.06),
    inset 0 0 18px rgba(255, 255, 255, 0.035);
}

.dark .liquid-glass-nav.is-scrolled {
  background: linear-gradient(
    180deg,
    rgba(32, 32, 40, 0.80) 0%,
    rgba(15, 15, 21, 0.66) 52%,
    rgba(22, 22, 30, 0.74) 100%
  );
  border-color: rgba(255, 255, 255, 0.20);
  box-shadow:
    0 24px 54px -14px rgba(0, 0, 0, 0.82),
    0 4px 14px -2px rgba(0, 0, 0, 0.58),
    inset 0 1.5px 0 rgba(255, 255, 255, 0.28),
    inset 0 -1px 2px rgba(255, 255, 255, 0.08),
    inset 0 0 22px rgba(255, 255, 255, 0.05);
}

/* Convex upper liquid meniscus gloss */
.liquid-glass-nav__meniscus {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.56) 0%,
    rgba(255, 255, 255, 0.14) 44%,
    transparent 52%
  );
}

.dark .liquid-glass-nav__meniscus {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.12) 0%,
    rgba(255, 255, 255, 0.025) 44%,
    transparent 54%
  );
}

/* Pointer-tracking refractive caustic highlight */
.liquid-glass-nav__caustic {
  opacity: var(--nav-glint);
  transition: opacity 0.35s ease;
  background: radial-gradient(
    220px 68px at var(--nav-mx) var(--nav-my),
    rgba(255, 255, 255, 0.72) 0%,
    rgba(217, 119, 87, 0.06) 35%,
    rgba(99, 102, 241, 0.055) 58%,
    transparent 78%
  );
}

.dark .liquid-glass-nav__caustic {
  background: radial-gradient(
    220px 68px at var(--nav-mx) var(--nav-my),
    rgba(255, 255, 255, 0.15) 0%,
    rgba(139, 147, 248, 0.10) 38%,
    rgba(86, 204, 242, 0.06) 60%,
    transparent 78%
  );
}

/* Prismatic specular hairline rim mask */
.liquid-glass-nav__rim {
  padding: 1px;
  background: linear-gradient(
    115deg,
    rgba(255, 255, 255, 0.96) 0%,
    rgba(20, 20, 19, 0.06) 28%,
    rgba(99, 102, 241, 0.18) 52%,
    rgba(217, 119, 87, 0.15) 74%,
    rgba(255, 255, 255, 0.90) 100%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  opacity: 0.78;
}

.dark .liquid-glass-nav__rim {
  background: linear-gradient(
    115deg,
    rgba(255, 255, 255, 0.38) 0%,
    rgba(255, 255, 255, 0.07) 28%,
    rgba(139, 147, 248, 0.24) 52%,
    rgba(86, 204, 242, 0.18) 74%,
    rgba(255, 255, 255, 0.30) 100%
  );
  opacity: 0.65;
}

/* Recessed center liquid channel */
.liquid-tray {
  background: rgba(20, 20, 19, 0.05);
  border: 1px solid rgba(20, 20, 19, 0.06);
  box-shadow:
    inset 0 1px 2.5px rgba(20, 20, 19, 0.06),
    0 1px 0 rgba(255, 255, 255, 0.72);
}

.dark .liquid-tray {
  background: rgba(0, 0, 0, 0.32);
  border: 1px solid rgba(255, 255, 255, 0.09);
  box-shadow:
    inset 0 1px 3px rgba(0, 0, 0, 0.52),
    0 1px 0 rgba(255, 255, 255, 0.06);
}

/* Active liquid water-droplet pill */
.liquid-pill-active {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.98) 0%,
    rgba(255, 255, 255, 0.86) 100%
  );
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow:
    0 3px 10px -3px rgba(20, 20, 19, 0.16),
    0 1px 2px rgba(20, 20, 19, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 1);
}

.dark .liquid-pill-active {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.20) 0%,
    rgba(255, 255, 255, 0.10) 100%
  );
  border: 1px solid rgba(255, 255, 255, 0.22);
  box-shadow:
    0 4px 12px -3px rgba(0, 0, 0, 0.55),
    inset 0 1px 0 rgba(255, 255, 255, 0.28);
  color: #F4F3EF;
}

.liquid-pill-idle {
  border: 1px solid transparent;
}

.liquid-pill-idle:hover {
  background: rgba(255, 255, 255, 0.62);
  border-color: rgba(20, 20, 19, 0.06);
}

.dark .liquid-pill-idle:hover {
  background: rgba(255, 255, 255, 0.09);
  border-color: rgba(255, 255, 255, 0.12);
}

/* Primary CTA Button (Register): Tactile Obsidian Glass in Light / Pearl Glass in Dark */
.liquid-cta-btn {
  background: linear-gradient(180deg, #2A2A2D 0%, #141413 100%);
  color: #FAF9F7;
  border: 1px solid rgba(20, 20, 19, 0.85);
  box-shadow:
    0 6px 16px -6px rgba(20, 20, 19, 0.45),
    0 1px 2px rgba(20, 20, 19, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.24);
}

.liquid-cta-btn:hover {
  background: linear-gradient(180deg, #343438 0%, #1B1B1D 100%);
  box-shadow:
    0 8px 20px -6px rgba(20, 20, 19, 0.52),
    inset 0 1px 0 rgba(255, 255, 255, 0.30);
}

.dark .liquid-cta-btn {
  background: linear-gradient(180deg, #FFFFFF 0%, #E7E5DF 100%);
  color: #111113;
  border: 1px solid rgba(255, 255, 255, 0.85);
  box-shadow:
    0 6px 18px -6px rgba(0, 0, 0, 0.68),
    0 0 12px -4px rgba(255, 255, 255, 0.22),
    inset 0 1px 0 rgba(255, 255, 255, 1);
}

.dark .liquid-cta-btn:hover {
  background: linear-gradient(180deg, #FFFFFF 0%, #F2F0EB 100%);
  box-shadow:
    0 8px 22px -6px rgba(0, 0, 0, 0.72),
    0 0 16px -3px rgba(255, 255, 255, 0.30),
    inset 0 1px 0 rgba(255, 255, 255, 1);
}

/* Secondary liquid glass pill controls (Search / User pill) */
.liquid-control {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.78) 0%,
    rgba(255, 255, 255, 0.50) 100%
  );
  border: 1px solid rgba(20, 20, 19, 0.09);
  box-shadow:
    0 2px 8px -3px rgba(20, 20, 19, 0.10),
    inset 0 1px 0 rgba(255, 255, 255, 0.96);
}

.liquid-control:hover {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.94) 0%,
    rgba(255, 255, 255, 0.72) 100%
  );
  border-color: rgba(20, 20, 19, 0.14);
}

.dark .liquid-control {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.11) 0%,
    rgba(255, 255, 255, 0.05) 100%
  );
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow:
    0 2px 10px -3px rgba(0, 0, 0, 0.48),
    inset 0 1px 0 rgba(255, 255, 255, 0.18);
}

.dark .liquid-control:hover {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.17) 0%,
    rgba(255, 255, 255, 0.09) 100%
  );
  border-color: rgba(255, 255, 255, 0.22);
}

.liquid-icon-btn:hover {
  background: rgba(20, 20, 19, 0.055);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.75);
}

.dark .liquid-icon-btn:hover {
  background: rgba(255, 255, 255, 0.11);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.16);
}

/* Liquid Glass Popovers & Mobile Sheet (higher legibility density with crisp outer hairline) */
.liquid-glass-popover {
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.88) 0%,
    rgba(255, 255, 255, 0.74) 55%,
    rgba(255, 255, 255, 0.82) 100%
  );
  backdrop-filter: blur(20px) saturate(200%) brightness(1.03);
  -webkit-backdrop-filter: blur(20px) saturate(200%) brightness(1.03);
  border: 1px solid rgba(20, 20, 19, 0.09);
  box-shadow:
    0 24px 54px -14px rgba(20, 20, 19, 0.22),
    inset 0 1.5px 0 rgba(255, 255, 255, 0.98),
    inset 0 -1px 2px rgba(255, 255, 255, 0.5),
    inset 0 0 0 1px rgba(255, 255, 255, 0.6);
}

.dark .liquid-glass-popover {
  background: linear-gradient(
    180deg,
    rgba(30, 30, 38, 0.88) 0%,
    rgba(16, 16, 22, 0.82) 58%,
    rgba(22, 22, 30, 0.85) 100%
  );
  backdrop-filter: blur(20px) saturate(190%) brightness(1.05);
  -webkit-backdrop-filter: blur(20px) saturate(190%) brightness(1.05);
  border: 1px solid rgba(255, 255, 255, 0.16);
  box-shadow:
    0 26px 60px -14px rgba(0, 0, 0, 0.80),
    0 0 0 0.5px rgba(0, 0, 0, 0.55),
    inset 0 1.5px 0 rgba(255, 255, 255, 0.24),
    inset 0 -1px 2px rgba(255, 255, 255, 0.06);
}
</style>

<style scoped>

/* GPU-composited always-mounted popover (Apple / Stripe / Linear pattern) */
.social-popover-card {
  transform-origin: top center;
  opacity: 0;
  transform: translate3d(0, -6px, 0) scale(0.96);
  visibility: hidden;
  pointer-events: none;
  will-change: transform, opacity;
  transition:
    transform 0.2s cubic-bezier(0.4, 0, 0.2, 1),
    opacity 0.16s cubic-bezier(0.4, 0, 0.2, 1),
    visibility 0s linear 0.2s;
}

.social-popover-card.is-open {
  opacity: 1;
  transform: translate3d(0, 0, 0) scale(1);
  visibility: visible;
  pointer-events: auto;
  transition:
    transform 0.32s cubic-bezier(0.2, 0.9, 0.25, 1),
    opacity 0.22s cubic-bezier(0.2, 0.9, 0.25, 1),
    visibility 0s linear 0s;
}

.social-popover-indicator {
  will-change: transform, opacity;
  transition:
    transform 0.24s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.18s ease;
}

.user-popover-card {
  transform-origin: top right;
  opacity: 0;
  transform: translate3d(0, -6px, 0) scale(0.96);
  visibility: hidden;
  pointer-events: none;
  will-change: transform, opacity;
  transition:
    transform 0.2s cubic-bezier(0.4, 0, 0.2, 1),
    opacity 0.16s cubic-bezier(0.4, 0, 0.2, 1),
    visibility 0s linear 0.2s;
}

.user-popover-card.is-open {
  opacity: 1;
  transform: translate3d(0, 0, 0) scale(1);
  visibility: visible;
  pointer-events: auto;
  transition:
    transform 0.3s cubic-bezier(0.2, 0.9, 0.25, 1),
    opacity 0.2s cubic-bezier(0.2, 0.9, 0.25, 1),
    visibility 0s linear 0s;
}

.dropdown-fade-enter-active {
  transform-origin: top right;
  transition:
    opacity 0.32s cubic-bezier(0.22, 1, 0.36, 1),
    transform 0.32s cubic-bezier(0.22, 1, 0.36, 1);
}

.dropdown-fade-leave-active {
  transform-origin: top right;
  transition:
    opacity 0.2s cubic-bezier(0.32, 0, 0.67, 0),
    transform 0.2s cubic-bezier(0.32, 0, 0.67, 0);
}

.dropdown-fade-enter-from,
.dropdown-fade-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.96);
}

@media (prefers-reduced-motion: reduce) {
  .social-popover-card,
  .social-popover-card.is-open,
  .user-popover-card,
  .user-popover-card.is-open,
  .social-popover-indicator,
  .dropdown-fade-enter-active,
  .dropdown-fade-leave-active {
    transition: opacity 0.14s ease;
  }

  .social-popover-card,
  .user-popover-card {
    transform: none;
  }

  .dropdown-fade-enter-from,
  .dropdown-fade-leave-to {
    transform: none;
  }

  .liquid-glass-nav__caustic {
    display: none;
  }
}
</style>

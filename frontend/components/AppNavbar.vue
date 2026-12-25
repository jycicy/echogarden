<template>
  <div>
    <!-- Apple-style Floating Island Navigation Capsule -->
    <header class="fixed top-4 left-0 right-0 z-50 flex justify-center px-3 sm:px-4 pointer-events-none">
      <nav
        class="pointer-events-auto w-full max-w-6xl h-14 rounded-full apple-glass px-3.5 sm:px-5 flex items-center justify-between gap-2 apple-spring"
        :class="isScrolled ? 'shadow-[0_18px_44px_-12px_rgba(20,20,19,0.16)] dark:shadow-[0_20px_48px_-12px_rgba(0,0,0,0.68)] border-black/[0.08] dark:border-white/[0.14]' : ''"
      >
        <!-- Logo -->
        <NuxtLink to="/" class="flex items-center gap-2.5 group shrink-0 focus:outline-none" aria-label="EchoGarden 首页">
          <BrandMark :size="30" interactive />
          <div class="font-sans text-[15.5px] tracking-[-0.024em] flex items-baseline select-none">
            <span class="font-semibold text-txt dark:text-txt-dark">Echo</span><span class="font-normal text-txt-secondary dark:text-txt-dark-secondary group-hover:text-txt dark:group-hover:text-txt-dark transition-colors duration-200">Garden</span>
          </div>
        </NuxtLink>

        <!-- Desktop Center Nav Links -->
        <div class="hidden lg:flex items-center gap-0.5 bg-black/[0.03] dark:bg-white/[0.04] p-1 rounded-full border border-black/[0.04] dark:border-white/[0.04]">
          <NuxtLink
            to="/"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            首页
          </NuxtLink>
          <NuxtLink
            to="/channel/dev"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/channel/dev' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            开发调优
          </NuxtLink>
          <NuxtLink
            to="/channel/algo"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/channel/algo' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            算法
          </NuxtLink>
          <NuxtLink
            to="/acg"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path.startsWith('/acg') ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            二次元
          </NuxtLink>

          <!-- Social Dropdown: 谈天说地 & 留言板 (Always-mounted GPU-composited popover) -->
          <div class="relative" @mouseenter="handleSocialEnter" @mouseleave="handleSocialLeave" @focusin="handleSocialFocusIn" @focusout="handleSocialFocusOut" @keydown.esc.stop.prevent="closeSocialMenu">
            <button
              ref="socialMenuButtonRef"
              type="button"
              aria-haspopup="true"
              :aria-expanded="socialMenuOpen"
              aria-controls="social-menu"
              @click="toggleSocialMenu"
              class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast flex items-center gap-1 whitespace-nowrap cursor-pointer"
              :class="(route.path === '/moments' || route.path === '/guestbook') ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
            >
              <span>茶室·留言</span>
              <svg class="w-3 h-3 transition-transform duration-300 ease-[cubic-bezier(0.2,0.9,0.25,1)]" :class="{ 'rotate-180': socialMenuOpen }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><polyline points="6 9 12 15 18 9"/></svg>
            </button>

            <!-- Outer wrapper isolates horizontal centering from GPU transform -->
            <div
              class="absolute left-1/2 -translate-x-1/2 top-full pt-2.5 w-56 z-50"
              :class="socialMenuOpen ? 'pointer-events-auto' : 'pointer-events-none'"
            >
              <div
                id="social-menu"
                :aria-hidden="!socialMenuOpen"
                :class="{ 'is-open': socialMenuOpen }"
                @mouseleave="socialHoverIdx = -1"
                class="social-popover-card rounded-2xl apple-glass p-1.5 shadow-[0_20px_46px_-14px_rgba(0,0,0,0.24)] border border-white/60 dark:border-white/10"
              >
                <div class="relative flex flex-col">
                  <!-- Stripe / Linear style sliding hover highlight pill -->
                  <div
                    aria-hidden="true"
                    class="social-popover-indicator absolute inset-x-0 top-0 h-1/2 rounded-xl bg-black/[0.045] dark:bg-white/[0.08] pointer-events-none"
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
                    <span class="w-8 h-8 rounded-lg flex items-center justify-center shrink-0 border border-black/[0.06] dark:border-white/[0.08] bg-white/75 dark:bg-white/[0.05] text-txt-secondary dark:text-txt-dark-secondary">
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
                    <span class="w-8 h-8 rounded-lg flex items-center justify-center shrink-0 border border-black/[0.06] dark:border-white/[0.08] bg-white/75 dark:bg-white/[0.05] text-txt-secondary dark:text-txt-dark-secondary">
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
            :class="route.path === '/chat' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] opacity-75"></span>
            <span>AI</span>
          </NuxtLink>

          <NuxtLink
            to="/about"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast whitespace-nowrap"
            :class="route.path === '/about' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            关于我
          </NuxtLink>
        </div>

        <!-- Right: Command Palette, Theme Toggle, Auth, Mobile Menu -->
        <div class="flex items-center gap-1.5 sm:gap-2 shrink-0">
          <!-- Global Command Palette Trigger (⌘K / Ctrl K) -->
          <button
            type="button"
            @click="openCommandPalette"
            class="h-8 px-2.5 rounded-full border border-black/[0.07] dark:border-white/[0.1] bg-black/[0.025] dark:bg-white/[0.04] hover:bg-black/[0.05] dark:hover:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark inline-flex items-center gap-1.5 apple-spring-fast cursor-pointer"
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
            class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-black/[0.04] dark:hover:bg-white/[0.08] apple-spring-fast text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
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
              class="flex items-center gap-2 pl-2 pr-2.5 py-1 rounded-full border border-border/60 dark:border-border-dark/60 hover:border-accent/50 dark:hover:border-accent-dark/50 bg-white/50 dark:bg-white/[0.04] apple-spring-fast cursor-pointer"
            >
              <img
                :src="user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')"
                :alt="user?.displayName"
                class="w-6 h-6 rounded-full object-cover ring-1 ring-black/10 dark:ring-white/15"
                :class="{ 'pixel-crisp': (user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')).startsWith('/avatars/pixel-') }"
              />
              <span class="hidden sm:inline text-xs font-medium text-txt dark:text-txt-dark max-w-[80px] truncate">
                {{ user?.displayName || user?.username }}
              </span>
              <span v-if="isAdmin" class="hidden md:inline px-1.5 py-0.2 rounded text-[9px] font-mono bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold">ADMIN</span>
            </button>

            <div
              class="absolute right-0 top-full pt-2.5 w-48 z-50"
              :class="userMenuOpen ? 'pointer-events-auto' : 'pointer-events-none'"
            >
              <div
                :aria-hidden="!userMenuOpen"
                :class="{ 'is-open': userMenuOpen }"
                class="user-popover-card rounded-2xl apple-glass p-1.5 shadow-[0_20px_46px_-14px_rgba(0,0,0,0.24)] border border-white/60 dark:border-white/10 flex flex-col gap-0.5"
              >
                <div class="px-3 py-2 border-b border-border/40 dark:border-border-dark/40 mb-0.5">
                  <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ user?.displayName }}</p>
                  <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">@{{ user?.username }}</p>
                </div>
                <NuxtLink
                  v-if="isAdmin"
                  to="/admin"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs font-semibold text-txt dark:text-txt-dark hover:bg-black/[0.045] dark:hover:bg-white/[0.07] transition-colors flex items-center justify-between"
                >
                  <span>进入 EchoStudio 后台</span>
                  <span>→</span>
                </NuxtLink>
                <NuxtLink
                  to="/profile"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors"
                >
                  个人资料设置
                </NuxtLink>
                <button
                  type="button"
                  :tabindex="userMenuOpen ? 0 : -1"
                  @click="$emit('open-sponsor'); userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs text-left text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors cursor-pointer"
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

          <div v-else class="flex items-center gap-1.5 pl-1 border-l border-border/40 dark:border-border-dark/40">
            <NuxtLink
              to="/login"
              class="px-3 py-1.5 rounded-full text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] apple-spring-fast"
            >
              登录
            </NuxtLink>
            <NuxtLink
              to="/register"
              class="hidden sm:inline-flex px-3.5 py-1.5 rounded-full text-xs font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] hover:opacity-90 active:scale-95 apple-spring-fast shadow-xs"
            >
              注册
            </NuxtLink>
          </div>

          <!-- Mobile Hamburger -->
          <button
            ref="mobileMenuButtonRef"
            type="button"
            @click="toggleMobileMenu"
            class="lg:hidden w-8 h-8 flex items-center justify-center rounded-full hover:bg-black/[0.04] dark:hover:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary cursor-pointer"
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
      class="fixed inset-0 z-30 bg-black/20 backdrop-blur-[1px] lg:hidden"
      aria-hidden="true"
      @click="closeMobileMenu"
    ></div>
    <Transition name="dropdown-fade">
      <div
        v-if="mobileMenuOpen"
        id="mobile-menu"
        ref="mobileMenuRef"
        class="fixed inset-x-4 top-20 z-40 lg:hidden rounded-3xl apple-glass p-4 shadow-2xl border border-white/60 dark:border-white/10"
        @keydown.esc.stop.prevent="closeMobileMenu"
      >
        <div class="grid grid-cols-2 gap-2">
          <NuxtLink
            v-for="item in mobileLinks"
            :key="item.to"
            :to="item.to"
            @click="mobileMenuOpen = false"
            class="px-4 py-2.5 rounded-2xl text-xs font-medium flex items-center justify-between transition-colors"
            :class="isMobileLinkActive(item.to) ? 'bg-[#141413] text-[#FAF9F7] dark:bg-[#F4F3EF] dark:text-[#111113] font-semibold' : 'bg-black/[0.02] dark:bg-white/[0.03] text-txt dark:text-txt-dark'"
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

const isScrolled = ref(false)
const shortcutHint = ref('⌘K')
const socialMenuOpen = ref(false)
const socialHoverIdx = ref(-1)
const userMenuOpen = ref(false)
const mobileMenuOpen = ref(false)
const userMenuRef = ref(null)
const socialMenuButtonRef = ref(null)
const mobileMenuButtonRef = ref(null)
const mobileMenuRef = ref(null)
let socialCloseTimer = null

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
}
</style>

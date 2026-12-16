<template>
  <div>
    <!-- Apple-style Floating Island Navigation Capsule -->
    <header class="fixed top-4 left-0 right-0 z-50 flex justify-center px-3 sm:px-4 pointer-events-none">
      <nav class="pointer-events-auto w-full max-w-6xl h-14 rounded-full apple-glass px-3.5 sm:px-5 flex items-center justify-between gap-2 apple-spring">
        <!-- Logo -->
        <NuxtLink to="/" class="flex items-center gap-2.5 group shrink-0">
          <div class="w-7 h-7 rounded-full border border-border/75 dark:border-border-dark/80 bg-white/80 dark:bg-white/[0.06] flex items-center justify-center text-txt dark:text-txt-dark group-hover:scale-110 apple-spring-fast shadow-xs">
            <svg width="15" height="15" viewBox="0 0 28 28" fill="none" aria-hidden="true">
              <circle cx="14" cy="14" r="11" stroke="currentColor" stroke-width="1.35" stroke-opacity="0.28" />
              <circle cx="14" cy="14" r="7" stroke="currentColor" stroke-width="1.5" stroke-opacity="0.68" stroke-dasharray="16 8" />
              <circle cx="14" cy="14" r="2.6" fill="currentColor" />
            </svg>
          </div>
          <div class="font-sans text-[15px] font-semibold tracking-tight text-txt dark:text-txt-dark flex items-center">
            <span>Echo</span><span class="font-medium text-txt-secondary dark:text-txt-dark-secondary">Garden</span>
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
            :class="route.path === '/acg' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            二次元
          </NuxtLink>

          <!-- Social Dropdown: 谈天说地 & 留言板 -->
          <div class="relative" @mouseenter="socialMenuOpen = true" @mouseleave="socialMenuOpen = false" @focusin="socialMenuOpen = true" @focusout="handleSocialFocusOut" @keydown.esc.stop.prevent="closeSocialMenu">
            <button
              ref="socialMenuButtonRef"
              type="button"
              aria-haspopup="true"
              :aria-expanded="socialMenuOpen"
              aria-controls="social-menu"
              @click="socialMenuOpen = !socialMenuOpen"
              class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast flex items-center gap-1 whitespace-nowrap cursor-pointer"
              :class="(route.path === '/moments' || route.path === '/guestbook') ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
            >
              <span>茶室·留言</span>
              <svg class="w-3 h-3 transition-transform" :class="{ 'rotate-180': socialMenuOpen }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><polyline points="6 9 12 15 18 9"/></svg>
            </button>

            <Transition name="dropdown-fade">
              <div
                v-if="socialMenuOpen"
                id="social-menu"
                class="absolute left-1/2 -translate-x-1/2 top-full pt-2 w-40 z-50"
              >
                <div class="rounded-2xl apple-glass p-1.5 shadow-xl border border-white/60 dark:border-white/10 flex flex-col gap-0.5">
                  <NuxtLink
                    to="/moments"
                    @click="socialMenuOpen = false"
                    class="px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-between hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors"
                    :class="route.path === '/moments' ? 'text-accent dark:text-accent-dark font-semibold' : 'text-txt dark:text-txt-dark'"
                  >
                    <span>谈天说地</span>
                    <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">Moments</span>
                  </NuxtLink>
                  <NuxtLink
                    to="/guestbook"
                    @click="socialMenuOpen = false"
                    class="px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-between hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors"
                    :class="route.path === '/guestbook' ? 'text-accent dark:text-accent-dark font-semibold' : 'text-txt dark:text-txt-dark'"
                  >
                    <span>留言板</span>
                    <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">Wall</span>
                  </NuxtLink>
                </div>
              </div>
            </Transition>
          </div>

          <NuxtLink
            to="/chat"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full flex items-center gap-1.5 apple-spring-fast whitespace-nowrap"
            :class="route.path === '/chat' ? 'bg-white dark:bg-bg-dark-elevated text-accent dark:text-accent-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark animate-pulse"></span>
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

        <!-- Right: Theme Toggle, Auth, Mobile Menu -->
        <div class="flex items-center gap-1.5 sm:gap-2.5 shrink-0">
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
                :src="user?.avatarUrl || '/avatar.jpg'"
                :alt="user?.displayName"
                class="w-6 h-6 rounded-full object-cover ring-1 ring-accent/30"
              />
              <span class="hidden sm:inline text-xs font-medium text-txt dark:text-txt-dark max-w-[80px] truncate">
                {{ user?.displayName || user?.username }}
              </span>
              <span v-if="isAdmin" class="hidden md:inline px-1.5 py-0.2 rounded text-[9px] font-mono bg-accent/15 text-accent dark:text-accent-dark font-semibold">ADMIN</span>
            </button>

            <Transition name="dropdown-fade">
              <div
                v-if="userMenuOpen"
                class="absolute right-0 top-full mt-2 w-48 rounded-2xl apple-glass p-1.5 shadow-xl border border-white/60 dark:border-white/10 flex flex-col gap-0.5 z-50"
              >
                <div class="px-3 py-2 border-b border-border/40 dark:border-border-dark/40 mb-0.5">
                  <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ user?.displayName }}</p>
                  <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">@{{ user?.username }}</p>
                </div>
                <NuxtLink
                  v-if="isAdmin"
                  to="/admin"
                  @click="userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs font-semibold text-accent dark:text-accent-dark hover:bg-accent/10 transition-colors flex items-center justify-between"
                >
                  <span>进入 EchoStudio 后台</span>
                  <span>→</span>
                </NuxtLink>
                <NuxtLink
                  to="/profile"
                  @click="userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors"
                >
                  个人资料设置
                </NuxtLink>
                <button type="button"
                  @click="$emit('open-sponsor'); userMenuOpen = false"
                  class="px-3 py-2 rounded-xl text-xs text-left text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors cursor-pointer"
                >
                  赞赏博主
                </button>
                <button type="button"
                  @click="handleLogout"
                  class="px-3 py-2 rounded-xl text-xs text-left text-red-500 hover:bg-red-500/10 transition-colors cursor-pointer"
                >
                  退出登录
                </button>
              </div>
            </Transition>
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
            :class="route.path === item.to ? 'bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark font-semibold' : 'bg-black/[0.02] dark:bg-white/[0.03] text-txt dark:text-txt-dark'"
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

const socialMenuOpen = ref(false)
const userMenuOpen = ref(false)
const mobileMenuOpen = ref(false)
const userMenuRef = ref(null)
const socialMenuButtonRef = ref(null)
const mobileMenuButtonRef = ref(null)
const mobileMenuRef = ref(null)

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

onMounted(() => {
  fetchMe()
  if (import.meta.client) {
    window.addEventListener('click', handleOutsideClick)
    window.addEventListener('keydown', handleGlobalKeydown)
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('click', handleOutsideClick)
    window.removeEventListener('keydown', handleGlobalKeydown)
  }
})

function handleSocialFocusOut(event) {
  if (!event.currentTarget.contains(event.relatedTarget)) {
    socialMenuOpen.value = false
  }
}

function closeSocialMenu() {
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
.dropdown-fade-enter-active,
.dropdown-fade-leave-active {
  transition: all 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}
.dropdown-fade-enter-from,
.dropdown-fade-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.97);
}
</style>

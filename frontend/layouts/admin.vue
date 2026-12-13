<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative selection:bg-accent/20 selection:text-accent dark:selection:text-accent-dark">
    <div class="fixed top-0 left-1/2 -translate-x-1/2 w-[700px] max-w-[100vw] h-[320px] bg-gradient-to-b from-accent/10 via-accent/5 to-transparent dark:from-accent-dark/8 dark:via-accent-dark/3 dark:to-transparent blur-3xl pointer-events-none -z-10"></div>

    <!-- Admin Top Floating Capsule -->
    <header class="fixed top-4 left-0 right-0 z-50 flex justify-center px-4 pointer-events-none">
      <nav class="pointer-events-auto w-full max-w-6xl h-14 rounded-full apple-glass px-4 sm:px-6 flex items-center justify-between gap-3">
        <div class="flex items-center gap-3 shrink-0">
          <NuxtLink to="/admin" class="flex items-center gap-2 group">
            <div class="w-7 h-7 rounded-full bg-accent/15 dark:bg-accent-dark/20 flex items-center justify-center text-accent dark:text-accent-dark">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 2a10 10 0 1 0 10 10H12V2z"/>
              </svg>
            </div>
            <span class="font-sans text-base font-semibold tracking-tight text-txt dark:text-txt-dark">
              Echo<span class="text-accent dark:text-accent-dark font-sans font-bold">Studio</span>
            </span>
          </NuxtLink>
        </div>

        <div class="flex items-center gap-1 bg-black/[0.03] dark:bg-white/[0.04] p-1 rounded-full border border-black/[0.04] dark:border-white/[0.04]">
          <NuxtLink
            to="/admin"
            class="px-3 sm:px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast"
            :class="route.path === '/admin' || route.path.startsWith('/admin/editor') ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            文章
          </NuxtLink>
          <NuxtLink
            to="/admin/acg"
            class="px-3 sm:px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast"
            :class="route.path === '/admin/acg' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            二次元
          </NuxtLink>
          <NuxtLink
            to="/admin/media"
            class="px-3 sm:px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast"
            :class="route.path === '/admin/media' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            图床
          </NuxtLink>
          <NuxtLink
            to="/admin/settings"
            class="px-3 sm:px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast"
            :class="route.path === '/admin/settings' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            设置
          </NuxtLink>
        </div>

        <div class="flex items-center gap-2 shrink-0">
          <NuxtLink
            to="/"
            class="hidden sm:inline-flex items-center gap-1 px-3 py-1.5 rounded-full text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark hover:bg-black/[0.03] dark:hover:bg-white/[0.06] apple-spring-fast"
          >
            <span>前台</span>
            <svg class="w-3 h-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></svg>
          </NuxtLink>

          <button
            @click="toggleTheme($event)"
            class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-black/[0.04] dark:hover:bg-white/[0.08] apple-spring-fast text-txt-secondary dark:text-txt-dark-secondary cursor-pointer"
            aria-label="Toggle dark mode"
          >
            <svg v-if="isDark" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
            <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>

          <button
            @click="logout"
            class="px-3 py-1.5 rounded-full text-xs font-medium text-txt-muted dark:text-txt-dark-muted hover:text-red-500 dark:hover:text-red-400 hover:bg-red-500/10 apple-spring-fast cursor-pointer"
          >
            退出
          </button>
        </div>
      </nav>
    </header>

    <main class="pt-24 pb-16 flex-1">
      <slot />
    </main>
  </div>
</template>

<script setup>
const route = useRoute()
const { isDark, toggleTheme } = useThemeToggle()
const { logout } = useAdminAuth()
</script>

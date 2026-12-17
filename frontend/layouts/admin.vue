<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex relative">
    <!-- Whisper-Quiet Studio Mist Backdrop -->
    <div class="fixed top-0 left-1/2 -translate-x-1/2 w-[820px] max-w-[100vw] h-[320px] bg-gradient-to-b from-black/[0.03] via-transparent to-transparent dark:from-white/[0.03] dark:via-transparent dark:to-transparent blur-3xl pointer-events-none -z-10" aria-hidden="true"></div>

    <!-- Mobile Sticky Topbar (< 1024px) -->
    <header class="lg:hidden fixed top-0 inset-x-0 z-40 h-14 px-4 flex items-center justify-between border-b border-border/70 dark:border-border-dark/70 bg-bg/85 dark:bg-bg-dark/85 backdrop-blur-xl">
      <div class="flex items-center gap-2.5">
        <button
          type="button"
          @click="mobileOpen = true"
          class="w-9 h-9 rounded-xl border border-border/80 dark:border-border-dark/80 flex items-center justify-center text-txt dark:text-txt-dark cursor-pointer"
          aria-label="打开后台菜单"
        >
          <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg>
        </button>
        <NuxtLink to="/admin" class="flex items-center gap-2">
          <span class="font-sans text-sm font-semibold tracking-tight text-txt dark:text-txt-dark">EchoStudio</span>
        </NuxtLink>
      </div>

      <div class="flex items-center gap-1.5">
        <NuxtLink
          to="/admin/editor/new"
          class="px-3 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold"
        >
          + 写作
        </NuxtLink>
        <button
          type="button"
          @click="toggleTheme($event)"
          class="w-8 h-8 rounded-full flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:bg-black/[0.04] dark:hover:bg-white/[0.08] cursor-pointer"
          aria-label="切换明暗主题"
        >
          <svg v-if="isDark" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
          </svg>
          <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
          </svg>
        </button>
      </div>
    </header>

    <!-- Mobile Backdrop -->
    <Transition name="modal-fade">
      <div
        v-if="mobileOpen"
        class="lg:hidden fixed inset-0 z-40 bg-black/45 backdrop-blur-[2px]"
        @click="mobileOpen = false"
      ></div>
    </Transition>

    <!-- Fixed Left Studio Sidebar -->
    <aside
      :class="[
        'fixed inset-y-0 left-0 z-50 w-60 flex flex-col border-r border-border/80 dark:border-border-dark/80 bg-bg-elevated/92 dark:bg-[#111115]/95 backdrop-blur-2xl transition-transform duration-300 ease-out',
        mobileOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
      ]"
    >
      <!-- Brand Header -->
      <div class="h-16 px-4 flex items-center justify-between border-b border-border/50 dark:border-border-dark/50 shrink-0">
        <NuxtLink to="/admin" class="flex items-center gap-2.5 group" @click="mobileOpen = false">
          <div class="w-8 h-8 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg/70 dark:bg-white/[0.05] flex items-center justify-center text-txt dark:text-txt-dark group-hover:scale-105 apple-spring-fast">
            <svg width="16" height="16" viewBox="0 0 28 28" fill="none" aria-hidden="true">
              <circle cx="14" cy="14" r="11" stroke="currentColor" stroke-width="1.35" stroke-opacity="0.28" />
              <circle cx="14" cy="14" r="7" stroke="currentColor" stroke-width="1.5" stroke-opacity="0.68" stroke-dasharray="16 8" />
              <circle cx="14" cy="14" r="2.6" fill="currentColor" />
            </svg>
          </div>
          <div class="flex items-center gap-1.5">
            <span class="font-sans text-[15px] font-semibold tracking-tight text-txt dark:text-txt-dark">Echo</span>
            <span class="px-1.5 py-0.5 rounded-md bg-black/[0.055] dark:bg-white/[0.08] text-[10px] font-mono font-semibold text-txt-secondary dark:text-txt-dark-secondary">Studio</span>
          </div>
        </NuxtLink>

        <button
          type="button"
          @click="mobileOpen = false"
          class="lg:hidden w-7 h-7 rounded-lg flex items-center justify-center text-txt-muted hover:text-txt cursor-pointer"
          aria-label="关闭菜单"
        >
          <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
        </button>
      </div>

      <!-- Navigation Groups -->
      <nav class="flex-1 overflow-y-auto px-3 py-4 space-y-5" aria-label="EchoStudio 后台导航">
        <div v-for="group in navGroups" :key="group.title">
          <p class="px-3 mb-1.5 text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">
            {{ group.title }}
          </p>
          <div class="space-y-0.5">
            <NuxtLink
              v-for="item in group.items"
              :key="item.to"
              :to="item.to"
              @click="mobileOpen = false"
              class="flex items-center gap-2.5 px-3 py-2 rounded-xl text-[13px] transition-all duration-150"
              :class="isActive(item.key)
                ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold shadow-xs'
                : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.05] font-medium'"
            >
              <!-- Overview -->
              <svg v-if="item.key === 'overview'" class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>
              <!-- Articles -->
              <svg v-else-if="item.key === 'articles'" class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="8" y1="13" x2="16" y2="13"/><line x1="8" y1="17" x2="13" y2="17"/></svg>
              <!-- Editor -->
              <svg v-else-if="item.key === 'editor'" class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M12 20h9"/><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg>
              <!-- ACG -->
              <svg v-else-if="item.key === 'acg'" class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
              <!-- Media -->
              <svg v-else-if="item.key === 'media'" class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><rect x="3" y="3" width="18" height="18" rx="2.5"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
              <!-- Users -->
              <svg v-else-if="item.key === 'users'" class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
              <!-- Settings -->
              <svg v-else class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.26.6.85 1 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>

              <span>{{ item.label }}</span>
            </NuxtLink>
          </div>
        </div>
      </nav>

      <!-- Sidebar Footer: Admin Identity & Utilities -->
      <div class="p-3 border-t border-border/50 dark:border-border-dark/50 space-y-2.5 shrink-0">
        <div v-if="adminUser" class="flex items-center gap-2.5 px-2 py-1.5 rounded-xl bg-black/[0.025] dark:bg-white/[0.03]">
          <img
            v-if="adminUser.avatarUrl"
            :src="adminUser.avatarUrl"
            alt=""
            class="w-7 h-7 rounded-full object-cover border border-border/80 dark:border-border-dark/80 shrink-0"
          />
          <div
            v-else
            class="w-7 h-7 rounded-full bg-black/[0.08] dark:bg-white/[0.12] flex items-center justify-center text-xs font-semibold shrink-0"
          >
            {{ (adminUser.displayName || adminUser.username || 'A').charAt(0).toUpperCase() }}
          </div>
          <div class="min-w-0 flex-1">
            <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ adminUser.displayName || adminUser.username }}</p>
            <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">@{{ adminUser.username }}</p>
          </div>
        </div>

        <div class="flex items-center justify-between gap-1">
          <NuxtLink
            to="/"
            class="flex-1 inline-flex items-center justify-center gap-1 py-1.5 rounded-lg border border-border/70 dark:border-border-dark/70 text-[11px] font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.03] dark:hover:bg-white/[0.05] transition-colors"
          >
            <span>前台</span>
            <svg class="w-3 h-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></svg>
          </NuxtLink>

          <button
            type="button"
            @click="toggleTheme($event)"
            class="w-8 h-7 rounded-lg border border-border/70 dark:border-border-dark/70 flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.03] dark:hover:bg-white/[0.05] cursor-pointer"
            aria-label="切换明暗主题"
            title="切换明暗主题"
          >
            <svg v-if="isDark" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
            <svg v-else class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>

          <button
            type="button"
            @click="logout"
            class="px-2.5 h-7 rounded-lg text-[11px] font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-red-500 dark:hover:text-red-400 hover:bg-red-500/10 cursor-pointer transition-colors"
          >
            退出
          </button>
        </div>
      </div>
    </aside>

    <!-- Main Studio Workspace -->
    <main class="lg:pl-60 flex-1 min-w-0">
      <div class="pt-20 lg:pt-8 pb-16 px-4 sm:px-6 lg:px-8">
        <slot />
      </div>
    </main>
  </div>
</template>

<script setup>
const route = useRoute()
const { isDark, toggleTheme } = useThemeToggle()
const { adminUser, logout } = useAdminAuth()
const mobileOpen = ref(false)

const navGroups = [
  {
    title: '工作台',
    items: [
      { key: 'overview', label: '数据概览', to: '/admin' }
    ]
  },
  {
    title: '内容管理',
    items: [
      { key: 'articles', label: '文章管理', to: '/admin/articles' },
      { key: 'editor', label: '写作台', to: '/admin/editor/new' },
      { key: 'acg', label: '二次元档案', to: '/admin/acg' },
      { key: 'media', label: '图床资源', to: '/admin/media' }
    ]
  },
  {
    title: '社区与系统',
    items: [
      { key: 'users', label: '用户管理', to: '/admin/users' },
      { key: 'settings', label: '站点设置', to: '/admin/settings' }
    ]
  }
]

function isActive(key) {
  const path = route.path
  if (key === 'overview') return path === '/admin'
  if (key === 'articles') return path === '/admin/articles' || (path.startsWith('/admin/editor/') && path !== '/admin/editor/new')
  if (key === 'editor') return path === '/admin/editor/new'
  if (key === 'acg') return path === '/admin/acg'
  if (key === 'media') return path === '/admin/media'
  if (key === 'users') return path === '/admin/users'
  if (key === 'settings') return path === '/admin/settings'
  return false
}
</script>

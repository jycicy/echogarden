<template>
  <Teleport to="body">
    <Transition name="cmd-fade">
      <div
        v-if="isOpen"
        class="fixed inset-0 z-[110] flex items-start justify-center px-4 pt-[11vh] sm:pt-[13vh] bg-black/45 dark:bg-black/65 backdrop-blur-md"
        role="dialog"
        aria-modal="true"
        aria-label="全局命令面板"
        @click.self="close"
      >
        <div
          class="cmd-panel w-full max-w-[600px] rounded-[24px] overflow-hidden bg-bg-elevated/96 dark:bg-[#151519]/96 backdrop-blur-2xl border border-black/[0.09] dark:border-white/[0.11] shadow-[0_32px_90px_-18px_rgba(0,0,0,0.38)] flex flex-col"
        >
          <!-- Search Input Header -->
          <div class="flex items-center gap-3 px-4 sm:px-5 h-14 border-b border-border/60 dark:border-border-dark/60 shrink-0">
            <svg
              class="w-4 h-4 text-txt-muted dark:text-txt-dark-muted shrink-0"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <circle cx="11" cy="11" r="8" />
              <line x1="21" y1="21" x2="16.65" y2="16.65" />
            </svg>
            <input
              ref="inputRef"
              v-model="query"
              type="text"
              autocomplete="off"
              spellcheck="false"
              placeholder="搜索文章、跳转页面或执行快捷操作..."
              class="flex-1 bg-transparent text-sm text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted outline-none"
              @keydown="handleInputKeydown"
            />
            <button
              v-if="query"
              type="button"
              @click="query = ''; inputRef?.focus()"
              class="text-xs text-txt-muted hover:text-txt dark:hover:text-txt-dark px-1.5 py-0.5 rounded-md cursor-pointer"
              aria-label="清空搜索"
            >
              清空
            </button>
            <kbd class="kbd-cap hidden sm:inline-flex">ESC</kbd>
          </div>

          <!-- Results List -->
          <div ref="listRef" class="max-h-[min(56vh,420px)] overflow-y-auto p-2 space-y-2">
            <template v-if="groupedResults.length">
              <div v-for="group in groupedResults" :key="group.title">
                <p class="px-3 pt-1.5 pb-1 text-[10px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                  {{ group.title }}
                </p>
                <div class="space-y-0.5">
                  <button
                    v-for="item in group.items"
                    :key="item.id"
                    :data-cmd-idx="item._flatIdx"
                    type="button"
                    @mouseenter="activeIdx = item._flatIdx"
                    @click="executeItem(item)"
                    class="w-full px-3 py-2.5 rounded-xl flex items-center justify-between gap-3 text-left transition-colors duration-100 cursor-pointer outline-none"
                    :class="activeIdx === item._flatIdx
                      ? 'bg-[#141413] text-[#FAF9F7] dark:bg-[#F4F3EF] dark:text-[#111113]'
                      : 'text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06]'"
                  >
                    <div class="flex items-center gap-3 min-w-0">
                      <span
                        class="w-7 h-7 rounded-lg flex items-center justify-center shrink-0 text-xs font-mono border"
                        :class="activeIdx === item._flatIdx
                          ? 'bg-white/15 dark:bg-black/10 border-white/20 dark:border-black/15'
                          : 'bg-black/[0.035] dark:bg-white/[0.06] border-black/[0.06] dark:border-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary'"
                        aria-hidden="true"
                      >
                        <svg v-if="item.icon === 'article'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="8" y1="13" x2="16" y2="13"/><line x1="8" y1="17" x2="13" y2="17"/></svg>
                        <svg v-else-if="item.icon === 'theme'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
                        <svg v-else-if="item.icon === 'link'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg>
                        <svg v-else-if="item.icon === 'spark'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 3l1.9 5.8L20 11l-6.1 2.2L12 19l-1.9-5.8L4 11l6.1-2.2z"/></svg>
                        <svg v-else class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                      </span>
                      <div class="min-w-0">
                        <p class="text-[13px] font-medium truncate">{{ item.title }}</p>
                        <p
                          v-if="item.subtitle"
                          class="text-[11px] truncate mt-0.5"
                          :class="activeIdx === item._flatIdx
                            ? 'opacity-70'
                            : 'text-txt-muted dark:text-txt-dark-muted'"
                        >
                          {{ item.subtitle }}
                        </p>
                      </div>
                    </div>

                    <span
                      v-if="item.badge"
                      class="text-[10px] font-mono px-2 py-0.5 rounded-full shrink-0"
                      :class="activeIdx === item._flatIdx
                        ? 'bg-white/15 dark:bg-black/10'
                        : 'bg-black/[0.045] dark:bg-white/[0.07] text-txt-muted dark:text-txt-dark-muted'"
                    >
                      {{ item.badge }}
                    </span>
                  </button>
                </div>
              </div>
            </template>

            <div v-else class="py-12 text-center">
              <p class="text-sm font-medium text-txt-secondary dark:text-txt-dark-secondary">
                {{ loadingArticles ? '正在加载文章索引...' : `未找到与「${query}」匹配的内容` }}
              </p>
              <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-1">
                试试搜索文章关键词、频道名，或输入「主题」「后台」
              </p>
            </div>
          </div>

          <!-- Footer Keyboard Legend -->
          <div class="px-4 py-2.5 border-t border-border/50 dark:border-border-dark/50 bg-black/[0.015] dark:bg-white/[0.02] flex items-center justify-between text-[11px] text-txt-muted dark:text-txt-dark-muted shrink-0">
            <div class="flex items-center gap-3">
              <span class="inline-flex items-center gap-1"><kbd class="kbd-cap">↑</kbd><kbd class="kbd-cap">↓</kbd> 选择</span>
              <span class="inline-flex items-center gap-1"><kbd class="kbd-cap">↵</kbd> 打开</span>
            </div>
            <span class="font-mono text-[10px] opacity-80">EchoGarden Command</span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
const router = useRouter()
const route = useRoute()
const { isOpen, close, toggle } = useCommandPalette()
const { isDark, toggleTheme } = useThemeToggle()
const { isAuthenticated, isAdmin } = useAuth()
const { openSponsor } = useSponsorModal()
const toast = useToast()

const allArticles = useState('articles-nav-cache', () => [])
const loadingArticles = ref(false)
const query = ref('')
const activeIdx = ref(0)
const inputRef = ref(null)
const listRef = ref(null)

async function ensureArticlesLoaded() {
  if (allArticles.value.length || loadingArticles.value) return
  loadingArticles.value = true
  try {
    const data = await $fetch(useApiUrl('/articles/nav'))
    allArticles.value = Array.isArray(data) ? data : (data?.articles || [])
  } catch {
    // Non-blocking fallback
  } finally {
    loadingArticles.value = false
  }
}

const navItems = computed(() => {
  const base = [
    { id: 'nav-home', group: '页面导航', title: '首页', subtitle: 'EchoGarden 数字花园主页', badge: 'Home', icon: 'nav', keywords: 'home index shouye', to: '/' },
    { id: 'nav-dev', group: '页面导航', title: '开发调优', subtitle: '后端架构、Spring Boot、数据库与工程实战', badge: 'Dev', icon: 'nav', keywords: 'dev engineering kaifa', to: '/channel/dev' },
    { id: 'nav-algo', group: '页面导航', title: '算法笔记', subtitle: '数据结构、算法思维与刷题沉淀', badge: 'Algo', icon: 'nav', keywords: 'algo leetcode suanfa', to: '/channel/algo' },
    { id: 'nav-acg', group: '页面导航', title: '二次元档案', subtitle: '番剧、游戏、漫画与视觉图集收藏', badge: 'ACG', icon: 'nav', keywords: 'acg anime game erciyuan', to: '/acg' },
    { id: 'nav-moments', group: '页面导航', title: '谈天说地', subtitle: '生活碎片与日常记录', badge: 'Talk', icon: 'nav', keywords: 'moments talk tantian', to: '/moments' },
    { id: 'nav-guestbook', group: '页面导航', title: '留言板', subtitle: '回声漫游墙 · 留下你的足迹', badge: 'Wall', icon: 'nav', keywords: 'guestbook wall liuyan', to: '/guestbook' },
    { id: 'nav-chat', group: '页面导航', title: 'AI 导师', subtitle: '基于全站文章知识的 RAG 智能对话', badge: 'AI', icon: 'spark', keywords: 'ai chat rag mentor', to: '/chat' },
    { id: 'nav-about', group: '页面导航', title: '关于我', subtitle: '园丁简介与站点工程栈', badge: 'About', icon: 'nav', keywords: 'about guanyu', to: '/about' }
  ]
  if (isAuthenticated.value) {
    base.push({ id: 'nav-profile', group: '页面导航', title: '个人资料设置', subtitle: '头像、昵称与账号安全', badge: 'Profile', icon: 'nav', keywords: 'profile user ziliao', to: '/profile' })
  }
  if (isAdmin.value) {
    base.push(
      { id: 'nav-admin', group: 'EchoStudio 后台', title: '进入 EchoStudio 控制台', subtitle: '数据概览、文章与社区管理', badge: 'Admin', icon: 'nav', keywords: 'admin studio houtai', to: '/admin' },
      { id: 'nav-editor', group: 'EchoStudio 后台', title: '新建文章', subtitle: '打开 Markdown 实时分屏写作台', badge: 'Write', icon: 'article', keywords: 'write new editor xiezuo', to: '/admin/editor/new' },
      { id: 'nav-media', group: 'EchoStudio 后台', title: '图床管理', subtitle: '管理 Cloudflare R2 与图片资源', badge: 'Media', icon: 'nav', keywords: 'media r2 image tuchuang', to: '/admin/media' }
    )
  }
  return base
})

const actionItems = computed(() => [
  {
    id: 'act-theme',
    group: '快捷操作',
    title: isDark.value ? '切换为浅色模式' : '切换为深色模式',
    subtitle: '以涟漪动效平滑切换全站明暗主题',
    badge: isDark.value ? 'Light' : 'Dark',
    icon: 'theme',
    keywords: 'theme dark light zhuti heiye baitian',
    action: () => toggleTheme()
  },
  {
    id: 'act-copy-url',
    group: '快捷操作',
    title: '复制当前页面链接',
    subtitle: route.fullPath,
    badge: 'Copy',
    icon: 'link',
    keywords: 'copy url link share fuzhi',
    action: async () => {
      if (!import.meta.client) return
      try {
        await navigator.clipboard.writeText(window.location.href)
        toast.success('页面链接已复制')
      } catch {
        toast.error('复制失败，请手动复制')
      }
    }
  },
  {
    id: 'act-sponsor',
    group: '快捷操作',
    title: '赞赏博主',
    subtitle: '请园丁喝一杯咖啡',
    badge: 'Sponsor',
    icon: 'spark',
    keywords: 'sponsor coffee zanshang',
    action: () => openSponsor()
  }
])

const articleItems = computed(() => {
  return (allArticles.value || []).map(a => ({
    id: `art-${a.slug}`,
    group: '文章检索',
    title: a.title || a.slug,
    subtitle: `/article/${a.slug}`,
    badge: a.channel === 'algo' ? '算法' : '开发',
    icon: 'article',
    keywords: `${a.slug || ''} ${a.channel || ''}`,
    to: `/article/${a.slug}`
  }))
})

const flatResults = computed(() => {
  const q = query.value.trim().toLowerCase()
  const match = (item) => {
    if (!q) return true
    const hay = `${item.title} ${item.subtitle || ''} ${item.badge || ''} ${item.keywords || ''}`.toLowerCase()
    return q.split(/\s+/).every(token => hay.includes(token))
  }

  const matchedArticles = articleItems.value.filter(match).slice(0, q ? 10 : 5)
  const matchedNav = navItems.value.filter(match)
  const matchedActions = actionItems.value.filter(match)

  // When searching, prioritize matching articles first; when empty, show nav + recent articles + actions.
  const ordered = q
    ? [...matchedArticles, ...matchedNav, ...matchedActions]
    : [...matchedNav.slice(0, 6), ...matchedArticles, ...matchedActions]

  return ordered.map((item, idx) => ({ ...item, _flatIdx: idx }))
})

const groupedResults = computed(() => {
  const map = new Map()
  for (const item of flatResults.value) {
    if (!map.has(item.group)) map.set(item.group, [])
    map.get(item.group).push(item)
  }
  return Array.from(map.entries()).map(([title, items]) => ({ title, items }))
})

watch(flatResults, () => {
  activeIdx.value = 0
})

watch(isOpen, async (val) => {
  if (!import.meta.client) return
  if (val) {
    query.value = ''
    activeIdx.value = 0
    ensureArticlesLoaded()
    await nextTick()
    inputRef.value?.focus()
  }
})

watch(() => route.fullPath, () => {
  if (isOpen.value) close()
})

function scrollActiveIntoView() {
  nextTick(() => {
    const el = listRef.value?.querySelector(`[data-cmd-idx="${activeIdx.value}"]`)
    el?.scrollIntoView({ block: 'nearest' })
  })
}

function handleInputKeydown(e) {
  const total = flatResults.value.length
  if (e.key === 'Escape') {
    e.preventDefault()
    close()
    return
  }
  if (!total) return
  if (e.key === 'ArrowDown') {
    e.preventDefault()
    activeIdx.value = (activeIdx.value + 1) % total
    scrollActiveIntoView()
  } else if (e.key === 'ArrowUp') {
    e.preventDefault()
    activeIdx.value = (activeIdx.value - 1 + total) % total
    scrollActiveIntoView()
  } else if (e.key === 'Enter') {
    e.preventDefault()
    const target = flatResults.value[activeIdx.value]
    if (target) executeItem(target)
  }
}

function executeItem(item) {
  close()
  if (item.to) {
    router.push(item.to)
  } else if (typeof item.action === 'function') {
    item.action()
  }
}

function handleGlobalShortcut(e) {
  if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
    e.preventDefault()
    toggle()
  }
}

onMounted(() => {
  if (import.meta.client) {
    window.addEventListener('keydown', handleGlobalShortcut)
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('keydown', handleGlobalShortcut)
  }
})
</script>

<style scoped>
.cmd-fade-enter-active,
.cmd-fade-leave-active {
  transition: opacity 0.18s cubic-bezier(0.16, 1, 0.3, 1);
}
.cmd-fade-enter-active .cmd-panel,
.cmd-fade-leave-active .cmd-panel {
  transition: transform 0.22s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.18s ease;
}
.cmd-fade-enter-from,
.cmd-fade-leave-to {
  opacity: 0;
}
.cmd-fade-enter-from .cmd-panel,
.cmd-fade-leave-to .cmd-panel {
  opacity: 0;
  transform: translateY(-10px) scale(0.975);
}
</style>

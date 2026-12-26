<template>
  <div class="max-w-5xl mx-auto px-6 pt-6 pb-24">
    <!-- Channel Header -->
    <header class="mb-10 animate-fade-in-up">
      <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-4 bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.09]">
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
            <span>{{ channelMeta.badge }}</span>
          </div>

          <!-- OpenCode-Inspired Crisp Pixel-Mosaic Block Wordmark -->
          <div class="mb-3">
            <ChannelMosaicTitle
              :muted-text="channelMeta.titleMuted"
              :solid-text="channelMeta.titleSolid"
              :variant="channelKey"
            />
          </div>

          <p class="text-sm sm:text-base text-txt-secondary dark:text-txt-dark-secondary max-w-2xl">
            {{ channelMeta.subtitle }}
          </p>
        </div>

        <NuxtLink
          v-if="isAdmin"
          to="/admin/editor/new"
          class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm self-start sm:self-auto"
        >
          + 在此频道写文章
        </NuxtLink>
      </div>
    </header>

    <!-- Search & Tag Filter -->
    <section class="mb-8 space-y-4 animate-fade-in-up">
      <div class="flex flex-col sm:flex-row items-stretch sm:items-center justify-between gap-4 pb-5 border-b border-border/40 dark:border-border-dark/40">
        <div class="flex items-center gap-3 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
          <span class="text-txt dark:text-txt-dark font-medium">
            <strong class="font-sans text-lg text-txt dark:text-txt-dark font-bold mr-1">{{ total }}</strong> 篇文章
          </span>
          <span>·</span>
          <span>{{ channelTags.length }} 个标签</span>
        </div>

        <div class="flex items-center gap-2.5">
          <div class="google-search-pill px-4 py-1.5 flex items-center gap-2 flex-1 sm:w-72">
            <svg class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
            </svg>
            <input
              ref="searchInputRef"
              v-model="searchInput"
              type="text"
              placeholder="在当前频道中筛选..."
              class="flex-1 bg-transparent text-xs outline-none text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
            />
            <button
              v-if="searchInput"
              type="button"
              aria-label="清空搜索"
              @click="clearSearch"
              class="text-xs text-txt-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer"
            >
              ✕
            </button>
            <kbd v-else class="kbd-cap hidden sm:inline-flex">/</kbd>
          </div>

          <!-- Grid / Compact List View Switcher -->
          <div class="ios-segmented-tray inline-flex items-center gap-0.5 shrink-0" role="group" aria-label="切换展示布局">
            <button
              type="button"
              :aria-pressed="viewMode === 'grid'"
              title="卡片视图"
              @click="setViewMode('grid')"
              class="w-7 h-7 rounded-full flex items-center justify-center apple-spring-fast cursor-pointer"
              :class="viewMode === 'grid' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/></svg>
            </button>
            <button
              type="button"
              :aria-pressed="viewMode === 'list'"
              title="紧凑索引视图"
              @click="setViewMode('list')"
              class="w-7 h-7 rounded-full flex items-center justify-center apple-spring-fast cursor-pointer"
              :class="viewMode === 'list' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/></svg>
            </button>
          </div>
        </div>
      </div>

      <div class="ios-segmented-tray inline-flex flex-wrap items-center gap-1" v-if="channelTags.length">
        <button
          type="button"
          :aria-pressed="selectedTag === ''"
          @click="selectTag('')"
          class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
          :class="selectedTag === '' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
        >
          全部
        </button>
        <button
          v-for="tag in channelTags"
          :key="tag"
          type="button"
          :aria-pressed="selectedTag === tag"
          @click="selectTag(selectedTag === tag ? '' : tag)"
          class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
          :class="selectedTag === tag ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
        >
          {{ tag }}
        </button>
      </div>
    </section>

    <!-- Loading Skeleton -->
    <div v-if="pending && !articles.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="i in 6" :key="i" class="tonal-card p-6 animate-pulse">
        <div class="h-4 w-24 rounded bg-border/35 dark:bg-border-dark/35 mb-4"></div>
        <div class="h-5 w-4/5 rounded bg-border/40 dark:bg-border-dark/40 mb-3"></div>
        <div class="h-14 w-full rounded bg-border/30 dark:bg-border-dark/30"></div>
      </div>
    </div>

    <!-- Articles Grid View -->
    <div v-else-if="articles.length && viewMode === 'grid'" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-6" :class="{ 'opacity-65 transition-opacity duration-200': pending }">
      <NuxtLink
        v-for="article in articles"
        :key="article.id"
        :to="`/article/${article.slug}`"
        class="tonal-card tonal-card--interactive overflow-hidden flex flex-col justify-between group"
      >
        <div>
          <div v-if="article.coverImage" class="aspect-[16/9] overflow-hidden border-b border-border/35 dark:border-border-dark/35 bg-black/[0.03] dark:bg-white/[0.03]">
            <img
              :src="article.coverImage"
              :alt="article.title"
              loading="lazy"
              decoding="async"
              class="w-full h-full object-cover transition-transform duration-500 ease-out group-hover:scale-[1.04]"
            />
          </div>

          <div class="p-6 pb-4">
            <div class="flex items-center justify-between gap-2 mb-3">
              <div class="flex items-center gap-1.5">
                <span v-if="article.isPinned" class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]">置顶</span>
                <span v-if="article.tags?.length" class="text-[10px] font-semibold tracking-wider uppercase text-txt-secondary dark:text-txt-dark-secondary bg-black/[0.045] dark:bg-white/[0.07] px-2.5 py-0.5 rounded-full">
                  {{ article.tags[0] }}
                </span>
              </div>
              <span class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
            </div>

            <h2 class="font-sans text-lg font-bold leading-snug text-txt dark:text-txt-dark apple-spring-fast mb-2.5">
              {{ article.title }}
            </h2>

            <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary line-clamp-3 leading-relaxed">
              {{ article.summary || '点击阅读全文与 AI 精读支持...' }}
            </p>
          </div>
        </div>

        <div class="px-6 py-3.5 border-t border-border/30 dark:border-border-dark/30 flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>{{ article.readingTime || 1 }} min · {{ article.viewCount || 0 }} 阅读 · {{ article.likesCount || 0 }} 赞</span>
          <span class="text-txt-secondary dark:text-txt-dark-secondary group-hover:text-txt dark:group-hover:text-txt-dark group-hover:translate-x-1.5 apple-spring-fast font-semibold">→</span>
        </div>
      </NuxtLink>
    </div>

    <!-- Articles Compact Index List View -->
    <div v-else-if="articles.length" class="tonal-card divide-y divide-border/40 dark:divide-border-dark/40 overflow-hidden" :class="{ 'opacity-65 transition-opacity duration-200': pending }">
      <NuxtLink
        v-for="article in articles"
        :key="article.id"
        :to="`/article/${article.slug}`"
        class="px-5 sm:px-6 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2.5 hover:bg-black/[0.025] dark:hover:bg-white/[0.03] transition-colors group"
      >
        <div class="min-w-0 flex-1">
          <div class="flex items-center gap-2 mb-1">
            <span v-if="article.isPinned" class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shrink-0">置顶</span>
            <h2 class="font-sans text-[15px] font-semibold text-txt dark:text-txt-dark truncate group-hover:translate-x-0.5 transition-transform">
              {{ article.title }}
            </h2>
          </div>
          <p v-if="article.summary" class="text-xs text-txt-secondary dark:text-txt-dark-secondary truncate">
            {{ article.summary }}
          </p>
        </div>

        <div class="flex items-center gap-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted shrink-0">
          <span v-if="article.tags?.length" class="hidden md:inline px-2 py-0.5 rounded-full bg-black/[0.04] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary">
            {{ article.tags[0] }}
          </span>
          <span class="tabular-nums">{{ article.readingTime || 1 }}m · {{ article.viewCount || 0 }}阅</span>
          <span class="tabular-nums">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
          <span class="text-txt-secondary dark:text-txt-dark-secondary group-hover:translate-x-1 transition-transform">→</span>
        </div>
      </NuxtLink>
    </div>

    <!-- Empty State -->
    <div v-else class="tonal-card p-14 text-center animate-fade-in-up">
      <p class="font-sans text-lg font-semibold text-txt dark:text-txt-dark mb-2">
        {{ hasActiveFilter ? '没有找到匹配的文章' : '这个频道还在蓄力中' }}
      </p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-5">
        {{ hasActiveFilter ? '尝试清空筛选条件看看其他文章' : '暂无已发布文章，去后台写第一篇吧' }}
      </p>
      <button
        v-if="hasActiveFilter"
        type="button"
        @click="resetFilters"
        class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast cursor-pointer"
      >
        清空筛选条件
      </button>
      <NuxtLink v-else-if="isAdmin" to="/admin/editor/new" class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast">
        前往写作台
      </NuxtLink>
    </div>

    <!-- Pagination -->
    <PaginationBar
      :current-page="currentPage"
      :total-pages="totalPages"
      :total-items="total"
      item-label="篇文章"
      @change="goToPage"
    />
  </div>
</template>

<script setup>
const PAGE_SIZE = 9

const route = useRoute()
const router = useRouter()
const nuxtApp = useNuxtApp()
const { isAdmin } = useAuth()

const channelKey = computed(() => {
  const key = String(route.params.channel || 'dev').toLowerCase()
  return key === 'algo' ? 'algo' : 'dev'
})

const CHANNEL_MAP = {
  dev: {
    badge: 'ENGINEERING · 开发调优',
    title: '开发调优',
    titleMuted: '开发',
    titleSolid: '调优',
    subtitle: '记录系统架构、Spring Boot / Nuxt 工程实战、数据库与性能调优笔记。'
  },
  algo: {
    badge: 'ALGORITHM · 算法与数理',
    title: '算法笔记',
    titleMuted: '算法',
    titleSolid: '笔记',
    subtitle: '数据结构、经典题解、图论动态规划以及 AI 底层数学原理的推导沉淀。'
  }
}

const channelMeta = computed(() => CHANNEL_MAP[channelKey.value] || CHANNEL_MAP.dev)

useHead(() => ({
  title: `${channelMeta.value.title} | EchoGarden`
}))

function parsePage(val) {
  const n = Number.parseInt(String(val || '1'), 10)
  return Number.isFinite(n) && n >= 1 ? n : 1
}

const selectedTag = ref('')
const searchInput = ref('')
const searchInputRef = ref(null)
const debouncedQuery = ref('')
const currentPage = ref(parsePage(route.query.page))
const viewMode = ref('grid')

function setViewMode(mode) {
  viewMode.value = mode
  if (import.meta.client) {
    try {
      localStorage.setItem('echogarden_channel_view', mode)
    } catch {}
  }
}

function handleChannelShortcut(e) {
  if (e.key !== '/' || e.metaKey || e.ctrlKey || e.altKey) return
  const tag = (e.target?.tagName || '').toLowerCase()
  if (tag === 'input' || tag === 'textarea' || e.target?.isContentEditable) return
  e.preventDefault()
  searchInputRef.value?.focus()
}

onMounted(() => {
  if (import.meta.client) {
    try {
      const saved = localStorage.getItem('echogarden_channel_view')
      if (saved === 'grid' || saved === 'list') viewMode.value = saved
    } catch {}
    window.addEventListener('keydown', handleChannelShortcut)
  }
})

let debounceTimer = null

watch(searchInput, (val) => {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    const trimmed = val.trim()
    if (debouncedQuery.value !== trimmed) {
      debouncedQuery.value = trimmed
      if (currentPage.value !== 1) {
        currentPage.value = 1
        syncPageQuery(1)
      }
    }
  }, 280)
})

onBeforeUnmount(() => {
  if (debounceTimer) clearTimeout(debounceTimer)
  if (import.meta.client) {
    window.removeEventListener('keydown', handleChannelShortcut)
  }
})

watch(() => route.query.page, (qPage) => {
  const nextPage = parsePage(qPage)
  if (nextPage !== currentPage.value) {
    currentPage.value = nextPage
  }
})

watch(channelKey, () => {
  if (debounceTimer) clearTimeout(debounceTimer)
  selectedTag.value = ''
  searchInput.value = ''
  debouncedQuery.value = ''
  currentPage.value = parsePage(route.query.page)
})

function syncPageQuery(page) {
  const query = { ...route.query }
  if (page > 1) query.page = String(page)
  else delete query.page
  router.replace({ query })
}

const { data: tagData } = await useAsyncData(
  () => `channel-tags-${channelKey.value}`,
  async () => {
    try {
      const res = await $fetch(useApiUrl(`/articles/tags?channel=${encodeURIComponent(channelKey.value)}`))
      return Array.isArray(res) ? res.filter(t => t && t !== '全部') : []
    } catch {
      return []
    }
  },
  {
    watch: [channelKey],
    lazy: true,
    default: () => nuxtApp.payload.data[`channel-tags-${channelKey.value}`] ?? []
  }
)

const channelTags = computed(() => tagData.value || [])

const { data: articleRes, pending } = await useAsyncData(
  () => `channel-${channelKey.value}-${currentPage.value}-${selectedTag.value}-${debouncedQuery.value}`,
  async () => {
    try {
      const params = new URLSearchParams({
        channel: channelKey.value,
        page: String(currentPage.value),
        size: String(PAGE_SIZE)
      })
      if (selectedTag.value) params.set('tag', selectedTag.value)
      if (debouncedQuery.value) params.set('q', debouncedQuery.value)
      return await $fetch(useApiUrl(`/articles?${params.toString()}`))
    } catch {
      return { articles: [], total: 0, pages: 1, current: 1 }
    }
  },
  {
    watch: [channelKey, currentPage, selectedTag, debouncedQuery],
    lazy: true,
    default: () => nuxtApp.payload.data[`channel-${channelKey.value}-${currentPage.value}-${selectedTag.value}-${debouncedQuery.value}`] ?? null
  }
)

const articles = computed(() => articleRes.value?.articles || [])
const total = computed(() => Number(articleRes.value?.total ?? articles.value.length))
const totalPages = computed(() => Math.max(1, Number(articleRes.value?.pages || 1)))

const hasActiveFilter = computed(() =>
  Boolean(selectedTag.value) || Boolean(debouncedQuery.value)
)

function selectTag(tag) {
  if (selectedTag.value === tag) return
  selectedTag.value = tag
  if (currentPage.value !== 1) {
    currentPage.value = 1
    syncPageQuery(1)
  }
}

function clearSearch() {
  if (debounceTimer) clearTimeout(debounceTimer)
  searchInput.value = ''
  debouncedQuery.value = ''
  if (currentPage.value !== 1) {
    currentPage.value = 1
    syncPageQuery(1)
  }
}

function resetFilters() {
  if (debounceTimer) clearTimeout(debounceTimer)
  selectedTag.value = ''
  searchInput.value = ''
  debouncedQuery.value = ''
  if (currentPage.value !== 1) {
    currentPage.value = 1
    syncPageQuery(1)
  }
}

function goToPage(page) {
  if (page === currentPage.value) return
  currentPage.value = page
  syncPageQuery(page)
  if (import.meta.client) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')}`
}
</script>

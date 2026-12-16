<template>
  <div class="max-w-5xl mx-auto px-6 pt-6 pb-24">
    <!-- Channel Header -->
    <header class="mb-10 animate-fade-in-up">
      <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-4 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark border border-accent/20 dark:border-accent-dark/25">
            <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark"></span>
            <span>{{ channelMeta.badge }}</span>
          </div>
          <h1 class="font-sans text-3.5xl sm:text-4xl font-bold mb-2.5 text-txt dark:text-txt-dark">
            {{ channelMeta.title }}
          </h1>
          <p class="text-sm sm:text-base text-txt-secondary dark:text-txt-dark-secondary max-w-2xl">
            {{ channelMeta.subtitle }}
          </p>
        </div>

        <NuxtLink
          v-if="isAdmin"
          to="/admin/editor/new"
          class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast shadow-sm self-start sm:self-auto"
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
            <strong class="font-sans text-lg text-accent dark:text-accent-dark font-bold mr-1">{{ filteredArticles.length }}</strong> 篇文章
          </span>
          <span>·</span>
          <span>{{ channelTags.length }} 个标签</span>
        </div>

        <div class="google-search-pill px-4 py-1.5 flex items-center gap-2 sm:w-72">
          <svg class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
          </svg>
          <input
            v-model="searchQuery"
            type="text"
            placeholder="在当前频道中筛选..."
            class="flex-1 bg-transparent text-xs outline-none text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
          />
          <button v-if="searchQuery" @click="searchQuery = ''" class="text-xs text-txt-muted hover:text-txt cursor-pointer">✕</button>
        </div>
      </div>

      <div class="ios-segmented-tray inline-flex flex-wrap items-center gap-1" v-if="channelTags.length">
        <button
          @click="selectedTag = ''"
          class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
          :class="selectedTag === '' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary'"
        >
          全部
        </button>
        <button
          v-for="tag in channelTags"
          :key="tag"
          @click="selectedTag = selectedTag === tag ? '' : tag"
          class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
          :class="selectedTag === tag ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary'"
        >
          {{ tag }}
        </button>
      </div>
    </section>

    <!-- Articles Grid -->
    <div v-if="filteredArticles.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
      <NuxtLink
        v-for="article in filteredArticles"
        :key="article.id"
        :to="`/article/${article.slug}`"
        class="tonal-card tonal-card--interactive p-6 flex flex-col justify-between group"
      >
        <div>
          <div class="flex items-center justify-between gap-2 mb-3">
            <div class="flex items-center gap-1.5">
              <span v-if="article.isPinned" class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-accent dark:bg-accent-dark text-white">置顶</span>
              <span v-if="article.tags?.length" class="text-[10px] font-semibold tracking-wider uppercase text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/15 px-2.5 py-0.5 rounded-full">
                {{ article.tags[0] }}
              </span>
            </div>
            <span class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
          </div>

          <h2 class="font-sans text-lg font-bold leading-snug text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast mb-2.5">
            {{ article.title }}
          </h2>

          <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary line-clamp-3 leading-relaxed mb-4">
            {{ article.summary || '点击阅读全文与 AI 精读支持...' }}
          </p>
        </div>

        <div class="pt-3 border-t border-border/30 dark:border-border-dark/30 flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>{{ article.readingTime || 1 }} min · {{ article.viewCount || 0 }} 阅读</span>
          <span class="text-accent dark:text-accent-dark group-hover:translate-x-1.5 apple-spring-fast font-semibold">→</span>
        </div>
      </NuxtLink>
    </div>

    <!-- Empty State -->
    <div v-else class="tonal-card p-14 text-center animate-fade-in-up">
      <p class="font-sans text-lg font-semibold text-txt dark:text-txt-dark mb-2">这个频道还在蓄力中</p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-5">
        {{ searchQuery || selectedTag ? '尝试清空筛选条件看看其他文章' : '暂无已发布文章，去后台写第一篇吧' }}
      </p>
      <NuxtLink v-if="isAdmin" to="/admin/editor/new" class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast">
        前往写作台
      </NuxtLink>
    </div>
  </div>
</template>

<script setup>
const route = useRoute()
const { isAdmin } = useAuth()

const channelKey = computed(() => String(route.params.channel || 'dev').toLowerCase())

const CHANNEL_MAP = {
  dev: {
    badge: 'ENGINEERING · 开发调优',
    title: '开发调优',
    subtitle: '记录系统架构、Spring Boot / Nuxt 工程实战、数据库与性能调优笔记。'
  },
  algo: {
    badge: 'ALGORITHM · 算法与数理',
    title: '算法笔记',
    subtitle: '数据结构、经典题解、图论动态规划以及 AI 底层数学原理的推导沉淀。'
  },
  notes: {
    badge: 'NOTES · 随笔思考',
    title: '随笔与思考',
    subtitle: '技术之外的阅读记录、方法论复盘与长篇随想。'
  }
}

const channelMeta = computed(() => CHANNEL_MAP[channelKey.value] || CHANNEL_MAP.dev)

const { data: articleRes } = await useAsyncData(
  () => `channel-${channelKey.value}`,
  async () => {
    try {
      const res = await $fetch(useApiUrl(`/articles?channel=${encodeURIComponent(channelKey.value)}`))
      return res?.articles || []
    } catch {
      return []
    }
  },
  { watch: [channelKey] }
)

const articles = computed(() => articleRes.value || [])
const selectedTag = ref('')
const searchQuery = ref('')

watch(channelKey, () => {
  selectedTag.value = ''
  searchQuery.value = ''
})

const channelTags = computed(() => {
  const set = new Set()
  articles.value.forEach(a => a.tags?.forEach(t => set.add(t)))
  return [...set]
})

const filteredArticles = computed(() => {
  let list = articles.value
  if (selectedTag.value) {
    list = list.filter(a => a.tags?.includes(selectedTag.value))
  }
  if (searchQuery.value.trim()) {
    const q = searchQuery.value.trim().toLowerCase()
    list = list.filter(a =>
      a.title?.toLowerCase().includes(q) ||
      a.summary?.toLowerCase().includes(q) ||
      a.tags?.some(t => t.toLowerCase().includes(q))
    )
  }
  return list
})

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')}`
}
</script>

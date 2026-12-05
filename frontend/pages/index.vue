<template>
  <div class="pb-24">
    <!-- Hero Section: Apple Typography + Google Gemini Intelligent Hub -->
    <section class="max-w-5xl mx-auto px-6 pt-8 pb-14 relative">
      <!-- Glow element in the background -->
      <div class="absolute -top-32 left-1/2 -translate-x-1/2 w-[600px] h-[350px] bg-gradient-to-tr from-accent/15 via-accent/5 to-transparent dark:from-accent-dark/15 dark:via-accent-dark/5 dark:to-transparent rounded-full blur-3xl -z-10 animate-float pointer-events-none"></div>

      <div class="max-w-3xl mx-auto text-center flex flex-col items-center animate-fade-in-up">
        <!-- Status Badge: iOS Live Capsule -->
        <div class="inline-flex items-center gap-2 px-3.5 py-1 rounded-full text-xs font-medium mb-6 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark border border-accent/20 dark:border-accent-dark/25 shadow-sm">
          <span class="w-2 h-2 rounded-full bg-accent dark:bg-accent-dark animate-pulse"></span>
          <span>AI 互动数字花园 · 灵感与思考沉淀</span>
        </div>

        <!-- Headline -->
        <h1 class="font-serif text-4xl sm:text-5xl md:text-6xl font-bold leading-[1.15] mb-5 text-txt dark:text-txt-dark tracking-tight">
          把想法种进土里，<br class="hidden sm:inline">等它长出<span class="text-accent dark:text-accent-dark relative inline-block mx-1">回声<span class="absolute bottom-1 left-0 w-full h-[6px] bg-accent/20 dark:bg-accent-dark/25 -z-10 rounded-full"></span></span>。
        </h1>

        <p class="text-base sm:text-lg text-txt-secondary dark:text-txt-dark-secondary max-w-xl mx-auto leading-relaxed mb-8">
          关于代码、分布式系统与 AI 的实践笔记。不求完美，但求真实与洞见。
        </p>

        <!-- Google × Apple Smart Interactive AI & Search Capsule -->
        <div class="w-full max-w-2xl mb-5">
          <form @submit.prevent="handleQuickAsk" class="google-search-pill p-2 pl-5 flex items-center gap-2.5 sm:gap-3">
            <svg class="w-5 h-5 text-accent dark:text-accent-dark flex-shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
              <path d="M12 12 2.1 12a10.1 10.1 0 0 0 9.9 10"></path>
            </svg>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="向全站 AI 导师提问，或实时筛选文章..."
              class="flex-1 min-w-0 bg-transparent border-none outline-none text-sm text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
            />
            <span
              v-if="searchQuery.trim() && !pending"
              class="hidden sm:inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-mono bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark shrink-0"
            >
              匹配 {{ filteredArticles.length }} 篇
            </span>
            <button
              v-if="searchQuery"
              type="button"
              @click="searchQuery = ''"
              class="w-6 h-6 rounded-full hover:bg-black/[0.05] dark:hover:bg-white/[0.08] text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark flex items-center justify-center apple-spring-fast cursor-pointer shrink-0"
              aria-label="清空输入"
            >
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
            <button
              type="submit"
              class="px-4 py-2 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm flex items-center gap-1.5 cursor-pointer shrink-0"
            >
              <span>问导师</span>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <polyline points="9 18 15 12 9 6"></polyline>
              </svg>
            </button>
          </form>

          <!-- Quick Inspiration Chips -->
          <div class="flex flex-wrap items-center justify-center gap-2 mt-3">
            <span class="text-[11px] text-txt-muted dark:text-txt-dark-muted mr-1 font-mono">灵感探索:</span>
            <button
              v-for="prompt in quickPrompts"
              :key="prompt"
              @click="askPreset(prompt)"
              class="apple-chip px-3 py-1 rounded-full text-xs bg-bg-elevated/70 dark:bg-bg-dark-elevated/70 hover:bg-bg-elevated dark:hover:bg-bg-dark-elevated border border-border/60 dark:border-border-dark/60 text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark shadow-xs cursor-pointer"
            >
              {{ prompt }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- Controls: Stats & iOS Segmented Filter -->
    <section class="max-w-5xl mx-auto px-6 mb-10 animate-fade-in-up" v-if="articles.length">
      <div class="flex flex-col sm:flex-row items-center justify-between gap-4 pb-6 border-b border-border/40 dark:border-border-dark/40">
        <!-- Stats -->
        <div class="flex items-center gap-3 text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span class="flex items-center gap-1 text-txt dark:text-txt-dark font-medium">
            <strong class="font-serif text-lg text-accent dark:text-accent-dark font-bold mr-1">{{ articles.length }}</strong> 篇沉淀
          </span>
          <span>·</span>
          <span>{{ allTags.length }} 个标签主题</span>
        </div>

        <!-- iOS Segmented Filter Tray -->
        <div class="ios-segmented-tray flex flex-wrap items-center gap-1">
          <button
            @click="selectedTag = ''"
            class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
            :class="[
              selectedTag === ''
                ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold'
                : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
            ]"
          >
            全部
          </button>
          <button
            v-for="tag in allTags"
            :key="tag"
            @click="selectedTag = selectedTag === tag ? '' : tag"
            class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
            :class="[
              selectedTag === tag
                ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold'
                : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
            ]"
          >
            {{ tag }}
          </button>
        </div>
      </div>
    </section>

    <!-- Bento Grid Section -->
    <section class="max-w-5xl mx-auto px-6" v-if="filteredArticles.length">
      <!-- Top Bento Row: Featured Article (7 Cols) + Author Bento Card (5 Cols) -->
      <div class="grid lg:grid-cols-12 gap-6 mb-8 items-stretch">
        <!-- Left: Featured Article (7 Cols) -->
        <div class="lg:col-span-7" v-if="filteredArticles[0]">
          <NuxtLink
            :to="`/article/${filteredArticles[0].slug}`"
            class="tonal-card block p-7 sm:p-9 h-full flex flex-col justify-between group relative overflow-hidden"
          >
            <!-- Ambient Accent Gradient Corner -->
            <div class="absolute -right-16 -top-16 w-48 h-48 bg-accent/10 dark:bg-accent-dark/15 rounded-full blur-2xl group-hover:scale-125 apple-spring pointer-events-none"></div>

            <div>
              <div class="flex items-center justify-between gap-2 mb-6">
                <div class="flex items-center gap-2">
                  <span class="inline-flex items-center gap-1.5 text-[11px] font-semibold text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/15 px-3 py-1 rounded-full border border-accent/20 dark:border-accent-dark/25">
                    <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark"></span>
                    {{ filteredArticles[0].isPinned ? '置顶推荐' : '最新发布' }}
                  </span>
                  <span v-if="filteredArticles[0].readingTime" class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
                    {{ filteredArticles[0].readingTime }} min read
                  </span>
                </div>
                <span class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">{{ formatDate(filteredArticles[0].publishedAt || filteredArticles[0].createdAt) }}</span>
              </div>

              <h2 class="font-serif text-2xl sm:text-3xl font-bold leading-snug mb-4 text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast">
                {{ filteredArticles[0].title }}
              </h2>

              <p class="text-sm sm:text-base leading-relaxed text-txt-secondary dark:text-txt-dark-secondary line-clamp-3 mb-6 font-normal">
                {{ filteredArticles[0].summary || filteredArticles[0].description || '点击探索文章完整内容与 AI 精读支持...' }}
              </p>
            </div>

            <div class="pt-6 border-t border-border/40 dark:border-border-dark/40 flex items-center justify-between">
              <div class="flex flex-wrap gap-1.5">
                <span
                  v-for="tag in (filteredArticles[0].tags || []).slice(0, 3)"
                  :key="tag"
                  class="text-[11px] px-2.5 py-0.5 rounded-full bg-black/[0.03] dark:bg-white/[0.05] text-txt-secondary dark:text-txt-dark-secondary"
                >
                  #{{ tag }}
                </span>
              </div>

              <span class="inline-flex items-center gap-1 text-xs font-semibold text-accent dark:text-accent-dark group-hover:translate-x-1 apple-spring-fast">
                <span>阅读文章</span>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                  <line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/>
                </svg>
              </span>
            </div>
          </NuxtLink>
        </div>

        <!-- Right: Author Profile Bento Card (5 Cols) -->
        <div class="lg:col-span-5">
          <AuthorBentoCard @open-sponsor="showSponsorModal = true" />
        </div>
      </div>

      <!-- Remaining Articles: Balanced 3-Column Grid -->
      <div v-if="filteredArticles.length > 1" class="mt-8">
        <div class="flex items-center justify-between mb-5 pl-1">
          <h3 class="text-xs font-semibold uppercase tracking-widest text-txt-muted dark:text-txt-dark-muted font-mono flex items-center gap-2">
            <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark"></span>
            <span>更多沉淀文章</span>
          </h3>
          <span class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">共 {{ filteredArticles.length - 1 }} 篇</span>
        </div>

        <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
          <NuxtLink
            v-for="article in filteredArticles.slice(1)"
            :key="article.id"
            :to="`/article/${article.slug}`"
            class="tonal-card p-6 flex flex-col justify-between group"
          >
            <div>
              <div class="flex items-center justify-between gap-2 mb-3">
                <span v-if="article.tags?.length" class="text-[10px] font-semibold tracking-wider uppercase text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/15 px-2.5 py-0.5 rounded-full">
                  {{ article.tags[0] }}
                </span>
                <span v-else class="text-[10px] text-txt-muted dark:text-txt-dark-muted font-mono">沉淀</span>
                <span class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">{{ formatDate(article.publishedAt || article.createdAt) }}</span>
              </div>

              <h4 class="font-serif text-lg font-bold leading-snug text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast mb-2.5">
                {{ article.title }}
              </h4>

              <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary line-clamp-2 leading-relaxed mb-4">
                {{ article.summary || '点击阅读全文与 AI 精读支持...' }}
              </p>
            </div>

            <div class="pt-3 border-t border-border/30 dark:border-border-dark/30 flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted">
              <span>阅读全文</span>
              <span class="text-accent dark:text-accent-dark group-hover:translate-x-1.5 apple-spring-fast font-semibold">→</span>
            </div>
          </NuxtLink>
        </div>
      </div>
    </section>

    <!-- Loading Skeleton State -->
    <section class="max-w-5xl mx-auto px-6 animate-pulse" v-else-if="pending">
      <div class="grid lg:grid-cols-12 gap-6 mb-8 items-stretch">
        <div class="lg:col-span-7 tonal-card p-7 sm:p-9 h-72 flex flex-col justify-between">
          <div class="space-y-4">
            <div class="h-5 w-24 rounded-full bg-border/50 dark:bg-border-dark/60"></div>
            <div class="h-8 w-3/4 rounded-lg bg-border/50 dark:bg-border-dark/60"></div>
            <div class="h-4 w-full rounded bg-border/40 dark:bg-border-dark/50"></div>
            <div class="h-4 w-5/6 rounded bg-border/40 dark:bg-border-dark/50"></div>
          </div>
          <div class="h-4 w-32 rounded bg-border/40 dark:bg-border-dark/50"></div>
        </div>
        <div class="lg:col-span-5">
          <AuthorBentoCard @open-sponsor="showSponsorModal = true" />
        </div>
      </div>
    </section>

    <!-- Empty State -->
    <section class="max-w-3xl mx-auto px-6 py-20 text-center animate-fade-in-up" v-else>
      <div class="w-16 h-16 rounded-3xl bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark flex items-center justify-center mx-auto mb-4">
        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
          <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
        </svg>
      </div>
      <h3 class="font-serif text-xl font-bold mb-2 text-txt dark:text-txt-dark">花园正在蓄力萌芽</h3>
      <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary">在所选分类下暂无文章，请尝试切换标签查看。</p>
    </section>

    <!-- Sponsor Modal -->
    <SponsorModal v-model="showSponsorModal" />
  </div>
</template>

<script setup>
const router = useRouter()
const searchQuery = ref('')
const showSponsorModal = ref(false)

const quickPrompts = [
  '✦ 博客架构实现',
  '✦ Notion 如何自动同步',
  '✦ 什么是 RAG 知识库',
  '✦ 了解博主 jycicy'
]

const { data: articleData, pending } = await useAsyncData('home-articles', async () => {
  try {
    const res = await $fetch(useApiUrl('/articles'))
    return Array.isArray(res) ? res : (res?.articles || [])
  } catch (e) {
    console.error('加载文章失败:', e)
    return []
  }
})

const articles = computed(() => articleData.value || [])

const selectedTag = ref('')

const allTags = computed(() => {
  const tags = new Set()
  articles.value.forEach(a => {
    if (a.tags) a.tags.forEach(t => tags.add(t))
  })
  return [...tags]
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

function handleQuickAsk() {
  const q = searchQuery.value.trim()
  if (!q) return
  router.push({ path: '/chat', query: { q } })
}

function askPreset(promptText) {
  const cleanPrompt = promptText.replace(/^✦\s*/, '')
  router.push({ path: '/chat', query: { q: cleanPrompt } })
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}
</script>

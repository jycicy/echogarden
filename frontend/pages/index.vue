<template>
  <div class="pb-24">
    <!-- 1. Editorial Hero & AI Entry -->
    <section class="max-w-5xl mx-auto px-6 pt-10 pb-14 relative">
      <div class="absolute -top-32 left-1/2 -translate-x-1/2 w-[640px] h-[360px] bg-gradient-to-tr from-accent/15 via-accent/5 to-transparent dark:from-accent-dark/15 dark:via-accent-dark/5 dark:to-transparent rounded-full blur-3xl -z-10 animate-float pointer-events-none"></div>

      <div class="max-w-3xl mx-auto text-center flex flex-col items-center animate-fade-in-up">
        <div class="inline-flex items-center gap-2 px-3.5 py-1 rounded-full text-xs font-mono font-medium mb-6 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark border border-accent/20 dark:border-accent-dark/25 shadow-sm">
          <span class="w-2 h-2 rounded-full bg-accent dark:bg-accent-dark animate-pulse"></span>
          <span>ECHOGARDEN · PERSONAL DIGITAL GARDEN</span>
        </div>

        <h1 class="font-serif text-4xl sm:text-5xl md:text-6xl font-bold leading-[1.15] mb-5 text-txt dark:text-txt-dark tracking-tight">
          把想法种进土里，<br class="hidden sm:inline">等它长出<span class="text-accent dark:text-accent-dark relative inline-block mx-1">回声<span class="absolute bottom-1 left-0 w-full h-[6px] bg-accent/20 dark:bg-accent-dark/25 -z-10 rounded-full"></span></span>。
        </h1>

        <p class="text-base sm:text-lg text-txt-secondary dark:text-txt-dark-secondary max-w-xl mx-auto leading-relaxed mb-8">
          一座融合工程实践、算法思考、二次元私藏与 RAG AI 分身的个人数字花园。
        </p>

        <!-- Primary AI Ask Capsule -->
        <div class="w-full max-w-2xl">
          <form @submit.prevent="handleQuickAsk" class="google-search-pill p-2 pl-5 flex items-center gap-2.5 sm:gap-3">
            <svg class="w-5 h-5 text-accent dark:text-accent-dark flex-shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
              <path d="M12 12 2.1 12a10.1 10.1 0 0 0 9.9 10"></path>
            </svg>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="向全站 AI 导师提问关于技术笔记或博客的任何问题..."
              class="flex-1 min-w-0 bg-transparent border-none outline-none text-sm text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
            />
            <button
              v-if="searchQuery"
              type="button"
              @click="searchQuery = ''"
              class="w-6 h-6 rounded-full hover:bg-black/[0.05] dark:hover:bg-white/[0.08] text-txt-muted flex items-center justify-center cursor-pointer"
              aria-label="清空"
            >
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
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

          <div class="flex flex-wrap items-center justify-center gap-2 mt-3.5">
            <span class="text-[11px] text-txt-muted dark:text-txt-dark-muted mr-1 font-mono">快速提问:</span>
            <button
              v-for="prompt in quickPrompts"
              :key="prompt"
              @click="askPreset(prompt)"
              class="apple-chip px-3 py-1 rounded-full text-xs border border-border/60 dark:border-border-dark/60 text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark cursor-pointer"
            >
              {{ prompt }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 2. Garden Four-Channel Dashboard -->
    <section class="max-w-5xl mx-auto px-6 mb-10 animate-fade-in-up">
      <div class="flex items-center justify-between mb-4 px-1">
        <span class="text-[11px] font-mono uppercase tracking-widest text-txt-muted dark:text-txt-dark-muted flex items-center gap-2">
          <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark"></span>
          <span>GARDEN CHANNELS · 花园仪表盘</span>
        </span>
        <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
          共 {{ totalEntries }} 份数字沉淀
        </span>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <NuxtLink
          v-for="card in dashboardCards"
          :key="card.to"
          :to="card.to"
          class="tonal-card p-5 sm:p-6 group relative overflow-hidden flex flex-col justify-between min-h-[152px]"
        >
          <div class="absolute -right-8 -top-8 w-24 h-24 rounded-full blur-2xl opacity-0 group-hover:opacity-100 transition-opacity duration-500 pointer-events-none" :class="card.glowClass"></div>

          <div class="flex items-center justify-between mb-5">
            <div class="w-9 h-9 rounded-2xl flex items-center justify-center" :class="card.iconBgClass">
              <svg v-if="card.key === 'dev'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>
              <svg v-else-if="card.key === 'algo'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/></svg>
              <svg v-else-if="card.key === 'acg'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
              <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
            </div>

            <span class="px-2.5 py-0.5 rounded-full text-[11px] font-mono font-semibold bg-black/[0.04] dark:bg-white/[0.06] text-txt-secondary dark:text-txt-dark-secondary">
              {{ card.countText }}
            </span>
          </div>

          <div>
            <div class="flex items-center justify-between">
              <h2 class="font-serif text-lg font-bold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast">
                {{ card.title }}
              </h2>
              <span class="text-xs text-txt-muted dark:text-txt-dark-muted group-hover:translate-x-1 group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast">→</span>
            </div>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1 line-clamp-1">
              {{ card.desc }}
            </p>
          </div>
        </NuxtLink>
      </div>
    </section>

    <!-- 3. Garden Showcase & Author Introduction Bento -->
    <section class="max-w-5xl mx-auto px-6 animate-fade-in-up">
      <div class="grid lg:grid-cols-12 gap-6 items-stretch">
        <!-- Left (7 Cols): Site Introduction & Architectural Pillars -->
        <div class="lg:col-span-7 tonal-card p-7 sm:p-9 flex flex-col justify-between relative overflow-hidden">
          <div class="absolute -left-16 -bottom-16 w-48 h-48 bg-accent/8 dark:bg-accent-dark/12 rounded-full blur-3xl pointer-events-none"></div>

          <div>
            <div class="flex items-center justify-between mb-5">
              <span class="inline-flex items-center gap-1.5 text-[11px] font-mono font-semibold text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/15 px-3 py-1 rounded-full border border-accent/20 dark:border-accent-dark/25">
                ABOUT THIS GARDEN
              </span>
              <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">v2.0 · Standalone</span>
            </div>

            <h2 class="font-serif text-2xl sm:text-3xl font-bold text-txt dark:text-txt-dark leading-snug mb-3">
              不只是静态文章列表，<br>而是一套可生长的知识系统。
            </h2>
            <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed mb-6">
              告别繁琐堆砌与冗长信息流，EchoGarden 将写作、技术归档、生活碎片与智能检索优雅地收敛在一处。
            </p>

            <!-- Three Clean Feature Pillars -->
            <div class="space-y-3">
              <div
                v-for="pillar in pillars"
                :key="pillar.code"
                class="p-3.5 rounded-2xl bg-black/[0.02] dark:bg-white/[0.03] border border-border/50 dark:border-border-dark/50 flex items-start gap-3.5"
              >
                <span class="text-[11px] font-mono font-bold text-accent dark:text-accent-dark pt-0.5 shrink-0">
                  {{ pillar.code }}
                </span>
                <div class="min-w-0">
                  <h3 class="text-xs sm:text-sm font-semibold text-txt dark:text-txt-dark">{{ pillar.title }}</h3>
                  <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-0.5 leading-relaxed">{{ pillar.detail }}</p>
                </div>
              </div>
            </div>
          </div>

          <div class="pt-6 mt-6 border-t border-border/40 dark:border-border-dark/40 flex flex-wrap items-center justify-between gap-3">
            <NuxtLink to="/about" class="inline-flex items-center gap-1.5 text-xs font-semibold text-txt dark:text-txt-dark hover:text-accent dark:hover:text-accent-dark apple-spring-fast">
              <span>了解更多关于我与技术栈</span>
              <span>→</span>
            </NuxtLink>
            <button
              v-if="!isAuthenticated"
              @click="openAuthModal('register')"
              class="text-xs font-mono text-accent dark:text-accent-dark hover:underline cursor-pointer"
            >
              注册成员解锁完整笔记 →
            </button>
            <NuxtLink
              v-else
              to="/channel/dev"
              class="text-xs font-mono text-accent dark:text-accent-dark hover:underline"
            >
              进入笔记阅读 →
            </NuxtLink>
          </div>
        </div>

        <!-- Right (5 Cols): Author Profile Card -->
        <div class="lg:col-span-5">
          <AuthorBentoCard @open-sponsor="showSponsorModal = true" />
        </div>
      </div>
    </section>

    <SponsorModal v-model="showSponsorModal" />
  </div>
</template>

<script setup>
const router = useRouter()
const { isAuthenticated, openAuthModal } = useAuth()
const searchQuery = ref('')
const showSponsorModal = ref(false)

const quickPrompts = [
  '✦ 博客架构是如何实现的',
  '✦ 后端性能与缓存优化思路',
  '✦ 什么是 pgvector RAG 知识库',
  '✦ 介绍一下博主 jycicy'
]

const pillars = [
  {
    code: '01',
    title: '深度笔记 · KaTeX & Mermaid 渲染',
    detail: '分频道沉淀「开发调优」与「算法笔记」，登录成员可解锁全文精读、目录锚点与 AI 上下文问答。'
  },
  {
    code: '02',
    title: '知识分身 · Spring AI + pgvector RAG',
    detail: '每篇文章发布后异步构建向量索引，通过顶部的智能胶囊随时向全站 AI 导师提问。'
  },
  {
    code: '03',
    title: '生活回声 · 二次元与花园茶室',
    detail: '在技术之外保留一块自留地：番剧游戏评分墙、谈天说地碎碎念以及访客留言板。'
  }
]

const { data: portalData } = await useAsyncData('portal-overview', async () => {
  try {
    return await $fetch(useApiUrl('/portal/overview'))
  } catch (e) {
    console.error('加载门户概览失败:', e)
    return null
  }
})

const stats = computed(() => portalData.value?.stats || {
  devCount: 0,
  algoCount: 0,
  acgCount: 0,
  momentCount: 0,
  guestbookCount: 0
})

const totalEntries = computed(() =>
  (stats.value.devCount || 0) +
  (stats.value.algoCount || 0) +
  (stats.value.acgCount || 0) +
  (stats.value.momentCount || 0) +
  (stats.value.guestbookCount || 0)
)

const dashboardCards = computed(() => [
  {
    key: 'dev',
    to: '/channel/dev',
    title: '开发调优',
    desc: '系统架构、后端工程与性能调优',
    countText: `${stats.value.devCount || 0} 篇`,
    iconBgClass: 'bg-accent/12 dark:bg-accent-dark/15 text-accent dark:text-accent-dark',
    glowClass: 'bg-accent/25 dark:bg-accent-dark/25'
  },
  {
    key: 'algo',
    to: '/channel/algo',
    title: '算法笔记',
    desc: '数据结构、数学推导与算法原理',
    countText: `${stats.value.algoCount || 0} 篇`,
    iconBgClass: 'bg-sky-500/12 text-sky-600 dark:text-sky-400',
    glowClass: 'bg-sky-500/20'
  },
  {
    key: 'acg',
    to: '/acg',
    title: '二次元',
    desc: '番剧、游戏、漫画与音乐私藏',
    countText: `${stats.value.acgCount || 0} 部`,
    iconBgClass: 'bg-amber-500/12 text-amber-600 dark:text-amber-400',
    glowClass: 'bg-amber-500/20'
  },
  {
    key: 'social',
    to: '/moments',
    title: '茶室与留言',
    desc: '谈天说地碎碎念与访客留言墙',
    countText: `${(stats.value.momentCount || 0) + (stats.value.guestbookCount || 0)} 条`,
    iconBgClass: 'bg-emerald-500/12 text-emerald-600 dark:text-emerald-400',
    glowClass: 'bg-emerald-500/20'
  }
])

function handleQuickAsk() {
  const q = searchQuery.value.trim()
  if (!q) return
  router.push({ path: '/chat', query: { q } })
}

function askPreset(promptText) {
  const cleanPrompt = promptText.replace(/^✦\s*/, '')
  router.push({ path: '/chat', query: { q: cleanPrompt } })
}
</script>

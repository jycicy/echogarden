<template>
  <div class="pb-10">
    <!-- =========================================================
         FIRST SCREEN: Looping Orbital Animation + Hero Greeting
         ========================================================= -->
    <section class="min-h-[calc(100dvh-6rem)] max-w-5xl mx-auto px-6 flex flex-col items-center justify-center relative py-8">
      <!-- Ambient Background Glow -->
      <div class="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[560px] h-[320px] bg-gradient-to-tr from-accent/15 via-accent/5 to-transparent dark:from-accent-dark/15 dark:via-accent-dark/5 dark:to-transparent rounded-full blur-3xl -z-10 pointer-events-none"></div>

      <div class="w-full max-w-3xl mx-auto flex flex-col items-center text-center animate-fade-in-up">
        <!-- Looping Orbital Echo Animation -->
        <div class="mb-7">
          <HomeHeroOrbit :avatar-url="settings.authorAvatar" />
        </div>

        <!-- Primary Greeting -->
        <h1 class="font-serif text-3xl sm:text-4xl md:text-[2.85rem] font-bold leading-[1.22] text-txt dark:text-txt-dark tracking-tight mb-4">
          Hello! 欢迎来到
          <span class="text-accent dark:text-accent-dark relative inline-block mx-1">
            Jycicy の Blog.
            <span class="absolute bottom-1 left-0 w-full h-[6px] bg-accent/20 dark:bg-accent-dark/25 -z-10 rounded-full"></span>
          </span>
        </h1>

        <!-- Dynamic Looping Subtitle -->
        <div class="h-7 flex items-center justify-center mb-8 overflow-hidden" @mouseenter="phrasePaused = true" @mouseleave="phrasePaused = false" @focusin="phrasePaused = true" @focusout="phrasePaused = false">
          <Transition name="phrase-slide" mode="out-in">
            <p
              :key="activePhraseIndex"
              class="text-sm sm:text-base text-txt-secondary dark:text-txt-dark-secondary font-serif italic"
            >
              {{ phrases[activePhraseIndex] }}
            </p>
          </Transition>
        </div>

        <!-- AI & Quick Search Capsule -->
        <div class="w-full max-w-xl mb-5">
          <form
            @submit.prevent="handleQuickAsk"
            class="google-search-pill px-4 py-2 sm:px-5 sm:py-2.5 flex items-center gap-2.5"
          >
            <svg
              class="w-4 h-4 text-accent dark:text-accent-dark flex-shrink-0"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <path d="M12 2a10 10 0 1 0 10 10H12V2z" />
              <path d="M12 12 2.1 12a10.1 10.1 0 0 0 9.9 10" />
            </svg>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="向全站 AI 导师提问，或探索花园笔记..."
              class="flex-1 min-w-0 bg-transparent border-none outline-none text-sm text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
              aria-label="向花园提问"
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
              class="px-4 py-1.5 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm flex items-center gap-1 cursor-pointer shrink-0"
            >
              <span>问导师</span>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="9 18 15 12 9 6"/></svg>
            </button>
          </form>

          <div class="mt-3.5 flex flex-wrap items-center justify-center gap-2">
            <button
              v-for="prompt in quietSuggestions"
              :key="prompt"
              type="button"
              @click="askPreset(prompt)"
              class="apple-chip px-3 py-1 rounded-full text-xs border border-border/60 dark:border-border-dark/60 text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark cursor-pointer"
            >
              ✦ {{ prompt }}
            </button>
          </div>
        </div>
      </div>

      <!-- Scroll Down Indicator -->
      <button
        type="button"
        @click="scrollToDashboard"
        class="mt-6 sm:mt-8 inline-flex flex-col items-center gap-1.5 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted hover:text-accent dark:hover:text-accent-dark transition-colors cursor-pointer group"
      >
        <span>向下探索</span>
        <span class="w-6 h-9 rounded-full border border-border dark:border-border-dark flex items-start justify-center p-1.5 group-hover:border-accent dark:group-hover:border-accent-dark transition-colors">
          <span class="w-1 h-2 rounded-full bg-accent dark:bg-accent-dark animate-bounce"></span>
        </span>
      </button>
    </section>

    <!-- =========================================================
         SECOND SCREEN: Site Status Dashboard
         ========================================================= -->
    <section id="dashboard" class="max-w-5xl mx-auto px-6 pt-10 pb-12 scroll-mt-24">
      <!-- Telemetry Header Bar -->
      <div v-scroll-reveal class="tonal-card p-4 sm:px-6 sm:py-4 mb-6 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div class="flex items-center gap-3">
<span class="h-2.5 w-2.5 rounded-full bg-accent dark:bg-accent-dark" aria-hidden="true"></span>
          <span class="text-xs font-mono font-semibold tracking-wider text-txt dark:text-txt-dark">
            GARDEN TELEMETRY · 全站状态仪表盘
          </span>
        </div>

        <div class="flex flex-wrap items-center gap-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
          <span class="px-2.5 py-0.5 rounded-full bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark font-medium">
            {{ timeGreeting }}
          </span>
          <span>·</span>
          <span>总沉淀 <strong class="text-txt dark:text-txt-dark">{{ totalEntriesText }}</strong> 项</span>
          <span>·</span>
          <span>Spring Boot + Nuxt 3 + pgvector</span>
        </div>
      </div>

      <!-- Four-Channel Dashboard Bento -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        <NuxtLink
          v-for="(card, cardIndex) in dashboardCards"
          :key="card.key"
          :to="card.to"
          v-scroll-reveal="cardIndex * 70"
          class="tonal-card tonal-card--interactive p-5 sm:p-6 group relative overflow-hidden flex flex-col justify-between min-h-[164px]"
        >
          <div class="absolute -right-8 -top-8 w-24 h-24 rounded-full blur-2xl opacity-0 group-hover:opacity-100 transition-opacity duration-500 pointer-events-none" :class="card.glowClass"></div>

          <div class="flex items-center justify-between mb-4">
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
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1 mb-3 line-clamp-1">
              {{ card.desc }}
            </p>
            <!-- Mini Activity Gauge -->
            <div class="h-1 w-full rounded-full bg-black/[0.04] dark:bg-white/[0.06] overflow-hidden">
              <div class="h-full rounded-full transition-all duration-700" :class="card.barClass" :style="{ width: `${card.ratio}%` }"></div>
            </div>
          </div>
        </NuxtLink>
      </div>

      <!-- =========================================================
           FUN INTERACTIVE BENTO: Random Echo Capsule + Feature Explorer + Author
           ========================================================= -->
      <div class="grid lg:grid-cols-12 gap-6 items-stretch mb-8">
        <!-- Left (7 Cols): Echo Capsule Drawer + Interactive Architecture Tabs -->
        <div class="lg:col-span-7 flex flex-col gap-6">
          <!-- Fun Widget 1: Random Echo Capsule (摇一摇抽灵感) -->
          <div v-scroll-reveal class="tonal-card p-6 sm:p-7 relative overflow-hidden">
            <div class="flex items-center justify-between mb-4">
              <div class="flex items-center gap-2">
                <span class="w-2 h-2 rounded-full bg-amber-500 animate-pulse"></span>
                <span class="text-xs font-mono font-semibold uppercase tracking-wider text-txt-secondary dark:text-txt-dark-secondary">
                  ECHO CAPSULE · 灵感扭蛋机
                </span>
              </div>
              <button
                type="button"
                @click="drawRandomEcho"
                class="px-3 py-1 rounded-full bg-accent/10 dark:bg-accent-dark/15 hover:bg-accent dark:hover:bg-accent-dark text-accent dark:text-accent-dark hover:text-white text-xs font-medium apple-spring-fast flex items-center gap-1.5 cursor-pointer active:scale-95"
              >
                <svg class="w-3.5 h-3.5 transition-transform duration-500" :class="{ 'rotate-180': spinningEcho }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                  <polyline points="23 4 23 10 17 10"/><polyline points="1 20 1 14 7 14"/><path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
                </svg>
                <span>换一条回声</span>
              </button>
            </div>

            <Transition name="phrase-slide" mode="out-in">
              <div :key="echoIndex" class="p-4 rounded-2xl bg-black/[0.025] dark:bg-white/[0.03] border border-border/50 dark:border-border-dark/50">
                <span class="inline-block text-[10px] font-mono px-2 py-0.5 rounded bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark mb-2">
                  {{ currentEcho.tag }}
                </span>
                <p class="font-serif text-base sm:text-lg text-txt dark:text-txt-dark leading-relaxed">
                  “{{ currentEcho.quote }}”
                </p>
                <div class="flex items-center justify-between mt-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
                  <span>— {{ currentEcho.source }}</span>
                  <NuxtLink :to="currentEcho.to" class="text-accent dark:text-accent-dark hover:underline">
                    去看看 →
                  </NuxtLink>
                </div>
              </div>
            </Transition>
          </div>

          <!-- Fun Widget 2: Interactive Garden Pillars Switcher -->
          <div v-scroll-reveal="70" class="tonal-card p-6 sm:p-7 flex-1 flex flex-col justify-between">
            <div>
              <div class="flex flex-wrap items-center justify-between gap-2 mb-4">
                <span class="text-xs font-mono font-semibold uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">
                  INSIDE ECHOGARDEN · 花园结构图鉴
                </span>
                <div class="ios-segmented-tray inline-flex items-center gap-1">
                  <button
                    v-for="(tab, idx) in gardenTabs"
                    :key="tab.key"
                    type="button"
                    :aria-pressed="activeTabIdx === idx"
                    @click="activeTabIdx = idx"
                    class="px-3 py-1 text-[11px] font-medium rounded-full apple-spring-fast cursor-pointer"
                    :class="activeTabIdx === idx ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary'"
                  >
                    {{ tab.label }}
                  </button>
                </div>
              </div>

              <Transition name="phrase-slide" mode="out-in">
                <div :key="activeTab.key" class="space-y-2.5">
                  <h3 class="font-serif text-xl font-bold text-txt dark:text-txt-dark">
                    {{ activeTab.title }}
                  </h3>
                  <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">
                    {{ activeTab.description }}
                  </p>
                </div>
              </Transition>
            </div>

            <div class="pt-4 mt-4 border-t border-border/40 dark:border-border-dark/40 flex items-center justify-between text-xs">
              <span class="font-mono text-txt-muted dark:text-txt-dark-muted">{{ activeTab.meta }}</span>
              <NuxtLink :to="activeTab.to" class="font-semibold text-accent dark:text-accent-dark hover:underline">
                {{ activeTab.cta }} →
              </NuxtLink>
            </div>
          </div>
        </div>

        <!-- Right (5 Cols): Author Profile Bento Card -->
        <div v-scroll-reveal="70" class="lg:col-span-5">
          <AuthorBentoCard @open-sponsor="openSponsor" />
        </div>
      </div>

      <!-- =========================================================
           MARQUEE RIBBON: Tech Stack & Interests (Hover to pause)
           ========================================================= -->
      <div v-scroll-reveal class="tonal-card py-5 px-2 overflow-hidden marquee-wrap space-y-3">
        <div class="animate-marquee gap-3" aria-hidden="true">
          <span
            v-for="(item, idx) in [...techTrack, ...techTrack]"
            :key="`t1-${idx}`"
            class="px-4 py-1.5 rounded-full text-xs font-mono border border-border/60 dark:border-border-dark/60 bg-bg/70 dark:bg-bg-dark/60 text-txt-secondary dark:text-txt-dark-secondary whitespace-nowrap"
          >
            {{ item }}
          </span>
        </div>
        <div class="animate-marquee-reverse gap-3" aria-hidden="true">
          <span
            v-for="(item, idx) in [...interestTrack, ...interestTrack]"
            :key="`t2-${idx}`"
            class="px-4 py-1.5 rounded-full text-xs font-serif border border-accent/20 dark:border-accent-dark/20 bg-accent/5 dark:bg-accent-dark/10 text-accent dark:text-accent-dark whitespace-nowrap"
          >
            {{ item }}
          </span>
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
const router = useRouter()
const { settings, refreshSettings } = useSiteSettings()

const searchQuery = ref('')
const { openSponsor } = useSponsorModal()
const activePhraseIndex = ref(0)
const echoIndex = ref(0)
const spinningEcho = ref(false)
const activeTabIdx = ref(0)
const timeGreeting = ref('欢迎来到数字花园')
const phrasePaused = ref(false)
const { prefersReducedMotion, scrollBehavior } = useReducedMotion()

const phrases = [
  '把想法种进土里，等它长出回声。',
  '记录后端工程调优、数据结构与 AI 架构探索。',
  '在代码之外，也收藏番剧、音乐与生活里的碎碎念。'
]

const quietSuggestions = [
  '博客架构是如何实现的',
  '什么是 pgvector RAG',
  '介绍一下博主'
]

const echoPool = [
  {
    tag: 'ENGINEERING',
    quote: '过早优化是万恶之源，但理解数据流向与边界本身就是优雅工程的起点。',
    source: '开发调优随笔',
    to: '/channel/dev'
  },
  {
    tag: 'AI & RAG',
    quote: '把散落的笔记切成向量存入 pgvector，每一篇文章都能成为会对话的知识分身。',
    source: 'EchoGarden AI Mentor',
    to: '/chat'
  },
  {
    tag: 'ALGORITHM',
    quote: '所有的动态规划，本质上都是在有向无环图上寻找最优子结构的拓扑序。',
    source: '算法笔记专栏',
    to: '/channel/algo'
  },
  {
    tag: 'ACG & LIFE',
    quote: '认真对待热爱的作品，和认真写好每一行代码一样重要。',
    source: '二次元私藏墙',
    to: '/acg'
  },
  {
    tag: 'GUESTBOOK',
    quote: '一座真正的数字花园，应该听得见访客留下的回声。欢迎来留言板坐坐！',
    source: '花园茶室',
    to: '/guestbook'
  }
]

const gardenTabs = [
  {
    key: 'notes',
    label: '深读笔记',
    title: '分频道沉淀 · 登录解锁全文精读',
    description: '技术笔记按「开发调优」与「算法」分频道组织，支持 Markdown、KaTeX 数学公式、Mermaid 流程图以及全屏目录导航。登录后即可解锁完整正文与 AI 单篇精读助手。',
    meta: 'Markdown · KaTeX · Mermaid · Auth Gate',
    to: '/channel/dev',
    cta: '进入开发调优频道'
  },
  {
    key: 'ai',
    label: 'AI 分身',
    title: 'Spring AI + pgvector 全站知识库问答',
    description: '每篇文章发布或更新时自动异步构建向量索引。无论是首页胶囊还是 AI 导师页面，都可以随时检索全站笔记并流式回答你的问题。',
    meta: 'Spring AI · pgvector · Async Indexing',
    to: '/chat',
    cta: '唤醒 AI 导师'
  },
  {
    key: 'life',
    label: '茶室与热爱',
    title: '二次元海报墙 · 谈天说地 · 留言板',
    description: '博客不止有严肃的技术文档。你可以逛逛二次元评分档案，在谈天说地看博主的图文日常，或者在留言板贴一张属于你的便签。',
    meta: 'ACG Archive · Moments · Guestbook',
    to: '/acg',
    cta: '逛逛二次元私藏'
  }
]

const techTrack = [
  'Java 17',
  'Spring Boot 3.3',
  'Spring AI',
  'PostgreSQL + pgvector',
  'MyBatis-Plus',
  'Caffeine Cache',
  'Nuxt 3 SSR',
  'Vue 3',
  'Tailwind CSS',
  'KaTeX',
  'Mermaid'
]

const interestTrack = [
  '后端性能调优',
  '分布式系统',
  '数据结构与算法',
  'RAG 知识库',
  '番剧收藏',
  '独立博客美学',
  '咖啡与深夜编码',
  '数字花园'
]

const activeTab = computed(() => gardenTabs[activeTabIdx.value])
const currentEcho = computed(() => echoPool[echoIndex.value])

const { data: portalData } = await useAsyncData('portal-overview', async () => {
  try {
    return await $fetch(useApiUrl('/portal/overview'))
  } catch (e) {
    console.error('加载门户概览失败:', e)
    return null
  }
})

const statsAvailable = computed(() => Boolean(portalData.value?.stats))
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

const totalEntriesText = computed(() => statsAvailable.value ? totalEntries.value : '—')

const dashboardCards = computed(() => {
  const total = Math.max(1, totalEntries.value)
  const ratioFor = (count) => statsAvailable.value && count > 0
    ? Math.round((count / total) * 100)
    : 0
  const countFor = (count, unit) => statsAvailable.value ? `${count || 0} ${unit}` : '—' 
  return [
    {
      key: 'dev',
      to: '/channel/dev',
      title: '开发调优',
      desc: '系统架构、后端工程与性能调优',
      countText: countFor(stats.value.devCount, '篇'),
      ratio: ratioFor(stats.value.devCount || 0),
      iconBgClass: 'bg-accent/12 dark:bg-accent-dark/15 text-accent dark:text-accent-dark',
      glowClass: 'bg-accent/25 dark:bg-accent-dark/25',
      barClass: 'bg-accent dark:bg-accent-dark'
    },
    {
      key: 'algo',
      to: '/channel/algo',
      title: '算法笔记',
      desc: '数据结构、数学推导与算法原理',
      countText: countFor(stats.value.algoCount, '篇'),
      ratio: ratioFor(stats.value.algoCount || 0),
      iconBgClass: 'bg-sky-500/12 text-sky-600 dark:text-sky-400',
      glowClass: 'bg-sky-500/20',
      barClass: 'bg-sky-500'
    },
    {
      key: 'acg',
      to: '/acg',
      title: '二次元',
      desc: '番剧、游戏、漫画与音乐私藏',
      countText: countFor(stats.value.acgCount, '部'),
      ratio: ratioFor(stats.value.acgCount || 0),
      iconBgClass: 'bg-amber-500/12 text-amber-600 dark:text-amber-400',
      glowClass: 'bg-amber-500/20',
      barClass: 'bg-amber-500'
    },
    {
      key: 'social',
      to: '/moments',
      title: '谈天说地',
      desc: '碎碎念与日常回声',
      countText: countFor(stats.value.momentCount, '条'),
      ratio: ratioFor(stats.value.momentCount || 0),
      iconBgClass: 'bg-emerald-500/12 text-emerald-600 dark:text-emerald-400',
      glowClass: 'bg-emerald-500/20',
      barClass: 'bg-emerald-500'
    }
  ]
})

let phraseTimer = null

function startPhraseTimer() {
  stopPhraseTimer()
  if (prefersReducedMotion.value) return
  phraseTimer = setInterval(() => {
    if (!phrasePaused.value) {
      activePhraseIndex.value = (activePhraseIndex.value + 1) % phrases.length
    }
  }, 4200)
}

function stopPhraseTimer() {
  if (phraseTimer) clearInterval(phraseTimer)
  phraseTimer = null
}

watch(prefersReducedMotion, (reduced) => {
  if (reduced) {
    stopPhraseTimer()
    activePhraseIndex.value = 0
  } else {
    startPhraseTimer()
  }
})

onMounted(() => {
  refreshSettings()

  const h = new Date().getHours()
  if (h < 6) timeGreeting.value = '深夜灵感时段 · Late Night'
  else if (h < 12) timeGreeting.value = '早安花园 · Morning'
  else if (h < 18) timeGreeting.value = '午后思考 · Afternoon'
  else timeGreeting.value = '夜晚漫游 · Evening'

  startPhraseTimer()
})

onBeforeUnmount(() => {
  stopPhraseTimer()
})

function drawRandomEcho() {
  spinningEcho.value = true
  echoIndex.value = (echoIndex.value + 1 + Math.floor(Math.random() * (echoPool.length - 1))) % echoPool.length
  setTimeout(() => {
    spinningEcho.value = false
  }, 450)
}

function scrollToDashboard() {
  if (!import.meta.client) return
  const el = document.getElementById('dashboard')
  if (el) {
    el.scrollIntoView({ behavior: scrollBehavior.value, block: 'start' })
  }
}

function handleQuickAsk() {
  const q = searchQuery.value.trim()
  if (!q) return
  router.push({ path: '/chat', query: { q } })
}

function askPreset(promptText) {
  router.push({ path: '/chat', query: { q: promptText } })
}
</script>

<style scoped>
.phrase-slide-enter-active,
.phrase-slide-leave-active {
  transition: all 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}
.phrase-slide-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.phrase-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>

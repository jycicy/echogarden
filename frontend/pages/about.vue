<template>
  <div class="pb-16">
    <!-- =========================================================
         FULL-BLEED EDITORIAL HERO: 6-Axis 3D Orbital Gyroscope + Gardener Identity
         ========================================================= -->
    <section
      aria-label="关于园丁"
      class="relative w-full -mt-24 min-h-[72dvh] lg:min-h-[76dvh] flex flex-col justify-between overflow-hidden px-5 sm:px-8 xl:px-14 pt-24 pb-0 cursor-crosshair"
      @pointermove="handleStagePointerMove"
      @pointerleave="handleStagePointerLeave"
      @click="handleStageClick"
    >
      <AboutOrbitalStage ref="orbitalRef">
        <template #nucleus>
          <div class="pointer-events-auto animate-fade-in-up flex flex-col items-center">
            <HomeHeroOrbit :avatar-url="settings.authorAvatar" />
            <div class="mt-3 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/75 dark:bg-[#141418]/75 border border-black/[0.06] dark:border-white/[0.1] backdrop-blur-md text-[10px] font-mono tracking-[0.14em] text-txt-secondary dark:text-txt-dark-secondary shadow-xs">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
              <span>@{{ settings.authorName || 'jycicy' }}</span>
            </div>
          </div>
        </template>
      </AboutOrbitalStage>

      <!-- Leica / Linear Architectural Corner Reticles -->
      <div class="pointer-events-none hidden lg:block absolute inset-x-8 xl:inset-x-14 top-24 bottom-8 z-[5]" aria-hidden="true">
        <span class="absolute top-0 left-0 w-3 h-3 border-t border-l border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute top-0 right-0 w-3 h-3 border-t border-r border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute bottom-0 left-0 w-3 h-3 border-b border-l border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute bottom-0 right-0 w-3 h-3 border-b border-r border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute top-0.5 left-5 text-[9.5px] font-mono tracking-[0.18em] text-txt-muted/65 dark:text-txt-dark-muted/65">
          CURATOR DOSSIER · ECHO GARDEN
        </span>
        <span class="absolute top-0.5 right-5 text-[9.5px] font-mono tracking-[0.18em] text-txt-muted/65 dark:text-txt-dark-muted/65">
          KEYS [SPACE] · CLICK TO PULSE
        </span>
      </div>

      <!-- Main Hero Content Layer -->
      <div class="relative z-10 w-full max-w-[1200px] mx-auto flex-1 flex flex-col justify-end lg:justify-center pt-[44dvh] lg:pt-8 pb-10 lg:pb-12 pointer-events-none">
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-8 items-center">
          <!-- Left (6 cols): Swiss Editorial Typography, Poetic Bio & Layered Actions -->
          <div class="lg:col-span-6 flex flex-col items-start pointer-events-auto animate-fade-in-up">
            <!-- Kicker Pill -->
            <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white/80 dark:bg-white/[0.06] border border-black/[0.07] dark:border-white/[0.11] backdrop-blur-md text-[10px] font-mono tracking-[0.16em] text-txt-secondary dark:text-txt-dark-secondary shadow-xs mb-5">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
              <span>ABOUT THE GARDENER · 关于园丁</span>
            </div>

            <!-- Two-Line Magazine Display Title -->
            <h1 class="font-sans text-3xl sm:text-4xl xl:text-[3rem] font-semibold tracking-[-0.032em] leading-[1.18] text-txt dark:text-txt-dark mb-3">
              <span class="block text-txt-secondary dark:text-txt-dark-secondary text-xl sm:text-2xl font-medium tracking-[-0.02em] mb-1.5">
                你好，我是
              </span>
              <span class="font-bold bg-gradient-to-r from-[#D97757] via-[#6366F1] to-[#38BDF8] dark:from-[#F09A80] dark:via-[#8B93F8] dark:to-[#56CCF2] bg-clip-text text-transparent">
                {{ settings.authorName }}
              </span>
            </h1>

            <!-- Role Subtitle -->
            <p class="text-[11px] sm:text-xs font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-5">
              {{ settings.authorRole || 'Full-Stack Engineer & Digital Gardener' }}
            </p>

            <!-- Editorial Bio with Left Hairline Accent -->
            <p class="text-sm sm:text-[15px] leading-relaxed text-txt-secondary dark:text-txt-dark-secondary max-w-md pl-4 border-l-2 border-black/[0.14] dark:border-white/[0.18] mb-7">
              {{ settings.authorBio }}
            </p>

            <!-- Tier 1: Primary CTAs -->
            <div class="flex flex-wrap items-center gap-2.5 mb-5">
              <NuxtLink
                to="/chat"
                class="px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:-translate-y-0.5 hover:opacity-95 active:scale-[0.98] transition-all duration-300 inline-flex items-center gap-1.5 group shadow-sm"
              >
                <span>和我的 AI 分身聊聊</span>
                <span class="group-hover:translate-x-0.5 transition-transform" aria-hidden="true">→</span>
              </NuxtLink>

              <NuxtLink
                to="/guestbook"
                class="px-4 py-2.5 rounded-full bg-white/80 dark:bg-white/[0.06] backdrop-blur-md border border-black/[0.08] dark:border-white/[0.12] text-xs font-medium text-txt dark:text-txt-dark hover:-translate-y-0.5 active:scale-[0.98] transition-all duration-300"
              >
                去留言板打个招呼
              </NuxtLink>
            </div>

            <!-- Tier 2: Quiet Direct Social & Coffee Strip -->
            <div class="flex flex-wrap items-center gap-x-4 gap-y-2 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
              <a
                v-if="settings.githubUrl"
                :href="settings.githubUrl"
                target="_blank"
                rel="noopener"
                class="inline-flex items-center gap-1 hover:text-txt dark:hover:text-txt-dark transition-colors"
              >
                <span>GitHub</span>
                <span class="opacity-60" aria-hidden="true">↗</span>
              </a>
              <span v-if="settings.githubUrl && settings.email" class="opacity-30" aria-hidden="true">/</span>
              <a
                v-if="settings.email"
                :href="`mailto:${settings.email}`"
                class="inline-flex items-center gap-1 hover:text-txt dark:hover:text-txt-dark transition-colors"
              >
                <span>Email</span>
                <span class="opacity-60" aria-hidden="true">↗</span>
              </a>
              <span v-if="settings.githubUrl || settings.email" class="opacity-30" aria-hidden="true">/</span>
              <button
                type="button"
                @click="openSponsor"
                class="inline-flex items-center gap-1.5 hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer"
              >
                <span>投喂咖啡</span>
                <span class="opacity-60" aria-hidden="true">☕</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Centered 1px Luminous Hairline Divider -->
      <div
        class="relative z-10 w-full max-w-6xl mx-auto h-px bg-gradient-to-r from-transparent via-black/[0.12] dark:via-white/[0.16] to-transparent pointer-events-none"
        aria-hidden="true"
      ></div>
    </section>

    <!-- =========================================================
         BODY SECTIONS: Asymmetric Editorial Dossier & Architecture
         ========================================================= -->
    <div class="about-body max-w-6xl mx-auto px-5 sm:px-6 pt-12 sm:pt-16 space-y-16">
      <!-- SECTION 1: 12-Column Garden Manifesto + Live Telemetry / Now Card -->
      <section v-scroll-reveal aria-label="花园自述与此刻状态" class="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        <!-- Left (7 cols): Garden Story & Craft Pillars -->
        <div
          @pointermove="handleCardSpotlight"
          class="about-glass about-spotlight-card lg:col-span-7 rounded-[28px] p-7 sm:p-9 flex flex-col justify-between gap-7"
        >
          <div class="relative z-10">
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-2.5">
              GARDEN MANIFESTO · 花园自述
            </p>
            <h2 class="font-sans text-2xl sm:text-[1.75rem] font-bold tracking-tight text-txt dark:text-txt-dark mb-4 leading-snug">
              一座会生长、也能听见回声的数字花园
            </h2>
            <p class="text-sm leading-relaxed text-txt-secondary dark:text-txt-dark-secondary mb-3.5">
              EchoGarden 是我亲手设计并持续打磨的数字花园：它不像传统博客那样只按时间线性堆叠，而是按主题与兴趣长成不同区域——后端工程调优、算法与大模型实践、二次元视觉私藏，以及随时可以坐下来聊两句的茶室与留言墙。
            </p>
            <p class="text-sm leading-relaxed text-txt-secondary dark:text-txt-dark-secondary">
              我相信每一次真诚的记录，都会在未来的某个时刻长出意想不到的回声。这里没有流量焦虑，只有克制的审美、可复用的工程思考，以及对生活细节的认真收藏。
            </p>
          </div>

          <div class="relative z-10 grid grid-cols-1 sm:grid-cols-3 gap-3 pt-5 border-t border-black/[0.06] dark:border-white/[0.08]">
            <div class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.035] border border-black/[0.04] dark:border-white/[0.06]">
              <p class="text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">01 · Focus</p>
              <p class="text-xs sm:text-[13px] font-semibold text-txt dark:text-txt-dark mt-1">后端架构 · 算法 · AI</p>
            </div>
            <div class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.035] border border-black/[0.04] dark:border-white/[0.06]">
              <p class="text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">02 · Aesthetic</p>
              <p class="text-xs sm:text-[13px] font-semibold text-txt dark:text-txt-dark mt-1">克制 · 精密 · 交互质感</p>
            </div>
            <div class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.035] border border-black/[0.04] dark:border-white/[0.06]">
              <p class="text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">03 · Off-Duty</p>
              <p class="text-xs sm:text-[13px] font-semibold text-txt dark:text-txt-dark mt-1">番剧 · 原声 · 城市漫游</p>
            </div>
          </div>
        </div>

        <!-- Right (5 cols): Live Garden Telemetry & "Now" Focus Card -->
        <div
          @pointermove="handleCardSpotlight"
          class="about-glass about-spotlight-card lg:col-span-5 rounded-[28px] p-7 sm:p-8 flex flex-col justify-between gap-6"
        >
          <div class="relative z-10">
            <div class="flex items-center justify-between gap-2 mb-5">
              <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                LIVE TELEMETRY · 花园脉搏
              </p>
              <span class="inline-flex items-center gap-1.5 text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">
                <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                <span>ACTIVE</span>
              </span>
            </div>

            <!-- Live Counts Matrix -->
            <div class="grid grid-cols-3 gap-2.5 mb-6">
              <NuxtLink
                to="/channel/dev"
                class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.05] dark:border-white/[0.07] hover:border-txt/25 dark:hover:border-txt-dark/25 transition-colors group"
              >
                <span class="block text-xl sm:text-2xl font-mono font-bold text-txt dark:text-txt-dark tabular-nums">
                  {{ statsAvailable ? (stats.devCount + stats.algoCount) : '—' }}
                </span>
                <span class="mt-1 block text-[10.5px] text-txt-muted dark:text-txt-dark-muted group-hover:text-txt dark:group-hover:text-txt-dark transition-colors">
                  技术与算法
                </span>
              </NuxtLink>
              <NuxtLink
                to="/acg"
                class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.05] dark:border-white/[0.07] hover:border-txt/25 dark:hover:border-txt-dark/25 transition-colors group"
              >
                <span class="block text-xl sm:text-2xl font-mono font-bold text-txt dark:text-txt-dark tabular-nums">
                  {{ statsAvailable ? stats.acgCount : '—' }}
                </span>
                <span class="mt-1 block text-[10.5px] text-txt-muted dark:text-txt-dark-muted group-hover:text-txt dark:group-hover:text-txt-dark transition-colors">
                  二次元私藏
                </span>
              </NuxtLink>
              <NuxtLink
                to="/guestbook"
                class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.05] dark:border-white/[0.07] hover:border-txt/25 dark:hover:border-txt-dark/25 transition-colors group"
              >
                <span class="block text-xl sm:text-2xl font-mono font-bold text-txt dark:text-txt-dark tabular-nums">
                  {{ statsAvailable ? (stats.momentCount + stats.guestbookCount) : '—' }}
                </span>
                <span class="mt-1 block text-[10.5px] text-txt-muted dark:text-txt-dark-muted group-hover:text-txt dark:group-hover:text-txt-dark transition-colors">
                  茶室与回声
                </span>
              </NuxtLink>
            </div>

            <!-- Now / Recent Focus List -->
            <p class="text-[10px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-3">
              NOW · 近期专注
            </p>
            <ul class="space-y-2.5">
              <li v-for="item in nowItems" :key="item.text" class="flex items-start gap-2.5 text-xs text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">
                <span class="mt-1.5 w-1.5 h-1.5 rounded-full shrink-0" :class="item.dot" aria-hidden="true"></span>
                <span>{{ item.text }}</span>
              </li>
            </ul>
          </div>

          <!-- Quick Jump Strip -->
          <div class="relative z-10 pt-4 border-t border-black/[0.06] dark:border-white/[0.08] flex items-center justify-between text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
            <span>EVERY ECHO READ & REPLIED</span>
            <NuxtLink to="/moments" class="text-txt dark:text-txt-dark hover:opacity-75 transition-opacity">
              谈天说地 →
            </NuxtLink>
          </div>
        </div>
      </section>

      <!-- SECTION 2: Garden Principles (Tactile 3-Column Index) -->
      <section v-scroll-reveal aria-label="花园理念">
        <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-2 mb-6">
          <div>
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1.5">
              PRINCIPLES · 创作准则
            </p>
            <h2 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">
              我如何打理这座数字花园
            </h2>
          </div>
          <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
            03 CORE TENETS
          </span>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div
            v-for="(principle, idx) in principles"
            :key="principle.no"
            v-scroll-reveal="idx * 65"
            @pointermove="handleCardSpotlight"
            class="about-glass about-spotlight-card rounded-[24px] p-6 sm:p-7 flex flex-col justify-between gap-6 relative overflow-hidden group transition-transform duration-300 hover:-translate-y-0.5"
          >
            <span
              class="pointer-events-none select-none absolute -top-2 right-4 font-mono text-6xl font-bold tracking-tighter text-black/[0.035] dark:text-white/[0.04] tabular-nums"
              aria-hidden="true"
            >
              {{ principle.no }}
            </span>

            <div class="relative z-10">
              <span class="inline-flex items-center gap-1.5 text-[10.5px] font-mono font-semibold text-txt-muted dark:text-txt-dark-muted tabular-nums">
                <span>{{ principle.no }}</span>
                <span class="opacity-40">/</span>
                <span>{{ principle.tag }}</span>
              </span>
              <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mt-3 mb-2.5">
                {{ principle.title }}
              </h3>
              <p class="text-xs sm:text-[13px] text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">
                {{ principle.desc }}
              </p>
            </div>

            <div class="relative z-10 pt-3.5 border-t border-black/[0.05] dark:border-white/[0.07] flex items-center justify-between text-[10.5px] font-mono text-txt-muted dark:text-txt-dark-muted">
              <span>{{ principle.metric }}</span>
              <span class="w-1.5 h-1.5 rounded-full bg-txt/25 dark:bg-txt-dark/30 group-hover:bg-txt dark:group-hover:bg-txt-dark transition-colors"></span>
            </div>
          </div>
        </div>
      </section>

      <!-- SECTION 3: Layered System Architecture & Tech Stack -->
      <section v-scroll-reveal aria-label="工程与技术栈">
        <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-2 mb-6">
          <div>
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1.5">
              ARCHITECTURE · 工程架构
            </p>
            <h2 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">
              驱动这座花园的技术栈
            </h2>
          </div>
          <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
            FULL-STACK · SSR · VECTOR RAG
          </span>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div
            v-for="(tech, idx) in techs"
            :key="tech.name"
            v-scroll-reveal="idx * 55"
            @pointermove="handleCardSpotlight"
            class="about-glass about-spotlight-card rounded-[22px] p-5 sm:p-6 flex flex-col justify-between gap-4 transition-transform duration-300 hover:-translate-y-0.5"
          >
            <div class="relative z-10">
              <div class="flex items-center justify-between mb-3">
                <span class="text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted font-semibold">
                  0{{ idx + 1 }} · {{ tech.layer }}
                </span>
              </div>
              <h3 class="text-sm sm:text-[15px] font-bold text-txt dark:text-txt-dark">
                {{ tech.name }}
              </h3>
              <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-2 leading-relaxed">
                {{ tech.desc }}
              </p>
            </div>

            <div class="relative z-10 flex flex-wrap gap-1.5 pt-3 border-t border-black/[0.05] dark:border-white/[0.07]">
              <span
                v-for="chip in tech.chips"
                :key="chip"
                class="px-2 py-0.5 rounded-full text-[10px] font-mono bg-black/[0.04] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary"
              >
                {{ chip }}
              </span>
            </div>
          </div>
        </div>
      </section>

      <!-- SECTION 4: High-Contrast Inverted Closing Callout -->
      <section v-scroll-reveal aria-label="联系与互动">
        <div class="rounded-[28px] p-7 sm:px-9 sm:py-8 bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shadow-[0_24px_60px_-24px_rgba(0,0,0,0.45)] flex flex-col md:flex-row md:items-center justify-between gap-6 relative overflow-hidden">
          <div class="pointer-events-none absolute -right-16 -top-20 w-72 h-72 rounded-full bg-white/[0.07] dark:bg-black/[0.06] blur-3xl" aria-hidden="true"></div>

          <div class="relative z-10 max-w-xl">
            <p class="text-[10px] font-mono uppercase tracking-[0.16em] opacity-60 mb-1.5">
              CONNECT · 留下回声
            </p>
            <h2 class="font-sans text-lg sm:text-xl font-bold tracking-tight mb-1.5">
              很高兴在这里与你相遇
            </h2>
            <p class="text-xs sm:text-[13px] opacity-75 leading-relaxed">
              无论是交流后端工程、探讨算法与 AI，还是单纯想推荐一部喜欢的番剧，都欢迎在留言板留下一句回声，或者直接给我发一封邮件。
            </p>
          </div>

          <div class="relative z-10 flex flex-wrap items-center gap-2.5 shrink-0">
            <NuxtLink
              to="/guestbook"
              class="px-5 py-2.5 rounded-full bg-[#FAF9F7] dark:bg-[#141413] text-[#141413] dark:text-[#FAF9F7] text-xs font-semibold hover:opacity-90 active:scale-[0.98] transition-all"
            >
              去留言板打招呼 →
            </NuxtLink>
            <button
              type="button"
              @click="openSponsor"
              class="px-4 py-2.5 rounded-full border border-white/25 dark:border-black/25 text-xs font-medium opacity-90 hover:opacity-100 hover:bg-white/10 dark:hover:bg-black/5 transition-colors cursor-pointer"
            >
              请我喝杯咖啡
            </button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
useHead({ title: '关于园丁 | EchoGarden' })

const { openSponsor } = useSponsorModal()
const { settings, refreshSettings } = useSiteSettings()
const orbitalRef = ref(null)

const nuxtApp = useNuxtApp()
const { data: portalData } = await useAsyncData(
  'portal-overview',
  async () => {
    try {
      return await $fetch(useApiUrl('/portal/overview'))
    } catch {
      return null
    }
  },
  {
    lazy: true,
    default: () => nuxtApp.payload.data['portal-overview'] ?? null
  }
)

const statsAvailable = computed(() => Boolean(portalData.value?.stats))
const stats = computed(() => portalData.value?.stats || {
  devCount: 0,
  algoCount: 0,
  acgCount: 0,
  momentCount: 0,
  guestbookCount: 0
})

function handleStagePointerMove(e) {
  if (e.pointerType === 'touch') return
  orbitalRef.value?.updatePointer(e.clientX, e.clientY)
}

function handleStagePointerLeave() {
  orbitalRef.value?.clearPointer()
}

function handleStageClick(e) {
  if (e.target?.closest?.('a, button')) return
  orbitalRef.value?.triggerPulse(e.clientX, e.clientY)
}

function triggerOrbitalPulse() {
  orbitalRef.value?.triggerPulse()
}

function handleAboutKeydown(e) {
  if (e.metaKey || e.ctrlKey || e.altKey) return
  const tag = (e.target?.tagName || '').toLowerCase()
  if (tag === 'input' || tag === 'textarea' || e.target?.isContentEditable) return
  if (window.scrollY > 520) return
  if (e.code === 'Space') {
    e.preventDefault()
    triggerOrbitalPulse()
  }
}

// rAF-throttled card spotlight with WeakMap rect cache (0 layout thrashing)
const cardRectCache = new WeakMap()
let spotlightRaf = 0
let pendingSpotEl = null
let pendingSpotX = 0
let pendingSpotY = 0

function handleCardSpotlight(e) {
  if (e.pointerType === 'touch') return
  const el = e.currentTarget
  if (!el) return
  const now = performance.now()
  let cached = cardRectCache.get(el)
  if (!cached || now - cached.ts > 250) {
    cached = { rect: el.getBoundingClientRect(), ts: now }
    cardRectCache.set(el, cached)
  }
  pendingSpotEl = el
  pendingSpotX = e.clientX - cached.rect.left
  pendingSpotY = e.clientY - cached.rect.top
  if (!spotlightRaf) {
    spotlightRaf = window.requestAnimationFrame(() => {
      spotlightRaf = 0
      if (pendingSpotEl) {
        pendingSpotEl.style.setProperty('--mx', `${pendingSpotX.toFixed(0)}px`)
        pendingSpotEl.style.setProperty('--my', `${pendingSpotY.toFixed(0)}px`)
        pendingSpotEl = null
      }
    })
  }
}

onMounted(() => {
  refreshSettings()
  window.addEventListener('keydown', handleAboutKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleAboutKeydown)
  if (spotlightRaf) window.cancelAnimationFrame(spotlightRaf)
})

const nowItems = [
  { dot: 'bg-[#D97757] dark:bg-[#F09A80]', text: '持续打磨 EchoGarden 全站交互质感与渲染性能' },
  { dot: 'bg-[#6366F1] dark:bg-[#8B93F8]', text: '深耕 Java 后端高并发、缓存闭环与 Spring AI RAG 实践' },
  { dot: 'bg-[#38BDF8] dark:bg-[#56CCF2]', text: '整理喜欢的番剧图集、原声黑胶与生活里的瞬间' }
]

const principles = [
  {
    no: '01',
    title: '长期主义记录',
    desc: '把零散的技术踩坑、算法推导与生活观察沉淀为可检索、可演进的数字笔记，让每一次思考都有迹可循。',
    tag: 'EVERGREEN NOTES',
    metric: '持续迭代 · 可检索'
  },
  {
    no: '02',
    title: '工程与审美并重',
    desc: '追求清晰的系统边界与克制的交互质感，在极致性能调优与极简视觉语言之间寻找平衡，让阅读成为愉悦体验。',
    tag: 'CRAFT & RESTRAINT',
    metric: '零冗余 · 高帧率'
  },
  {
    no: '03',
    title: '听得见回声的花园',
    desc: '这里不止单向输出。欢迎在留言板留下足迹、在文章下交流想法，或随时向基于全站笔记的 AI 分身提问。',
    tag: 'ECHO & DIALOGUE',
    metric: '开放交流 · AI 伴读'
  }
]

const techs = [
  {
    layer: 'Frontend',
    name: 'Nuxt 3 + Tailwind',
    desc: 'SSR 首屏直出、极简黑白设计语言、原生 Canvas 3D 动效与双栏 Markdown 创作台。',
    chips: ['Vue 3', 'SSR', 'Canvas 2D']
  },
  {
    layer: 'Backend',
    name: 'Spring Boot 3 + Java 17',
    desc: '分层业务架构、Caffeine 本地多级缓存、JWT 双角色鉴权与异步文档索引。',
    chips: ['Java 17', 'Caffeine', 'JWT']
  },
  {
    layer: 'AI & RAG',
    name: 'Spring AI + pgvector',
    desc: '全站文章语义向量检索与流式问答分身，支持上下文精读与快捷提问。',
    chips: ['Spring AI', 'pgvector', 'SSE']
  },
  {
    layer: 'Storage',
    name: 'PostgreSQL + R2',
    desc: '关系与向量融合存储，接入 Cloudflare R2 全球对象存储与本地自动回退。',
    chips: ['PostgreSQL', 'Cloudflare R2']
  }
]
</script>

<style>
.about-body > section {
  content-visibility: auto;
  contain-intrinsic-size: auto 380px;
}

.about-glass {
  position: relative;
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow:
    0 16px 42px -28px rgba(0, 0, 0, 0.14),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px) saturate(130%);
  -webkit-backdrop-filter: blur(12px) saturate(130%);
}

.dark .about-glass {
  background: rgba(22, 22, 26, 0.78);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow:
    0 22px 52px -28px rgba(0, 0, 0, 0.62),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

.about-spotlight-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: radial-gradient(
    340px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.045),
    transparent 65%
  );
  z-index: 1;
}

.about-spotlight-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  padding: 1px;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: radial-gradient(
    220px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.28),
    transparent 68%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  z-index: 2;
}

.dark .about-spotlight-card::before {
  background: radial-gradient(
    340px circle at var(--mx, 50%) var(--my, 50%),
    rgba(255, 255, 255, 0.065),
    transparent 65%
  );
}

.dark .about-spotlight-card::after {
  background: radial-gradient(
    220px circle at var(--mx, 50%) var(--my, 50%),
    rgba(255, 255, 255, 0.34),
    transparent 68%
  );
}

.about-spotlight-card:hover::before,
.about-spotlight-card:hover::after {
  opacity: 1;
}
</style>

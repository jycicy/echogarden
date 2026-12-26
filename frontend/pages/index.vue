<template>
  <div class="pb-8">
    <!-- =========================================================
         FIRST SCREEN: Center Avatar Nucleus + Swiss Editorial Hero
         ========================================================= -->
    <section
      ref="heroRef"
      class="hero-stage w-full -mt-24 min-h-[96dvh] flex flex-col justify-between relative overflow-hidden px-5 sm:px-8 xl:px-14 pt-24 pb-0"
      @pointermove="handleHeroPointerMove"
      @pointerleave="handleHeroPointerLeave"
      @click="handleHeroClick"
    >
      <!-- 3D Interactive Toroidal Lattice Manifold Canvas (True Dual-Canvas Front/Back Occlusion around Avatar) -->
      <HeroResonanceStage ref="resonanceRef">
        <template #nucleus>
          <div class="pointer-events-auto animate-fade-in-up flex flex-col items-center">
            <HomeHeroOrbit :avatar-url="settings.authorAvatar" />
            <div class="mt-3.5 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-white/75 dark:bg-[#141418]/75 border border-black/[0.06] dark:border-white/[0.1] backdrop-blur-md text-[10px] font-mono tracking-[0.14em] text-txt-secondary dark:text-txt-dark-secondary shadow-xs">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
              <span>@{{ settings.authorName || 'jycicy' }}</span>
            </div>
          </div>
        </template>
      </HeroResonanceStage>

      <!-- Architectural Spatial Corner Reticles (Desktop Leica/Linear framing + Live Telemetry) -->
      <div ref="reticlesRef" class="pointer-events-none hidden lg:block absolute inset-x-8 xl:inset-x-14 top-24 bottom-8 z-[5] will-change-[opacity]" aria-hidden="true">
        <span class="absolute top-0 left-0 w-3 h-3 border-t border-l border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute top-0 right-0 w-3 h-3 border-t border-r border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute bottom-0 left-0 w-3 h-3 border-b border-l border-black/[0.15] dark:border-white/[0.18]"></span>
        <span class="absolute bottom-0 right-0 w-3 h-3 border-b border-r border-black/[0.15] dark:border-white/[0.18]"></span>
        <span ref="clockElRef" class="absolute top-0.5 left-5 text-[9.5px] font-mono tracking-[0.18em] text-txt-muted/60 dark:text-txt-dark-muted/60 tabular-nums"></span>
        <span class="absolute top-0.5 right-5 text-[9.5px] font-mono tracking-[0.18em] text-txt-muted/60 dark:text-txt-dark-muted/60">
          KEYS [SPACE] · CLICK TO PULSE
        </span>
      </div>

      <!-- Scroll-Linked Parallax Content Layer (Bottom Editorial Anchor) -->
      <div ref="heroContentRef" class="relative z-10 flex-1 flex flex-col justify-end pointer-events-none pt-[54dvh] lg:pt-0 will-change-[transform,opacity]">

        <!-- BOTTOM EDITORIAL ANCHOR ROW: Left Swiss Title + Center Scroll Guide + Right Spatial Hardware Dial -->
        <div class="w-full max-w-[1380px] mx-auto mt-auto pb-8 lg:pb-12 grid grid-cols-1 lg:grid-cols-12 gap-6 lg:gap-4 items-end">
          <!-- Left (5 cols): Editorial Title, Poetic Subtitle & Action Pills -->
          <div class="lg:col-span-5 flex flex-col items-center lg:items-start text-center lg:text-left animate-fade-in-up pointer-events-auto">
            <div class="mb-3 inline-flex items-center gap-2 px-2.5 py-1 rounded-full bg-white/75 dark:bg-white/[0.06] border border-black/[0.07] dark:border-white/[0.11] backdrop-blur-md text-[10px] font-mono tracking-[0.14em] text-txt-secondary dark:text-txt-dark-secondary shadow-xs">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" aria-hidden="true"></span>
              <span>ECHO GARDEN · DIGITAL ARCHIVE</span>
            </div>

            <h1 class="hero-art-title relative mb-4 select-none" aria-label="Hello! 欢迎来到 Jycicy の Blog.">
              <!-- Line 1: Editorial Italic Serif "Hello!" + Airy Mincho "欢迎来到" -->
              <span class="hero-art-title__greeting flex items-baseline justify-center lg:justify-start gap-2.5 mb-1">
                <span class="hero-art-title__hello relative inline-flex items-baseline">
                  <span>Hello!</span>
                  <svg
                    class="hero-art-title__sparkle w-3.5 h-3.5 ml-0.5 -translate-y-2.5 text-[#D97757] dark:text-[#F09A80] shrink-0"
                    viewBox="0 0 24 24"
                    fill="currentColor"
                    aria-hidden="true"
                  >
                    <path d="M12 1.5 14.3 9.7 22.5 12 14.3 14.3 12 22.5 9.7 14.3 1.5 12 9.7 9.7Z" />
                  </svg>
                </span>
                <span class="hero-art-title__welcome">欢迎来到</span>
              </span>

              <!-- Line 2: Sculpted Layered Art Wordmark "Jycicy の Blog." -->
              <span class="hero-art-title__signature relative inline-flex items-baseline flex-wrap justify-center lg:justify-start gap-x-2">
                <span class="hero-art-title__brand relative inline-block" data-text="Jycicy">
                  <span class="hero-art-title__brand-ghost" aria-hidden="true">Jycicy</span>
                  <span class="hero-art-title__brand-fill hero-title-shimmer">Jycicy</span>
                  <!-- Hand-brushed Calligraphic Swash Underline -->
                  <svg
                    class="hero-art-title__swash pointer-events-none absolute -bottom-2.5 left-0 w-full h-3 overflow-visible"
                    viewBox="0 0 180 14"
                    fill="none"
                    preserveAspectRatio="none"
                    aria-hidden="true"
                  >
                    <defs>
                      <linearGradient id="hero-swash-grad" x1="0%" y1="0%" x2="100%" y2="0%">
                        <stop offset="0%" stop-color="#D97757" stop-opacity="0.85" />
                        <stop offset="55%" stop-color="#6366F1" stop-opacity="0.72" />
                        <stop offset="100%" stop-color="#38BDF8" stop-opacity="0" />
                      </linearGradient>
                    </defs>
                    <path
                      class="hero-art-title__swash-path"
                      d="M3 10.5 C42 3.5, 118 2.5, 176 7.5"
                      stroke="url(#hero-swash-grad)"
                      stroke-width="2.2"
                      stroke-linecap="round"
                    />
                  </svg>
                </span>

                <span class="hero-art-title__no" aria-hidden="false">の</span>

                <span class="hero-art-title__blog" data-text="Blog">
                  <span class="hero-art-title__blog-text">Blog</span><span class="hero-art-title__dot">.</span>
                </span>
              </span>
            </h1>

            <div
              class="min-h-[2.75rem] sm:min-h-6 max-w-md flex items-center justify-center lg:justify-start mb-5"
              @mouseenter="phrasePaused = true"
              @mouseleave="phrasePaused = false"
              @focusin="phrasePaused = true"
              @focusout="phrasePaused = false"
            >
              <Transition name="phrase-slide" mode="out-in">
                <p
                  :key="activePhraseIndex"
                  class="hero-copy-halo text-xs sm:text-sm leading-relaxed text-txt-secondary dark:text-txt-dark-secondary font-sans font-normal [overflow-wrap:anywhere]"
                >
                  {{ phrases[activePhraseIndex] }}
                </p>
              </Transition>
            </div>

            <div class="flex flex-wrap items-center justify-center lg:justify-start gap-2">
              <NuxtLink
                to="/channel/dev"
                class="hero-primary-btn px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:-translate-y-0.5 hover:opacity-95 active:scale-[0.98] transition-all duration-300 ease-out inline-flex items-center gap-1.5 group"
              >
                <span>探索开发调优</span>
                <span class="group-hover:translate-x-0.5 transition-transform" aria-hidden="true">→</span>
              </NuxtLink>
              <NuxtLink
                to="/guestbook"
                class="px-4 py-2.5 rounded-full apple-glass border border-black/[0.08] dark:border-white/[0.12] text-xs font-medium text-txt dark:text-txt-dark hover:border-txt/25 dark:hover:border-txt-dark/28 hover:bg-white/85 dark:hover:bg-white/[0.1] hover:-translate-y-0.5 active:scale-[0.98] transition-all duration-300 ease-out"
              >
                留言板
              </NuxtLink>
              <NuxtLink
                to="/chat"
                class="px-4 py-2.5 rounded-full apple-glass border border-black/[0.07] dark:border-white/[0.1] text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:-translate-y-0.5 active:scale-[0.98] transition-all duration-300 ease-out inline-flex items-center gap-1.5"
              >
                <span class="w-1.5 h-1.5 rounded-full bg-indigo-500 dark:bg-indigo-400" aria-hidden="true"></span>
                <span>AI 导师</span>
              </NuxtLink>
            </div>
          </div>

          <!-- Center (2 cols): Minimal Hairline Scroll Breath Guide -->
          <div class="lg:col-span-2 flex justify-center order-last lg:order-none pointer-events-auto" @click.stop>
            <button
              type="button"
              @click="scrollToDashboard"
              class="inline-flex flex-col items-center gap-1.5 text-[10px] font-mono tracking-[0.18em] uppercase text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer group"
            >
              <span>向下探索</span>
              <span class="flex flex-col items-center">
                <span class="hero-scroll-line w-px h-6 bg-gradient-to-b from-txt/40 dark:from-txt-dark/45 to-transparent"></span>
                <svg class="w-3 h-3 -mt-1 opacity-60 group-hover:translate-y-0.5 group-hover:opacity-100 transition-all" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                  <polyline points="6 9 12 15 18 9" />
                </svg>
              </span>
            </button>
          </div>

          <!-- Right (5 cols): Empty spatial balance column so Scroll Guide stays optically centered -->
          <div class="hidden lg:block lg:col-span-5" aria-hidden="true"></div>
        </div>
      </div>

      <!-- Centered 1px Luminous Hairline Divider -->
      <div
        class="relative z-10 w-full max-w-6xl mx-auto h-px bg-gradient-to-r from-transparent via-black/[0.12] dark:via-white/[0.16] to-transparent pointer-events-none"
        aria-hidden="true"
      ></div>
    </section>

    <!-- =========================================================
         KINETIC TELEMETRY TICKER STRIP (Seamless Infinite Loop)
         ========================================================= -->
    <div class="marquee-wrap marquee-fade max-w-6xl mx-auto px-5 sm:px-6 py-4 overflow-hidden select-none [contain:layout_paint]" aria-hidden="true">
      <div class="animate-marquee items-center gap-8 text-[11px] font-mono tracking-[0.1em] text-txt-muted dark:text-txt-dark-muted">
        <template v-for="loop in 2" :key="loop">
          <span class="inline-flex items-center gap-2">
            <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
            <span>LIVE ARCHIVE · {{ statsAvailable ? totalEntries : '—' }} ENTRIES</span>
          </span>
          <span class="opacity-30">/</span>
          <span>DEV ENGINEERING · {{ statsAvailable ? stats.devCount : '—' }}</span>
          <span class="opacity-30">/</span>
          <span>ALGORITHMS · {{ statsAvailable ? stats.algoCount : '—' }}</span>
          <span class="opacity-30">/</span>
          <span>ACG GALLERY · {{ statsAvailable ? stats.acgCount : '—' }}</span>
          <span class="opacity-30">/</span>
          <span>ECHO WALL · {{ statsAvailable ? stats.guestbookCount : '—' }}</span>
          <span class="opacity-30">/</span>
          <span>SPRING BOOT 3 · NUXT 3 · POSTGRESQL · R2 · RAG AI</span>
          <span class="opacity-30">/</span>
        </template>
      </div>
    </div>

    <!-- =========================================================
         SECOND SCREEN: Spotlight Editorial Showcase
         ========================================================= -->
    <div id="dashboard" class="home-editorial max-w-6xl mx-auto px-5 sm:px-6 pt-10 sm:pt-14 pb-16 space-y-16 scroll-mt-24">
      <!-- SECTION A: LATEST WRITING · 12-Column Magazine Layout -->
      <section v-scroll-reveal aria-label="近期文章">
        <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-6">
          <div>
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-2">
              LATEST WRITING · 最新深读
            </p>
            <h2 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">
              近期文章
            </h2>
          </div>

          <div class="flex flex-wrap items-center gap-2 text-xs font-mono">
            <NuxtLink
              to="/channel/dev"
              class="px-3.5 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/65 dark:bg-white/[0.04] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:border-txt/30 dark:hover:border-txt-dark/30 transition-colors"
            >
              开发调优 · {{ statsAvailable ? stats.devCount : '—' }}
            </NuxtLink>
            <NuxtLink
              to="/channel/algo"
              class="px-3.5 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/65 dark:bg-white/[0.04] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:border-txt/30 dark:hover:border-txt-dark/30 transition-colors"
            >
              算法笔记 · {{ statsAvailable ? stats.algoCount : '—' }}
            </NuxtLink>
          </div>
        </div>

        <div v-if="leadArticle" class="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
          <!-- Left (7 cols): Lead Article Magazine Card -->
          <NuxtLink
            :to="`/article/${leadArticle.slug}`"
            @pointermove="handleCardSpotlight"
            class="home-editorial__glass home-spotlight-card lg:col-span-7 rounded-[28px] overflow-hidden flex flex-col justify-between group transition-all duration-500 ease-out hover:-translate-y-0.5"
          >
            <div class="relative aspect-[16/9] overflow-hidden border-b border-black/[0.06] dark:border-white/[0.08]">
              <img
                v-if="leadArticle.coverImage"
                :src="leadArticle.coverImage"
                :alt="leadArticle.title"
                loading="lazy"
                decoding="async"
                class="w-full h-full object-cover transition-transform duration-700 ease-out group-hover:scale-[1.03]"
              />
              <div
                v-else
                class="home-editorial__cover w-full h-full p-7 sm:p-9 flex flex-col justify-between"
              >
                <div class="flex items-center justify-between text-[11px] font-mono opacity-55">
                  <span>NO.01 · LEAD ESSAY</span>
                  <span>{{ channelLabel(leadArticle.channel) }}</span>
                </div>
                <p class="font-sans text-2xl sm:text-3xl font-bold tracking-tight line-clamp-2 max-w-lg">
                  {{ leadArticle.title }}
                </p>
                <div class="h-px w-12 bg-current opacity-30"></div>
              </div>

              <div class="absolute top-3.5 left-3.5 flex items-center gap-1.5">
                <span class="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-[#141413]/85 text-[#FAF9F7] dark:bg-[#F4F3EF]/90 dark:text-[#111113] backdrop-blur-md">
                  {{ channelLabel(leadArticle.channel) }}
                </span>
                <span class="px-2 py-0.5 rounded-full text-[10px] font-mono font-medium bg-black/50 text-white backdrop-blur-md">
                  NEW
                </span>
              </div>
            </div>

            <div class="p-6 sm:p-7 flex flex-col justify-between flex-1 gap-5 relative z-10">
              <div>
                <div class="flex items-center gap-2 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-2.5">
                  <span>{{ formatDate(leadArticle.publishedAt || leadArticle.createdAt) }}</span>
                  <span v-if="leadArticle.isPinned">·</span>
                  <span v-if="leadArticle.isPinned" class="text-txt dark:text-txt-dark font-semibold">置顶精选</span>
                </div>

                <h3 class="font-sans text-xl sm:text-2xl font-bold tracking-tight text-txt dark:text-txt-dark mb-2.5 line-clamp-2 group-hover:opacity-80 transition-opacity">
                  {{ leadArticle.title }}
                </h3>

                <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed line-clamp-2">
                  {{ leadArticle.summary || '点击进入阅读全文，探索完整思考与实现细节。' }}
                </p>

                <div v-if="leadArticle.tags?.length" class="flex flex-wrap gap-1.5 mt-4">
                  <span
                    v-for="tag in leadArticle.tags.slice(0, 3)"
                    :key="tag"
                    class="px-2.5 py-0.5 rounded-full text-[11px] font-mono bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary"
                  >
                    #{{ tag }}
                  </span>
                </div>
              </div>

              <div class="pt-4 border-t border-black/[0.06] dark:border-white/[0.08] flex items-center justify-between text-xs font-mono">
                <span class="text-txt-muted dark:text-txt-dark-muted tabular-nums">
                  {{ leadArticle.readingTime || 1 }} min · {{ leadArticle.viewCount || 0 }} 阅读
                </span>
                <span class="inline-flex items-center gap-1 font-sans font-semibold text-txt dark:text-txt-dark group-hover:translate-x-1 transition-transform">
                  阅读全文 <span aria-hidden="true">→</span>
                </span>
              </div>
            </div>
          </NuxtLink>

          <!-- Right (5 cols): Editorial Article Stack (02, 03, 04) -->
          <div class="lg:col-span-5 flex flex-col gap-3.5">
            <NuxtLink
              v-for="(article, idx) in sideArticles"
              :key="article.id"
              :to="`/article/${article.slug}`"
              @pointermove="handleCardSpotlight"
              class="home-editorial__glass home-spotlight-card rounded-[22px] p-5 flex-1 flex flex-col justify-between group transition-all duration-300 ease-out hover:-translate-y-0.5"
            >
              <div class="relative z-10">
                <div class="flex items-center justify-between gap-2 mb-2.5">
                  <div class="flex items-center gap-2 text-[10px] font-mono">
                    <span class="text-txt-muted dark:text-txt-dark-muted tabular-nums">{{ String(idx + 2).padStart(2, '0') }}</span>
                    <span class="px-2 py-0.5 rounded-full bg-black/[0.05] dark:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary font-medium">
                      {{ channelLabel(article.channel) }}
                    </span>
                  </div>
                  <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums">
                    {{ formatDate(article.publishedAt || article.createdAt) }}
                  </span>
                </div>

                <h3 class="font-sans text-base sm:text-[17px] font-bold text-txt dark:text-txt-dark leading-snug line-clamp-2 mb-1.5">
                  {{ article.title }}
                </h3>

                <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary line-clamp-1">
                  {{ article.summary || '点击阅读全文' }}
                </p>
              </div>

              <div class="relative z-10 flex items-center justify-between mt-4 pt-3 border-t border-black/[0.05] dark:border-white/[0.07] text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
                <span class="tabular-nums">{{ article.readingTime || 1 }} min · {{ article.viewCount || 0 }} 阅读</span>
                <span class="text-txt dark:text-txt-dark group-hover:translate-x-1 transition-transform" aria-hidden="true">→</span>
              </div>
            </NuxtLink>

            <NuxtLink
              v-if="sideArticles.length < 3"
              to="/channel/dev"
              @pointermove="handleCardSpotlight"
              class="home-editorial__glass home-spotlight-card rounded-[22px] p-5 flex items-center justify-between group"
            >
              <div class="relative z-10">
                <p class="text-xs font-semibold text-txt dark:text-txt-dark">浏览更多历史文章</p>
                <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-0.5">进入频道归档按标签检索</p>
              </div>
              <span class="relative z-10 text-sm text-txt dark:text-txt-dark group-hover:translate-x-1 transition-transform" aria-hidden="true">→</span>
            </NuxtLink>
          </div>
        </div>

        <div v-else class="home-editorial__glass rounded-[28px] p-12 text-center">
          <p class="font-sans text-base font-semibold text-txt dark:text-txt-dark mb-1">文章正在酝酿中</p>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">很快会发布新的技术笔记与算法思考。</p>
        </div>
      </section>

      <!-- SECTION B: EXPLORE CHANNELS · Tactile 4-Column Spotlight Matrix -->
      <section v-scroll-reveal aria-label="花园频道">
        <div class="flex items-end justify-between mb-5">
          <div>
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1.5">
              EXPLORE CHANNELS · 花园频道
            </p>
            <h2 class="font-sans text-xl sm:text-2xl font-bold tracking-tight text-txt dark:text-txt-dark">
              按兴趣漫游
            </h2>
          </div>
          <span class="hidden sm:inline text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums">
            共 {{ statsAvailable ? totalEntries : '—' }} 项实时沉淀
          </span>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <NuxtLink
            v-for="(ch, idx) in channelCards"
            :key="ch.key"
            :to="ch.to"
            v-scroll-reveal="idx * 55"
            @pointermove="handleCardSpotlight"
            class="home-editorial__glass home-spotlight-card rounded-[22px] p-5 flex flex-col justify-between min-h-[148px] group transition-all duration-300 ease-out hover:-translate-y-0.5"
          >
            <div class="relative z-10 flex items-center justify-between mb-4">
              <span class="w-9 h-9 rounded-xl flex items-center justify-center border border-black/[0.06] dark:border-white/[0.09] bg-black/[0.03] dark:bg-white/[0.05] text-txt dark:text-txt-dark group-hover:scale-105 transition-transform">
                <svg v-if="ch.key === 'dev'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>
                <svg v-else-if="ch.key === 'algo'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/></svg>
                <svg v-else-if="ch.key === 'acg'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
                <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              </span>

              <span class="px-2.5 py-0.5 rounded-full text-[11px] font-mono font-semibold bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary tabular-nums">
                {{ ch.countText }}
              </span>
            </div>

            <div class="relative z-10">
              <div class="flex items-center justify-between">
                <h3 class="font-sans text-base font-bold text-txt dark:text-txt-dark">{{ ch.title }}</h3>
                <span class="text-xs text-txt-muted dark:text-txt-dark-muted group-hover:translate-x-1 group-hover:text-txt dark:group-hover:text-txt-dark transition-all" aria-hidden="true">→</span>
              </div>
              <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1 line-clamp-1">
                {{ ch.desc }}
              </p>
            </div>
          </NuxtLink>
        </div>
      </section>

      <!-- SECTION C: LIVE GARDEN · Featured ACG Poster + Guestbook/Moments Echoes -->
      <section v-scroll-reveal aria-label="此刻花园" class="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        <!-- Left (5 cols): Featured ACG Poster Card -->
        <div
          @pointermove="handleCardSpotlight"
          class="home-editorial__glass home-spotlight-card lg:col-span-5 rounded-[28px] p-6 flex flex-col justify-between gap-5"
        >
          <div class="relative z-10 flex items-center justify-between gap-2">
            <div>
              <p class="text-[10px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                ACG ARCHIVE · 最近私藏
              </p>
              <h2 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mt-0.5">
                二次元档案
              </h2>
            </div>
            <NuxtLink
              to="/acg"
              class="text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors shrink-0"
            >
              进入私藏馆 →
            </NuxtLink>
          </div>

          <NuxtLink
            v-if="featuredAcg"
            :to="`/acg/${featuredAcg.id}`"
            class="relative z-10 flex gap-4 sm:gap-5 items-center p-3.5 rounded-2xl bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.04] dark:border-white/[0.06] group hover:bg-black/[0.04] dark:hover:bg-white/[0.07] transition-colors"
          >
            <div class="w-24 sm:w-28 aspect-[2/3] rounded-xl overflow-hidden shrink-0 shadow-lg border border-black/10 dark:border-white/10 bg-black/5">
              <img
                v-if="featuredAcg.coverUrl"
                :src="featuredAcg.coverUrl"
                :alt="featuredAcg.title"
                loading="lazy"
                decoding="async"
                class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
              />
              <div v-else class="home-editorial__cover w-full h-full flex items-center justify-center p-2 text-center">
                <span class="text-xs font-bold line-clamp-3">{{ featuredAcg.title }}</span>
              </div>
            </div>

            <div class="flex-1 min-w-0 flex flex-col gap-2">
              <div class="flex flex-wrap items-center gap-1.5 text-[10px] font-mono">
                <span class="px-2 py-0.5 rounded-full bg-black/[0.06] dark:bg-white/[0.1] text-txt-secondary dark:text-txt-dark-secondary">
                  {{ acgCategoryLabel(featuredAcg.category) }}
                </span>
                <span class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-black/[0.06] dark:bg-white/[0.1] text-txt-secondary dark:text-txt-dark-secondary">
                  <span v-if="featuredAcg.status === 'WATCHING'" class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
                  {{ acgStatusLabel(featuredAcg.status) }}
                </span>
              </div>

              <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark truncate">
                {{ featuredAcg.title }}
              </h3>

              <p class="text-xs font-mono font-semibold text-txt dark:text-txt-dark tabular-nums">
                <span class="text-amber-500">★</span> {{ featuredAcg.rating }} / 10
              </p>

              <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary leading-relaxed line-clamp-3">
                {{ featuredAcg.comment || '点击前往二次元私藏馆查看完整档案。' }}
              </p>

              <div v-if="featuredAcg.tags?.length" class="flex flex-wrap gap-1 pt-0.5">
                <span
                  v-for="tag in featuredAcg.tags.slice(0, 3)"
                  :key="tag"
                  class="text-[10px] px-2 py-0.5 rounded-full bg-black/[0.05] dark:bg-white/[0.08] text-txt-muted dark:text-txt-dark-muted"
                >
                  #{{ tag }}
                </span>
              </div>
            </div>
          </NuxtLink>

          <div v-else class="relative z-10 flex-1 flex items-center justify-center rounded-2xl bg-black/[0.025] dark:bg-white/[0.03] p-6 text-center">
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">书架正在整理中，很快会有新推荐。</p>
          </div>
        </div>

        <!-- Right (7 cols): Recent Guestbook Echoes & Moments Highlight -->
        <div
          @pointermove="handleCardSpotlight"
          class="home-editorial__glass home-spotlight-card lg:col-span-7 rounded-[28px] p-6 flex flex-col justify-between gap-5"
        >
          <div class="relative z-10 flex flex-wrap items-center justify-between gap-2">
            <div>
              <p class="text-[10px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                RECENT ECHOES · 花园回声
              </p>
              <h2 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mt-0.5">
                来自访客与茶室的新动态
              </h2>
            </div>

            <div class="flex items-center gap-3 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary">
              <NuxtLink to="/moments" class="hover:text-txt dark:hover:text-txt-dark transition-colors">谈天说地</NuxtLink>
              <span class="opacity-30">·</span>
              <NuxtLink to="/guestbook" class="hover:text-txt dark:hover:text-txt-dark transition-colors">留言板 →</NuxtLink>
            </div>
          </div>

          <div class="relative z-10 space-y-2.5 flex-1">
            <NuxtLink
              v-if="latestMoment"
              to="/moments"
              class="block p-3.5 rounded-2xl bg-[#141413]/[0.04] dark:bg-[#F4F3EF]/[0.06] border border-black/[0.06] dark:border-white/[0.08] hover:bg-black/[0.06] dark:hover:bg-white/[0.09] transition-colors"
            >
              <div class="flex items-center justify-between text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">
                <span>MOMENTS · 最新碎碎念</span>
                <span>{{ formatDate(latestMoment.createdAt) }}</span>
              </div>
              <p class="text-xs sm:text-sm text-txt dark:text-txt-dark line-clamp-2 leading-relaxed">
                {{ latestMoment.content }}
              </p>
            </NuxtLink>

            <div v-if="recentEchoes.length" class="space-y-2">
              <NuxtLink
                v-for="msg in recentEchoes"
                :key="msg.id"
                to="/guestbook"
                class="flex items-start gap-3 p-3 rounded-2xl bg-black/[0.02] dark:bg-white/[0.03] border border-black/[0.035] dark:border-white/[0.05] hover:bg-black/[0.045] dark:hover:bg-white/[0.06] transition-colors"
              >
                <img
                  :src="msg.authorAvatar || (msg.isAdmin ? (settings.authorAvatar || '/avatar.jpg') : '/avatars/pixel-cat.svg')"
                  :alt="msg.authorName || '访客'"
                  loading="lazy"
                  decoding="async"
                  class="w-8 h-8 rounded-full object-cover shrink-0 border border-black/10 dark:border-white/10"
                  :class="{ 'pixel-crisp': (msg.authorAvatar || (!msg.isAdmin ? '/avatars/pixel-cat.svg' : '')).startsWith('/avatars/pixel-') }"
                />
                <div class="flex-1 min-w-0">
                  <div class="flex items-center justify-between gap-2 mb-0.5">
                    <span class="text-xs font-semibold text-txt dark:text-txt-dark truncate">
                      {{ msg.authorName || '匿名旅人' }}
                    </span>
                    <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted shrink-0">
                      {{ formatRelative(msg.createdAt) }}
                    </span>
                  </div>
                  <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary line-clamp-1 leading-relaxed">
                    {{ msg.content }}
                  </p>
                </div>
              </NuxtLink>
            </div>

            <div v-if="!latestMoment && !recentEchoes.length" class="rounded-2xl bg-black/[0.02] dark:bg-white/[0.03] p-8 text-center">
              <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">还没有人留下回声，来成为第一位吧！</p>
            </div>
          </div>

          <div class="relative z-10 flex flex-wrap items-center gap-2.5 pt-3 border-t border-black/[0.05] dark:border-white/[0.07]">
            <NuxtLink
              to="/guestbook"
              class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-[0.98] apple-spring-fast"
            >
              去留言板留下一句回声 →
            </NuxtLink>
            <NuxtLink
              to="/moments"
              class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors"
            >
              逛逛谈天说地
            </NuxtLink>
          </div>
        </div>
      </section>

      <!-- SECTION D: HIGH-CONTRAST INVERTED FLAGSHIP CALLOUT -->
      <section v-scroll-reveal aria-label="更多探索">
        <div class="home-flagship-callout rounded-[28px] p-6 sm:px-8 sm:py-7 bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shadow-[0_24px_60px_-24px_rgba(0,0,0,0.45)] flex flex-col gap-5 relative overflow-hidden">
          <!-- Subtle diagonal specular sheen -->
          <div class="pointer-events-none absolute -right-16 -top-20 w-72 h-72 rounded-full bg-white/[0.07] dark:bg-black/[0.06] blur-3xl" aria-hidden="true"></div>

          <div class="relative z-10 flex flex-col sm:flex-row sm:items-center justify-between gap-5">
            <div class="flex items-start sm:items-center gap-4">
              <span class="w-11 h-11 rounded-2xl bg-white/[0.12] dark:bg-black/[0.08] border border-white/[0.16] dark:border-black/[0.1] flex items-center justify-center shrink-0">
                <span class="ai-eq flex items-end gap-[2.5px] h-4" aria-hidden="true">
                  <span class="w-[2.5px] rounded-full bg-current ai-eq__b1"></span>
                  <span class="w-[2.5px] rounded-full bg-current ai-eq__b2"></span>
                  <span class="w-[2.5px] rounded-full bg-current ai-eq__b3"></span>
                </span>
              </span>
              <div>
                <p class="text-[10px] font-mono uppercase tracking-[0.16em] opacity-60 mb-1">
                  RAG AI MENTOR · 全站知识分身
                </p>
                <h2 class="font-sans text-base sm:text-lg font-bold tracking-tight">
                  向全站笔记直接提问，或进一步了解花园主人
                </h2>
                <p class="text-xs opacity-70 mt-1 max-w-xl">
                  基于 Spring AI + 向量检索驱动的专属分身，随时陪你复盘架构设计、算法题解与工程细节。
                </p>
              </div>
            </div>

            <div class="flex flex-wrap items-center gap-2.5 shrink-0">
              <NuxtLink
                to="/chat"
                class="px-5 py-2.5 rounded-full bg-[#FAF9F7] dark:bg-[#141413] text-[#141413] dark:text-[#FAF9F7] text-xs font-semibold hover:opacity-90 active:scale-[0.98] apple-spring-fast"
              >
                唤醒 AI 导师 →
              </NuxtLink>
              <NuxtLink
                to="/about"
                class="px-4 py-2.5 rounded-full border border-white/20 dark:border-black/20 text-xs font-medium opacity-90 hover:opacity-100 hover:bg-white/10 dark:hover:bg-black/5 transition-colors"
              >
                关于园丁 →
              </NuxtLink>
            </div>
          </div>

          <!-- Instant RAG Quick-Ask Prompt Pills -->
          <div class="relative z-10 pt-4 border-t border-white/[0.1] dark:border-black/[0.1] flex flex-wrap items-center gap-2">
            <span class="text-[10px] font-mono uppercase tracking-[0.14em] opacity-55 mr-1">快捷提问</span>
            <NuxtLink
              v-for="q in quickPrompts"
              :key="q"
              :to="{ path: '/chat', query: { q } }"
              class="px-3 py-1 rounded-full text-[11px] bg-white/[0.08] dark:bg-black/[0.06] hover:bg-white/[0.16] dark:hover:bg-black/[0.12] border border-white/[0.12] dark:border-black/[0.1] transition-colors inline-flex items-center gap-1"
            >
              <span>{{ q }}</span>
              <span class="opacity-55" aria-hidden="true">↗</span>
            </NuxtLink>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
useHead({ title: 'EchoGarden · Jycicy 的数字花园' })

const { settings, refreshSettings } = useSiteSettings()
const activePhraseIndex = ref(0)
const phrasePaused = ref(false)
const resonanceRef = ref(null)
const heroRef = ref(null)
const heroContentRef = ref(null)
const reticlesRef = ref(null)
const clockElRef = ref(null)
const { prefersReducedMotion, scrollBehavior } = useReducedMotion()

// Imperative scroll-linked exit: 0 Vue re-renders & 0 layout reads during scroll
let heroScrollRaf = 0
let lastHeroScroll = -1
let cachedHeroHeight = 0

function syncHeroHeight() {
  cachedHeroHeight = heroRef.value?.offsetHeight || window.innerHeight || 800
}

function handleHeroScroll() {
  if (heroScrollRaf) return
  heroScrollRaf = window.requestAnimationFrame(() => {
    heroScrollRaf = 0
    if (prefersReducedMotion.value) return
    const h = cachedHeroHeight || window.innerHeight || 800
    const p = Math.min(1, Math.max(0, window.scrollY / (h * 0.85)))
    if (Math.abs(p - lastHeroScroll) < 0.002) return
    lastHeroScroll = p
    resonanceRef.value?.setScrollProgress(p)
    const contentEl = heroContentRef.value
    if (contentEl) {
      if (p <= 0) {
        contentEl.style.transform = ''
        contentEl.style.opacity = ''
      } else {
        contentEl.style.transform = `translate3d(0, ${(-p * 56).toFixed(1)}px, 0) scale(${(1 - p * 0.04).toFixed(4)})`
        contentEl.style.opacity = String(Math.max(0, 1 - p * 1.25).toFixed(3))
      }
    }
    const retEl = reticlesRef.value
    if (retEl) {
      retEl.style.opacity = String(Math.max(0, 1 - p * 1.4).toFixed(3))
    }
  })
}

const quickPrompts = [
  'Redis 为什么这么快？',
  'InnoDB 和 MyISAM 的核心区别',
  '总结一下全链路缓存闭环设计'
]

let clockTimer = null

function updateClock() {
  if (document.hidden || window.innerWidth < 1024 || window.scrollY > window.innerHeight) return
  const el = clockElRef.value
  if (!el) return
  const now = new Date()
  el.textContent = `UTC+8 · ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
}

function triggerCenterPulse() {
  const rect = heroRef.value?.getBoundingClientRect()
  if (rect) {
    resonanceRef.value?.triggerPulse(rect.left + rect.width * 0.5, rect.top + rect.height * 0.45)
  }
}

function handleHeroKeydown(e) {
  if (e.metaKey || e.ctrlKey || e.altKey) return
  const tag = (e.target?.tagName || '').toLowerCase()
  if (tag === 'input' || tag === 'textarea' || e.target?.isContentEditable) return
  if (window.scrollY > (heroRef.value?.offsetHeight || 600) * 0.75) return
  if (e.code === 'Space') {
    e.preventDefault()
    triggerCenterPulse()
  }
}

function handleHeroPointerMove(e) {
  if (e.pointerType === 'touch') return
  resonanceRef.value?.updatePointer(e.clientX, e.clientY)
}

function handleHeroPointerLeave() {
  resonanceRef.value?.clearPointer()
}

function handleHeroClick(e) {
  if (e.target?.closest?.('a, button')) return
  resonanceRef.value?.triggerPulse(e.clientX, e.clientY)
}

// rAF-throttled card spotlight with WeakMap rect cache (0 layout thrashing on 120Hz+ mice)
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

const phrases = [
  '把想法种进土里，等它长出回声。',
  '记录后端工程调优、数据结构与 AI 架构探索。',
  '在代码之外，也收藏番剧、音乐与生活里的碎碎念。'
]

const nuxtApp = useNuxtApp()
const { data: portalData } = await useAsyncData(
  'portal-overview',
  async () => {
    try {
      return await $fetch(useApiUrl('/portal/overview'))
    } catch (e) {
      console.error('加载门户概览失败:', e)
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

const totalEntries = computed(() =>
  (stats.value.devCount || 0) +
  (stats.value.algoCount || 0) +
  (stats.value.acgCount || 0) +
  (stats.value.momentCount || 0) +
  (stats.value.guestbookCount || 0)
)

const recentArticles = computed(() => portalData.value?.recentArticles || [])
const leadArticle = computed(() => recentArticles.value[0] || null)
const sideArticles = computed(() => recentArticles.value.slice(1, 4))

const featuredAcg = computed(() => portalData.value?.recentAcg?.[0] || null)
const latestMoment = computed(() => portalData.value?.recentMoments?.[0] || null)
const recentEchoes = computed(() => (portalData.value?.recentGuestbook || []).slice(0, 3))

const channelCards = computed(() => {
  const countFor = (count, unit) => statsAvailable.value ? `${count || 0} ${unit}` : '—'
  const socialCount = (stats.value.momentCount || 0) + (stats.value.guestbookCount || 0)
  return [
    {
      key: 'dev',
      to: '/channel/dev',
      title: '开发调优',
      desc: '系统架构、后端工程与性能调优',
      countText: countFor(stats.value.devCount, '篇')
    },
    {
      key: 'algo',
      to: '/channel/algo',
      title: '算法笔记',
      desc: '数据结构、数学推导与算法原理',
      countText: countFor(stats.value.algoCount, '篇')
    },
    {
      key: 'acg',
      to: '/acg',
      title: '二次元私藏',
      desc: '番剧、游戏、漫画与原声黑胶档案',
      countText: countFor(stats.value.acgCount, '部')
    },
    {
      key: 'social',
      to: '/guestbook',
      title: '茶室与留言',
      desc: '谈天说地与访客回声漫游墙',
      countText: countFor(socialCount, '条')
    }
  ]
})

function channelLabel(ch) {
  if (ch === 'algo') return '算法笔记'
  if (ch === 'dev') return '开发调优'
  return ch || '文章'
}

function acgCategoryLabel(cat) {
  const map = { ANIME: '番剧', GAME: '游戏', MANGA: '漫画', MUSIC: '音乐' }
  return map[cat] || 'ACG'
}

function acgStatusLabel(st) {
  const map = { WATCHING: '进行中', COMPLETED: '已完结', WISH: '想看' }
  return map[st] || '已收藏'
}

function formatDate(val) {
  if (!val) return ''
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return ''
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}

function formatRelative(val) {
  if (!val) return ''
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return ''
  const diffMin = Math.floor((Date.now() - d.getTime()) / 60000)
  if (diffMin < 1) return '刚刚'
  if (diffMin < 60) return `${diffMin} 分钟前`
  const diffHr = Math.floor(diffMin / 60)
  if (diffHr < 24) return `${diffHr} 小时前`
  const diffDay = Math.floor(diffHr / 24)
  if (diffDay < 30) return `${diffDay} 天前`
  return formatDate(val)
}

let phraseTimer = null

function startPhraseTimer() {
  stopPhraseTimer()
  if (prefersReducedMotion.value) return
  phraseTimer = setInterval(() => {
    if (!phrasePaused.value) {
      activePhraseIndex.value = (activePhraseIndex.value + 1) % phrases.length
    }
  }, 4800)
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
  startPhraseTimer()
  updateClock()
  syncHeroHeight()
  clockTimer = setInterval(updateClock, 1000)
  window.addEventListener('resize', syncHeroHeight, { passive: true })
  window.addEventListener('scroll', handleHeroScroll, { passive: true })
  window.addEventListener('keydown', handleHeroKeydown)
  handleHeroScroll()
})

onBeforeUnmount(() => {
  stopPhraseTimer()
  if (clockTimer) clearInterval(clockTimer)
  window.removeEventListener('resize', syncHeroHeight)
  window.removeEventListener('scroll', handleHeroScroll)
  window.removeEventListener('keydown', handleHeroKeydown)
  if (heroScrollRaf) window.cancelAnimationFrame(heroScrollRaf)
  if (spotlightRaf) window.cancelAnimationFrame(spotlightRaf)
})

function scrollToDashboard() {
  if (!import.meta.client) return
  const el = document.getElementById('dashboard')
  if (el) {
    el.scrollIntoView({ behavior: scrollBehavior.value, block: 'start' })
  }
}
</script>

<style>
.home-editorial__glass {
  position: relative;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow:
    0 16px 40px -26px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.95);
}

.dark .home-editorial__glass {
  background: rgba(22, 22, 26, 0.94);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow:
    0 22px 50px -26px rgba(0, 0, 0, 0.62),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

/* Linear / Vercel-grade dual-layer cursor-tracking spotlight (surface sheen + specular rim) */
.home-spotlight-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: radial-gradient(
    360px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.045),
    transparent 65%
  );
  z-index: 1;
}

.home-spotlight-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  padding: 1px;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: radial-gradient(
    240px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.28),
    transparent 68%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  z-index: 2;
}

.dark .home-spotlight-card::before {
  background: radial-gradient(
    360px circle at var(--mx, 50%) var(--my, 50%),
    rgba(255, 255, 255, 0.065),
    transparent 65%
  );
}

.dark .home-spotlight-card::after {
  background: radial-gradient(
    240px circle at var(--mx, 50%) var(--my, 50%),
    rgba(255, 255, 255, 0.34),
    transparent 68%
  );
}

.home-spotlight-card:hover::before,
.home-spotlight-card:hover::after {
  opacity: 1;
}

/* Living audio-wave icon on the flagship AI Mentor banner */
.ai-eq__b1 { animation: ai-eq-pulse 1.3s ease-in-out infinite; }
.ai-eq__b2 { animation: ai-eq-pulse 1.3s ease-in-out 0.22s infinite; }
.ai-eq__b3 { animation: ai-eq-pulse 1.3s ease-in-out 0.44s infinite; }

@keyframes ai-eq-pulse {
  0%, 100% { height: 40%; opacity: 0.65; }
  50% { height: 100%; opacity: 1; }
}

@media (prefers-reduced-motion: reduce) {
  .ai-eq__b1, .ai-eq__b2, .ai-eq__b3 { animation: none; height: 70%; }
}

.home-editorial__cover {
  background:
    radial-gradient(rgba(20, 20, 19, 0.08) 1px, transparent 1px),
    linear-gradient(145deg, #f3f2ed, #e7e5de);
  background-size: 14px 14px, 100% 100%;
  color: #141413;
}

.dark .home-editorial__cover {
  background:
    radial-gradient(rgba(244, 243, 239, 0.09) 1px, transparent 1px),
    linear-gradient(145deg, #1d1d22, #121215);
  background-size: 14px 14px, 100% 100%;
  color: #f4f3ef;
}

.hero-copy-halo {
  text-shadow:
    0 2px 20px rgba(250, 249, 247, 0.92),
    0 0 8px rgba(250, 249, 247, 0.85);
}

.dark .hero-copy-halo {
  text-shadow:
    0 2px 22px rgba(12, 12, 14, 0.94),
    0 0 10px rgba(12, 12, 14, 0.88);
}

.hero-copy-no-halo {
  text-shadow: none;
}

/* ==========================================================================
   BESPOKE EDITORIAL ART TYPOGRAPHY ("Hello! 欢迎来到 / Jycicy の Blog.")
   Layered display italic serif + ghost hairline offset + calligraphic swash
   ========================================================================== */
.hero-art-title {
  line-height: 1.15;
}

.hero-art-title__hello {
  font-family: "Bodoni MT", "Didot", "Playfair Display", "Georgia", "Times New Roman", serif;
  font-style: italic;
  font-weight: 600;
  font-size: clamp(1.65rem, 2.8vw, 2.25rem);
  letter-spacing: -0.02em;
  color: #141413;
  text-shadow:
    0 2px 18px rgba(250, 249, 247, 0.92),
    1px 1px 0 rgba(255, 255, 255, 0.7);
}

.dark .hero-art-title__hello {
  color: #F4F3EF;
  text-shadow:
    0 2px 20px rgba(12, 12, 14, 0.95),
    0 0 14px rgba(139, 147, 248, 0.16);
}

.hero-art-title__sparkle {
  animation: hero-sparkle-twinkle 4.2s ease-in-out infinite;
}

@keyframes hero-sparkle-twinkle {
  0%, 100% { transform: translateY(-0.55rem) scale(0.92) rotate(0deg); opacity: 0.78; }
  50% { transform: translateY(-0.62rem) scale(1.12) rotate(14deg); opacity: 1; }
}

.hero-art-title__welcome {
  font-family: "Songti SC", "STSong", "Noto Serif SC", "SimSun", Georgia, serif;
  font-weight: 500;
  font-size: clamp(1.15rem, 1.9vw, 1.48rem);
  letter-spacing: 0.14em;
  color: rgba(20, 20, 19, 0.78);
  text-shadow: 0 2px 16px rgba(250, 249, 247, 0.92);
}

.dark .hero-art-title__welcome {
  color: rgba(244, 243, 239, 0.78);
  text-shadow: 0 2px 18px rgba(12, 12, 14, 0.94);
}

.hero-art-title__brand {
  font-family: "Bodoni MT", "Didot", "Playfair Display", "Georgia", serif;
  font-style: italic;
  font-weight: 700;
  font-size: clamp(2.45rem, 4.3vw, 3.35rem);
  letter-spacing: -0.025em;
  line-height: 1.12;
  padding-right: 0.12em;
}

.hero-art-title__brand-ghost {
  position: absolute;
  inset: 0;
  padding-right: 0.12em;
  color: transparent;
  -webkit-text-stroke: 1px rgba(20, 20, 19, 0.18);
  transform: translate3d(3px, 3px, 0);
  transition: transform 0.4s cubic-bezier(0.22, 1, 0.36, 1), -webkit-text-stroke-color 0.3s ease;
  pointer-events: none;
}

.dark .hero-art-title__brand-ghost {
  -webkit-text-stroke: 1px rgba(244, 243, 239, 0.24);
}

.hero-art-title:hover .hero-art-title__brand-ghost {
  transform: translate3d(5px, 4.5px, 0);
  -webkit-text-stroke-color: rgba(99, 102, 241, 0.36);
}

.dark .hero-art-title:hover .hero-art-title__brand-ghost {
  -webkit-text-stroke-color: rgba(139, 147, 248, 0.42);
}

.hero-art-title__brand-fill {
  position: relative;
  z-index: 1;
  display: inline-block;
  padding-right: 0.06em;
  background-image: linear-gradient(105deg, #D97757 0%, #6366F1 52%, #38BDF8 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  filter: drop-shadow(0 6px 18px rgba(99, 102, 241, 0.14));
}

.dark .hero-art-title__brand-fill {
  background-image: linear-gradient(105deg, #F09A80 0%, #8B93F8 52%, #56CCF2 100%);
  filter: drop-shadow(0 6px 22px rgba(139, 147, 248, 0.24));
}

.hero-art-title__swash-path {
  stroke-dasharray: 200;
  stroke-dashoffset: 0;
  animation: hero-swash-draw 1.2s cubic-bezier(0.22, 1, 0.36, 1) 0.15s both;
}

@keyframes hero-swash-draw {
  from { stroke-dashoffset: 200; opacity: 0; }
  to { stroke-dashoffset: 0; opacity: 1; }
}

.hero-art-title__no {
  font-family: "Kaiti SC", "STKaiti", "KaiTi", "Yu Mincho", "Songti SC", serif;
  font-weight: 500;
  font-size: clamp(1.55rem, 2.6vw, 2.05rem);
  color: #D97757;
  display: inline-block;
  transform: rotate(-7deg) translateY(-0.08em);
  margin: 0 0.04em;
  text-shadow: 0 2px 14px rgba(217, 119, 87, 0.22);
  transition: transform 0.35s cubic-bezier(0.22, 1, 0.36, 1);
}

.dark .hero-art-title__no {
  color: #F09A80;
  text-shadow: 0 2px 16px rgba(240, 154, 128, 0.30);
}

.hero-art-title:hover .hero-art-title__no {
  transform: rotate(4deg) translateY(-0.12em) scale(1.06);
}

.hero-art-title__blog {
  font-family: "Bodoni MT", "Didot", "Playfair Display", "Georgia", serif;
  font-weight: 600;
  font-size: clamp(2.15rem, 3.6vw, 2.85rem);
  letter-spacing: -0.02em;
  line-height: 1.12;
  display: inline-flex;
  align-items: baseline;
}

.hero-art-title__blog-text {
  color: #141413;
  -webkit-text-stroke: 0.45px rgba(20, 20, 19, 0.35);
  text-shadow:
    0 2px 18px rgba(250, 249, 247, 0.92),
    2px 2px 0 rgba(20, 20, 19, 0.07);
}

.dark .hero-art-title__blog-text {
  color: #F4F3EF;
  -webkit-text-stroke: 0.45px rgba(244, 243, 239, 0.30);
  text-shadow:
    0 2px 20px rgba(12, 12, 14, 0.94),
    2px 2px 0 rgba(255, 255, 255, 0.08);
}

.hero-art-title__dot {
  color: #6366F1;
  font-size: 1.08em;
  margin-left: 0.03em;
  text-shadow: 0 0 14px rgba(99, 102, 241, 0.38);
}

.dark .hero-art-title__dot {
  color: #8B93F8;
  text-shadow: 0 0 18px rgba(139, 147, 248, 0.52);
}

/* Slow liquid gradient drift across the brand wordmark */
.hero-title-shimmer {
  background-size: 220% auto;
  animation: hero-gradient-pan 9s ease-in-out infinite alternate;
}

@keyframes hero-gradient-pan {
  0% { background-position: 0% 50%; }
  100% { background-position: 100% 50%; }
}

@media (prefers-reduced-motion: reduce) {
  .hero-title-shimmer,
  .hero-art-title__sparkle,
  .hero-art-title__swash-path {
    animation: none;
  }
}

.hero-primary-btn {
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.2),
    0 10px 24px -10px rgba(0, 0, 0, 0.3);
}

.dark .hero-primary-btn {
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.65),
    0 10px 26px -10px rgba(0, 0, 0, 0.52);
}

.hero-scroll-line {
  transform-origin: top center;
  animation: hero-line-breathe 2.8s ease-in-out infinite;
}

@keyframes hero-line-breathe {
  0%, 100% {
    opacity: 0.45;
    transform: scaleY(0.85);
  }
  50% {
    opacity: 0.95;
    transform: scaleY(1);
  }
}

@media (prefers-reduced-motion: reduce) {
  .hero-scroll-line {
    animation: none;
  }
}
</style>

<style scoped>
.phrase-slide-enter-active,
.phrase-slide-leave-active {
  transition: opacity 0.45s cubic-bezier(0.22, 1, 0.36, 1), transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}
.phrase-slide-enter-from {
  opacity: 0;
  transform: translateY(6px);
}
.phrase-slide-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>

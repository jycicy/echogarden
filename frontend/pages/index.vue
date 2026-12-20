<template>
  <div class="pb-6">
    <!-- =========================================================
         FIRST SCREEN: Full-Bleed Spatial LED Dot-Matrix Hero Stage
         ========================================================= -->
    <section
      class="hero-stage w-full -mt-24 min-h-[88dvh] flex flex-col items-center justify-between relative overflow-hidden px-6 pt-32 sm:pt-[8.5rem] pb-0"
      @pointermove="handleHeroPointerMove"
      @pointerleave="handleHeroPointerLeave"
      @click.self="cycleHeroTotem"
    >
      <!-- Full-Bleed Edge-to-Edge Morphing Dot-Matrix Stage -->
      <HeroDotMatrixStage ref="matrixRef" v-model="activeTotemIdx" />

      <!-- Centered Foreground Sanctuary Stack -->
      <div class="relative z-10 w-full max-w-3xl mx-auto flex flex-col items-center text-center my-auto py-8 animate-fade-in-up pointer-events-none">
        <!-- 1. Jewel-Like Glass Avatar Medallion -->
        <div class="mb-5 pointer-events-auto">
          <HomeHeroOrbit :avatar-url="settings.authorAvatar" />
        </div>

        <!-- 2. Sculpted Headline -->
        <h1 class="hero-copy-halo font-sans text-3xl sm:text-5xl md:text-[3.15rem] font-semibold leading-[1.32] text-txt dark:text-txt-dark tracking-[-0.032em] mb-4 pointer-events-auto">
          Hello! 欢迎来到
          <span class="hero-copy-no-halo inline-block py-2 -my-1 leading-[1.42] mx-1 font-bold bg-gradient-to-r from-[#D97757] via-[#6366F1] to-[#38BDF8] dark:from-[#F09A80] dark:via-[#8B93F8] dark:to-[#56CCF2] bg-clip-text text-transparent">
            Jycicy の Blog.
          </span>
        </h1>

        <!-- 3. Calm Cross-Fading Subtitle -->
        <div
          class="min-h-[3.25rem] sm:min-h-7 max-w-xl flex items-center justify-center mb-8 px-1 pointer-events-auto"
          @mouseenter="phrasePaused = true"
          @mouseleave="phrasePaused = false"
          @focusin="phrasePaused = true"
          @focusout="phrasePaused = false"
        >
          <Transition name="phrase-slide" mode="out-in">
            <p
              :key="activePhraseIndex"
              class="hero-copy-halo text-sm sm:text-base leading-relaxed text-center text-txt-secondary dark:text-txt-dark-secondary font-sans font-normal [overflow-wrap:anywhere]"
            >
              {{ phrases[activePhraseIndex] }}
            </p>
          </Transition>
        </div>

        <!-- 4. Tactile Apple / Claude Pill Buttons -->
        <div class="flex flex-wrap items-center justify-center gap-3 pointer-events-auto">
          <NuxtLink
            to="/channel/dev"
            class="hero-primary-btn px-6 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs sm:text-sm font-semibold hover:-translate-y-0.5 hover:opacity-95 active:scale-[0.98] transition-all duration-300 ease-out inline-flex items-center gap-1.5 group"
          >
            <span>探索开发调优</span>
            <span class="group-hover:translate-x-0.5 transition-transform" aria-hidden="true">→</span>
          </NuxtLink>
          <NuxtLink
            to="/guestbook"
            class="px-5 py-2.5 rounded-full apple-glass border border-black/[0.08] dark:border-white/[0.12] text-xs sm:text-sm font-medium text-txt dark:text-txt-dark hover:border-txt/25 dark:hover:border-txt-dark/28 hover:bg-white/80 dark:hover:bg-white/[0.09] hover:-translate-y-0.5 active:scale-[0.98] transition-all duration-300 ease-out"
          >
            去留言板坐坐
          </NuxtLink>
        </div>
      </div>

      <!-- Bottom Hero Footer: Totem Switcher Micro-Pill + Hairline Scroll Guide -->
      <div class="relative z-10 w-full flex flex-col items-center gap-4 mt-6">
        <!-- Discreet Totem Switcher Micro-Pill -->
        <div class="inline-flex items-center gap-2.5 pl-3 pr-1.5 py-1 rounded-full bg-white/70 dark:bg-white/[0.05] border border-black/[0.07] dark:border-white/[0.1] backdrop-blur-md shadow-xs">
          <span class="text-[9.5px] font-mono tracking-[0.18em] text-txt-muted dark:text-txt-dark-muted tabular-nums">
            {{ heroTotems[activeTotemIdx].label }}
          </span>
          <span class="h-3 w-px bg-black/[0.08] dark:bg-white/[0.12]" aria-hidden="true"></span>
          <div class="flex items-center gap-0.5" role="tablist" aria-label="切换全屏点阵图腾">
            <button
              v-for="(t, idx) in heroTotems"
              :key="t.key"
              type="button"
              role="tab"
              :aria-selected="activeTotemIdx === idx"
              :aria-label="t.title"
              @click="selectHeroTotem(idx)"
              class="h-5 min-w-[22px] px-1.5 rounded-full text-[10px] font-mono leading-none flex items-center justify-center transition-colors cursor-pointer"
              :class="activeTotemIdx === idx
                ? 'bg-[#141413] text-[#FAF9F7] dark:bg-[#F4F3EF] dark:text-[#111113] font-semibold'
                : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.05] dark:hover:bg-white/[0.08]'"
            >
              <svg
                v-if="t.icon === 'paper-plane'"
                class="w-3 h-3"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <path d="M22 2 11 13" />
                <path d="m22 2-7 20-4-9-9-4Z" />
              </svg>
              <template v-else>{{ t.glyph }}</template>
            </button>
          </div>
        </div>

        <!-- Minimal Hairline Scroll Breath Guide -->
        <button
          type="button"
          @click="scrollToDashboard"
          class="inline-flex flex-col items-center gap-2 text-[10px] font-mono tracking-[0.18em] uppercase text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer group"
        >
          <span>向下探索</span>
          <span class="flex flex-col items-center">
            <span class="hero-scroll-line w-px h-7 bg-gradient-to-b from-txt/40 dark:from-txt-dark/45 to-transparent"></span>
            <svg class="w-3 h-3 -mt-1 opacity-60 group-hover:translate-y-0.5 group-hover:opacity-100 transition-all" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <polyline points="6 9 12 15 18 9" />
            </svg>
          </span>
        </button>

        <!-- Centered 1px Luminous Hairline Divider (exact bottom boundary of Hero canvas) -->
        <div
          class="w-full max-w-6xl h-px mt-3 bg-gradient-to-r from-transparent via-black/[0.12] dark:via-white/[0.16] to-transparent pointer-events-none"
          aria-hidden="true"
        ></div>
      </div>
    </section>

    <!-- =========================================================
         SECOND SCREEN: Living Content & Editorial Showcase
         ========================================================= -->
    <div id="dashboard" class="home-editorial max-w-6xl mx-auto px-5 sm:px-6 pt-16 sm:pt-20 pb-16 space-y-16 scroll-mt-24">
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
            class="home-editorial__glass lg:col-span-7 rounded-[28px] overflow-hidden flex flex-col justify-between group transition-all duration-500 ease-out hover:-translate-y-0.5"
          >
            <!-- 16:9 Cover or Monochrome Editorial Typography Cover -->
            <div class="relative aspect-[16/9] overflow-hidden border-b border-black/[0.06] dark:border-white/[0.08]">
              <img
                v-if="leadArticle.coverImage"
                :src="leadArticle.coverImage"
                :alt="leadArticle.title"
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

            <div class="p-6 sm:p-7 flex flex-col justify-between flex-1 gap-5">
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
              class="home-editorial__glass rounded-[22px] p-5 flex-1 flex flex-col justify-between group transition-all duration-300 ease-out hover:-translate-y-0.5"
            >
              <div>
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

              <div class="flex items-center justify-between mt-4 pt-3 border-t border-black/[0.05] dark:border-white/[0.07] text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
                <span class="tabular-nums">{{ article.readingTime || 1 }} min · {{ article.viewCount || 0 }} 阅读</span>
                <span class="text-txt dark:text-txt-dark group-hover:translate-x-1 transition-transform" aria-hidden="true">→</span>
              </div>
            </NuxtLink>

            <!-- Compact Fill Card if fewer than 3 side articles -->
            <NuxtLink
              v-if="sideArticles.length < 3"
              to="/channel/dev"
              class="home-editorial__glass rounded-[22px] p-5 flex items-center justify-between group"
            >
              <div>
                <p class="text-xs font-semibold text-txt dark:text-txt-dark">浏览更多历史文章</p>
                <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-0.5">进入频道归档按标签检索</p>
              </div>
              <span class="text-sm text-txt dark:text-txt-dark group-hover:translate-x-1 transition-transform" aria-hidden="true">→</span>
            </NuxtLink>
          </div>
        </div>

        <div v-else class="home-editorial__glass rounded-[28px] p-12 text-center">
          <p class="font-sans text-base font-semibold text-txt dark:text-txt-dark mb-1">文章正在酝酿中</p>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">很快会发布新的技术笔记与算法思考。</p>
        </div>
      </section>

      <!-- SECTION B: EXPLORE CHANNELS · Compact Monochrome 4-Column Strip -->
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
            class="home-editorial__glass rounded-[22px] p-5 flex flex-col justify-between min-h-[144px] group transition-all duration-300 ease-out hover:-translate-y-0.5"
          >
            <div class="flex items-center justify-between mb-4">
              <span class="w-9 h-9 rounded-xl flex items-center justify-center border border-black/[0.06] dark:border-white/[0.09] bg-black/[0.03] dark:bg-white/[0.05] text-txt dark:text-txt-dark">
                <svg v-if="ch.key === 'dev'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>
                <svg v-else-if="ch.key === 'algo'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><line x1="8.59" y1="13.51" x2="15.42" y2="17.49"/><line x1="15.41" y1="6.51" x2="8.59" y2="10.49"/></svg>
                <svg v-else-if="ch.key === 'acg'" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
                <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              </span>

              <span class="px-2.5 py-0.5 rounded-full text-[11px] font-mono font-semibold bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary tabular-nums">
                {{ ch.countText }}
              </span>
            </div>

            <div>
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

      <!-- SECTION C: LIVE GARDEN · Real ACG Poster + Guestbook/Moments Echoes -->
      <section v-scroll-reveal aria-label="此刻花园" class="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
        <!-- Left (5 cols): Featured ACG Poster Card -->
        <div class="home-editorial__glass lg:col-span-5 rounded-[28px] p-6 flex flex-col justify-between gap-5">
          <div class="flex items-center justify-between gap-2">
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
            to="/acg"
            class="flex gap-4 sm:gap-5 items-center p-3.5 rounded-2xl bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.04] dark:border-white/[0.06] group hover:bg-black/[0.04] dark:hover:bg-white/[0.07] transition-colors"
          >
            <div class="w-24 sm:w-28 aspect-[2/3] rounded-xl overflow-hidden shrink-0 shadow-lg border border-black/10 dark:border-white/10 bg-black/5">
              <img
                v-if="featuredAcg.coverUrl"
                :src="featuredAcg.coverUrl"
                :alt="featuredAcg.title"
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

          <div v-else class="flex-1 flex items-center justify-center rounded-2xl bg-black/[0.025] dark:bg-white/[0.03] p-6 text-center">
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">书架正在整理中，很快会有新推荐。</p>
          </div>
        </div>

        <!-- Right (7 cols): Recent Guestbook Echoes & Moments Highlight -->
        <div class="home-editorial__glass lg:col-span-7 rounded-[28px] p-6 flex flex-col justify-between gap-5">
          <div class="flex flex-wrap items-center justify-between gap-2">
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

          <div class="space-y-2.5 flex-1">
            <!-- Latest Moment Highlight (if exists) -->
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

            <!-- Up to 3 Latest Guestbook Echoes -->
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
                  class="w-8 h-8 rounded-full object-cover shrink-0 border border-black/10 dark:border-white/10"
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

          <div class="flex flex-wrap items-center gap-2.5 pt-3 border-t border-black/[0.05] dark:border-white/[0.07]">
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

      <!-- SECTION D: AI MENTOR & ABOUT · Minimal Horizontal Entry Banner -->
      <section v-scroll-reveal aria-label="更多探索">
        <div class="home-editorial__glass rounded-[24px] p-5 sm:px-7 sm:py-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div class="flex items-start sm:items-center gap-3.5">
            <span class="w-10 h-10 rounded-2xl bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] flex items-center justify-center shrink-0">
              <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2a4 4 0 0 0-4 4v2H6a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8a2 2 0 0 0-2-2h-2V6a4 4 0 0 0-4-4Z"/><circle cx="9" cy="14" r="1"/><circle cx="15" cy="14" r="1"/></svg>
            </span>
            <div>
              <h2 class="font-sans text-sm sm:text-base font-bold text-txt dark:text-txt-dark">
                想直接向全站笔记提问，或了解花园主人？
              </h2>
              <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-0.5">
                基于 Spring AI + pgvector 向量检索的 AI 导师，随时陪你回顾每一篇技术笔记。
              </p>
            </div>
          </div>

          <div class="flex flex-wrap items-center gap-2.5 shrink-0">
            <NuxtLink
              to="/chat"
              class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-[0.98] apple-spring-fast"
            >
              唤醒 AI 导师 →
            </NuxtLink>
            <NuxtLink
              to="/about"
              class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors"
            >
              关于园丁 →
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
const activeTotemIdx = ref(0)
const matrixRef = ref(null)
const { prefersReducedMotion, scrollBehavior } = useReducedMotion()

const heroTotems = [
  { key: 'hello', label: '01 · HELLO', glyph: 'hello', title: 'hello' },
  { key: 'code', label: '02 · CODE', glyph: '</>', title: '代码图腾' },
  { key: 'flight', label: '03 · PAPER', glyph: '', icon: 'paper-plane', title: '纸飞机' },
  { key: 'name', label: '04 · NAME', glyph: 'Jycicy', title: 'Jycicy' }
]

function handleHeroPointerMove(e) {
  if (e.pointerType === 'touch') return
  matrixRef.value?.updatePointer(e.clientX, e.clientY)
}

function handleHeroPointerLeave() {
  matrixRef.value?.clearPointer()
}

function selectHeroTotem(idx) {
  activeTotemIdx.value = idx
  matrixRef.value?.selectTotem(idx)
}

function cycleHeroTotem() {
  matrixRef.value?.cycleTotem()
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
})

onBeforeUnmount(() => {
  stopPhraseTimer()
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
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow: 0 16px 42px -28px rgba(0, 0, 0, 0.14);
  backdrop-filter: blur(22px) saturate(140%);
  -webkit-backdrop-filter: blur(22px) saturate(140%);
}

.dark .home-editorial__glass {
  background: rgba(22, 22, 26, 0.72);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow: 0 22px 52px -28px rgba(0, 0, 0, 0.58);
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

<template>
  <div class="acg-vault max-w-6xl mx-auto px-5 sm:px-6 pt-5 pb-28">
    <!-- =========================================================
         IMMERSIVE ACG HERO BANNER (Inspired by moejue.cn warmth)
         ========================================================= -->
    <section
      class="acg-vault__hero rounded-[30px] overflow-hidden relative mb-8 animate-fade-in-up"
      aria-label="二次元频道横幅"
    >
      <!-- Atmospheric Blurred Backdrop -->
      <div class="absolute inset-0 pointer-events-none overflow-hidden" aria-hidden="true">
        <img
          v-if="heroBackdropUrl"
          :src="heroBackdropUrl"
          alt=""
          class="w-full h-full object-cover opacity-[0.26] dark:opacity-[0.28] blur-2xl scale-115"
        />
        <div class="acg-vault__hero-scrim absolute inset-0"></div>

        <!-- Subtle Pure-CSS Floating Sakura / Light Motes -->
        <span class="acg-vault__petal acg-vault__petal--1"></span>
        <span class="acg-vault__petal acg-vault__petal--2"></span>
        <span class="acg-vault__petal acg-vault__petal--3"></span>
        <span class="acg-vault__petal acg-vault__petal--4"></span>
        <span class="acg-vault__petal acg-vault__petal--5"></span>
        <span class="acg-vault__petal acg-vault__petal--6"></span>
      </div>

      <div class="relative z-10 p-6 sm:p-9 lg:p-10 flex flex-col lg:flex-row lg:items-end justify-between gap-6">
        <div class="max-w-2xl">
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-[11px] font-mono font-medium mb-4 bg-white/75 dark:bg-white/[0.1] text-rose-600 dark:text-rose-300 border border-rose-500/20 dark:border-rose-400/25 backdrop-blur-md">
            <span class="w-1.5 h-1.5 rounded-full bg-rose-400"></span>
            <span>ACG ARCHIVE · 次元茶馆</span>
          </div>

          <div class="flex flex-wrap items-baseline gap-x-3 gap-y-1 mb-2.5">
            <h1 class="font-sans text-3xl sm:text-4xl lg:text-[2.65rem] font-bold tracking-tight text-txt dark:text-txt-dark">
              二次元
            </h1>
            <span class="font-mono text-sm sm:text-base font-medium text-rose-500/90 dark:text-rose-300/90 select-none">
              (゜-゜)つロ 干杯~
            </span>
          </div>

          <p class="text-sm sm:text-[15px] text-txt-secondary dark:text-txt-dark-secondary leading-relaxed mb-5">
            逐梦二次元世界 · 收藏番剧、游戏、漫画与原声音乐的私藏手记。
          </p>

          <!-- Interactive Anime Quote / Hitokoto Pill -->
          <div class="inline-flex flex-wrap sm:flex-nowrap items-center gap-2.5 max-w-full rounded-2xl bg-white/70 dark:bg-[#141418]/65 border border-black/[0.06] dark:border-white/[0.1] px-3.5 py-2 backdrop-blur-md">
            <span class="text-[10px] font-mono uppercase tracking-wider px-2 py-0.5 rounded-full bg-rose-500/12 dark:bg-rose-400/15 text-rose-600 dark:text-rose-300 shrink-0">
              台词
            </span>
            <Transition name="acg-quote" mode="out-in">
              <p :key="quoteIndex" class="text-xs text-txt dark:text-txt-dark leading-relaxed min-w-0">
                “{{ currentQuote.text }}”
                <span class="text-[11px] text-txt-muted dark:text-txt-dark-muted ml-1.5 whitespace-nowrap">
                  — {{ currentQuote.source }}
                </span>
              </p>
            </Transition>
            <button
              type="button"
              @click="cycleQuote"
              class="shrink-0 inline-flex items-center gap-1 text-[11px] font-mono text-txt-secondary dark:text-txt-dark-secondary hover:text-rose-500 dark:hover:text-rose-300 px-2 py-0.5 rounded-full hover:bg-black/[0.04] dark:hover:bg-white/[0.08] transition-colors cursor-pointer"
              title="换一句台词"
            >
              <svg class="w-3 h-3 transition-transform duration-500" :class="{ 'rotate-180': quoteSpinning }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                <polyline points="23 4 23 10 17 10" />
                <polyline points="1 20 1 14 7 14" />
                <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15" />
              </svg>
              <span>换一句</span>
            </button>
          </div>
        </div>

        <!-- Hero Right Actions & Quick Live Stats -->
        <div class="flex flex-col lg:items-end gap-3.5 shrink-0">
          <div class="flex flex-wrap items-center gap-2.5">
            <button
              v-if="items.length > 0"
              type="button"
              @click="openRandom"
              class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full border border-black/[0.08] dark:border-white/[0.14] bg-white/80 dark:bg-white/[0.08] text-xs font-medium text-txt dark:text-txt-dark hover:bg-white dark:hover:bg-white/[0.15] active:scale-95 apple-spring-fast cursor-pointer backdrop-blur-md shadow-xs"
            >
              <svg class="w-3.5 h-3.5 text-rose-500 dark:text-rose-300" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <polyline points="16 3 21 3 21 8" />
                <line x1="4" y1="20" x2="21" y2="3" />
                <polyline points="21 16 21 21 16 21" />
                <line x1="15" y1="15" x2="21" y2="21" />
                <line x1="4" y1="4" x2="9" y2="9" />
              </svg>
              <span>随机漫游</span>
            </button>

            <NuxtLink
              v-if="isAdmin"
              to="/admin/acg"
              class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <line x1="12" y1="5" x2="12" y2="19" />
                <line x1="5" y1="12" x2="19" y2="12" />
              </svg>
              <span>管理条目</span>
            </NuxtLink>
          </div>

          <div
            v-if="items.length > 0"
            class="inline-flex flex-wrap items-center gap-x-3 gap-y-1 px-3.5 py-1.5 rounded-full bg-white/65 dark:bg-[#141418]/55 border border-black/[0.05] dark:border-white/[0.08] text-[11px] font-mono text-txt-secondary dark:text-txt-dark-secondary backdrop-blur-md tabular-nums"
          >
            <span>共 <strong class="text-txt dark:text-txt-dark">{{ total }}</strong> 部</span>
            <span class="opacity-35">·</span>
            <span>均分 <strong class="text-txt dark:text-txt-dark">{{ averageRating }}</strong> <span class="text-amber-500">★</span></span>
            <span class="opacity-35">·</span>
            <span>在追 <strong class="text-emerald-600 dark:text-emerald-400">{{ watchingCount }}</strong></span>
            <span class="opacity-35">·</span>
            <span>已阅 <strong class="text-txt dark:text-txt-dark">{{ completedCount }}</strong></span>
          </div>
        </div>
      </div>
    </section>

    <!-- =========================================================
         TOP 12-COLUMN BENTO: Spotlight Stage + Taste Profile
         ========================================================= -->
    <section
      v-if="items.length > 0"
      class="grid grid-cols-1 lg:grid-cols-12 gap-5 mb-10 animate-fade-in-up"
      aria-label="本命精选与品味画像"
    >
      <!-- Left (8 cols): Featured Spotlight Stage -->
      <div
        v-if="activeSpotlight"
        class="acg-vault__glass lg:col-span-8 rounded-[28px] overflow-hidden relative flex flex-col justify-between min-h-[296px]"
      >
        <div
          v-if="activeSpotlight.coverUrl"
          class="absolute inset-0 pointer-events-none overflow-hidden"
          aria-hidden="true"
        >
          <img
            :src="activeSpotlight.coverUrl"
            alt=""
            class="w-full h-full object-cover opacity-[0.14] dark:opacity-[0.22] blur-3xl scale-125"
          />
          <div class="absolute inset-0 bg-gradient-to-br from-white/75 via-white/60 to-white/80 dark:from-[#121216]/75 dark:via-[#121216]/62 dark:to-[#121216]/85"></div>
        </div>

        <Transition name="acg-spotlight" mode="out-in">
          <div
            :key="activeSpotlight.id"
            class="relative z-10 p-6 sm:p-8 flex flex-col sm:flex-row gap-6 sm:gap-8 items-start sm:items-center h-full"
          >
            <!-- Cover / Vinyl / Archival Sleeve -->
            <button
              type="button"
              @click="openDetail(activeSpotlight)"
              class="group shrink-0 cursor-pointer focus:outline-none focus-visible:ring-2 focus-visible:ring-rose-400/50 rounded-2xl mx-auto sm:mx-0"
              :aria-label="`查看《${activeSpotlight.title}》详情`"
            >
              <div
                v-if="activeSpotlight.category === 'MUSIC' && activeSpotlight.coverUrl"
                class="relative w-44 h-44 sm:w-48 sm:h-48 flex items-center"
              >
                <div class="acg-vault__vinyl acg-vault__vinyl--spotlight group-hover:translate-x-5" aria-hidden="true">
                  <div class="acg-vault__vinyl-label"></div>
                </div>
                <div class="relative z-10 w-36 h-36 sm:w-40 sm:h-40 rounded-2xl overflow-hidden shadow-2xl border border-white/25">
                  <img
                    :src="activeSpotlight.coverUrl"
                    :alt="activeSpotlight.title"
                    class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                  />
                </div>
              </div>

              <div
                v-else-if="activeSpotlight.coverUrl"
                class="w-36 sm:w-44 aspect-[2/3] rounded-2xl overflow-hidden shadow-[0_20px_44px_-16px_rgba(0,0,0,0.4)] border border-white/40 dark:border-white/15 bg-black/5"
              >
                <img
                  :src="activeSpotlight.coverUrl"
                  :alt="activeSpotlight.title"
                  class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                />
              </div>

              <div
                v-else
                class="w-36 sm:w-44 aspect-[2/3] rounded-2xl p-4 flex flex-col justify-between text-left shadow-xl border"
                :class="sleeveClass(activeSpotlight.category)"
              >
                <div class="flex items-center justify-between text-[10px] font-mono opacity-65">
                  <span>NO.{{ archiveNo(activeSpotlight.id) }}</span>
                  <span>{{ categoryLabel(activeSpotlight.category) }}</span>
                </div>
                <p class="font-sans text-lg font-bold leading-snug line-clamp-4">
                  {{ activeSpotlight.title }}
                </p>
                <div class="h-px w-8 bg-current opacity-35"></div>
              </div>
            </button>

            <!-- Spotlight Copy -->
            <div class="flex-1 min-w-0 flex flex-col justify-between gap-4 w-full">
              <div>
                <div class="flex flex-wrap items-center justify-between gap-2 mb-3">
                  <div class="flex flex-wrap items-center gap-1.5">
                    <span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-rose-500/12 dark:bg-rose-400/20 text-rose-600 dark:text-rose-200 border border-rose-500/20 dark:border-rose-300/25">
                      <span aria-hidden="true">✦</span>
                      <span>{{ activeSpotlight.isFeatured ? '本命推荐 · FEATURED' : '高分精选 · TOP PICK' }}</span>
                    </span>
                    <span class="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-medium border" :class="categoryPillClass(activeSpotlight.category)">
                      {{ categoryLabel(activeSpotlight.category) }}
                    </span>
                    <span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[10px] font-medium bg-black/[0.05] dark:bg-white/[0.09] text-txt-secondary dark:text-txt-dark-secondary">
                      <span v-if="activeSpotlight.status === 'WATCHING'" class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                      <span>{{ statusLabel(activeSpotlight.status) }}</span>
                    </span>
                  </div>

                  <div v-if="spotlightItems.length > 1" class="flex items-center gap-1.5">
                    <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums mr-1">
                      {{ String(spotlightIndex + 1).padStart(2, '0') }} / {{ String(spotlightItems.length).padStart(2, '0') }}
                    </span>
                    <button
                      type="button"
                      @click="stepSpotlight(-1)"
                      class="w-7 h-7 rounded-full border border-black/10 dark:border-white/15 bg-white/75 dark:bg-white/[0.07] flex items-center justify-center text-txt dark:text-txt-dark hover:bg-white dark:hover:bg-white/[0.15] transition-colors cursor-pointer"
                      aria-label="上一部精选"
                    >
                      <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6" /></svg>
                    </button>
                    <button
                      type="button"
                      @click="stepSpotlight(1)"
                      class="w-7 h-7 rounded-full border border-black/10 dark:border-white/15 bg-white/75 dark:bg-white/[0.07] flex items-center justify-center text-txt dark:text-txt-dark hover:bg-white dark:hover:bg-white/[0.15] transition-colors cursor-pointer"
                      aria-label="下一部精选"
                    >
                      <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6" /></svg>
                    </button>
                  </div>
                </div>

                <h2 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark mb-3 line-clamp-2">
                  {{ activeSpotlight.title }}
                </h2>

                <!-- 10-Bar Rating Meter -->
                <div class="flex flex-wrap items-center gap-3 mb-4">
                  <div class="flex items-center gap-1" :aria-label="`评分 ${activeSpotlight.rating} 分，满分 10 分`">
                    <span
                      v-for="n in 10"
                      :key="n"
                      class="h-1.5 w-3.5 rounded-full transition-colors"
                      :class="n <= (activeSpotlight.rating || 0) ? ratingBarClass(activeSpotlight.category) : 'bg-black/[0.09] dark:bg-white/[0.13]'"
                    ></span>
                  </div>
                  <div class="flex items-center gap-2">
                    <span class="text-xs font-mono font-bold text-txt dark:text-txt-dark tabular-nums">
                      <span class="text-amber-500">★</span> {{ activeSpotlight.rating }}<span class="text-txt-muted dark:text-txt-dark-muted font-normal"> / 10</span>
                    </span>
                    <span class="text-[11px] font-medium text-txt-secondary dark:text-txt-dark-secondary">
                      · {{ ratingTier(activeSpotlight.rating) }}
                    </span>
                  </div>
                </div>

                <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed line-clamp-3 mb-4">
                  {{ activeSpotlight.comment || '暂未写下短评，点击展开档案查看条目详情。' }}
                </p>

                <div v-if="activeSpotlight.tags?.length" class="flex flex-wrap gap-1.5">
                  <button
                    v-for="tag in activeSpotlight.tags.slice(0, 5)"
                    :key="tag"
                    type="button"
                    @click="toggleTag(tag, true)"
                    class="px-2.5 py-0.5 rounded-full text-[11px] bg-black/[0.045] dark:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary hover:bg-rose-500/12 dark:hover:bg-rose-400/20 hover:text-rose-600 dark:hover:text-rose-200 transition-colors cursor-pointer"
                  >
                    #{{ tag }}
                  </button>
                </div>
              </div>

              <!-- Spotlight Actions -->
              <div class="flex flex-wrap items-center justify-between gap-3 pt-2">
                <div class="flex flex-wrap items-center gap-2.5">
                  <button
                    type="button"
                    @click="openDetail(activeSpotlight)"
                    class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer"
                  >
                    <span>展开完整手记</span>
                    <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6" /></svg>
                  </button>

                  <NuxtLink
                    v-if="activeSpotlight.articleSlug"
                    :to="`/article/${activeSpotlight.articleSlug}`"
                    class="inline-flex items-center gap-1 px-3.5 py-2 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/75 dark:bg-white/[0.06] text-xs font-medium text-txt dark:text-txt-dark hover:bg-white dark:hover:bg-white/[0.12] transition-colors"
                  >
                    <span>阅读站内长评 →</span>
                  </NuxtLink>

                  <a
                    v-if="activeSpotlight.linkUrl"
                    :href="activeSpotlight.linkUrl"
                    target="_blank"
                    rel="noopener noreferrer"
                    class="inline-flex items-center gap-1 px-3.5 py-2 rounded-full border border-border/70 dark:border-border-dark/70 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors"
                  >
                    <span>外部条目 ↗</span>
                  </a>
                </div>

                <div v-if="spotlightItems.length > 1" class="flex items-center gap-1.5">
                  <button
                    v-for="(slide, idx) in spotlightItems"
                    :key="slide.id"
                    type="button"
                    @click="spotlightIndex = idx"
                    class="h-1.5 rounded-full transition-all duration-300 cursor-pointer"
                    :class="idx === spotlightIndex ? 'w-5 bg-rose-500 dark:bg-rose-300' : 'w-1.5 bg-black/20 dark:bg-white/25 hover:bg-black/35 dark:hover:bg-white/40'"
                    :aria-label="`切换到第 ${idx + 1} 部精选：${slide.title}`"
                  ></button>
                </div>
              </div>
            </div>
          </div>
        </Transition>
      </div>

      <!-- Right (4 cols): Taste Profile + Now Playing -->
      <div class="lg:col-span-4 flex flex-col gap-5">
        <div class="acg-vault__glass rounded-[28px] p-5 sm:p-6 flex flex-col gap-4 flex-1">
          <div class="flex items-center justify-between">
            <h2 class="text-[11px] font-mono uppercase tracking-wider font-semibold text-txt-secondary dark:text-txt-dark-secondary">
              品味画像 · TASTE
            </h2>
            <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums">
              NO.01–{{ String(total).padStart(2, '0') }}
            </span>
          </div>

          <div class="grid grid-cols-2 gap-2.5">
            <div class="rounded-2xl bg-rose-500/[0.06] dark:bg-rose-400/[0.09] px-3.5 py-2.5 border border-rose-500/12 dark:border-rose-300/15">
              <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-0.5">总藏品</p>
              <p class="text-xl font-bold font-mono text-txt dark:text-txt-dark tabular-nums">{{ total }}</p>
            </div>
            <div class="rounded-2xl bg-amber-500/[0.07] dark:bg-amber-400/[0.09] px-3.5 py-2.5 border border-amber-500/14 dark:border-amber-300/15">
              <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-0.5">平均分</p>
              <p class="text-xl font-bold font-mono text-txt dark:text-txt-dark tabular-nums">
                {{ averageRating }}<span class="text-xs text-amber-500 ml-0.5">★</span>
              </p>
            </div>
            <div class="rounded-2xl bg-indigo-500/[0.06] dark:bg-indigo-400/[0.09] px-3.5 py-2.5 border border-indigo-500/12 dark:border-indigo-300/15">
              <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-0.5">神作 9+</p>
              <p class="text-xl font-bold font-mono text-txt dark:text-txt-dark tabular-nums">
                {{ masterpieceCount }}<span class="text-[11px] font-normal text-txt-muted dark:text-txt-dark-muted ml-1">{{ masterpieceRatio }}%</span>
              </p>
            </div>
            <div class="rounded-2xl bg-sky-500/[0.06] dark:bg-sky-400/[0.09] px-3.5 py-2.5 border border-sky-500/12 dark:border-sky-300/15">
              <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-0.5">在追 / 已阅</p>
              <p class="text-xl font-bold font-mono text-txt dark:text-txt-dark tabular-nums">
                {{ watchingCount }}<span class="text-xs font-normal text-txt-muted dark:text-txt-dark-muted mx-1">/</span>{{ completedCount }}
              </p>
            </div>
          </div>

          <!-- Pastel Category Distribution Bar -->
          <div class="space-y-2">
            <div class="h-2 w-full rounded-full overflow-hidden flex bg-black/[0.06] dark:bg-white/[0.08] gap-0.5">
              <div
                v-for="seg in categoryBreakdown"
                :key="seg.value"
                v-show="seg.count > 0"
                class="h-full transition-all duration-500 rounded-full"
                :class="seg.barClass"
                :style="{ width: `${seg.percent}%` }"
                :title="`${seg.label}: ${seg.count} 部 (${seg.percent}%)`"
              ></div>
            </div>
            <div class="flex flex-wrap items-center gap-x-3 gap-y-1 text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary">
              <span
                v-for="seg in categoryBreakdown"
                :key="seg.value"
                class="inline-flex items-center gap-1"
              >
                <span class="w-1.5 h-1.5 rounded-full" :class="seg.dotClass"></span>
                <span>{{ seg.label }} {{ seg.count }}</span>
              </span>
            </div>
          </div>

          <div v-if="topTags.length" class="flex flex-wrap gap-1.5 pt-1">
            <button
              v-for="entry in topTags"
              :key="entry.tag"
              type="button"
              @click="toggleTag(entry.tag, true)"
              class="px-2.5 py-0.5 rounded-full text-[11px] font-medium transition-colors cursor-pointer"
              :class="selectedTag === entry.tag
                ? 'bg-rose-500 text-white dark:bg-rose-400 dark:text-[#141413]'
                : 'bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary hover:bg-rose-500/12 dark:hover:bg-rose-400/20 hover:text-rose-600 dark:hover:text-rose-200'"
            >
              #{{ entry.tag }}
              <span class="font-mono text-[10px] opacity-60 ml-0.5">{{ entry.count }}</span>
            </button>
          </div>
        </div>

        <!-- Now Playing Card -->
        <div class="acg-vault__glass rounded-[28px] p-5 flex flex-col gap-3">
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2">
              <span
                class="w-2 h-2 rounded-full"
                :class="watchingItems.length ? 'bg-emerald-500 animate-pulse' : 'bg-black/20 dark:bg-white/25'"
              ></span>
              <h2 class="text-[11px] font-mono uppercase tracking-wider font-semibold text-txt-secondary dark:text-txt-dark-secondary">
                正在追 · NOW PLAYING
              </h2>
            </div>
            <button
              v-if="watchingItems.length > 2"
              type="button"
              @click="focusStatus('WATCHING')"
              class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer"
            >
              全部 {{ watchingItems.length }} →
            </button>
          </div>

          <div v-if="watchingItems.length" class="space-y-2">
            <button
              v-for="item in watchingItems.slice(0, 2)"
              :key="item.id"
              type="button"
              @click="openDetail(item)"
              class="w-full flex items-center gap-3 p-2 rounded-2xl hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors text-left cursor-pointer group"
            >
              <div class="w-10 h-14 rounded-lg overflow-hidden shrink-0 border border-black/10 dark:border-white/10 bg-black/5">
                <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" />
                <div v-else class="w-full h-full flex items-center justify-center text-[10px] font-mono font-bold border" :class="sleeveClass(item.category)">
                  {{ item.title.slice(0, 1) }}
                </div>
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ item.title }}</p>
                <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted truncate mt-0.5">
                  {{ categoryLabel(item.category) }} · <span class="text-amber-500">★</span> {{ item.rating }}/10
                </p>
              </div>
              <svg class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted shrink-0 group-hover:translate-x-0.5 transition-transform" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6" /></svg>
            </button>
          </div>

          <div v-else class="flex flex-col items-start gap-2.5 py-1">
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">
              近期暂无在追条目，沉浸补番或寻觅新作中。
            </p>
            <button
              v-if="wishCount > 0"
              type="button"
              @click="focusStatus('WISH')"
              class="text-[11px] font-medium px-3 py-1 rounded-full bg-sky-500/12 dark:bg-sky-400/15 text-sky-700 dark:text-sky-300 hover:opacity-85 transition-opacity cursor-pointer"
            >
              看看想看清单 ({{ wishCount }}) →
            </button>
            <button
              v-else
              type="button"
              @click="openRandom"
              class="text-[11px] font-medium px-3 py-1 rounded-full bg-rose-500/12 dark:bg-rose-400/15 text-rose-600 dark:text-rose-300 hover:opacity-85 transition-opacity cursor-pointer"
            >
              随机抽一部漫游 →
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- =========================================================
         MULTI-DIMENSIONAL FILTER, SEARCH & 3-VIEW TOOLBAR
         ========================================================= -->
    <section
      v-if="items.length > 0"
      ref="toolbarRef"
      class="mb-7 space-y-3 scroll-mt-24"
      aria-label="筛选与视图工具栏"
    >
      <div class="flex flex-col lg:flex-row lg:items-center justify-between gap-3">
        <div class="ios-segmented-tray inline-flex flex-wrap items-center gap-1 self-start">
          <button
            v-for="cat in categories"
            :key="cat.value"
            type="button"
            :aria-pressed="selectedCategory === cat.value"
            @click="selectCategory(cat.value)"
            class="px-3 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer inline-flex items-center gap-1.5"
            :class="selectedCategory === cat.value
              ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold'
              : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            <span v-if="cat.value !== 'ALL'" class="w-1.5 h-1.5 rounded-full" :class="categoryDotClass(cat.value)"></span>
            <span>{{ cat.label }}</span>
            <span class="text-[10px] font-mono opacity-55 tabular-nums">{{ categoryCount(cat.value) }}</span>
          </button>
        </div>

        <div class="flex flex-wrap items-center gap-2">
          <!-- Search Input -->
          <div class="relative flex-1 sm:flex-none sm:w-52">
            <svg class="w-3.5 h-3.5 absolute left-3 top-1/2 -translate-y-1/2 text-txt-muted dark:text-txt-dark-muted pointer-events-none" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <circle cx="11" cy="11" r="8" />
              <line x1="21" y1="21" x2="16.65" y2="16.65" />
            </svg>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="搜索标题、短评或标签..."
              class="w-full h-9 pl-8 pr-7 rounded-full text-xs bg-white/75 dark:bg-white/[0.06] border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted outline-none focus:border-rose-400/60 dark:focus:border-rose-300/60 transition-colors backdrop-blur-md"
              aria-label="搜索作品"
            />
            <button
              v-if="searchQuery"
              type="button"
              @click="searchQuery = ''"
              class="absolute right-2.5 top-1/2 -translate-y-1/2 text-txt-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer text-sm leading-none"
              aria-label="清除搜索"
            >
              ×
            </button>
          </div>

          <!-- Sort Select -->
          <div class="relative">
            <select
              v-model="sortBy"
              class="h-9 pl-3.5 pr-8 rounded-full text-xs font-medium bg-white/75 dark:bg-white/[0.06] border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-rose-400/60 appearance-none cursor-pointer backdrop-blur-md"
              aria-label="排序方式"
            >
              <option value="featured" class="bg-white dark:bg-[#161619]">默认策展</option>
              <option value="rating" class="bg-white dark:bg-[#161619]">评分最高</option>
              <option value="latest" class="bg-white dark:bg-[#161619]">最新收录</option>
            </select>
            <svg class="w-3.5 h-3.5 absolute right-2.5 top-1/2 -translate-y-1/2 text-txt-muted pointer-events-none" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <polyline points="6 9 12 15 18 9" />
            </svg>
          </div>

          <!-- 3-Mode View Toggle: Editorial / Poster / List -->
          <div class="inline-flex items-center p-1 rounded-full bg-black/[0.045] dark:bg-white/[0.06] border border-black/[0.05] dark:border-white/[0.07]" role="group" aria-label="视图切换">
            <button
              type="button"
              @click="viewMode = 'editorial'"
              :aria-pressed="viewMode === 'editorial'"
              class="w-7 h-7 rounded-full flex items-center justify-center transition-all cursor-pointer"
              :class="viewMode === 'editorial' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
              title="图文画报视图"
              aria-label="图文画报视图"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="10" rx="2" /><line x1="3" y1="17" x2="21" y2="17" /><line x1="3" y1="21" x2="15" y2="21" /></svg>
            </button>
            <button
              type="button"
              @click="viewMode = 'poster'"
              :aria-pressed="viewMode === 'poster'"
              class="w-7 h-7 rounded-full flex items-center justify-center transition-all cursor-pointer"
              :class="viewMode === 'poster' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
              title="2:3 海报墙视图"
              aria-label="2:3 海报墙视图"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7" rx="1.5" /><rect x="14" y="3" width="7" height="7" rx="1.5" /><rect x="3" y="14" width="7" height="7" rx="1.5" /><rect x="14" y="14" width="7" height="7" rx="1.5" /></svg>
            </button>
            <button
              type="button"
              @click="viewMode = 'list'"
              :aria-pressed="viewMode === 'list'"
              class="w-7 h-7 rounded-full flex items-center justify-center transition-all cursor-pointer"
              :class="viewMode === 'list' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
              title="档案清单视图"
              aria-label="档案清单视图"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="8" y1="6" x2="21" y2="6" /><line x1="8" y1="12" x2="21" y2="12" /><line x1="8" y1="18" x2="21" y2="18" /><circle cx="4" cy="6" r="1" fill="currentColor" /><circle cx="4" cy="12" r="1" fill="currentColor" /><circle cx="4" cy="18" r="1" fill="currentColor" /></svg>
            </button>
          </div>
        </div>
      </div>

      <div class="flex flex-wrap items-center justify-between gap-2 pb-4 border-b border-border/45 dark:border-border-dark/45">
        <div class="flex flex-wrap items-center gap-1.5">
          <button
            v-for="st in statusFilters"
            :key="st.value"
            type="button"
            :aria-pressed="selectedStatus === st.value"
            @click="selectStatus(st.value)"
            class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-medium transition-colors cursor-pointer border"
            :class="selectedStatus === st.value
              ? 'bg-[#141413] text-[#FAF9F7] border-transparent dark:bg-[#F4F3EF] dark:text-[#111113]'
              : 'bg-transparent border-border/70 dark:border-border-dark/70 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.03] dark:hover:bg-white/[0.05]'"
          >
            <span v-if="st.value === 'WATCHING'" class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
            <span>{{ st.label }}</span>
          </button>

          <button
            v-if="selectedTag"
            type="button"
            @click="selectedTag = ''"
            class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-medium bg-rose-500 text-white dark:bg-rose-400 dark:text-[#141413] cursor-pointer hover:opacity-85"
          >
            <span>#{{ selectedTag }}</span>
            <span aria-hidden="true">×</span>
          </button>

          <button
            v-if="hasActiveFilters"
            type="button"
            @click="resetFilters"
            class="text-[11px] font-medium text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark px-2 py-1 cursor-pointer transition-colors"
          >
            重置筛选
          </button>
        </div>

        <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums">
          共匹配 {{ filteredItems.length }} / {{ total }} 部
        </span>
      </div>
    </section>

    <!-- =========================================================
         VIEW 1 (DEFAULT): EDITORIAL STORY CARDS (moejue.cn warmth + Apple craft)
         ========================================================= -->
    <div
      v-if="paginatedItems.length && viewMode === 'editorial'"
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"
    >
      <article
        v-for="item in paginatedItems"
        :key="item.id"
        role="button"
        tabindex="0"
        @click="openDetail(item)"
        @keydown.enter.prevent="openDetail(item)"
        @keydown.space.prevent="openDetail(item)"
        class="acg-vault__glass rounded-[24px] overflow-hidden flex flex-col justify-between group cursor-pointer transition-all duration-500 ease-out hover:-translate-y-1 hover:shadow-[0_24px_48px_-24px_rgba(0,0,0,0.22)] dark:hover:shadow-[0_26px_54px_-22px_rgba(0,0,0,0.65)] focus:outline-none focus-visible:ring-2 focus-visible:ring-rose-400/50"
      >
        <div>
          <!-- 16:10 Visual Cover -->
          <div class="relative aspect-[16/10] overflow-hidden border-b border-black/[0.06] dark:border-white/[0.08]">
            <!-- MUSIC Vinyl Stage -->
            <div
              v-if="item.category === 'MUSIC' && item.coverUrl"
              class="w-full h-full flex items-center justify-center relative bg-gradient-to-br from-[#23212c] via-[#17161e] to-[#0f0f13] p-4"
            >
              <div class="relative h-[86%] aspect-square flex items-center justify-center -translate-x-4">
                <div class="acg-vault__vinyl group-hover:translate-x-5" aria-hidden="true">
                  <div class="acg-vault__vinyl-label"></div>
                </div>
                <img
                  :src="item.coverUrl"
                  :alt="item.title"
                  class="relative z-10 w-full h-full object-cover rounded-xl shadow-2xl border border-white/15 group-hover:scale-[1.03] transition-transform duration-500"
                />
              </div>
            </div>

            <img
              v-else-if="item.coverUrl"
              :src="item.coverUrl"
              :alt="item.title"
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-700 ease-out"
            />

            <!-- Pastel Typographic Fallback Sleeve -->
            <div
              v-else
              class="w-full h-full p-6 flex flex-col justify-between"
              :class="sleeveClass(item.category)"
            >
              <div class="flex items-center justify-between text-[10px] font-mono opacity-65">
                <span>NO.{{ archiveNo(item.id) }}</span>
                <span>{{ categoryLabel(item.category) }}</span>
              </div>
              <p class="font-sans text-xl font-bold leading-snug line-clamp-2">{{ item.title }}</p>
              <div class="h-px w-8 bg-current opacity-30"></div>
            </div>

            <!-- Restrained Overlay Pills -->
            <div class="absolute top-3 left-3 flex items-center gap-1.5 z-10">
              <span class="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-semibold backdrop-blur-md border shadow-xs" :class="categoryOverlayClass(item.category)">
                {{ categoryLabel(item.category) }}
              </span>
              <span
                v-if="item.status === 'WATCHING'"
                class="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-medium backdrop-blur-md bg-emerald-500/85 text-white"
              >
                <span class="w-1.5 h-1.5 rounded-full bg-white animate-pulse"></span>
                <span>进行中</span>
              </span>
              <span
                v-else-if="item.status === 'WISH'"
                class="px-2.5 py-0.5 rounded-full text-[10px] font-medium backdrop-blur-md bg-sky-500/80 text-white"
              >
                想看
              </span>
            </div>

            <div class="absolute top-3 right-3 px-2.5 py-0.5 rounded-full text-[11px] font-mono font-bold backdrop-blur-md bg-black/60 text-white border border-white/15 tabular-nums z-10">
              <span class="text-amber-400">★</span> {{ item.rating }}/10
            </div>
          </div>

          <!-- Always-Visible Warm Readable Body -->
          <div class="p-5">
            <div class="flex items-center justify-between gap-2 text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-2">
              <div class="flex items-center gap-1.5">
                <span class="tabular-nums">NO.{{ archiveNo(item.id) }}</span>
                <span>·</span>
                <span>{{ formatShortDate(item.createdAt) || statusLabel(item.status) }}</span>
              </div>
              <div class="flex items-center gap-2">
                <span v-if="item.gallery?.length" class="text-txt-secondary dark:text-txt-dark-secondary">图集 {{ item.gallery.length }} 张</span>
                <span v-if="item.likesCount > 0" class="text-rose-500 dark:text-rose-300 tabular-nums">♥ {{ item.likesCount }}</span>
                <span v-if="item.isFeatured" class="text-rose-500 dark:text-rose-300 font-semibold">✦ 本命</span>
              </div>
            </div>

            <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark leading-snug line-clamp-1 mb-2">
              {{ item.title }}
            </h3>

            <p class="text-xs sm:text-[13px] text-txt-secondary dark:text-txt-dark-secondary leading-relaxed line-clamp-3 mb-3.5 min-h-[3.75rem]">
              {{ item.comment || '暂无简评，点击展开档案补充观后感。' }}
            </p>

            <div v-if="item.tags?.length" class="flex flex-wrap gap-1.5">
              <button
                v-for="tag in item.tags.slice(0, 4)"
                :key="tag"
                type="button"
                @click.stop="toggleTag(tag, false)"
                class="text-[11px] px-2.5 py-0.5 rounded-full bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary hover:bg-rose-500/12 dark:hover:bg-rose-400/20 hover:text-rose-600 dark:hover:text-rose-200 transition-colors cursor-pointer"
              >
                #{{ tag }}
              </button>
            </div>
          </div>
        </div>

        <div class="px-5 py-3 border-t border-black/[0.05] dark:border-white/[0.07] flex items-center justify-between gap-2 text-xs">
          <div class="flex items-center gap-3">
            <NuxtLink
              v-if="item.articleSlug"
              :to="`/article/${item.articleSlug}`"
              @click.stop
              class="font-medium text-rose-600 dark:text-rose-300 hover:underline"
            >
              站内长评
            </NuxtLink>
            <a
              v-if="item.linkUrl"
              :href="item.linkUrl"
              target="_blank"
              rel="noopener noreferrer"
              @click.stop
              class="text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark"
            >
              外部条目 ↗
            </a>
          </div>
          <span class="font-mono text-[11px] text-txt-secondary dark:text-txt-dark-secondary group-hover:text-txt dark:group-hover:text-txt-dark group-hover:translate-x-0.5 transition-all">
            查看手记 →
          </span>
        </div>
      </article>
    </div>

    <!-- =========================================================
         VIEW 2: 2:3 CINEPHILE POSTER WALL
         ========================================================= -->
    <div
      v-else-if="paginatedItems.length && viewMode === 'poster'"
      class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-5 sm:gap-6"
    >
      <article
        v-for="item in paginatedItems"
        :key="item.id"
        role="button"
        tabindex="0"
        @click="openDetail(item)"
        @keydown.enter.prevent="openDetail(item)"
        @keydown.space.prevent="openDetail(item)"
        class="acg-vault__poster group flex flex-col gap-2.5 cursor-pointer focus:outline-none focus-visible:ring-2 focus-visible:ring-rose-400/50 rounded-[22px]"
        :aria-label="`查看《${item.title}》档案详情`"
      >
        <div class="relative aspect-[2/3] rounded-[22px] overflow-hidden border border-black/[0.08] dark:border-white/[0.1] bg-[#161618] shadow-[0_14px_30px_-18px_rgba(0,0,0,0.35)] transition-all duration-500 ease-out group-hover:-translate-y-1 group-hover:shadow-[0_22px_44px_-18px_rgba(0,0,0,0.48)]">
          <div
            v-if="item.category === 'MUSIC' && item.coverUrl"
            class="w-full h-full flex items-center justify-center relative bg-gradient-to-b from-[#1f1f24] via-[#141417] to-[#0f0f12] p-4"
          >
            <div class="relative w-[82%] aspect-square flex items-center justify-center -translate-x-2">
              <div class="acg-vault__vinyl group-hover:translate-x-4" aria-hidden="true">
                <div class="acg-vault__vinyl-label"></div>
              </div>
              <img
                :src="item.coverUrl"
                :alt="item.title"
                class="relative z-10 w-full h-full object-cover rounded-xl shadow-2xl border border-white/15 group-hover:scale-[1.03] transition-transform duration-500"
              />
            </div>
          </div>

          <img
            v-else-if="item.coverUrl"
            :src="item.coverUrl"
            :alt="item.title"
            class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-700 ease-out"
          />

          <div
            v-else
            class="w-full h-full p-4 flex flex-col justify-between"
            :class="sleeveClass(item.category)"
          >
            <div class="flex items-center justify-between text-[10px] font-mono opacity-60">
              <span>NO.{{ archiveNo(item.id) }}</span>
              <span>{{ categoryLabel(item.category) }}</span>
            </div>
            <p class="font-sans text-lg font-bold leading-snug line-clamp-4">{{ item.title }}</p>
            <div class="h-4"></div>
          </div>

          <div class="absolute top-2.5 left-2.5 right-2.5 flex items-center justify-between gap-2 pointer-events-none z-10">
            <span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[10px] font-mono font-medium backdrop-blur-md border" :class="categoryOverlayClass(item.category)">
              <span v-if="item.status === 'WATCHING'" class="w-1.5 h-1.5 rounded-full bg-white"></span>
              <span v-else-if="item.isFeatured" class="text-[9px]">✦</span>
              <span>{{ categoryLabel(item.category) }}</span>
            </span>

            <span class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-mono font-bold backdrop-blur-md bg-black/60 text-white border border-white/10 tabular-nums">
              <span class="text-amber-400">★</span>
              <span>{{ item.rating }}</span>
            </span>
          </div>

          <div class="absolute inset-x-0 bottom-0 pt-16 pb-3.5 px-3.5 bg-gradient-to-t from-black/85 via-black/45 to-transparent text-white z-10">
            <div class="flex items-center gap-1.5 text-[10px] font-mono text-white/70 mb-1">
              <span>NO.{{ archiveNo(item.id) }}</span>
              <span>·</span>
              <span>{{ statusLabel(item.status) }}</span>
            </div>
            <h3 class="font-sans text-[15px] font-semibold leading-snug line-clamp-2 tracking-tight">
              {{ item.title }}
            </h3>
            <div class="acg-vault__poster-reveal">
              <p class="text-[11px] text-white/75 line-clamp-2 leading-relaxed mt-1.5">
                {{ item.comment || '点击展开查看完整档案与评分。' }}
              </p>
              <span class="inline-flex items-center gap-1 text-[10px] font-mono text-white/90 mt-1.5">
                查看档案 →
              </span>
            </div>
          </div>
        </div>

        <div class="flex items-center justify-between gap-2 px-1 min-h-[20px]">
          <div class="flex items-center gap-1.5 overflow-hidden">
            <button
              v-for="tag in (item.tags || []).slice(0, 2)"
              :key="tag"
              type="button"
              @click.stop="toggleTag(tag, false)"
              class="text-[10px] px-2 py-0.5 rounded-full bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary hover:bg-rose-500/12 dark:hover:bg-rose-400/20 hover:text-rose-600 dark:hover:text-rose-200 transition-colors truncate cursor-pointer"
            >
              #{{ tag }}
            </button>
            <span v-if="!item.tags?.length" class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ formatShortDate(item.createdAt) }}
            </span>
          </div>

          <div class="flex items-center gap-1.5 shrink-0 text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">
            <span v-if="item.gallery?.length" title="含多图图集">{{ item.gallery.length }}图</span>
            <span v-if="item.likesCount > 0" class="text-rose-500 dark:text-rose-300 tabular-nums">♥{{ item.likesCount }}</span>
            <span v-if="item.articleSlug" title="含站内长评" class="text-rose-500 dark:text-rose-300">长评</span>
            <span v-if="item.linkUrl" title="含外部条目链接">↗</span>
          </div>
        </div>
      </article>
    </div>

    <!-- =========================================================
         VIEW 3: ARCHIVE LIST VIEW
         ========================================================= -->
    <div
      v-else-if="paginatedItems.length && viewMode === 'list'"
      class="acg-vault__glass rounded-[24px] overflow-hidden divide-y divide-border/45 dark:divide-border-dark/45"
    >
      <div
        v-for="item in paginatedItems"
        :key="item.id"
        role="button"
        tabindex="0"
        @click="openDetail(item)"
        @keydown.enter.prevent="openDetail(item)"
        @keydown.space.prevent="openDetail(item)"
        class="flex items-center gap-4 px-4 sm:px-5 py-3.5 hover:bg-black/[0.025] dark:hover:bg-white/[0.04] transition-colors cursor-pointer group"
      >
        <span class="hidden sm:inline-block w-7 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums shrink-0">
          {{ archiveNo(item.id) }}
        </span>

        <div class="w-11 h-[60px] rounded-lg overflow-hidden shrink-0 border border-black/[0.08] dark:border-white/[0.1] bg-black/5">
          <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300" />
          <div v-else class="w-full h-full flex items-center justify-center text-xs font-bold" :class="sleeveClass(item.category)">
            {{ item.title.slice(0, 1) }}
          </div>
        </div>

        <div class="flex-1 min-w-0">
          <div class="flex flex-wrap items-center gap-2 mb-0.5">
            <h3 class="font-sans text-sm sm:text-[15px] font-semibold text-txt dark:text-txt-dark truncate">
              {{ item.title }}
            </h3>
            <span v-if="item.isFeatured" class="text-[10px] font-mono px-1.5 py-0.5 rounded bg-rose-500/12 dark:bg-rose-400/20 text-rose-600 dark:text-rose-200">
              ✦ 本命
            </span>
            <span v-if="item.gallery?.length" class="text-[10px] font-mono px-1.5 py-0.5 rounded bg-black/[0.045] dark:bg-white/[0.07] text-txt-muted dark:text-txt-dark-muted">
              图集 {{ item.gallery.length }} 张
            </span>
            <span v-if="item.likesCount > 0" class="text-[10px] font-mono text-rose-500 dark:text-rose-300 tabular-nums">
              ♥ {{ item.likesCount }}
            </span>
          </div>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary truncate max-w-xl">
            {{ item.comment || '暂无简评。' }}
          </p>
          <div v-if="item.tags?.length" class="flex flex-wrap gap-1 mt-1.5">
            <button
              v-for="tag in item.tags.slice(0, 4)"
              :key="tag"
              type="button"
              @click.stop="toggleTag(tag, false)"
              class="text-[10px] px-1.5 py-0.5 rounded bg-black/[0.045] dark:bg-white/[0.07] text-txt-muted dark:text-txt-dark-muted hover:text-rose-600 dark:hover:text-rose-200 cursor-pointer"
            >
              #{{ tag }}
            </button>
          </div>
        </div>

        <div class="hidden md:flex items-center gap-2 shrink-0 text-[11px] font-mono">
          <span class="px-2.5 py-0.5 rounded-full border" :class="categoryPillClass(item.category)">
            {{ categoryLabel(item.category) }}
          </span>
          <span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary">
            <span v-if="item.status === 'WATCHING'" class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
            {{ statusLabel(item.status) }}
          </span>
        </div>

        <div class="flex items-center gap-3 shrink-0">
          <div class="hidden sm:flex items-center gap-2 text-[11px] font-mono">
            <NuxtLink
              v-if="item.articleSlug"
              :to="`/article/${item.articleSlug}`"
              @click.stop
              class="text-rose-600 dark:text-rose-300 hover:underline"
            >
              长评
            </NuxtLink>
            <a
              v-if="item.linkUrl"
              :href="item.linkUrl"
              target="_blank"
              rel="noopener noreferrer"
              @click.stop
              class="text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark"
            >
              外链↗
            </a>
          </div>

          <span class="px-2.5 py-1 rounded-full text-xs font-mono font-bold bg-black/[0.05] dark:bg-white/[0.09] text-txt dark:text-txt-dark tabular-nums">
            <span class="text-amber-500">★</span> {{ item.rating }}/10
          </span>
        </div>
      </div>
    </div>

    <!-- Loading Skeleton -->
    <div v-else-if="pending && !items.length" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="i in 6" :key="i" class="acg-vault__glass rounded-[24px] overflow-hidden animate-pulse">
        <div class="aspect-[16/10] bg-black/[0.06] dark:bg-white/[0.07]"></div>
        <div class="p-5 space-y-3">
          <div class="h-4 w-24 rounded-full bg-black/[0.06] dark:bg-white/[0.07]"></div>
          <div class="h-5 w-3/4 rounded-lg bg-black/[0.07] dark:bg-white/[0.08]"></div>
          <div class="h-10 w-full rounded-lg bg-black/[0.05] dark:bg-white/[0.06]"></div>
        </div>
      </div>
    </div>

    <!-- Empty States -->
    <div v-else-if="items.length > 0" class="acg-vault__glass rounded-[28px] p-14 text-center animate-fade-in-up">
      <p class="font-sans text-lg font-semibold text-txt dark:text-txt-dark mb-2">没有找到符合条件的作品</p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-5">试试放宽筛选条件、更换关键词或切换回全部分类。</p>
      <button
        type="button"
        @click="resetFilters"
        class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast cursor-pointer"
      >
        清除筛选条件
      </button>
    </div>

    <div v-else class="acg-vault__glass rounded-[28px] p-14 text-center animate-fade-in-up">
      <p class="font-sans text-lg font-semibold text-txt dark:text-txt-dark mb-2">次元茶馆还是空的</p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-5">在后台「二次元管理」中添加你看过的番剧、玩过的游戏、漫画或喜欢的音乐吧。</p>
      <NuxtLink
        v-if="isAdmin"
        to="/admin/acg"
        class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast"
      >
        去添加第一部作品
      </NuxtLink>
    </div>

    <!-- Pagination -->
    <PaginationBar
      v-if="filteredItems.length > 0"
      :current-page="currentPage"
      :total-pages="totalPages"
      :total-items="filteredItems.length"
      item-label="部作品"
      @change="goToPage"
    />
  </div>
</template>

<script setup>
useHead({ title: '二次元私藏 | EchoGarden' })

const PAGE_SIZE = 12

const route = useRoute()
const router = useRouter()
const nuxtApp = useNuxtApp()
const { isAdmin } = useAuth()

const categories = [
  { label: '全部', value: 'ALL' },
  { label: '番剧', value: 'ANIME' },
  { label: '游戏', value: 'GAME' },
  { label: '漫画/小说', value: 'MANGA' },
  { label: '音乐', value: 'MUSIC' }
]

const statusFilters = [
  { label: '全部状态', value: 'ALL' },
  { label: '进行中', value: 'WATCHING' },
  { label: '已完结', value: 'COMPLETED' },
  { label: '想看', value: 'WISH' }
]

const animeQuotes = [
  { text: '正因为生命有限，才更想去了解人类，珍惜与大家一起度过的时光。', source: '葬送的芙莉莲' },
  { text: '我想知道“我爱你”是什么意思。', source: '紫罗兰永恒花园' },
  { text: '一切都是命运石之门的选择。', source: '命运石之门' },
  { text: '只要记住你的名字，不管你在世界的哪个地方，我一定会去见你。', source: '你的名字。' },
  { text: '春天来了，我遇见了你。', source: '四月是你的谎言' },
  { text: '如果真有来生，我还是想站在同一个舞台上，认真热爱一次。', source: 'ACG 手记' }
]

function parsePage(val) {
  const n = Number.parseInt(String(val || '1'), 10)
  return Number.isFinite(n) && n >= 1 ? n : 1
}

const selectedCategory = ref('ALL')
const selectedStatus = ref('ALL')
const selectedTag = ref(typeof route.query.tag === 'string' ? route.query.tag : '')
const searchQuery = ref('')
const sortBy = ref('featured')
const viewMode = ref('editorial')
const currentPage = ref(parsePage(route.query.page))
const spotlightIndex = ref(0)
const toolbarRef = ref(null)
const quoteIndex = ref(0)
const quoteSpinning = ref(false)

const currentQuote = computed(() => animeQuotes[quoteIndex.value])

function cycleQuote() {
  quoteSpinning.value = true
  quoteIndex.value = (quoteIndex.value + 1) % animeQuotes.length
  setTimeout(() => {
    quoteSpinning.value = false
  }, 420)
}

watch(() => route.query.page, (qPage) => {
  const nextPage = parsePage(qPage)
  if (nextPage !== currentPage.value) {
    currentPage.value = nextPage
  }
})

function syncPageQuery(page) {
  const query = { ...route.query }
  if (page > 1) query.page = String(page)
  else delete query.page
  router.replace({ query })
}

const { data: acgData, pending } = await useAsyncData(
  'acg-list',
  async () => {
    try {
      return await $fetch(useApiUrl('/acg'))
    } catch {
      return { items: [], total: 0, watchingCount: 0, completedCount: 0 }
    }
  },
  {
    lazy: true,
    default: () => nuxtApp.payload.data['acg-list'] ?? null
  }
)

const items = computed(() => acgData.value?.items || [])
const total = computed(() => items.value.length)
const watchingItems = computed(() => items.value.filter(i => i.status === 'WATCHING'))
const watchingCount = computed(() => watchingItems.value.length)
const completedCount = computed(() => items.value.filter(i => i.status === 'COMPLETED').length)
const wishCount = computed(() => items.value.filter(i => i.status === 'WISH').length)

const archiveIndexMap = computed(() => {
  const sorted = [...items.value].sort((a, b) => {
    const ta = new Date(a.createdAt || 0).getTime()
    const tb = new Date(b.createdAt || 0).getTime()
    if (ta !== tb) return ta - tb
    return Number(a.id || 0) - Number(b.id || 0)
  })
  const map = new Map()
  sorted.forEach((item, idx) => {
    map.set(item.id, String(idx + 1).padStart(2, '0'))
  })
  return map
})

function archiveNo(id) {
  return archiveIndexMap.value.get(id) || '01'
}

const spotlightItems = computed(() => {
  const featured = items.value.filter(i => i.isFeatured)
  if (featured.length) return featured.slice(0, 5)
  return [...items.value]
    .sort((a, b) => (b.rating || 0) - (a.rating || 0))
    .slice(0, 5)
})

const activeSpotlight = computed(() => {
  if (!spotlightItems.value.length) return null
  return spotlightItems.value[spotlightIndex.value % spotlightItems.value.length]
})

const heroBackdropUrl = computed(() => activeSpotlight.value?.coverUrl || items.value.find(i => i.coverUrl)?.coverUrl || '')

function stepSpotlight(delta) {
  const len = spotlightItems.value.length
  if (len <= 1) return
  spotlightIndex.value = (spotlightIndex.value + delta + len) % len
}

const averageRating = computed(() => {
  if (!items.value.length) return '0.0'
  const sum = items.value.reduce((acc, i) => acc + Number(i.rating || 0), 0)
  return (sum / items.value.length).toFixed(1)
})

const masterpieceCount = computed(() => items.value.filter(i => Number(i.rating || 0) >= 9).length)
const masterpieceRatio = computed(() => {
  if (!items.value.length) return 0
  return Math.round((masterpieceCount.value / items.value.length) * 100)
})

const categoryBreakdown = computed(() => {
  const totalCount = items.value.length || 1
  const defs = [
    { value: 'ANIME', label: '番剧', barClass: 'bg-rose-400 dark:bg-rose-400', dotClass: 'bg-rose-400' },
    { value: 'GAME', label: '游戏', barClass: 'bg-sky-400 dark:bg-sky-400', dotClass: 'bg-sky-400' },
    { value: 'MANGA', label: '漫画', barClass: 'bg-amber-400 dark:bg-amber-400', dotClass: 'bg-amber-400' },
    { value: 'MUSIC', label: '音乐', barClass: 'bg-indigo-400 dark:bg-indigo-400', dotClass: 'bg-indigo-400' }
  ]
  return defs.map(d => {
    const count = items.value.filter(i => i.category === d.value).length
    return {
      ...d,
      count,
      percent: Math.round((count / totalCount) * 100)
    }
  })
})

const topTags = computed(() => {
  const counts = new Map()
  for (const item of items.value) {
    if (!Array.isArray(item.tags)) continue
    for (const raw of item.tags) {
      const tag = String(raw || '').trim()
      if (!tag) continue
      counts.set(tag, (counts.get(tag) || 0) + 1)
    }
  }
  return Array.from(counts.entries())
    .sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0]))
    .slice(0, 6)
    .map(([tag, count]) => ({ tag, count }))
})

function categoryCount(cat) {
  if (cat === 'ALL') return items.value.length
  return items.value.filter(i => i.category === cat).length
}

const hasActiveFilters = computed(() =>
  selectedCategory.value !== 'ALL'
  || selectedStatus.value !== 'ALL'
  || Boolean(selectedTag.value)
  || Boolean(searchQuery.value.trim())
)

const filteredItems = computed(() => {
  const q = searchQuery.value.trim().toLowerCase()
  const list = items.value.filter((item) => {
    if (selectedCategory.value !== 'ALL' && item.category !== selectedCategory.value) return false
    if (selectedStatus.value !== 'ALL' && item.status !== selectedStatus.value) return false
    if (selectedTag.value && !(item.tags || []).includes(selectedTag.value)) return false
    if (q) {
      const hay = [
        item.title,
        item.comment,
        ...(Array.isArray(item.tags) ? item.tags : [])
      ].filter(Boolean).join(' ').toLowerCase()
      if (!hay.includes(q)) return false
    }
    return true
  })

  return [...list].sort((a, b) => {
    if (sortBy.value === 'rating') {
      const dr = Number(b.rating || 0) - Number(a.rating || 0)
      if (dr !== 0) return dr
    } else if (sortBy.value === 'latest') {
      const dt = new Date(b.createdAt || 0).getTime() - new Date(a.createdAt || 0).getTime()
      if (dt !== 0) return dt
    } else {
      const df = Number(Boolean(b.isFeatured)) - Number(Boolean(a.isFeatured))
      if (df !== 0) return df
      const dr = Number(b.rating || 0) - Number(a.rating || 0)
      if (dr !== 0) return dr
    }
    return new Date(b.createdAt || 0).getTime() - new Date(a.createdAt || 0).getTime()
  })
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredItems.value.length / PAGE_SIZE)))

const paginatedItems = computed(() => {
  const page = Math.min(currentPage.value, totalPages.value)
  const start = (page - 1) * PAGE_SIZE
  return filteredItems.value.slice(start, start + PAGE_SIZE)
})

watch([selectedCategory, selectedStatus, selectedTag, searchQuery, sortBy], () => {
  if (currentPage.value !== 1) {
    currentPage.value = 1
    syncPageQuery(1)
  }
})

function scrollToToolbar() {
  if (import.meta.client && toolbarRef.value) {
    toolbarRef.value.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

function selectCategory(cat) {
  selectedCategory.value = cat
}

function selectStatus(st) {
  selectedStatus.value = st
}

function focusStatus(st) {
  selectedCategory.value = 'ALL'
  selectedStatus.value = st
  scrollToToolbar()
}

function toggleTag(tag, shouldScroll = false) {
  selectedTag.value = selectedTag.value === tag ? '' : tag
  if (shouldScroll && selectedTag.value) {
    scrollToToolbar()
  }
}

function resetFilters() {
  selectedCategory.value = 'ALL'
  selectedStatus.value = 'ALL'
  selectedTag.value = ''
  searchQuery.value = ''
  sortBy.value = 'featured'
}

function goToPage(page) {
  if (page === currentPage.value) return
  currentPage.value = page
  syncPageQuery(page)
  scrollToToolbar()
}

function openDetail(item) {
  if (!item?.id) return
  router.push(`/acg/${item.id}`)
}

function openRandom() {
  const pool = filteredItems.value.length ? filteredItems.value : items.value
  if (!pool.length) return
  const pick = pool[Math.floor(Math.random() * pool.length)]
  openDetail(pick)
}

function categoryLabel(cat) {
  const map = { ANIME: '番剧', GAME: '游戏', MANGA: '漫画/小说', MUSIC: '音乐' }
  return map[cat] || 'ACG'
}

function statusLabel(st) {
  const map = { WATCHING: '进行中', COMPLETED: '已完结', WISH: '想看' }
  return map[st] || '已收藏'
}

function categoryDotClass(cat) {
  const map = { ANIME: 'bg-rose-400', GAME: 'bg-sky-400', MANGA: 'bg-amber-400', MUSIC: 'bg-indigo-400' }
  return map[cat] || 'bg-slate-400'
}

function categoryPillClass(cat) {
  const map = {
    ANIME: 'bg-rose-500/10 text-rose-600 border-rose-500/20 dark:bg-rose-400/15 dark:text-rose-200 dark:border-rose-300/25',
    GAME: 'bg-sky-500/10 text-sky-600 border-sky-500/20 dark:bg-sky-400/15 dark:text-sky-200 dark:border-sky-300/25',
    MANGA: 'bg-amber-500/10 text-amber-700 border-amber-500/20 dark:bg-amber-400/15 dark:text-amber-200 dark:border-amber-300/25',
    MUSIC: 'bg-indigo-500/10 text-indigo-600 border-indigo-500/20 dark:bg-indigo-400/15 dark:text-indigo-200 dark:border-indigo-300/25'
  }
  return map[cat] || 'bg-black/[0.05] text-txt-secondary border-black/10'
}

function categoryOverlayClass(cat) {
  const map = {
    ANIME: 'bg-rose-500/80 text-white border-white/20',
    GAME: 'bg-sky-500/80 text-white border-white/20',
    MANGA: 'bg-amber-500/85 text-white border-white/20',
    MUSIC: 'bg-indigo-500/80 text-white border-white/20'
  }
  return map[cat] || 'bg-black/60 text-white border-white/15'
}

function ratingBarClass(cat) {
  const map = {
    ANIME: 'bg-rose-400 dark:bg-rose-300',
    GAME: 'bg-sky-400 dark:bg-sky-300',
    MANGA: 'bg-amber-400 dark:bg-amber-300',
    MUSIC: 'bg-indigo-400 dark:bg-indigo-300'
  }
  return map[cat] || 'bg-[#141413] dark:bg-[#F4F3EF]'
}

function sleeveClass(cat) {
  const map = {
    ANIME: 'bg-gradient-to-br from-rose-50 via-stone-50 to-orange-50 text-rose-950 border-rose-200/70 dark:from-[#261a20] dark:to-[#17141a] dark:text-rose-100 dark:border-rose-400/20',
    GAME: 'bg-gradient-to-br from-sky-50 via-slate-50 to-indigo-50 text-sky-950 border-sky-200/70 dark:from-[#16212b] dark:to-[#14161f] dark:text-sky-100 dark:border-sky-400/20',
    MANGA: 'bg-gradient-to-br from-amber-50 via-stone-50 to-yellow-50 text-amber-950 border-amber-200/70 dark:from-[#262016] dark:to-[#171614] dark:text-amber-100 dark:border-amber-400/20',
    MUSIC: 'bg-gradient-to-br from-indigo-50 via-slate-50 to-purple-50 text-indigo-950 border-indigo-200/70 dark:from-[#1b1a2a] dark:to-[#141419] dark:text-indigo-100 dark:border-indigo-400/20'
  }
  return map[cat] || 'bg-stone-100 text-stone-900 border-stone-200 dark:bg-[#1e1e22] dark:text-stone-100 dark:border-white/10'
}

function ratingTier(rating) {
  const r = Number(rating || 0)
  if (r >= 10) return '传世神作'
  if (r >= 9) return '强烈安利'
  if (r >= 8) return '优秀佳作'
  if (r >= 7) return '值得一看'
  return '随缘记录'
}

function formatShortDate(val) {
  if (!val) return ''
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return ''
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}`
}

function formatFullDate(val) {
  if (!val) return ''
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return ''
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style>
.acg-vault__hero {
  border: 1px solid rgba(244, 114, 182, 0.16);
  background: linear-gradient(135deg, rgba(255, 245, 247, 0.88) 0%, rgba(244, 248, 255, 0.85) 52%, rgba(255, 251, 242, 0.88) 100%);
  box-shadow: 0 22px 54px -30px rgba(244, 114, 182, 0.22), 0 12px 28px -20px rgba(0, 0, 0, 0.08);
}

.dark .acg-vault__hero {
  border-color: rgba(255, 255, 255, 0.1);
  background: linear-gradient(135deg, rgba(32, 22, 29, 0.88) 0%, rgba(18, 23, 34, 0.88) 52%, rgba(24, 21, 26, 0.9) 100%);
  box-shadow: 0 26px 60px -28px rgba(0, 0, 0, 0.65);
}

.acg-vault__hero-scrim {
  background: linear-gradient(
    115deg,
    rgba(255, 247, 249, 0.78) 0%,
    rgba(246, 249, 255, 0.66) 55%,
    rgba(255, 251, 244, 0.78) 100%
  );
}

.dark .acg-vault__hero-scrim {
  background: linear-gradient(
    115deg,
    rgba(22, 17, 22, 0.76) 0%,
    rgba(16, 19, 27, 0.66) 55%,
    rgba(20, 18, 24, 0.8) 100%
  );
}

/* Pure-CSS floating sakura petals / light motes */
.acg-vault__petal {
  position: absolute;
  top: -12px;
  border-radius: 70% 30% 70% 30%;
  background: radial-gradient(circle at 30% 30%, rgba(255, 228, 235, 0.95), rgba(251, 146, 176, 0.55));
  opacity: 0.65;
  animation: acg-petal-drift linear infinite;
}

.dark .acg-vault__petal {
  background: radial-gradient(circle at 30% 30%, rgba(255, 214, 226, 0.6), rgba(244, 114, 182, 0.25));
  opacity: 0.45;
}

.acg-vault__petal--1 { left: 10%; width: 9px; height: 7px; animation-duration: 13s; animation-delay: -1s; }
.acg-vault__petal--2 { left: 26%; width: 7px; height: 6px; animation-duration: 16s; animation-delay: -6s; }
.acg-vault__petal--3 { left: 48%; width: 10px; height: 8px; animation-duration: 14s; animation-delay: -4s; }
.acg-vault__petal--4 { left: 66%; width: 8px; height: 6px; animation-duration: 18s; animation-delay: -9s; }
.acg-vault__petal--5 { left: 82%; width: 9px; height: 7px; animation-duration: 15s; animation-delay: -2s; }
.acg-vault__petal--6 { left: 93%; width: 6px; height: 5px; animation-duration: 17s; animation-delay: -11s; }

@keyframes acg-petal-drift {
  0% {
    transform: translate3d(0, -10px, 0) rotate(0deg);
    opacity: 0;
  }
  12% {
    opacity: 0.65;
  }
  85% {
    opacity: 0.5;
  }
  100% {
    transform: translate3d(-44px, 260px, 0) rotate(220deg);
    opacity: 0;
  }
}

.acg-vault__glass {
  background: rgba(255, 255, 255, 0.74);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow: 0 18px 48px -28px rgba(0, 0, 0, 0.14);
  backdrop-filter: blur(22px) saturate(140%);
  -webkit-backdrop-filter: blur(22px) saturate(140%);
}

.dark .acg-vault__glass {
  background: rgba(22, 22, 27, 0.74);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow: 0 22px 54px -26px rgba(0, 0, 0, 0.6);
}

/* Vinyl disc for MUSIC items */
.acg-vault__vinyl {
  position: absolute;
  right: -24%;
  width: 86%;
  aspect-ratio: 1 / 1;
  border-radius: 999px;
  background:
    repeating-radial-gradient(
      circle at center,
      rgba(255, 255, 255, 0.06) 0px,
      rgba(255, 255, 255, 0.06) 1px,
      transparent 1px,
      transparent 4px
    ),
    radial-gradient(circle at 35% 35%, #2f2f35 0%, #101012 58%, #070709 100%);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.5s cubic-bezier(0.22, 1, 0.36, 1);
}

.acg-vault__vinyl--spotlight {
  right: -12%;
  width: 80%;
}

.acg-vault__vinyl-label {
  width: 30%;
  aspect-ratio: 1 / 1;
  border-radius: 999px;
  background: #fce7f3;
  border: 3px solid #232327;
  position: relative;
}

.acg-vault__vinyl-label::after {
  content: '';
  position: absolute;
  inset: 40%;
  border-radius: 999px;
  background: #141413;
}

.acg-vault__poster-reveal {
  max-height: 0;
  opacity: 0;
  overflow: hidden;
  transition: max-height 0.35s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.3s ease;
}

.acg-vault__poster:hover .acg-vault__poster-reveal,
.acg-vault__poster:focus-visible .acg-vault__poster-reveal {
  max-height: 88px;
  opacity: 1;
}

/* Transitions */
.acg-quote-enter-active,
.acg-quote-leave-active {
  transition: opacity 0.24s ease, transform 0.28s cubic-bezier(0.22, 1, 0.36, 1);
}

.acg-quote-enter-from {
  opacity: 0;
  transform: translateY(5px);
}

.acg-quote-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

.acg-spotlight-enter-active,
.acg-spotlight-leave-active {
  transition: opacity 0.28s ease, transform 0.34s cubic-bezier(0.22, 1, 0.36, 1);
}

.acg-spotlight-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.acg-spotlight-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

@media (prefers-reduced-motion: reduce) {
  .acg-vault__petal {
    display: none;
  }

  .acg-vault__vinyl,
  .acg-vault__poster-reveal,
  .acg-quote-enter-active,
  .acg-quote-leave-active,
  .acg-spotlight-enter-active,
  .acg-spotlight-leave-active {
    transition: none;
  }
}
</style>

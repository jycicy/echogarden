<template>
  <div class="acg-detail max-w-6xl mx-auto px-5 sm:px-6 pt-5 pb-28">
    <!-- Top Breadcrumb / Back Navigation -->
    <nav class="flex flex-wrap items-center justify-between gap-3 mb-6" aria-label="面包屑导航">
      <div class="flex items-center gap-2.5">
        <NuxtLink
          to="/acg"
          class="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/75 dark:bg-white/[0.06] text-xs font-medium text-txt dark:text-txt-dark hover:bg-white dark:hover:bg-white/[0.12] apple-spring-fast backdrop-blur-md"
        >
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6" /></svg>
          <span>返回二次元私藏</span>
        </NuxtLink>

        <span
          v-if="item"
          class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted tabular-nums"
        >
          ARCHIVE NO.{{ String(item.id).padStart(2, '0') }}
        </span>
      </div>

      <NuxtLink
        v-if="isAdmin && item"
        to="/admin/acg"
        class="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast"
      >
        <span>去后台编辑图集</span>
      </NuxtLink>
    </nav>

    <!-- Loading Skeleton -->
    <div v-if="pending && !item" class="acg-detail__glass rounded-[30px] p-8 sm:p-10 animate-pulse space-y-6">
      <div class="flex flex-col md:flex-row gap-8">
        <div class="w-48 aspect-[2/3] rounded-2xl bg-black/[0.07] dark:bg-white/[0.08] shrink-0 mx-auto md:mx-0"></div>
        <div class="flex-1 space-y-4">
          <div class="h-5 w-40 rounded-full bg-black/[0.07] dark:bg-white/[0.08]"></div>
          <div class="h-9 w-2/3 rounded-xl bg-black/[0.07] dark:bg-white/[0.08]"></div>
          <div class="h-4 w-full rounded bg-black/[0.05] dark:bg-white/[0.06]"></div>
          <div class="h-4 w-5/6 rounded bg-black/[0.05] dark:bg-white/[0.06]"></div>
        </div>
      </div>
    </div>

    <!-- 404 Not Found State -->
    <div v-else-if="!item" class="acg-detail__glass rounded-[30px] p-14 text-center animate-fade-in-up">
      <p class="text-[11px] font-mono uppercase tracking-widest text-txt-muted dark:text-txt-dark-muted mb-2">404 · NOT FOUND</p>
      <h1 class="font-sans text-2xl font-bold text-txt dark:text-txt-dark mb-3">没有找到这部作品档案</h1>
      <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary mb-6">
        它可能已被移出私藏馆，或链接编号有误。
      </p>
      <NuxtLink
        to="/acg"
        class="inline-flex items-center gap-1.5 px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90"
      >
        ← 返回二次元私藏
      </NuxtLink>
    </div>

    <!-- Main Detail Content -->
    <template v-else>
      <!-- =========================================================
           HERO WORK DOSSIER CARD
           ========================================================= -->
      <section class="acg-detail__glass rounded-[30px] overflow-hidden relative mb-10 animate-fade-in-up">
        <!-- Soft Blurred Cover Backdrop -->
        <div v-if="item.coverUrl" class="absolute inset-0 pointer-events-none overflow-hidden" aria-hidden="true">
          <img
            :src="item.coverUrl"
            alt=""
            class="w-full h-full object-cover opacity-[0.16] dark:opacity-[0.24] blur-3xl scale-125"
          />
          <div class="absolute inset-0 bg-gradient-to-br from-white/80 via-white/65 to-white/85 dark:from-[#121216]/80 dark:via-[#121216]/68 dark:to-[#121216]/88"></div>
        </div>

        <div class="relative z-10 p-6 sm:p-9 lg:p-10 grid grid-cols-1 md:grid-cols-12 gap-7 lg:gap-10 items-start">
          <!-- Poster / Vinyl Column -->
          <div class="md:col-span-4 flex flex-col items-center gap-3">
            <div
              v-if="item.category === 'MUSIC' && item.coverUrl"
              class="relative w-56 h-56 flex items-center my-1"
            >
              <div class="acg-detail__vinyl translate-x-4" aria-hidden="true">
                <div class="acg-detail__vinyl-label"></div>
              </div>
              <button
                type="button"
                @click="openCoverPreview"
                class="relative z-10 w-48 h-48 rounded-2xl overflow-hidden shadow-2xl border border-white/25 cursor-zoom-in group"
                aria-label="放大查看封面"
              >
                <img :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
              </button>
            </div>

            <button
              v-else-if="item.coverUrl"
              type="button"
              @click="openCoverPreview"
              class="w-full max-w-[260px] aspect-[2/3] rounded-2xl overflow-hidden shadow-[0_24px_48px_-18px_rgba(0,0,0,0.42)] border border-white/40 dark:border-white/15 bg-black/5 cursor-zoom-in group"
              aria-label="放大查看封面"
            >
              <img :src="item.coverUrl" :alt="item.title" class="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-500" />
            </button>

            <div
              v-else
              class="w-full max-w-[260px] aspect-[2/3] rounded-2xl p-6 flex flex-col justify-between shadow-xl border"
              :class="sleeveClass(item.category)"
            >
              <div class="flex items-center justify-between text-[11px] font-mono opacity-65">
                <span>NO.{{ String(item.id).padStart(2, '0') }}</span>
                <span>{{ categoryLabel(item.category) }}</span>
              </div>
              <p class="font-sans text-2xl font-bold leading-snug">{{ item.title }}</p>
              <div class="h-px w-10 bg-current opacity-30"></div>
            </div>

            <div class="flex flex-wrap items-center justify-center gap-2 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              <span v-if="item.createdAt">收录于 {{ formatFullDate(item.createdAt) }}</span>
              <button
                v-if="item.coverUrl"
                type="button"
                @click="downloadImage(item.coverUrl, buildFilename(0, 'cover'))"
                class="inline-flex items-center gap-1 hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer"
              >
                · 下载封面 ↓
              </button>
            </div>
          </div>

          <!-- Dossier Metadata & Full Review Column -->
          <div class="md:col-span-8 flex flex-col justify-between gap-6">
            <div>
              <div class="flex flex-wrap items-center gap-2 mb-3.5">
                <span class="px-2.5 py-0.5 rounded-full text-[11px] font-mono font-semibold border" :class="categoryPillClass(item.category)">
                  {{ categoryLabel(item.category) }}
                </span>
                <span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-medium bg-black/[0.055] dark:bg-white/[0.09] text-txt-secondary dark:text-txt-dark-secondary">
                  <span v-if="item.status === 'WATCHING'" class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                  <span>{{ statusLabel(item.status) }}</span>
                </span>
                <span
                  v-if="item.isFeatured"
                  class="px-2.5 py-0.5 rounded-full text-[11px] font-mono font-semibold bg-rose-500/12 dark:bg-rose-400/20 text-rose-600 dark:text-rose-200 border border-rose-500/20"
                >
                  ✦ 本命推荐
                </span>
                <span
                  v-if="rawGallery.length > 0"
                  class="px-2.5 py-0.5 rounded-full text-[11px] font-mono bg-black/[0.05] dark:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary"
                >
                  图集 {{ rawGallery.length }} 张
                </span>
              </div>

              <h1 class="font-sans text-3xl sm:text-4xl font-bold tracking-tight text-txt dark:text-txt-dark mb-5">
                {{ item.title }}
              </h1>

              <!-- Rating Meter Card -->
              <div class="rounded-2xl bg-white/60 dark:bg-white/[0.05] border border-black/[0.06] dark:border-white/[0.08] p-4 sm:p-5 mb-6 max-w-md backdrop-blur-sm">
                <div class="flex items-baseline justify-between mb-3">
                  <div class="flex items-baseline gap-1.5">
                    <span class="text-2xl sm:text-3xl font-mono font-bold tabular-nums text-txt dark:text-txt-dark">
                      <span class="text-amber-500 text-xl sm:text-2xl">★</span> {{ item.rating }}
                    </span>
                    <span class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted">/ 10</span>
                  </div>
                  <span class="text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary">
                    {{ ratingTier(item.rating) }}
                  </span>
                </div>
                <div class="grid grid-cols-10 gap-1.5">
                  <span
                    v-for="n in 10"
                    :key="n"
                    class="h-1.5 rounded-full"
                    :class="n <= (item.rating || 0) ? ratingBarClass(item.category) : 'bg-black/[0.09] dark:bg-white/[0.14]'"
                  ></span>
                </div>
              </div>

              <!-- Full Review / Personal Notes -->
              <div class="mb-6">
                <h2 class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-2.5">
                  个人观后感 · REVIEW
                </h2>
                <p class="text-sm sm:text-[15px] text-txt-secondary dark:text-txt-dark-secondary leading-[1.85] whitespace-pre-wrap">
                  {{ item.comment || '博主暂时还没有写下长评，先逛逛下面的图集吧。' }}
                </p>
              </div>

              <!-- Clickable Tags -->
              <div v-if="item.tags?.length" class="flex flex-wrap gap-2">
                <NuxtLink
                  v-for="tag in item.tags"
                  :key="tag"
                  :to="{ path: '/acg', query: { tag } }"
                  class="px-3 py-1 rounded-full text-xs bg-black/[0.045] dark:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary hover:bg-rose-500 hover:text-white dark:hover:bg-rose-400 dark:hover:text-[#141413] transition-colors"
                >
                  #{{ tag }}
                </NuxtLink>
              </div>
            </div>

            <!-- Action Row: Like (打 Call) + Long Review + External Link -->
            <div class="flex flex-wrap items-center gap-2.5 pt-5 border-t border-black/[0.06] dark:border-white/[0.08]">
              <button
                type="button"
                @click="handleLike"
                :disabled="liking"
                class="inline-flex items-center gap-2 px-4 py-2.5 rounded-full text-xs font-semibold transition-all active:scale-95 cursor-pointer border"
                :class="hasLiked
                  ? 'bg-rose-500 text-white border-transparent shadow-sm'
                  : 'bg-white/80 dark:bg-white/[0.07] text-txt dark:text-txt-dark border-border/80 dark:border-border-dark/80 hover:border-rose-400/60 hover:text-rose-600 dark:hover:text-rose-300'"
              >
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" :fill="hasLiked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2" aria-hidden="true">
                  <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
                </svg>
                <span>{{ hasLiked ? '已打 Call' : '为作品打 Call' }}</span>
                <span class="font-mono tabular-nums opacity-85">{{ likesCount }}</span>
              </button>

              <NuxtLink
                v-if="item.articleSlug"
                :to="`/article/${item.articleSlug}`"
                class="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast"
              >
                <span>阅读站内长评 →</span>
              </NuxtLink>

              <a
                v-if="item.linkUrl"
                :href="item.linkUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/75 dark:bg-white/[0.06] text-xs font-medium text-txt dark:text-txt-dark hover:bg-white dark:hover:bg-white/[0.12] transition-colors"
              >
                <span>外部条目 ↗</span>
              </a>

              <button
                v-if="galleryImages.length > 0"
                type="button"
                @click="scrollToGallery"
                class="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-full text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer transition-colors"
              >
                <span>直达图集 ({{ galleryImages.length }}) ↓</span>
              </button>
            </div>
          </div>
        </div>
      </section>

      <!-- =========================================================
           ARTBOOK GALLERY (MULTI-IMAGE + MASONRY/GRID + DOWNLOAD)
           ========================================================= -->
      <section ref="galleryRef" class="mb-14 scroll-mt-24 animate-fade-in-up" aria-label="作品图集">
        <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-6">
          <div>
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1.5">
              ARTBOOK GALLERY · 精选图集
            </p>
            <h2 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">
              作品图集
              <span class="text-base font-mono font-normal text-txt-muted dark:text-txt-dark-muted ml-1.5 tabular-nums">
                ({{ galleryImages.length }} 张)
              </span>
            </h2>
          </div>

          <div class="flex flex-wrap items-center gap-2">
            <!-- Include Cover Toggle (when both cover & gallery exist) -->
            <button
              v-if="item.coverUrl && rawGallery.length > 0 && !rawGallery.includes(item.coverUrl)"
              type="button"
              @click="includeCover = !includeCover"
              class="h-8 px-3 rounded-full text-[11px] font-medium border transition-colors cursor-pointer"
              :class="includeCover
                ? 'bg-rose-500/12 text-rose-600 border-rose-500/25 dark:bg-rose-400/15 dark:text-rose-200 dark:border-rose-300/25'
                : 'border-border/80 dark:border-border-dark/80 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
            >
              {{ includeCover ? '已包含封面' : '包含封面' }}
            </button>

            <!-- Layout Switch: Masonry vs Uniform Grid -->
            <div
              v-if="galleryImages.length > 1"
              class="inline-flex items-center p-1 rounded-full bg-black/[0.045] dark:bg-white/[0.06] border border-black/[0.05] dark:border-white/[0.07]"
              role="group"
              aria-label="图集布局切换"
            >
              <button
                type="button"
                @click="galleryLayout = 'masonry'"
                :aria-pressed="galleryLayout === 'masonry'"
                class="px-2.5 py-1 rounded-full text-[11px] font-medium transition-all cursor-pointer"
                :class="galleryLayout === 'masonry' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs font-semibold' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
              >
                瀑布流
              </button>
              <button
                type="button"
                @click="galleryLayout = 'grid'"
                :aria-pressed="galleryLayout === 'grid'"
                class="px-2.5 py-1 rounded-full text-[11px] font-medium transition-all cursor-pointer"
                :class="galleryLayout === 'grid' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs font-semibold' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark'"
              >
                整齐网格
              </button>
            </div>

            <!-- Batch Download All -->
            <button
              v-if="galleryImages.length > 1"
              type="button"
              @click="downloadAll"
              :disabled="batchDownloading"
              class="inline-flex items-center gap-1.5 h-8 px-4 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer disabled:opacity-60"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                <polyline points="7 10 12 15 17 10" />
                <line x1="12" y1="15" x2="12" y2="3" />
              </svg>
              <span>{{ batchDownloading ? `下载中 (${batchProgress}/${galleryImages.length})` : '全部下载' }}</span>
            </button>
          </div>
        </div>

        <!-- Gallery Content: Masonry -->
        <div
          v-if="galleryImages.length > 0 && galleryLayout === 'masonry'"
          class="columns-1 sm:columns-2 lg:columns-3 gap-4 space-y-4"
        >
          <figure
            v-for="(url, idx) in galleryImages"
            :key="`${url}-${idx}`"
            class="acg-detail__art-card break-inside-avoid relative rounded-[20px] overflow-hidden border border-black/[0.08] dark:border-white/[0.1] bg-black/[0.03] dark:bg-white/[0.04] group cursor-zoom-in shadow-sm"
            @click="openLightbox(idx)"
          >
            <img
              :src="url"
              :alt="`${item.title} 图集 ${idx + 1}`"
              loading="lazy"
              class="w-full h-auto block transition-transform duration-700 ease-out group-hover:scale-[1.03]"
            />

            <!-- Index Badge -->
            <span class="absolute top-3 left-3 px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-black/55 text-white backdrop-blur-md tabular-nums">
              {{ String(idx + 1).padStart(2, '0') }}
            </span>

            <!-- Hover / Touch Toolbar -->
            <div class="acg-detail__art-bar absolute inset-x-0 bottom-0 p-3 pt-10 bg-gradient-to-t from-black/80 via-black/40 to-transparent flex items-center justify-between gap-2">
              <button
                type="button"
                @click.stop="openLightbox(idx)"
                class="px-2.5 py-1 rounded-full text-[11px] font-medium bg-white/15 hover:bg-white/25 text-white backdrop-blur-md transition-colors cursor-pointer"
              >
                查看大图
              </button>

              <div class="flex items-center gap-1.5">
                <button
                  type="button"
                  @click.stop="copyImageUrl(url)"
                  class="w-7 h-7 rounded-full bg-white/15 hover:bg-white/25 text-white backdrop-blur-md flex items-center justify-center transition-colors cursor-pointer"
                  title="复制图片链接"
                  aria-label="复制图片链接"
                >
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" /><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" /></svg>
                </button>
                <button
                  type="button"
                  @click.stop="downloadImage(url, buildFilename(idx))"
                  class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-semibold bg-white text-[#141413] hover:bg-white/90 transition-colors cursor-pointer shadow-xs"
                  title="下载原图"
                >
                  <svg class="w-3 h-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" /><polyline points="7 10 12 15 17 10" /><line x1="12" y1="15" x2="12" y2="3" /></svg>
                  <span>下载</span>
                </button>
              </div>
            </div>
          </figure>
        </div>

        <!-- Gallery Content: Uniform Grid -->
        <div
          v-else-if="galleryImages.length > 0 && galleryLayout === 'grid'"
          class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4"
        >
          <figure
            v-for="(url, idx) in galleryImages"
            :key="`${url}-${idx}`"
            class="acg-detail__art-card relative aspect-[4/3] rounded-[20px] overflow-hidden border border-black/[0.08] dark:border-white/[0.1] bg-black/[0.03] dark:bg-white/[0.04] group cursor-zoom-in shadow-sm"
            @click="openLightbox(idx)"
          >
            <img
              :src="url"
              :alt="`${item.title} 图集 ${idx + 1}`"
              loading="lazy"
              class="w-full h-full object-cover transition-transform duration-700 ease-out group-hover:scale-105"
            />

            <span class="absolute top-3 left-3 px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-black/55 text-white backdrop-blur-md tabular-nums">
              {{ String(idx + 1).padStart(2, '0') }}
            </span>

            <div class="acg-detail__art-bar absolute inset-x-0 bottom-0 p-3 pt-10 bg-gradient-to-t from-black/80 via-black/40 to-transparent flex items-center justify-between gap-2">
              <button
                type="button"
                @click.stop="openLightbox(idx)"
                class="px-2.5 py-1 rounded-full text-[11px] font-medium bg-white/15 hover:bg-white/25 text-white backdrop-blur-md transition-colors cursor-pointer"
              >
                查看大图
              </button>

              <div class="flex items-center gap-1.5">
                <button
                  type="button"
                  @click.stop="copyImageUrl(url)"
                  class="w-7 h-7 rounded-full bg-white/15 hover:bg-white/25 text-white backdrop-blur-md flex items-center justify-center transition-colors cursor-pointer"
                  title="复制图片链接"
                  aria-label="复制图片链接"
                >
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" /><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" /></svg>
                </button>
                <button
                  type="button"
                  @click.stop="downloadImage(url, buildFilename(idx))"
                  class="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-[11px] font-semibold bg-white text-[#141413] hover:bg-white/90 transition-colors cursor-pointer shadow-xs"
                >
                  <svg class="w-3 h-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" /><polyline points="7 10 12 15 17 10" /><line x1="12" y1="15" x2="12" y2="3" /></svg>
                  <span>下载</span>
                </button>
              </div>
            </div>
          </figure>
        </div>

        <!-- Empty Gallery State -->
        <div v-else class="acg-detail__glass rounded-[24px] p-12 text-center">
          <p class="font-sans text-base font-semibold text-txt dark:text-txt-dark mb-1.5">这部作品还没有上传图集</p>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-4">
            在后台「二次元管理」中支持批量上传多张高清插画、剧照或壁纸。
          </p>
          <NuxtLink
            v-if="isAdmin"
            to="/admin/acg"
            class="inline-flex px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90"
          >
            去上传图集
          </NuxtLink>
        </div>
      </section>

      <!-- =========================================================
           PREV / NEXT WORK NAVIGATION
           ========================================================= -->
      <section v-if="prevItem || nextItem" class="grid grid-cols-1 sm:grid-cols-2 gap-4 mb-12" aria-label="上下部作品导航">
        <NuxtLink
          v-if="prevItem"
          :to="`/acg/${prevItem.id}`"
          class="acg-detail__glass rounded-[22px] p-4 flex items-center gap-3.5 group hover:-translate-y-0.5 transition-all"
        >
          <div class="w-11 h-14 rounded-lg overflow-hidden shrink-0 border border-black/10 dark:border-white/10 bg-black/5">
            <img v-if="prevItem.coverUrl" :src="prevItem.coverUrl" :alt="prevItem.title" class="w-full h-full object-cover" />
            <div v-else class="w-full h-full flex items-center justify-center text-xs font-bold" :class="sleeveClass(prevItem.category)">{{ prevItem.title.slice(0, 1) }}</div>
          </div>
          <div class="min-w-0">
            <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-0.5">← 上一部</p>
            <p class="text-sm font-semibold text-txt dark:text-txt-dark truncate">{{ prevItem.title }}</p>
          </div>
        </NuxtLink>
        <div v-else class="hidden sm:block"></div>

        <NuxtLink
          v-if="nextItem"
          :to="`/acg/${nextItem.id}`"
          class="acg-detail__glass rounded-[22px] p-4 flex items-center justify-end gap-3.5 text-right group hover:-translate-y-0.5 transition-all"
        >
          <div class="min-w-0">
            <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mb-0.5">下一部 →</p>
            <p class="text-sm font-semibold text-txt dark:text-txt-dark truncate">{{ nextItem.title }}</p>
          </div>
          <div class="w-11 h-14 rounded-lg overflow-hidden shrink-0 border border-black/10 dark:border-white/10 bg-black/5">
            <img v-if="nextItem.coverUrl" :src="nextItem.coverUrl" :alt="nextItem.title" class="w-full h-full object-cover" />
            <div v-else class="w-full h-full flex items-center justify-center text-xs font-bold" :class="sleeveClass(nextItem.category)">{{ nextItem.title.slice(0, 1) }}</div>
          </div>
        </NuxtLink>
      </section>

      <!-- =========================================================
           RELATED WORKS
           ========================================================= -->
      <section v-if="relatedItems.length" aria-label="相关推荐">
        <div class="flex items-end justify-between mb-5">
          <div>
            <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1">
              MORE TO EXPLORE · 更多私藏
            </p>
            <h2 class="font-sans text-xl font-bold text-txt dark:text-txt-dark">相关推荐</h2>
          </div>
          <NuxtLink to="/acg" class="text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark">
            全部作品 →
          </NuxtLink>
        </div>

        <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">
          <NuxtLink
            v-for="rel in relatedItems"
            :key="rel.id"
            :to="`/acg/${rel.id}`"
            class="acg-detail__glass rounded-[20px] overflow-hidden group hover:-translate-y-0.5 transition-all"
          >
            <div class="aspect-[2/3] relative overflow-hidden">
              <img v-if="rel.coverUrl" :src="rel.coverUrl" :alt="rel.title" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
              <div v-else class="w-full h-full p-4 flex flex-col justify-between" :class="sleeveClass(rel.category)">
                <span class="text-[10px] font-mono opacity-60">{{ categoryLabel(rel.category) }}</span>
                <p class="font-sans text-sm font-bold line-clamp-3">{{ rel.title }}</p>
                <span></span>
              </div>
              <span class="absolute top-2 right-2 px-2 py-0.5 rounded-full text-[10px] font-mono font-bold bg-black/60 text-white backdrop-blur-md">
                <span class="text-amber-400">★</span> {{ rel.rating }}
              </span>
            </div>
            <div class="p-3">
              <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ rel.title }}</p>
              <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5">
                {{ categoryLabel(rel.category) }}
                <template v-if="rel.gallery?.length"> · {{ rel.gallery.length }} 图</template>
              </p>
            </div>
          </NuxtLink>
        </div>
      </section>
    </template>

    <!-- =========================================================
         FULL-SCREEN LIGHTBOX VIEWER
         ========================================================= -->
    <Teleport to="body">
      <Transition name="acg-lightbox">
        <div
          v-if="lightboxIndex >= 0 && currentLightboxUrl"
          class="fixed inset-0 z-[90] bg-black/92 backdrop-blur-xl flex flex-col justify-between select-none"
          role="dialog"
          aria-modal="true"
          aria-label="高清大图预览"
          @click.self="closeLightbox"
        >
          <!-- Top Bar -->
          <div class="flex items-center justify-between gap-3 px-4 sm:px-6 py-4 text-white z-10">
            <div class="flex items-center gap-3 text-xs font-mono">
              <span class="tabular-nums font-semibold">
                {{ String(lightboxIndex + 1).padStart(2, '0') }} / {{ String(galleryImages.length).padStart(2, '0') }}
              </span>
              <span v-if="naturalSize" class="px-2 py-0.5 rounded-full bg-white/10 text-white/80 text-[10px] tabular-nums">
                {{ naturalSize }}
              </span>
              <span class="hidden sm:inline text-white/50 text-[10px]">
                快捷键：← / → 切图 · D 下载 · Esc 关闭
              </span>
            </div>

            <div class="flex items-center gap-2">
              <button
                type="button"
                @click="zoomed = !zoomed"
                class="h-8 px-3 rounded-full bg-white/10 hover:bg-white/20 text-xs font-mono text-white transition-colors cursor-pointer"
                :title="zoomed ? '还原大小' : '放大预览'"
              >
                {{ zoomed ? '1×' : '1.75×' }}
              </button>
              <button
                type="button"
                @click="copyImageUrl(currentLightboxUrl)"
                class="h-8 px-3 rounded-full bg-white/10 hover:bg-white/20 text-xs text-white transition-colors cursor-pointer hidden sm:inline-flex items-center"
              >
                复制链接
              </button>
              <button
                type="button"
                @click="downloadImage(currentLightboxUrl, buildFilename(lightboxIndex))"
                class="inline-flex items-center gap-1.5 h-8 px-3.5 rounded-full bg-white text-[#141413] text-xs font-semibold hover:bg-white/90 transition-colors cursor-pointer"
              >
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" /><polyline points="7 10 12 15 17 10" /><line x1="12" y1="15" x2="12" y2="3" /></svg>
                <span>下载原图</span>
              </button>
              <button
                type="button"
                @click="closeLightbox"
                class="w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-colors cursor-pointer"
                aria-label="关闭预览"
              >
                <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" /></svg>
              </button>
            </div>
          </div>

          <!-- Center Image Stage -->
          <div
            class="flex-1 relative flex items-center justify-center px-4 sm:px-16 overflow-auto"
            @click.self="closeLightbox"
          >
            <button
              v-if="galleryImages.length > 1"
              type="button"
              @click.stop="stepLightbox(-1)"
              class="hidden sm:flex absolute left-4 w-11 h-11 rounded-full bg-white/10 hover:bg-white/20 text-white items-center justify-center transition-colors cursor-pointer z-10"
              aria-label="上一张图片"
            >
              <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6" /></svg>
            </button>

            <img
              :key="currentLightboxUrl"
              :src="currentLightboxUrl"
              :alt="`${item?.title || ''} 图集 ${lightboxIndex + 1}`"
              @load="onLightboxLoad"
              @click="zoomed = !zoomed"
              class="max-h-[72vh] max-w-full object-contain rounded-lg shadow-2xl transition-transform duration-300 ease-out"
              :class="zoomed ? 'scale-[1.75] cursor-zoom-out' : 'cursor-zoom-in'"
            />

            <button
              v-if="galleryImages.length > 1"
              type="button"
              @click.stop="stepLightbox(1)"
              class="hidden sm:flex absolute right-4 w-11 h-11 rounded-full bg-white/10 hover:bg-white/20 text-white items-center justify-center transition-colors cursor-pointer z-10"
              aria-label="下一张图片"
            >
              <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6" /></svg>
            </button>
          </div>

          <!-- Bottom Thumbnail Filmstrip -->
          <div
            v-if="galleryImages.length > 1"
            class="px-4 py-4 flex items-center justify-center gap-2 overflow-x-auto"
          >
            <button
              v-for="(thumb, idx) in galleryImages"
              :key="`thumb-${idx}`"
              type="button"
              @click="openLightbox(idx)"
              class="w-12 h-12 rounded-lg overflow-hidden shrink-0 border-2 transition-all cursor-pointer"
              :class="idx === lightboxIndex ? 'border-white opacity-100 scale-105' : 'border-transparent opacity-50 hover:opacity-85'"
              :aria-label="`切换到第 ${idx + 1} 张`"
            >
              <img :src="thumb" alt="" class="w-full h-full object-cover" />
            </button>
          </div>
          <div v-else class="h-4"></div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
const route = useRoute()
const nuxtApp = useNuxtApp()
const toast = useToast()
const { isAdmin } = useAuth()

const workId = computed(() => String(route.params.id || ''))
const includeCover = ref(true)
const galleryLayout = ref('masonry')
const galleryRef = ref(null)

const lightboxIndex = ref(-1)
const zoomed = ref(false)
const naturalSize = ref('')

const likesCount = ref(0)
const hasLiked = ref(false)
const liking = ref(false)

const batchDownloading = ref(false)
const batchProgress = ref(0)

const { data: detailData, pending } = await useAsyncData(
  () => `acg-detail-${workId.value}`,
  async () => {
    try {
      return await $fetch(useApiUrl(`/acg/${workId.value}`))
    } catch {
      return null
    }
  },
  {
    watch: [workId],
    lazy: true,
    default: () => nuxtApp.payload.data[`acg-detail-${workId.value}`] ?? null
  }
)

const item = computed(() => detailData.value?.item || null)
const prevItem = computed(() => detailData.value?.prevItem || null)
const nextItem = computed(() => detailData.value?.nextItem || null)
const relatedItems = computed(() => detailData.value?.relatedItems || [])

const rawGallery = computed(() => {
  const g = item.value?.gallery
  return Array.isArray(g) ? g.filter(Boolean) : []
})

const galleryImages = computed(() => {
  const list = []
  const seen = new Set()
  const add = (url) => {
    if (!url || seen.has(url)) return
    seen.add(url)
    list.push(url)
  }
  if (rawGallery.value.length === 0) {
    add(item.value?.coverUrl)
  } else {
    if (includeCover.value) add(item.value?.coverUrl)
    rawGallery.value.forEach(add)
  }
  return list
})

const currentLightboxUrl = computed(() => {
  if (lightboxIndex.value < 0 || lightboxIndex.value >= galleryImages.value.length) return ''
  return galleryImages.value[lightboxIndex.value]
})

useHead(() => ({
  title: item.value ? `${item.value.title} · 二次元私藏 | EchoGarden` : '二次元私藏 | EchoGarden'
}))

watch(item, (val) => {
  likesCount.value = val?.likesCount || 0
  if (import.meta.client && val?.id) {
    hasLiked.value = localStorage.getItem(`acg_liked_${val.id}`) === '1'
  }
}, { immediate: true })

async function handleLike() {
  if (!item.value || liking.value) return
  if (hasLiked.value) {
    toast.info('你已经为这部作品打过 Call 啦')
    return
  }
  liking.value = true
  try {
    const res = await $fetch(useApiUrl(`/acg/${item.value.id}/like`), { method: 'POST' })
    likesCount.value = res?.likesCount ?? (likesCount.value + 1)
    hasLiked.value = true
    if (import.meta.client) {
      localStorage.setItem(`acg_liked_${item.value.id}`, '1')
    }
    toast.success('打 Call 成功！感谢喜欢')
  } catch (err) {
    toast.error(err?.data?.error || '操作失败，请稍后重试')
  } finally {
    liking.value = false
  }
}

function buildFilename(index, suffix = '') {
  const safeTitle = String(item.value?.title || 'echogarden-acg')
    .replace(/[\\/:*?"<>|]+/g, '_')
    .trim()
  const url = index === 0 && suffix === 'cover' ? (item.value?.coverUrl || '') : (galleryImages.value[index] || '')
  const extMatch = url.split('?')[0].match(/\.(jpg|jpeg|png|webp|gif|avif)$/i)
  const ext = extMatch ? extMatch[1].toLowerCase() : 'jpg'
  if (suffix) return `${safeTitle}_${suffix}.${ext}`
  return `${safeTitle}_${String(index + 1).padStart(2, '0')}.${ext}`
}

async function downloadImage(url, filename, silent = false) {
  if (!url) return false
  try {
    const resp = await fetch(url, { mode: 'cors' })
    if (!resp.ok) throw new Error('HTTP ' + resp.status)
    const blob = await resp.blob()
    const objectUrl = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    link.download = filename
    document.body.appendChild(link)
    link.click()
    link.remove()
    setTimeout(() => URL.revokeObjectURL(objectUrl), 1500)
    if (!silent) toast.success(`已开始下载 ${filename}`)
    return true
  } catch {
    window.open(url, '_blank', 'noopener,noreferrer')
    if (!silent) toast.warning('该外链图床限制跨域直下，已为你打开原图（右键另存即可）')
    return false
  }
}

async function downloadAll() {
  if (batchDownloading.value || galleryImages.value.length === 0) return
  batchDownloading.value = true
  batchProgress.value = 0
  let okCount = 0
  for (let i = 0; i < galleryImages.value.length; i++) {
    batchProgress.value = i + 1
    const ok = await downloadImage(galleryImages.value[i], buildFilename(i), true)
    if (ok) okCount++
    if (i < galleryImages.value.length - 1) {
      await new Promise(resolve => setTimeout(resolve, 280))
    }
  }
  batchDownloading.value = false
  if (okCount === galleryImages.value.length) {
    toast.success(`已全部触发下载（共 ${okCount} 张）`)
  } else {
    toast.info(`已直接下载 ${okCount} 张，其余受跨域限制的已在新标签页打开`)
  }
}

async function copyImageUrl(url) {
  if (!import.meta.client || !url) return
  const fullUrl = url.startsWith('http') ? url : `${window.location.origin}${url}`
  try {
    await navigator.clipboard.writeText(fullUrl)
    toast.success('图片链接已复制')
  } catch {
    toast.error('复制失败，请手动复制')
  }
}

function scrollToGallery() {
  if (import.meta.client && galleryRef.value) {
    galleryRef.value.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

function openCoverPreview() {
  if (!item.value?.coverUrl) return
  const idx = galleryImages.value.indexOf(item.value.coverUrl)
  if (idx >= 0) {
    openLightbox(idx)
  } else {
    includeCover.value = true
    nextTick(() => {
      const nextIdx = galleryImages.value.indexOf(item.value.coverUrl)
      if (nextIdx >= 0) openLightbox(nextIdx)
    })
  }
}

function openLightbox(idx) {
  lightboxIndex.value = idx
  zoomed.value = false
  naturalSize.value = ''
}

function closeLightbox() {
  lightboxIndex.value = -1
  zoomed.value = false
  naturalSize.value = ''
}

function stepLightbox(delta) {
  const len = galleryImages.value.length
  if (len <= 1) return
  lightboxIndex.value = (lightboxIndex.value + delta + len) % len
  zoomed.value = false
  naturalSize.value = ''
}

function onLightboxLoad(e) {
  const img = e.target
  if (img?.naturalWidth && img?.naturalHeight) {
    naturalSize.value = `${img.naturalWidth} × ${img.naturalHeight}`
  }
}

function handleKeydown(e) {
  if (lightboxIndex.value < 0) return
  if (e.key === 'Escape') {
    closeLightbox()
  } else if (e.key === 'ArrowLeft') {
    stepLightbox(-1)
  } else if (e.key === 'ArrowRight') {
    stepLightbox(1)
  } else if (e.key === 'd' || e.key === 'D') {
    downloadImage(currentLightboxUrl.value, buildFilename(lightboxIndex.value))
  }
}

watch(lightboxIndex, (val) => {
  if (!import.meta.client) return
  document.body.style.overflow = val >= 0 ? 'hidden' : ''
})

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  if (import.meta.client) {
    window.removeEventListener('keydown', handleKeydown)
    document.body.style.overflow = ''
  }
})

function categoryLabel(cat) {
  const map = { ANIME: '番剧', GAME: '游戏', MANGA: '漫画/小说', MUSIC: '音乐' }
  return map[cat] || 'ACG'
}

function statusLabel(st) {
  const map = { WATCHING: '进行中', COMPLETED: '已完结', WISH: '想看' }
  return map[st] || '已收藏'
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

function formatFullDate(val) {
  if (!val) return ''
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return ''
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style>
.acg-detail__glass {
  background: rgba(255, 255, 255, 0.74);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow: 0 18px 48px -28px rgba(0, 0, 0, 0.14);
  backdrop-filter: blur(22px) saturate(140%);
  -webkit-backdrop-filter: blur(22px) saturate(140%);
}

.dark .acg-detail__glass {
  background: rgba(22, 22, 27, 0.74);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow: 0 22px 54px -26px rgba(0, 0, 0, 0.6);
}

.acg-detail__vinyl {
  position: absolute;
  right: -8%;
  width: 82%;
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
}

.acg-detail__vinyl-label {
  width: 30%;
  aspect-ratio: 1 / 1;
  border-radius: 999px;
  background: #fce7f3;
  border: 3px solid #232327;
  position: relative;
}

.acg-detail__vinyl-label::after {
  content: '';
  position: absolute;
  inset: 40%;
  border-radius: 999px;
  background: #141413;
}

.acg-detail__art-bar {
  opacity: 0;
  transform: translateY(6px);
  transition: opacity 0.25s ease, transform 0.28s cubic-bezier(0.22, 1, 0.36, 1);
}

.acg-detail__art-card:hover .acg-detail__art-bar,
.acg-detail__art-card:focus-within .acg-detail__art-bar {
  opacity: 1;
  transform: translateY(0);
}

@media (hover: none) {
  .acg-detail__art-bar {
    opacity: 1;
    transform: none;
  }
}

.acg-lightbox-enter-active,
.acg-lightbox-leave-active {
  transition: opacity 0.22s ease;
}

.acg-lightbox-enter-from,
.acg-lightbox-leave-to {
  opacity: 0;
}
</style>

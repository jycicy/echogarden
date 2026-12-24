<template>
  <div class="article-page bg-transparent text-txt dark:text-txt-dark min-h-screen transition-colors duration-300 relative">
    <!-- Minimalist Reading Progress Line -->
    <div
      class="fixed top-0 left-0 h-[2px] bg-[#141413] dark:bg-[#F4F3EF] z-[100] transition-all duration-150 ease-out"
      :style="{ width: `${readingProgress}%` }"
    ></div>

    <!-- Mobile Drawer Backdrop -->
    <Transition name="modal-fade">
      <div
        v-if="drawerOpen"
        @click="drawerOpen = false"
        class="fixed inset-0 z-30 bg-black/20 backdrop-blur-[1px]"
      ></div>
    </Transition>

    <!-- Left drawer (List of all articles) -->
    <aside
      :class="['fixed left-0 top-20 z-40 border-r overflow-y-auto apple-spring bg-bg-elevated/95 dark:bg-bg-dark-elevated/95 backdrop-blur-xl w-[260px] h-[calc(100vh-80px)] border-border/30 dark:border-border-dark/30 shadow-xl', drawerOpen ? 'translate-x-0' : '-translate-x-full']"
    >
      <div class="p-4 pt-4">
        <div class="flex items-center justify-between mb-3 pl-3 pr-1">
          <p class="text-[10px] tracking-wide text-txt-muted/80 dark:text-txt-dark-muted/80">全站文章</p>
          <button
            type="button"
            @click="drawerOpen = false"
            class="w-7 h-7 rounded-full flex items-center justify-center text-txt-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] cursor-pointer"
            aria-label="关闭文章目录"
          >
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>
        </div>
        <nav class="flex flex-col gap-1">
          <NuxtLink
            v-for="a in allArticles"
            :key="a.slug"
            :to="`/article/${a.slug}`"
            class="block px-3 py-2 text-xs rounded-xl apple-spring-fast leading-snug border border-transparent hover:bg-black/[0.03] dark:hover:bg-white/[0.04]"
            :class="[
              a.slug === route.params.slug
                ? 'bg-black/[0.05] dark:bg-white/[0.08] text-txt dark:text-txt-dark font-semibold'
                : 'text-txt-secondary dark:text-txt-dark-secondary'
            ]"
          >
            {{ a.title }}
          </NuxtLink>
        </nav>
      </div>
    </aside>

    <!-- Drawer toggle: quiet frosted-glass pill -->
    <button
      v-show="!drawerOpen"
      @click="drawerOpen = true"
      class="fixed z-40 left-3 sm:left-5 top-[5.25rem] w-9 h-9 rounded-full apple-glass flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:scale-105 apple-spring-fast cursor-pointer"
      aria-label="打开文章目录"
    >
      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round">
        <line x1="4" y1="7" x2="20" y2="7"/><line x1="4" y1="12" x2="14" y2="12"/><line x1="4" y1="17" x2="18" y2="17"/>
      </svg>
    </button>

    <!-- Symmetric 3-column grid: article always stays dead-center in track 2, TOC hugs its right edge in track 3 -->
    <div class="pt-10 sm:pt-12 pb-8 xl:grid xl:grid-cols-[minmax(0,1fr)_minmax(0,820px)_minmax(0,1fr)] 2xl:grid-cols-[minmax(0,1fr)_minmax(0,860px)_minmax(0,1fr)] xl:items-start">
      <!-- Centered Article Column (Track 2 — strictly centered regardless of TOC) -->
      <div class="w-full max-w-[820px] 2xl:max-w-[860px] mx-auto px-5 sm:px-6 min-w-0 xl:col-start-2 xl:max-w-none xl:mx-0">
        <!-- Article header -->
        <header class="relative z-20 pb-7 border-b border-border/50 dark:border-border-dark/50 mb-8 animate-fade-in-up">
          <div class="mb-5 flex items-center justify-between gap-3 relative">
            <NuxtLink
              :to="article ? backChannelTo : '/'"
              class="inline-flex items-center gap-1.5 text-xs font-medium text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark transition-colors"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <path d="m15 18-6-6 6-6" />
              </svg>
              <span>{{ article ? `返回${backChannelLabel}` : '返回首页' }}</span>
            </NuxtLink>

            <!-- Compact TOC trigger for < xl viewports -->
            <div v-if="headings.length > 0" ref="mobileTocRef" class="xl:hidden relative">
              <button
                type="button"
                @click="mobileTocOpen = !mobileTocOpen"
                class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full border border-border/70 dark:border-border-dark/70 bg-bg-elevated/70 dark:bg-bg-dark-elevated/70 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer"
                :aria-expanded="mobileTocOpen"
                aria-label="切换本页目录"
              >
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                  <line x1="4" y1="6" x2="20" y2="6"/><line x1="4" y1="12" x2="14" y2="12"/><line x1="4" y1="18" x2="18" y2="18"/>
                </svg>
                <span>目录</span>
                <span class="font-mono text-[10px] opacity-70">{{ Math.round(readingProgress) }}%</span>
              </button>

              <Transition name="modal-fade">
                <div
                  v-if="mobileTocOpen"
                  class="absolute right-0 top-full mt-2 w-64 max-w-[80vw] max-h-[60vh] overflow-y-auto toc-scrollbar rounded-2xl apple-glass p-3.5 shadow-xl z-30"
                >
                  <div class="flex items-center justify-between mb-2 px-1">
                    <p class="text-[11px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">本页目录</p>
                    <button
                      type="button"
                      @click="mobileTocOpen = false"
                      class="w-6 h-6 rounded-full flex items-center justify-center text-txt-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer"
                      aria-label="关闭目录"
                    >
                      <svg class="w-3 h-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                    </button>
                  </div>
                  <nav class="flex flex-col gap-0.5 border-l border-border/60 dark:border-border-dark/60">
                    <a
                      v-for="h in headings"
                      :key="h.id"
                      :href="'#' + h.id"
                      :class="[
                        'toc-item text-[12px] leading-snug py-1 transition-colors duration-200',
                        activeHeading === h.id
                          ? 'border-l-2 border-[#141413] dark:border-[#F4F3EF] -ml-[1px] text-txt dark:text-txt-dark font-semibold'
                          : 'text-txt-muted/85 dark:text-txt-dark-muted/85 hover:text-txt-secondary dark:hover:text-txt-dark-secondary'
                      ]"
                      :style="{ paddingLeft: h.level === 3 ? '1.35rem' : '0.75rem' }"
                      @click.prevent="scrollToHeading(h.id); mobileTocOpen = false"
                    >
                      {{ h.text }}
                    </a>
                  </nav>
                </div>
              </Transition>
            </div>
          </div>

          <div v-if="article">
            <h1 class="font-sans text-3xl sm:text-[2.35rem] font-bold leading-[1.26] mb-4 text-txt dark:text-txt-dark tracking-[-0.025em]">
              {{ article.title }}
            </h1>
            <div class="flex items-center gap-2.5 text-[13px] font-mono text-txt-muted dark:text-txt-dark-muted flex-wrap mb-4">
              <time>{{ formatDate(article.publishedAt || article.createdAt) }}</time>
              <span aria-hidden="true">·</span>
              <span>{{ article.viewCount || 0 }} 阅读</span>
              <span aria-hidden="true">·</span>
              <span>{{ article.likesCount || 0 }} 点赞</span>
              <template v-if="article.readingTime">
                <span aria-hidden="true">·</span>
                <span>约 {{ article.readingTime }} 分钟</span>
              </template>
            </div>
            <div class="flex flex-wrap gap-2" v-if="article.tags?.length">
              <span
                v-for="tag in article.tags"
                :key="tag"
                class="px-2.5 py-0.5 rounded-full bg-black/[0.04] dark:bg-white/[0.06] text-[11px] font-mono text-txt-secondary dark:text-txt-dark-secondary"
              >
                #{{ tag }}
              </span>
            </div>
          </div>
          <div v-else-if="notFound">
            <p class="text-[13px] text-txt-muted dark:text-txt-dark-muted">404</p>
            <h1 class="font-sans text-3xl font-bold text-txt dark:text-txt-dark mt-2 tracking-tight">未找到这篇文章</h1>
          </div>
          <div v-else-if="loadError">
            <p class="text-[13px] text-txt-muted dark:text-txt-dark-muted">加载失败</p>
            <h1 class="font-sans text-3xl font-bold text-txt dark:text-txt-dark mt-2 tracking-tight">这篇文章暂时没能打开</h1>
          </div>
          <div v-else>
            <div class="h-8 w-4/5 rounded bg-border/35 dark:bg-border-dark/35 mb-4 animate-pulse"></div>
            <div class="h-4 w-40 rounded bg-border/35 dark:bg-border-dark/35 animate-pulse"></div>
          </div>
        </header>

        <!-- Article content -->
        <article @click="handleArticleBodyClick">
          <div v-if="article" class="animate-fade-in-up">
            <NotionRenderer v-if="article.contentJson" :blocks="parsedBlocks" @headings="headings = $event" />
            <MarkdownRenderer v-else :content="article.content || ''" @headings="headings = $event" />

            <!-- Tactile post-article action bar -->
            <div class="mt-14 pt-8 border-t border-border/50 dark:border-border-dark/50">
              <div class="flex flex-wrap items-center gap-2.5">
                <button
                  type="button"
                  :disabled="liking"
                  @click="toggleArticleLike"
                  class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full border text-xs font-medium apple-spring-fast cursor-pointer disabled:opacity-60"
                  :class="article.liked
                    ? 'border-rose-500/40 bg-rose-500/10 text-rose-600 dark:text-rose-400'
                    : 'border-border/80 dark:border-border-dark/80 bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 hover:border-txt/30 dark:hover:border-txt-dark/30 text-txt dark:text-txt-dark'"
                >
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" :fill="article.liked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
                    <path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1-1.1a5.5 5.5 0 0 0-7.8 7.8l1 1.1L12 21l7.8-7.5 1-1.1a5.5 5.5 0 0 0 0-7.8Z" />
                  </svg>
                  <span>{{ article.liked ? '已赞' : '点赞' }}</span>
                  <span class="font-mono text-[11px] opacity-80">{{ article.likesCount || 0 }}</span>
                </button>
                <button
                  type="button"
                  @click="showAiChat = true"
                  class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 hover:border-txt/30 dark:hover:border-txt-dark/30 text-xs font-medium text-txt dark:text-txt-dark apple-spring-fast cursor-pointer"
                >
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
                    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                  </svg>
                  <span>问 AI</span>
                </button>
                <button
                  type="button"
                  @click="openSponsor"
                  class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 hover:border-txt/30 dark:hover:border-txt-dark/30 text-xs font-medium text-txt dark:text-txt-dark apple-spring-fast cursor-pointer"
                >
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
                    <path d="M18 8h1a4 4 0 0 1 0 8h-1" />
                    <path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z" />
                  </svg>
                  <span>投喂咖啡</span>
                </button>
                <button
                  type="button"
                  @click="copyArticleLink"
                  class="inline-flex items-center gap-1.5 px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 hover:border-txt/30 dark:hover:border-txt-dark/30 text-xs font-medium text-txt dark:text-txt-dark apple-spring-fast cursor-pointer"
                >
                  <svg v-if="copiedLink" class="w-3.5 h-3.5 text-emerald-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" aria-hidden="true">
                    <polyline points="20 6 9 17 4 12" />
                  </svg>
                  <svg v-else class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
                    <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71" />
                    <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71" />
                  </svg>
                  <span :class="copiedLink ? 'text-emerald-600 dark:text-emerald-400' : ''">{{ copiedLink ? '已复制链接' : '分享' }}</span>
                </button>
              </div>
              <p class="mt-6 text-[12px] leading-relaxed text-txt-muted/85 dark:text-txt-dark-muted/85 font-mono">
                <a
                  href="https://creativecommons.org/licenses/by-nc-sa/4.0/deed.zh-hans"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="hover:text-txt dark:hover:text-txt-dark transition-colors"
                >CC BY-NC-SA 4.0</a>
                · {{ settings.authorName || 'Jycicy' }} · {{ formatDate(article.publishedAt || article.createdAt) }}
              </p>
            </div>
          </div>

          <!-- Article comments (guests can read, login required to post) -->
          <ArticleComments
            v-if="article"
            :key="String(route.params.slug)"
            :slug="String(route.params.slug)"
            :article-id="article.id"
          />

          <!-- Not Found -->
          <div v-else-if="notFound" class="py-12">
            <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary mb-5">这篇文章可能已被移除或设为草稿。</p>
            <NuxtLink to="/" class="text-sm text-accent dark:text-accent-dark hover:underline">
              返回首页
            </NuxtLink>
          </div>
          <!-- Load Error -->
          <div v-else-if="loadError" class="py-12">
            <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary mb-5">网络或服务暂时不可用，请稍后重试。</p>
            <div class="flex flex-wrap items-center gap-3">
              <button
                type="button"
                @click="loadArticle(route.params.slug)"
                class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer"
              >
                重试
              </button>
              <NuxtLink to="/" class="text-sm text-accent dark:text-accent-dark hover:underline">
                返回首页
              </NuxtLink>
            </div>
          </div>
          <!-- Content Skeleton -->
          <div v-else class="space-y-4 animate-pulse pt-2">
            <div class="h-4 bg-border/35 dark:bg-border-dark/35 rounded w-full"></div>
            <div class="h-4 bg-border/35 dark:bg-border-dark/35 rounded w-11/12"></div>
            <div class="h-4 bg-border/35 dark:bg-border-dark/35 rounded w-3/4"></div>
            <div class="h-4 bg-border/35 dark:bg-border-dark/35 rounded w-full"></div>
            <div class="h-4 bg-border/35 dark:bg-border-dark/35 rounded w-5/6"></div>
          </div>
        </article>

        <!-- Previous / Next -->
        <div v-if="article && allArticles.length > 1" class="mt-10 grid grid-cols-1 sm:grid-cols-2 gap-3.5">
          <!-- Previous Article Card -->
          <NuxtLink
            v-if="prevArticle"
            :to="`/article/${prevArticle.slug}`"
            class="group p-5 rounded-2xl border border-border/60 dark:border-border-dark/60 bg-bg-elevated/70 dark:bg-bg-dark-elevated/60 hover:border-txt/25 dark:hover:border-txt-dark/25 apple-spring-fast flex flex-col justify-between"
          >
            <div class="flex items-center gap-1.5 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted uppercase tracking-wider mb-2">
              <svg class="w-3.5 h-3.5 group-hover:-translate-x-1 apple-spring-fast" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/></svg>
              <span>上一篇 · PREV</span>
            </div>
            <h4 class="font-sans text-sm font-semibold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast line-clamp-2 leading-snug">
              {{ prevArticle.title }}
            </h4>
            <div class="mt-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ formatDate(prevArticle.createdAt) }}
            </div>
          </NuxtLink>
          <div
            v-else
            class="p-5 rounded-2xl border border-dashed border-border/60 dark:border-border-dark/60 bg-bg-elevated/40 dark:bg-bg-dark-elevated/30 flex flex-col justify-center items-start text-txt-muted dark:text-txt-dark-muted text-xs"
          >
            <span class="font-mono text-[11px] uppercase tracking-wider mb-1 flex items-center gap-1.5 text-txt-secondary dark:text-txt-dark-secondary">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 20h10"/><path d="M10 20c5.5-2.5.8-6.4 3-10"/><path d="M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z"/><path d="M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z"/></svg>
              <span>ORIGIN · 起点</span>
            </span>
            <span>已经是最初的一篇啦</span>
          </div>

          <!-- Next Article Card -->
          <NuxtLink
            v-if="nextArticle"
            :to="`/article/${nextArticle.slug}`"
            class="group p-5 rounded-2xl border border-border/60 dark:border-border-dark/60 bg-bg-elevated/70 dark:bg-bg-dark-elevated/60 hover:border-txt/25 dark:hover:border-txt-dark/25 apple-spring-fast flex flex-col justify-between text-right"
          >
            <div class="flex items-center justify-end gap-1.5 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted uppercase tracking-wider mb-2">
              <span>NEXT · 下一篇</span>
              <svg class="w-3.5 h-3.5 group-hover:translate-x-1 apple-spring-fast" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
            </div>
            <h4 class="font-sans text-sm font-semibold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast line-clamp-2 leading-snug">
              {{ nextArticle.title }}
            </h4>
            <div class="mt-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ formatDate(nextArticle.createdAt) }}
            </div>
          </NuxtLink>
          <NuxtLink
            v-else
            to="/"
            class="group p-5 rounded-2xl border border-dashed border-border/60 dark:border-border-dark/60 hover:border-txt/25 dark:hover:border-txt-dark/25 bg-bg-elevated/40 dark:bg-bg-dark-elevated/30 flex flex-col justify-center items-end text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast text-xs"
          >
            <span class="font-mono text-[11px] uppercase tracking-wider mb-1 flex items-center gap-1.5">
              <span>EXPLORE · 探索</span>
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76"/></svg>
            </span>
            <span>已读完最新篇，去首页逛逛 →</span>
          </NuxtLink>
        </div>
      </div>

      <!-- Right Sticky TOC (Track 3 — hugs the right edge of the centered article) -->
      <aside
        v-if="headings.length > 0"
        class="hidden xl:block xl:col-start-3 justify-self-start w-full max-w-[260px] min-w-0 pl-5 2xl:pl-8 pr-4 sticky top-24 self-start max-h-[calc(100vh-7.5rem)] overflow-y-auto toc-scrollbar"
      >
        <div class="pt-1 pb-6">
          <div class="flex items-center justify-between mb-3 pl-3 pr-1">
            <p class="text-[11px] font-mono uppercase tracking-wider text-txt-muted/80 dark:text-txt-dark-muted/80">目录</p>
            <span class="text-[11px] font-mono tabular-nums text-txt-muted/70 dark:text-txt-dark-muted/70">{{ Math.round(readingProgress) }}%</span>
          </div>
          <nav class="flex flex-col gap-0.5 border-l border-border/60 dark:border-border-dark/60">
            <a
              v-for="h in headings"
              :key="h.id"
              :href="'#' + h.id"
              :class="[
                'toc-item text-[12px] leading-snug py-1 transition-colors duration-200 break-words',
                activeHeading === h.id
                  ? 'border-l-2 border-[#141413] dark:border-[#F4F3EF] -ml-[1px] text-txt dark:text-txt-dark font-semibold'
                  : 'text-txt-muted/85 dark:text-txt-dark-muted/85 hover:text-txt-secondary dark:hover:text-txt-dark-secondary'
              ]"
              :style="{
                paddingLeft: h.level === 3 ? '1.35rem' : '0.75rem'
              }"
              @click.prevent="scrollToHeading(h.id)"
            >
              {{ h.text }}
            </a>
          </nav>
        </div>
      </aside>
    </div>

    <!-- Quiet article footer -->
    <footer class="mt-16 border-t border-border/30 dark:border-border-dark/30">
      <div class="max-w-[820px] 2xl:max-w-[860px] mx-auto px-5 sm:px-6 py-8 flex items-center justify-between gap-4 text-[12px] text-txt-muted/80 dark:text-txt-dark-muted/80">
        <NuxtLink to="/" class="inline-flex items-center gap-2 hover:text-txt dark:hover:text-txt-dark transition-colors">
          <BrandMark :size="20" />
          <span class="font-sans font-medium">EchoGarden</span>
        </NuxtLink>
        <span class="font-mono">© {{ new Date().getFullYear() }} {{ settings.authorName || 'Jycicy' }}</span>
      </div>
    </footer>

    <!-- Back to top -->
    <button
      v-show="showBackTop"
      @click="scrollToTop"
      class="fixed bottom-6 left-6 w-10 h-10 rounded-full apple-glass flex items-center justify-center transition-premium hover:scale-105 active:scale-95 text-txt dark:text-txt-dark cursor-pointer z-30"
      aria-label="Back to top"
    >
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="12" y1="19" x2="12" y2="5"/><polyline points="5 12 12 5 19 12"/>
      </svg>
    </button>

    <!-- AI Floating Bubble (FAB) -->
    <button
      v-if="!showAiChat && article"
      type="button"
      aria-label="打开 AI 精读助手"
      class="fixed bottom-6 right-6 w-11 h-11 rounded-full flex items-center justify-center cursor-pointer shadow-md transition-premium hover:scale-105 active:scale-95 bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] border-transparent z-30 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-txt/40 focus-visible:ring-offset-2"
      @click="showAiChat = true"
    >
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
      </svg>
    </button>

    <!-- AI Chat Panel (Floating Glass Drawer below Navbar) -->
    <div
      v-if="showAiChat"
      class="fixed top-20 right-3 bottom-3 sm:right-4 sm:bottom-4 w-[calc(100%-1.5rem)] sm:w-96 flex flex-col z-40 rounded-3xl overflow-hidden border border-border/80 dark:border-border-dark/80 bg-bg-elevated/95 dark:bg-bg-dark-elevated/95 backdrop-blur-xl shadow-2xl transition-all duration-300"
    >
      <!-- Panel Header -->
      <div class="flex items-center justify-between px-4 py-3.5 border-b border-border/60 dark:border-border-dark/60">
        <div class="flex items-center gap-2">
          <span class="relative flex h-2 w-2">
            <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-[#141413] dark:bg-[#F4F3EF] opacity-40"></span>
            <span class="relative inline-flex rounded-full h-2 w-2 bg-[#141413] dark:bg-[#F4F3EF]"></span>
          </span>
          <span class="text-sm font-semibold text-txt dark:text-txt-dark">AI 精读助手</span>
        </div>
        <div class="flex items-center gap-2">
          <!-- Clear Button -->
          <button
            v-if="aiMessages.length > 0"
            @click="clearAiHistory"
            class="p-1.5 rounded-lg hover:bg-bg/60 dark:hover:bg-bg-dark/60 transition-colors text-txt-muted dark:text-txt-dark-muted hover:text-red-500 dark:hover:text-red-400 cursor-pointer"
            title="清空此文章对话"
            aria-label="清空此文章对话"
          >
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="3 6 5 6 21 6"></polyline>
              <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
              <line x1="10" y1="11" x2="10" y2="17"></line>
              <line x1="14" y1="11" x2="14" y2="17"></line>
            </svg>
          </button>
          <!-- Close Button -->
          <button type="button" aria-label="关闭 AI 精读助手" @click="showAiChat = false" class="p-1.5 rounded-lg hover:bg-bg/60 dark:hover:bg-bg-dark/60 transition-colors text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>
        </div>
      </div>

      <!-- Messages Box -->
      <div class="flex-1 overflow-y-auto p-4 flex flex-col gap-4 chat-scrollbar" ref="aiMessagesRef">
        <!-- AI Welcome Message -->
        <div v-if="aiMessages.length === 0" class="text-center py-8">
          <div class="w-11 h-11 rounded-2xl bg-black/[0.05] dark:bg-white/[0.07] text-txt dark:text-txt-dark flex items-center justify-center mx-auto mb-4 animate-float border border-black/[0.06] dark:border-white/[0.09]">
            <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
            </svg>
          </div>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary px-4">
            我是这篇文章的 AI 精读助手。您可以针对本篇文章的逻辑、代码或疑问向我提问，我将全力为您解答。
          </p>
        </div>

        <div
          v-for="(msg, i) in aiMessages"
          :key="i"
          :class="['flex w-full', msg.role === 'user' ? 'justify-end' : 'justify-start']"
        >
          <!-- User message bubble -->
          <div
            v-if="msg.role === 'user'"
            class="max-w-[85%] px-4 py-2.5 rounded-2xl text-xs leading-relaxed shadow-sm bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] rounded-br-sm"
          >
            <div v-html="renderMarkdown(msg.text)"></div>
          </div>
          <!-- AI message bubble -->
          <div
            v-else
            class="max-w-[85%] px-4 py-2.5 rounded-2xl text-xs leading-relaxed shadow-sm bg-bg dark:bg-bg-dark text-txt dark:text-txt-dark border border-border/50 dark:border-border-dark/50 rounded-bl-sm prose-markdown"
          >
            <div v-if="msg.text" v-html="renderMarkdown(msg.text)"></div>
            <div v-else class="flex items-center gap-1 py-0.5">
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
            </div>
          </div>
        </div>
      </div>

      <!-- Input controls -->
      <div class="p-4 border-t border-border/60 dark:border-border-dark/60 bg-bg/50 dark:bg-bg-dark/50 backdrop-blur-sm">
        <div class="flex gap-2 items-end">
          <textarea
            v-model="aiInput"
            @keydown.enter.exact.prevent="handleAiSend"
            :disabled="aiTyping"
            placeholder="针对文章提问..."
            ref="aiInputRef"
            rows="1"
            class="flex-1 px-4 py-2.5 rounded-xl text-xs outline-none border border-border/80 dark:border-border-dark/80 bg-bg-elevated dark:bg-bg-dark-elevated text-txt dark:text-txt-dark focus:border-accent dark:focus:border-accent-dark focus:ring-1 focus:ring-accent/15 shadow-sm resize-none h-[38px] max-h-32 py-[9px] overflow-y-hidden transition-all duration-200"
            @input="autoResize"
          ></textarea>

          <!-- Send / Stop button -->
          <button
            v-if="!aiTyping"
            @click="handleAiSend"
            :disabled="!aiInput.trim()"
            class="w-10 h-10 rounded-xl bg-[#141413] dark:bg-[#F4F3EF] hover:opacity-90 active:scale-95 text-[#FAF9F7] dark:text-[#111113] flex items-center justify-center transition-premium shadow-md disabled:bg-border/60 dark:disabled:bg-border-dark/60 disabled:text-txt-muted/50 disabled:shadow-none cursor-pointer"
            aria-label="Send"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="transform -rotate-45 translate-x-[1px] -translate-y-[1px]">
              <line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/>
            </svg>
          </button>
          <button
            v-else
            @click="stopAiTyping"
            class="w-10 h-10 rounded-xl border border-border/80 dark:border-border-dark/80 bg-bg-elevated dark:bg-bg-dark-elevated hover:bg-bg-elevated/80 dark:hover:bg-bg-dark-elevated/80 text-accent dark:text-accent-dark flex items-center justify-center transition-premium shadow-sm cursor-pointer"
            aria-label="Stop"
          >
            <svg width="12" height="12" viewBox="0 0 24 24" fill="currentColor">
              <rect x="6" y="6" width="12" height="12" rx="2"/>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Custom Clear Confirmation Modal -->
    <Transition name="modal-fade">
      <div v-if="showClearModal" class="fixed inset-0 bg-black/45 backdrop-blur-sm z-50 flex items-center justify-center p-4">
        <div class="w-full max-w-sm p-6 rounded-3xl bg-bg-elevated dark:bg-bg-dark-elevated border border-border/60 dark:border-border-dark/60 shadow-2xl flex flex-col items-center text-center scale-up-anim animate-fade-in">
          <div class="w-12 h-12 rounded-2xl bg-red-500/10 dark:bg-red-500/15 text-red-500 flex items-center justify-center mb-4">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
              <line x1="12" y1="9" x2="12" y2="13"></line>
              <line x1="12" y1="17" x2="12.01" y2="17"></line>
            </svg>
          </div>
          <h3 class="font-semibold text-base text-txt dark:text-txt-dark">确认清空精读历史？</h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-2 mb-6 max-w-[240px]">
            此操作将永久清空当前文章下的所有 AI 精读对话记录，清空后无法恢复。
          </p>
          <div class="flex gap-3 w-full">
            <button
              @click="showClearModal = false"
              class="flex-1 py-2.5 rounded-xl border border-border dark:border-border-dark text-xs font-semibold text-txt-secondary dark:text-txt-dark-secondary hover:bg-bg dark:hover:bg-bg-dark hover:text-txt dark:hover:text-txt-dark transition-premium cursor-pointer"
            >
              取消
            </button>
            <button
              @click="confirmClear"
              class="flex-1 py-2.5 rounded-xl bg-red-500 hover:bg-red-600 active:scale-95 text-xs font-semibold text-white transition-premium cursor-pointer shadow-md shadow-red-500/10"
            >
              确认清空
            </button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Article Image Zoom Lightbox -->
    <Teleport to="body">
      <Transition name="modal-fade">
        <div
          v-if="lightboxImage"
          class="fixed inset-0 z-[115] bg-black/82 backdrop-blur-xl flex flex-col items-center justify-center p-4 sm:p-8"
          role="dialog"
          aria-modal="true"
          aria-label="图片放大预览"
          @click.self="closeLightbox"
        >
          <div class="relative max-w-6xl w-full flex flex-col items-center gap-4">
            <div class="max-h-[80vh] max-w-full overflow-auto rounded-2xl">
              <img
                :src="lightboxImage.src"
                :alt="lightboxImage.alt || '文章插图'"
                @click="lightboxZoomed = !lightboxZoomed"
                class="rounded-2xl border border-white/10 shadow-2xl transition-transform duration-300 ease-out"
                :class="lightboxZoomed ? 'max-h-none max-w-none w-auto scale-100 cursor-zoom-out' : 'max-h-[78vh] w-auto object-contain cursor-zoom-in'"
              />
            </div>

            <div class="flex items-center gap-2.5 px-4 py-2 rounded-full bg-white/10 border border-white/15 backdrop-blur-md text-white text-xs font-mono">
              <span v-if="lightboxImage.alt" class="truncate max-w-[200px] sm:max-w-xs">{{ lightboxImage.alt }}</span>
              <span v-if="lightboxImage.alt" class="opacity-40">·</span>
              <button
                type="button"
                @click="lightboxZoomed = !lightboxZoomed"
                class="px-2.5 py-0.5 rounded-full bg-white/15 hover:bg-white/25 transition-colors cursor-pointer"
              >
                {{ lightboxZoomed ? '适应屏幕' : '原尺寸' }}
              </button>
              <a
                :href="lightboxImage.src"
                target="_blank"
                rel="noopener noreferrer"
                class="px-2.5 py-0.5 rounded-full bg-white/15 hover:bg-white/25 transition-colors"
              >
                新标签打开
              </a>
              <button
                type="button"
                @click="closeLightbox"
                class="px-2.5 py-0.5 rounded-full bg-white text-black font-semibold hover:opacity-90 transition-opacity cursor-pointer"
              >
                关闭
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>

  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, watch, onBeforeUnmount } from 'vue'
import { marked } from 'marked'

definePageMeta({ layout: 'article' })

const route = useRoute()
const config = useRuntimeConfig()
const apiBase = config.public.apiBase

const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')
const { settings, refreshSettings } = useSiteSettings()

const nuxtApp = useNuxtApp()
const articleSlug = computed(() => String(route.params.slug || ''))
const article = ref(null)
const notFound = ref(false)
const loadError = ref(false)
const headings = ref([])
const activeHeading = ref('')
const lightboxImage = ref(null)
const lightboxZoomed = ref(false)

function handleArticleBodyClick(e) {
  const target = e.target
  if (!(target instanceof HTMLImageElement)) return
  if (!target.closest('.prose-article')) return
  const src = target.currentSrc || target.src
  if (!src) return
  lightboxImage.value = { src, alt: target.alt || '' }
  lightboxZoomed.value = false
}

function closeLightbox() {
  lightboxImage.value = null
  lightboxZoomed.value = false
}

function handleLightboxKeydown(e) {
  if (e.key === 'Escape' && lightboxImage.value) {
    closeLightbox()
  }
}
const { token, isAuthenticated, authFetch, openAuthModal } = useAuth()
const { scrollBehavior } = useReducedMotion()
const allArticles = useState('articles-nav-cache', () => [])

const { data: ssrArticleData } = await useAsyncData(
  () => `article-detail-${articleSlug.value}`,
  async () => {
    const slug = articleSlug.value
    if (!slug) return { status: 404, article: null }
    try {
      const headers = token.value ? { Authorization: `Bearer ${token.value}` } : {}
      const data = await $fetch(useApiUrl(`/articles/${encodeURIComponent(slug)}`), { headers })
      return { status: 200, article: data }
    } catch (e) {
      const status = getErrorStatus(e)
      return { status: status === 404 ? 404 : 500, article: null }
    }
  },
  {
    watch: [articleSlug],
    lazy: true,
    default: () => nuxtApp.payload.data[`article-detail-${articleSlug.value}`] ?? null
  }
)

watch(articleSlug, (slug) => {
  if (!nuxtApp.payload.data[`article-detail-${slug}`]) {
    article.value = null
    notFound.value = false
    loadError.value = false
    headings.value = []
  }
})

watch(
  ssrArticleData,
  (res) => {
    if (!res) return
    headings.value = []
    if (res.status === 200 && res.article) {
      article.value = res.article
      notFound.value = false
      loadError.value = false
    } else if (res.status === 404) {
      article.value = null
      notFound.value = true
      loadError.value = false
    } else {
      article.value = null
      notFound.value = false
      loadError.value = true
    }
  },
  { immediate: true }
)

useHead(() => ({
  title: article.value?.title ? `${article.value.title} | EchoGarden` : '文章阅读 | EchoGarden',
  meta: article.value?.summary
    ? [{ name: 'description', content: article.value.summary }]
    : []
}))
const backChannelTo = computed(() =>
  article.value?.channel === 'algo' ? '/channel/algo' : '/channel/dev'
)
const backChannelLabel = computed(() =>
  article.value?.channel === 'algo' ? '算法笔记' : '开发调优'
)
const parsedBlocks = computed(() => {
  if (!article.value || !article.value.contentJson) return []
  try {
    return JSON.parse(article.value.contentJson)
  } catch (e) {
    console.error('Failed to parse article contentJson', e)
    return []
  }
})
const showBackTop = ref(false)
const readingProgress = ref(0)
let scrollRafId = null

function handleScroll() {
  if (!import.meta.client || scrollRafId !== null) return
  scrollRafId = window.requestAnimationFrame(() => {
    scrollRafId = null
    const scrollTop = window.scrollY || document.documentElement.scrollTop
    const docHeight = document.documentElement.scrollHeight - window.innerHeight
    if (docHeight > 0) {
      readingProgress.value = Math.min(100, Math.max(0, (scrollTop / docHeight) * 100))
    }
    onScroll()
  })
}

// Default false on SSR & initial hydration; restore persisted preference in onMounted.
const drawerOpen = useState('drawerOpen', () => false)

watch(drawerOpen, (val) => {
  if (import.meta.client) {
    try {
      localStorage.setItem('drawerOpen', String(val))
    } catch {}
  }
})

const showAiChat = ref(false)
const mobileTocOpen = ref(false)
const mobileTocRef = ref(null)

function handleMobileTocOutsideClick(e) {
  if (!mobileTocOpen.value) return
  if (mobileTocRef.value && !mobileTocRef.value.contains(e.target)) {
    mobileTocOpen.value = false
  }
}

function handleMobileTocKeydown(e) {
  if (e.key === 'Escape' && mobileTocOpen.value) {
    mobileTocOpen.value = false
  }
}
const { openSponsor } = useSponsorModal()
const toast = useToast()
const copiedLink = ref(false)
const liking = ref(false)

async function toggleArticleLike() {
  if (!article.value || liking.value) return
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  liking.value = true
  try {
    const res = await authFetch(`/articles/${encodeURIComponent(article.value.slug)}/like`, {
      method: 'POST'
    })
    article.value.liked = Boolean(res.liked)
    article.value.likesCount = res.likesCount ?? article.value.likesCount
  } catch (e) {
    toast.error(e?.data?.error || '点赞失败，请稍后重试')
  } finally {
    liking.value = false
  }
}

const currentArticleUrl = computed(() => {
  if (process.client) {
    return window.location.href
  }
  return `/article/${route.params.slug}`
})

const currentIndex = computed(() => {
  if (!article.value || !allArticles.value.length) return -1
  return allArticles.value.findIndex(a => a.slug === article.value.slug || a.id === article.value.id)
})

const prevArticle = computed(() => {
  if (currentIndex.value > 0) {
    return allArticles.value[currentIndex.value - 1]
  }
  return null
})

const nextArticle = computed(() => {
  if (currentIndex.value >= 0 && currentIndex.value < allArticles.value.length - 1) {
    return allArticles.value[currentIndex.value + 1]
  }
  return null
})

function copyArticleLink() {
  if (!process.client) return
  const url = window.location.href
  if (navigator.clipboard && window.isSecureContext) {
    navigator.clipboard.writeText(url).then(() => {
      copiedLink.value = true
      toast.success('文章链接已复制')
      setTimeout(() => { copiedLink.value = false }, 2200)
    }).catch(() => fallbackCopy(url))
  } else {
    fallbackCopy(url)
  }
}

function fallbackCopy(text) {
  try {
    const dummy = document.createElement('input')
    document.body.appendChild(dummy)
    dummy.value = text
    dummy.select()
    document.execCommand('copy')
    document.body.removeChild(dummy)
    copiedLink.value = true
    toast.success('文章链接已复制')
    setTimeout(() => { copiedLink.value = false }, 2200)
  } catch (err) {
    toast.error('复制失败，请手动复制链接')
  }
}
const aiMessages = ref([])
const aiInput = ref('')
const aiTyping = ref(false)
const aiThinking = ref(false)
const aiMessagesRef = ref(null)
const aiInputRef = ref(null)
let typewriterTimer = null
let activeAbortController = null

marked.setOptions({ breaks: true, gfm: true })

function slugify(text) {
  return text.toLowerCase().replace(/<[^>]*>/g, '').replace(/[^\w一-鿿]+/g, '-').replace(/^-|-$/g, '')
}

function renderMarkdownToHtml(md) {
  if (!md) return ''
  const headingRegex = /^(#{1,3})\s+(.+)$/gm
  const extracted = []
  let match
  while ((match = headingRegex.exec(md)) !== null) {
    extracted.push({ level: match[1].length, text: match[2].trim(), id: slugify(match[2].trim()) })
  }
  headings.value = extracted
  let html = marked.parse(md)
  extracted.forEach(h => {
    const safe = h.text.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
    html = html.replace(new RegExp(`(<h${h.level})(>)(${safe})`), `$1 id="${h.id}"$2$3`)
  })
  return html
}

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')}`
}

// Custom smooth scroll that offsets the navbar height
function scrollToHeading(id) {
  const el = document.getElementById(id)
  if (el) {
    const yOffset = -76
    const y = el.getBoundingClientRect().top + window.pageYOffset + yOffset
    window.scrollTo({ top: y, behavior: scrollBehavior.value })
  }
  activeHeading.value = id
}

function autoResize(e) {
  const el = e.target
  el.style.height = 'auto'
  const scrollH = el.scrollHeight
  if (scrollH <= 38) {
    el.style.height = '38px'
    el.style.overflowY = 'hidden'
  } else if (scrollH <= 120) {
    el.style.height = scrollH + 'px'
    el.style.overflowY = 'hidden'
  } else {
    el.style.height = '120px'
    el.style.overflowY = 'auto'
  }
}

function scrollToTop() { window.scrollTo({ top: 0, behavior: scrollBehavior.value }) }

function onScroll() {
  showBackTop.value = window.scrollY > 300
  const yOffset = 90
  for (let i = headings.value.length - 1; i >= 0; i--) {
    const el = document.getElementById(headings.value[i].id)
    if (el && el.getBoundingClientRect().top <= yOffset) {
      activeHeading.value = headings.value[i].id
      break
    }
  }
}

function scrollToAiBottom() {
  nextTick(() => { 
    if (aiMessagesRef.value) {
      aiMessagesRef.value.scrollTo({
        top: aiMessagesRef.value.scrollHeight,
        behavior: scrollBehavior.value
      })
    }
  })
}

function stopAiTyping() {
  if (activeAbortController) {
    activeAbortController.abort()
    activeAbortController = null
  }
  if (typewriterTimer) { clearInterval(typewriterTimer); typewriterTimer = null }
  aiTyping.value = false
  aiThinking.value = false
}

function typewriterEffect(msgIndex, fullText, speed = 15) {
  return new Promise((resolve) => {
    let i = 0
    typewriterTimer = setInterval(() => {
      if (i < fullText.length) {
        aiMessages.value[msgIndex].text += fullText[i]
        i++
        if (i % 2 === 0 || i === fullText.length) {
          scrollToAiBottom()
        }
      } else {
        clearInterval(typewriterTimer)
        typewriterTimer = null
        resolve()
      }
    }, speed)
  })
}

function handleAiSend() {
  if (aiTyping.value) return
  sendAiMessage()
}

async function sendAiMessage() {
  const msg = aiInput.value.trim()
  if (!msg) return
  aiMessages.value.push({ role: 'user', text: msg })
  aiInput.value = ''
  nextTick(() => { if (aiInputRef.value) aiInputRef.value.style.height = '38px' })
  aiTyping.value = true
  aiThinking.value = true
  scrollToAiBottom()
  const idx = aiMessages.value.length
  aiMessages.value.push({ role: 'assistant', text: '' })
  
  // 只保留最近 10 条（5轮）对话历史发送给后端，防止 Token 超限与上下文过载
  const historyPayload = aiMessages.value
    .slice(0, -2)
    .slice(-10)
    .map(m => ({
      role: m.role,
      text: m.text
    }))
  
  activeAbortController = new AbortController()
  try {
    const res = await fetch(`${apiBase}/chat/article`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      signal: activeAbortController.signal,
      body: JSON.stringify({ 
        message: msg, 
        articleId: article.value?.id, 
        sessionId: `article-${route.params.slug}`,
        history: historyPayload
      })
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    activeAbortController = null
    aiThinking.value = false
    await typewriterEffect(idx, data.message || '暂无回复')
    aiTyping.value = false
  } catch (err) {
    if (err.name === 'AbortError') {
      aiMessages.value[idx].text = '已停止解答'
    } else {
      aiMessages.value[idx].text = '请求失败，请稍后重试。'
    }
    aiThinking.value = false
    aiTyping.value = false
  } finally {
    scrollToAiBottom()
  }
}

const showClearModal = ref(false)

function clearAiHistory() {
  showClearModal.value = true
}

function confirmClear() {
  aiMessages.value = []
  showClearModal.value = false
}

function renderMarkdown(text) {
  // AI/user chat bubbles go through v-html: sanitize the markdown output.
  return text ? sanitizeHtml(marked.parse(text)) : ''
}

let articleLoadSeq = 0
let saveArticleChatTimer = null

async function loadArticle(slug) {
  if (!slug) return
  const seq = ++articleLoadSeq
  notFound.value = false
  loadError.value = false
  try {
    const headers = token.value ? { Authorization: `Bearer ${token.value}` } : {}
    const res = await fetch(`${apiBase}/articles/${encodeURIComponent(slug)}`, { headers })
    if (seq !== articleLoadSeq) return
    if (res.status === 404) {
      article.value = null
      notFound.value = true
      return
    }
    if (res.ok) {
      headings.value = []
      article.value = await res.json()
      return
    }
    article.value = null
    headings.value = []
    loadError.value = true
  } catch (e) {
    if (seq !== articleLoadSeq) return
    console.error('加载文章失败:', e)
    article.value = null
    headings.value = []
    loadError.value = true
  }
}

function loadChatHistory(slug) {
  if (!import.meta.client) return
  const saved = localStorage.getItem(`echogarden_article_history_${slug}`)
  if (saved) {
    try {
      let parsed = JSON.parse(saved)
      if (parsed.length > 0) {
        const lastMsg = parsed[parsed.length - 1]
        if (lastMsg.role === 'assistant' && (!lastMsg.text || !lastMsg.text.trim())) {
          parsed.pop()
        }
      }
      aiMessages.value = parsed
    } catch (e) {
      console.error('Failed to parse article chat history', e)
      aiMessages.value = []
    }
  } else {
    aiMessages.value = []
  }
}

onMounted(async () => {
  refreshSettings()
  try {
    const savedDrawer = localStorage.getItem('drawerOpen')
    if (savedDrawer !== null) drawerOpen.value = savedDrawer === 'true'
  } catch {}
  window.addEventListener('scroll', handleScroll, { passive: true })
  window.addEventListener('click', handleMobileTocOutsideClick)
  window.addEventListener('keydown', handleMobileTocKeydown)
  window.addEventListener('keydown', handleLightboxKeydown)
  handleScroll()

  loadChatHistory(articleSlug.value)

  // Fetch lightweight nav list only if not already cached in useState.
  if (!allArticles.value.length) {
    try {
      const listRes = await fetch(`${apiBase}/articles/nav`)
      if (listRes.ok) {
        const data = await listRes.json()
        allArticles.value = Array.isArray(data) ? data : (data.articles || [])
      }
    } catch (e) {
      console.error('加载文章导航失败:', e)
    }
  }
})

watch(aiMessages, (newVal) => {
  if (!import.meta.client) return
  const targetSlug = articleSlug.value
  if (saveArticleChatTimer) clearTimeout(saveArticleChatTimer)
  saveArticleChatTimer = setTimeout(() => {
    try {
      localStorage.setItem(`echogarden_article_history_${targetSlug}`, JSON.stringify(newVal.slice(-40)))
    } catch {}
  }, 350)
}, { deep: true })

watch(() => route.params.slug, (newSlug) => {
  stopAiTyping()
  mobileTocOpen.value = false
  closeLightbox()
  if (saveArticleChatTimer) {
    clearTimeout(saveArticleChatTimer)
    saveArticleChatTimer = null
  }
  if (newSlug) {
    if (import.meta.client) {
      window.scrollTo({ top: 0, behavior: scrollBehavior.value })
      readingProgress.value = 0
    }
    loadChatHistory(String(newSlug))
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('scroll', handleScroll)
    window.removeEventListener('click', handleMobileTocOutsideClick)
    window.removeEventListener('keydown', handleMobileTocKeydown)
    window.removeEventListener('keydown', handleLightboxKeydown)
  }
  if (scrollRafId !== null && import.meta.client) {
    window.cancelAnimationFrame(scrollRafId)
    scrollRafId = null
  }
  if (saveArticleChatTimer) {
    clearTimeout(saveArticleChatTimer)
    saveArticleChatTimer = null
  }
  if (activeAbortController) {
    activeAbortController.abort()
  }
  if (typewriterTimer) {
    clearInterval(typewriterTimer)
  }
})
</script>

<style scoped>
.toc-item {
  display: block;
  padding: 0.35rem 0.75rem;
  font-size: 0.8125rem;
  text-decoration: none;
  line-height: 1.5;
}

.toc-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.toc-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.toc-scrollbar::-webkit-scrollbar-thumb {
  background: var(--border);
  border-radius: 999px;
}

.chat-scrollbar::-webkit-scrollbar {
  width: 5px;
}
.chat-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.chat-scrollbar::-webkit-scrollbar-thumb {
  background: var(--border);
  border-radius: 2px;
}

textarea::-webkit-scrollbar {
  width: 3px;
}
textarea::-webkit-scrollbar-button {
  display: none;
}
textarea::-webkit-scrollbar-track {
  background: transparent;
}
textarea::-webkit-scrollbar-thumb {
  background: var(--border);
  border-radius: 1.5px;
}

.typing-dot {
  width: 5px;
  height: 5px;
  background: currentColor;
  border-radius: 50%;
  display: inline-block;
  animation: typingBounce 1.4s infinite ease-in-out both;
}
.typing-dot:nth-child(1) { animation-delay: -0.32s; }
.typing-dot:nth-child(2) { animation-delay: -0.16s; }

@keyframes typingBounce {
  0%, 80%, 100% { transform: scale(0); opacity: 0.3; }
  40% { transform: scale(1); opacity: 1; }
}

/* Prose markdown customization for floating panel */
.prose-markdown :deep(pre) {
  background: var(--bg) !important;
  border: 1px solid var(--border);
  border-radius: 6px;
  padding: 0.65rem;
  overflow-x: auto;
  font-size: 0.75rem;
  margin: 0.5rem 0;
}
.prose-markdown :deep(code) {
  font-family: SFMono-Regular, Menlo, Consolas, ui-monospace, "Liberation Mono", monospace;
  font-size: 0.85em;
  padding: 0.1em 0.3em;
  background: var(--accent-light);
  color: var(--text);
  border-radius: 4px;
}
.prose-markdown :deep(pre code) {
  background: none !important;
  padding: 0 !important;
  color: inherit !important;
  font-size: inherit !important;
}
.prose-markdown :deep(ul) {
  list-style-type: disc;
  padding-left: 1.15rem;
  margin-bottom: 0.5rem;
}
.prose-markdown :deep(ol) {
  list-style-type: decimal;
  padding-left: 1.15rem;
  margin-bottom: 0.5rem;
}
.prose-markdown :deep(p) {
  margin-bottom: 0.5rem;
}
.prose-markdown :deep(p:last-child) {
  margin-bottom: 0;
}
.prose-markdown :deep(a) {
  color: var(--accent);
  text-decoration: underline;
}

/* Modal animation */
.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.22s ease;
}
.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}

.scale-up-anim {
  animation: scaleUp 0.25s cubic-bezier(0.34, 1.56, 0.64, 1) both;
}

@keyframes scaleUp {
  from {
    transform: scale(0.9) translateY(10px);
    opacity: 0;
  }
  to {
    transform: scale(1) translateY(0);
    opacity: 1;
  }
}
</style>

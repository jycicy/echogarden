<template>
  <div class="article-page bg-transparent text-txt dark:text-txt-dark min-h-screen transition-colors duration-300 relative">
    <!-- Apple / Medium Reading Progress Line -->
    <div
      class="fixed top-0 left-0 h-[3px] bg-accent dark:bg-accent-dark z-[100] transition-all duration-150 ease-out"
      :style="{ width: `${readingProgress}%` }"
    ></div>

    <!-- Mobile Drawer Backdrop -->
    <Transition name="modal-fade">
      <div
        v-if="drawerOpen"
        @click="drawerOpen = false"
        class="fixed inset-0 z-30 bg-black/25 backdrop-blur-[1px] lg:hidden"
      ></div>
    </Transition>

    <!-- Left drawer (List of all articles) -->
    <aside
      :class="['fixed left-0 top-20 z-40 border-r overflow-y-auto apple-spring shadow-sm bg-bg-elevated/92 dark:bg-bg-dark-elevated/92 backdrop-blur-xl w-[260px] h-[calc(100vh-80px)] border-border/40 dark:border-border-dark/40', drawerOpen ? 'translate-x-0' : '-translate-x-full']"
    >
      <div class="p-4 pt-4">
        <p class="text-[10px] uppercase tracking-wider font-semibold mb-3 text-txt-muted dark:text-txt-dark-muted pl-3">全站文章</p>
        <nav class="flex flex-col gap-1">
          <NuxtLink
            v-for="a in allArticles"
            :key="a.slug"
            :to="`/article/${a.slug}`"
            class="block px-3 py-2 text-xs rounded-xl apple-spring-fast leading-snug border border-transparent hover:bg-black/[0.03] dark:hover:bg-white/[0.04]"
            :class="[
              a.slug === route.params.slug
                ? 'text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/15 font-semibold'
                : 'text-txt-secondary dark:text-txt-dark-secondary'
            ]"
          >
            {{ a.title }}
          </NuxtLink>
        </nav>
      </div>
    </aside>

    <!-- Drawer toggle button -->
    <button
      @click="drawerOpen = !drawerOpen"
      class="fixed z-50 w-9 h-9 rounded-full apple-glass flex items-center justify-center apple-spring-fast hover:scale-105 shadow-md text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
      :style="{ left: drawerOpen ? '276px' : '16px', top: '80px', transition: 'left 0.4s cubic-bezier(0.16, 1, 0.3, 1)' }"
      aria-label="Toggle navigation drawer"
    >
      <svg v-if="drawerOpen" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <polyline points="15 18 9 12 15 6"/>
      </svg>
      <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
      </svg>
    </button>

    <!-- Main content area -->
    <div
      :class="[
        'transition-all duration-300',
        drawerOpen ? 'lg:pl-[260px]' : 'lg:pl-0',
        headings.length > 0 ? 'lg:pr-56' : 'lg:pr-0'
      ]"
    >

      <!-- Article header -->
      <header class="max-w-4xl mx-auto px-6 pt-20 pb-10 text-center animate-fade-in-up">
        <div v-if="article">
          <h1 class="font-serif text-3xl md:text-4xl lg:text-5xl font-bold leading-tight mb-5 text-txt dark:text-txt-dark">
            {{ article.title }}
          </h1>
          <div class="flex flex-wrap gap-2.5 mb-6 justify-center" v-if="article.tags?.length">
            <span
              v-for="tag in article.tags"
              :key="tag"
              class="px-3 py-0.5 text-xs rounded-full border border-accent/20 dark:border-accent-dark/20 bg-accent/5 dark:bg-accent-dark/5 text-accent dark:text-accent-dark font-medium"
            >
              {{ tag }}
            </span>
          </div>
          <div class="flex items-center justify-center gap-3 sm:gap-4 text-xs font-mono text-txt-muted dark:text-txt-dark-muted flex-wrap">
            <time>{{ formatDate(article.publishedAt || article.createdAt) }}</time>
            <span>·</span>
            <span>{{ article.viewCount || 0 }} 阅读</span>
            <template v-if="article.readingTime">
              <span>·</span>
              <span>约 {{ article.readingTime }} 分钟</span>
            </template>
          </div>
        </div>
        <!-- Locked / Not found / Skeleton header -->
        <div v-else-if="requiresAuth" class="max-w-2xl mx-auto">
          <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-mono font-medium mb-4 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark border border-accent/20">
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
            <span>MEMBERS ONLY · 需登录阅读</span>
          </span>
          <h1 class="font-serif text-3xl md:text-4xl font-bold text-txt dark:text-txt-dark">
            花园笔记已上锁
          </h1>
        </div>
        <div v-else-if="notFound" class="max-w-2xl mx-auto">
          <span class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted">404 · NOT FOUND</span>
          <h1 class="font-serif text-3xl font-bold text-txt dark:text-txt-dark mt-2">未找到这篇文章</h1>
        </div>
        <!-- Skeleton loader -->
        <div v-else class="max-w-2xl mx-auto">
          <div class="h-4 w-20 rounded bg-border/40 dark:bg-border-dark/40 mx-auto mb-4 animate-pulse"></div>
          <div class="h-10 w-4/5 rounded bg-border/40 dark:bg-border-dark/40 mx-auto mb-5 animate-pulse"></div>
          <div class="h-4 w-32 rounded bg-border/40 dark:bg-border-dark/40 mx-auto animate-pulse"></div>
        </div>
      </header>

      <!-- Divider -->
      <div class="max-w-4xl mx-auto px-6">
        <div class="border-t border-border/60 dark:border-border-dark/60"></div>
      </div>

      <!-- Article content -->
      <div class="max-w-4xl mx-auto px-4 sm:px-6 py-8">
        <article class="max-w-3xl mx-auto p-6 sm:p-10 md:p-12 rounded-[32px] bg-bg-elevated dark:bg-bg-dark-elevated shadow-[0_12px_40px_-12px_rgba(0,0,0,0.07)] border border-border/70 dark:border-border-dark/70">
          <div v-if="article" class="animate-fade-in-up">
            <NotionRenderer v-if="article.contentJson" :blocks="parsedBlocks" />
            <MarkdownRenderer v-else :content="article.content || ''" @headings="headings = $event" />

            <!-- End of Essay Divider & Ceremony -->
            <div class="mt-16 pt-10 border-t border-border/50 dark:border-border-dark/50">
              <!-- Ceremony Badge -->
              <div class="flex items-center justify-center gap-3 mb-8">
                <span class="h-px w-10 sm:w-16 bg-border/60 dark:bg-border-dark/60"></span>
                <span class="text-[11px] font-mono tracking-widest uppercase text-txt-muted dark:text-txt-dark-muted flex items-center gap-1.5 select-none">
                  <span class="text-accent dark:text-accent-dark">✦</span>
                  <span>END OF ESSAY</span>
                  <span class="text-accent dark:text-accent-dark">✦</span>
                </span>
                <span class="h-px w-10 sm:w-16 bg-border/60 dark:bg-border-dark/60"></span>
              </div>

              <!-- Interactive Post-Article Action Deck -->
              <div class="flex flex-wrap items-center justify-center gap-3 mb-10">
                <!-- AI Ask Pill -->
                <button
                  @click="showAiChat = true"
                  class="group inline-flex items-center gap-2 px-4 py-2 rounded-full border border-accent/25 dark:border-accent-dark/30 bg-accent/5 dark:bg-accent-dark/10 hover:bg-accent/10 dark:hover:bg-accent-dark/20 text-accent dark:text-accent-dark text-xs font-medium apple-spring-fast hover:scale-105 active:scale-95 cursor-pointer shadow-sm"
                >
                  <svg class="w-3.5 h-3.5 group-hover:rotate-12 transition-transform duration-300" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M12 3l1.912 5.813a2 2 0 0 0 1.275 1.275L21 12l-5.813 1.912a2 2 0 0 0-1.275 1.275L12 21l-1.912-5.813a2 2 0 0 0-1.275-1.275L3 12l5.813-1.912a2 2 0 0 0 1.275-1.275L12 3z"/>
                  </svg>
                  <span>问 AI 精读助手</span>
                  <span class="relative flex h-2 w-2">
                    <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-accent opacity-75"></span>
                    <span class="relative inline-flex rounded-full h-2 w-2 bg-accent dark:bg-accent-dark"></span>
                  </span>
                </button>

                <!-- Sponsor Pill -->
                <button
                  @click="showSponsorModal = true"
                  class="inline-flex items-center gap-2 px-4 py-2 rounded-full border border-amber-500/25 dark:border-amber-400/30 bg-amber-500/5 dark:bg-amber-400/10 hover:bg-amber-500/10 dark:hover:bg-amber-400/20 text-amber-700 dark:text-amber-300 text-xs font-medium apple-spring-fast hover:scale-105 active:scale-95 cursor-pointer shadow-sm"
                >
                  <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M18 8h1a4 4 0 0 1 0 8h-1"/><path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z"/><line x1="6" y1="1" x2="6" y2="4"/><line x1="10" y1="1" x2="10" y2="4"/>
                  </svg>
                  <span>投喂咖啡</span>
                </button>

                <!-- Share / Copy Link Pill -->
                <button
                  @click="copyArticleLink"
                  class="inline-flex items-center gap-2 px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg-elevated/70 dark:bg-bg-dark-elevated/70 hover:bg-bg-elevated dark:hover:bg-bg-dark-elevated text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark text-xs font-medium apple-spring-fast hover:scale-105 active:scale-95 cursor-pointer shadow-sm"
                >
                  <svg v-if="copiedLink" class="w-3.5 h-3.5 text-emerald-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
                  <svg v-else class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8"/><polyline points="16 6 12 2 8 6"/><line x1="12" y1="2" x2="12" y2="15"/></svg>
                  <span>{{ copiedLink ? '链接已复制！' : '分享文章' }}</span>
                </button>
              </div>

              <!-- Creative Commons Bento Card (CC BY-NC-SA 4.0) -->
              <div class="rounded-2xl p-5 sm:p-6 bg-black/[0.02] dark:bg-white/[0.02] border border-border/70 dark:border-border-dark/70 relative overflow-hidden">
                <div class="absolute -right-3 -bottom-4 font-mono font-black text-6xl text-txt/[0.03] dark:text-txt-dark/[0.04] select-none pointer-events-none">
                  CC
                </div>
                <div class="relative z-10 flex flex-col gap-3">
                  <div class="flex items-center justify-between pb-3 border-b border-border/40 dark:border-border-dark/40">
                    <div class="flex items-center gap-2">
                      <span class="w-2 h-2 rounded-full bg-accent dark:bg-accent-dark"></span>
                      <span class="font-semibold text-xs text-txt dark:text-txt-dark">EchoGarden 知识共享声明</span>
                    </div>
                    <a
                      href="https://creativecommons.org/licenses/by-nc-sa/4.0/deed.zh-hans"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-medium bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark hover:opacity-80 apple-spring-fast"
                    >
                      CC BY-NC-SA 4.0
                    </a>
                  </div>
                  <div class="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs">
                    <div>
                      <span class="text-txt-muted dark:text-txt-dark-muted">本文作者：</span>
                      <span class="font-medium text-txt dark:text-txt-dark ml-1">Jiang</span>
                    </div>
                    <div>
                      <span class="text-txt-muted dark:text-txt-dark-muted">发布时间：</span>
                      <span class="font-mono text-txt dark:text-txt-dark ml-1">{{ formatDate(article.createdAt) }}</span>
                    </div>
                    <div class="sm:col-span-2 flex items-center justify-between gap-2 overflow-hidden pt-0.5">
                      <div class="truncate text-xs">
                        <span class="text-txt-muted dark:text-txt-dark-muted">本文链接：</span>
                        <span class="font-mono text-txt dark:text-txt-dark ml-1 select-all underline decoration-dotted underline-offset-4 decoration-border dark:decoration-border-dark">{{ currentArticleUrl }}</span>
                      </div>
                      <button
                        @click="copyArticleLink"
                        class="shrink-0 px-2 py-0.5 rounded-lg border border-border/80 dark:border-border-dark/80 bg-white dark:bg-white/[0.05] hover:bg-black/[0.03] dark:hover:bg-white/[0.1] text-[11px] font-medium text-txt dark:text-txt-dark apple-spring-fast cursor-pointer flex items-center gap-1"
                      >
                        <svg v-if="copiedLink" class="w-3 h-3 text-emerald-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
                        <svg v-else class="w-3 h-3 text-txt-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path></svg>
                        <span>{{ copiedLink ? '已复制' : '复制' }}</span>
                      </button>
                    </div>
                  </div>
                  <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted leading-relaxed pt-1 border-t border-border/30 dark:border-border-dark/30">
                    本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。自由转载-非商用-保持署名-相同方式共享。
                  </p>
                </div>
              </div>
            </div>
          </div>
          <!-- Login Gate Card -->
          <div v-else-if="requiresAuth" class="py-10 px-4 text-center max-w-md mx-auto animate-fade-in-up">
            <div class="w-16 h-16 rounded-3xl bg-accent/12 dark:bg-accent-dark/15 text-accent dark:text-accent-dark flex items-center justify-center mx-auto mb-5 border border-accent/20 dark:border-accent-dark/25">
              <svg class="w-7 h-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
            </div>
            <h2 class="font-serif text-2xl font-bold text-txt dark:text-txt-dark mb-2.5">登录后查看完整笔记</h2>
            <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed mb-7">
              为了保护沉淀内容与未来的互动交流体验，笔记正文仅对登录成员开放。登录后将自动为你展开全文。
            </p>
            <div class="flex flex-wrap items-center justify-center gap-3">
              <button
                @click="openAuthModal('login')"
                class="px-6 py-2.5 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-md cursor-pointer"
              >
                立即登录
              </button>
              <button
                @click="openAuthModal('register')"
                class="px-5 py-2.5 rounded-full border border-border dark:border-border-dark text-xs font-medium text-txt dark:text-txt-dark hover:border-accent dark:hover:border-accent-dark apple-spring-fast cursor-pointer"
              >
                免费注册
              </button>
            </div>
            <div class="mt-6 pt-5 border-t border-border/40 dark:border-border-dark/40">
              <NuxtLink to="/channel/dev" class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted hover:text-accent dark:hover:text-accent-dark">
                ← 返回频道目录
              </NuxtLink>
            </div>
          </div>
          <!-- Not Found -->
          <div v-else-if="notFound" class="py-12 text-center">
            <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary mb-5">这篇文章可能已被移除或设为草稿。</p>
            <NuxtLink to="/" class="inline-flex px-5 py-2 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold">
              返回首页
            </NuxtLink>
          </div>
          <!-- Content Skeleton -->
          <div v-else class="space-y-4 max-w-3xl mx-auto animate-pulse">
            <div class="h-4 bg-border/40 dark:bg-border-dark/40 rounded w-full"></div>
            <div class="h-4 bg-border/40 dark:bg-border-dark/40 rounded w-11/12"></div>
            <div class="h-4 bg-border/40 dark:bg-border-dark/40 rounded w-3/4"></div>
            <div class="h-4 bg-border/40 dark:bg-border-dark/40 rounded w-full"></div>
            <div class="h-4 bg-border/40 dark:bg-border-dark/40 rounded w-5/6"></div>
          </div>
        </article>

        <!-- Previous / Next Article Bento Cards -->
        <div v-if="article && allArticles.length > 1" class="max-w-3xl mx-auto mt-6 grid grid-cols-1 sm:grid-cols-2 gap-4">
          <!-- Previous Article Card -->
          <NuxtLink
            v-if="prevArticle"
            :to="`/article/${prevArticle.slug}`"
            class="group p-5 rounded-2xl tonal-card border border-border/70 dark:border-border-dark/70 hover:border-accent/40 dark:hover:border-accent-dark/40 shadow-sm hover:shadow-md apple-spring-fast flex flex-col justify-between"
          >
            <div class="flex items-center gap-1.5 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted uppercase tracking-wider mb-2">
              <svg class="w-3.5 h-3.5 group-hover:-translate-x-1 apple-spring-fast" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="19" y1="12" x2="5" y2="12"/><polyline points="12 19 5 12 12 5"/></svg>
              <span>上一篇 · PREV</span>
            </div>
            <h4 class="font-serif text-sm font-semibold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast line-clamp-2 leading-snug">
              {{ prevArticle.title }}
            </h4>
            <div class="mt-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ formatDate(prevArticle.createdAt) }}
            </div>
          </NuxtLink>
          <div
            v-else
            class="p-5 rounded-2xl border border-dashed border-border/50 dark:border-border-dark/50 bg-white/40 dark:bg-white/[0.01] flex flex-col justify-center items-start text-txt-muted dark:text-txt-dark-muted text-xs"
          >
            <span class="font-mono text-[11px] uppercase tracking-wider mb-1 flex items-center gap-1.5 text-accent dark:text-accent-dark">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 20h10"/><path d="M10 20c5.5-2.5.8-6.4 3-10"/><path d="M9.5 9.4c1.1.8 1.8 2.2 2.3 3.7-2 .4-3.5.4-4.8-.3-1.2-.6-2.3-1.9-3-4.2 2.8-.5 4.4 0 5.5.8z"/><path d="M14.1 6a7 7 0 0 0-1.1 4c1.9-.1 3.3-.6 4.3-1.4 1-1 1.6-2.3 1.7-4.6-2.7.1-4 1-4.9 2z"/></svg>
              <span>ORIGIN · 起点</span>
            </span>
            <span>已经是最初的一篇啦</span>
          </div>

          <!-- Next Article Card -->
          <NuxtLink
            v-if="nextArticle"
            :to="`/article/${nextArticle.slug}`"
            class="group p-5 rounded-2xl tonal-card border border-border/70 dark:border-border-dark/70 hover:border-accent/40 dark:hover:border-accent-dark/40 shadow-sm hover:shadow-md apple-spring-fast flex flex-col justify-between text-right"
          >
            <div class="flex items-center justify-end gap-1.5 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted uppercase tracking-wider mb-2">
              <span>NEXT · 下一篇</span>
              <svg class="w-3.5 h-3.5 group-hover:translate-x-1 apple-spring-fast" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
            </div>
            <h4 class="font-serif text-sm font-semibold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark apple-spring-fast line-clamp-2 leading-snug">
              {{ nextArticle.title }}
            </h4>
            <div class="mt-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ formatDate(nextArticle.createdAt) }}
            </div>
          </NuxtLink>
          <NuxtLink
            v-else
            to="/"
            class="group p-5 rounded-2xl border border-dashed border-border/60 dark:border-border-dark/60 hover:border-accent/40 dark:hover:border-accent-dark/40 bg-white/40 dark:bg-white/[0.01] flex flex-col justify-center items-end text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast text-xs"
          >
            <span class="font-mono text-[11px] uppercase tracking-wider mb-1 flex items-center gap-1.5">
              <span>EXPLORE · 探索</span>
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76"/></svg>
            </span>
            <span>已读完最新篇，去首页逛逛 →</span>
          </NuxtLink>
        </div>
      </div>

      <!-- TOC fixed to right edge -->
      <aside class="hidden lg:block fixed right-0 top-20 w-56 overflow-y-auto border-l border-border/40 dark:border-border-dark/40 bg-bg/40 dark:bg-bg-dark/40 backdrop-blur-sm h-[calc(100vh-80px-120px)]" v-if="headings.length > 0">
        <div class="p-4 pt-8">
          <p class="text-[10px] uppercase tracking-wider font-semibold mb-4 text-txt-muted dark:text-txt-dark-muted pl-3">本页目录</p>
          <nav class="flex flex-col gap-0.5">
            <a
              v-for="h in headings"
              :key="h.id"
              :href="'#' + h.id"
              :class="['toc-item transition-all duration-200', activeHeading === h.id ? 'text-accent dark:text-accent-dark font-semibold' : 'text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark']"
              :style="{
                paddingLeft: h.level === 3 ? '1.5rem' : '0.75rem'
              }"
              @click.prevent="scrollToHeading(h.id)"
            >
              {{ h.text }}
            </a>
          </nav>
        </div>
      </aside>
    </div>

    <!-- Footer -->
    <footer
      :class="[
        'border-t border-border/60 dark:border-border-dark/60 mt-24 bg-bg-elevated/10 dark:bg-bg-dark-elevated/10 transition-all duration-300',
        drawerOpen ? 'lg:pl-[260px]' : 'lg:pl-0'
      ]"
    >
      <div class="max-w-5xl mx-auto px-6 py-10">
        <div class="flex flex-col md:flex-row items-center justify-between gap-4">
          <div class="flex items-center gap-1 font-serif font-semibold">
            <span class="text-txt dark:text-txt-dark">Echo</span>
            <span class="text-accent dark:text-accent-dark">Garden</span>
          </div>
          <p class="text-sm text-txt-muted dark:text-txt-dark-muted font-serif italic">在知识的花园里，播种与收获</p>
          <p class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">© {{ new Date().getFullYear() }}</p>
        </div>
      </div>
    </footer>

    <!-- Back to top -->
    <button
      v-show="showBackTop"
      @click="scrollToTop"
      class="fixed bottom-6 left-6 w-10 h-10 rounded-xl border flex items-center justify-center shadow-md transition-premium hover:scale-105 active:scale-95 bg-bg-elevated dark:bg-bg-dark-elevated border-border dark:border-border-dark text-txt dark:text-txt-dark cursor-pointer z-30"
      aria-label="Back to top"
    >
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="12" y1="19" x2="12" y2="5"/><polyline points="5 12 12 5 19 12"/>
      </svg>
    </button>

    <!-- AI Floating Bubble (FAB) -->
    <div
      v-if="!showAiChat && !requiresAuth && article"
      class="fixed bottom-6 right-6 w-12 h-12 rounded-full flex items-center justify-center cursor-pointer shadow-lg transition-premium hover:scale-110 active:scale-95 bg-accent dark:bg-accent-dark text-white border-transparent animate-pulse-glow z-30"
      @click="showAiChat = true"
    >
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
      </svg>
    </div>

    <!-- AI Chat Panel (Sliding Drawer) -->
    <div
      v-if="showAiChat"
      class="fixed top-14 right-0 bottom-0 w-full md:w-96 flex flex-col z-40 border-l border-border/80 dark:border-border-dark/80 bg-bg-elevated/95 dark:bg-bg-dark-elevated/95 backdrop-blur-md shadow-2xl transition-all duration-300"
    >
      <!-- Panel Header -->
      <div class="flex items-center justify-between px-4 py-3.5 border-b border-border/60 dark:border-border-dark/60">
        <div class="flex items-center gap-2">
          <span class="relative flex h-2 w-2">
            <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-accent opacity-75"></span>
            <span class="relative inline-flex rounded-full h-2 w-2 bg-accent dark:bg-accent-dark"></span>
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
          >
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="3 6 5 6 21 6"></polyline>
              <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
              <line x1="10" y1="11" x2="10" y2="17"></line>
              <line x1="14" y1="11" x2="14" y2="17"></line>
            </svg>
          </button>
          <!-- Close Button -->
          <button @click="showAiChat = false" class="p-1.5 rounded-lg hover:bg-bg/60 dark:hover:bg-bg-dark/60 transition-colors text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>
        </div>
      </div>

      <!-- Messages Box -->
      <div class="flex-1 overflow-y-auto p-4 flex flex-col gap-4 chat-scrollbar" ref="aiMessagesRef">
        <!-- AI Welcome Message -->
        <div v-if="aiMessages.length === 0" class="text-center py-8">
          <div class="w-11 h-11 rounded-2xl bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark flex items-center justify-center mx-auto mb-4 animate-float border border-accent/15 dark:border-accent-dark/20">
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
            class="max-w-[85%] px-4 py-2.5 rounded-2xl text-xs leading-relaxed shadow-sm bg-accent dark:bg-accent-dark text-white rounded-br-sm"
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
            class="w-10 h-10 rounded-xl bg-accent dark:bg-accent-dark hover:opacity-90 active:scale-95 text-white flex items-center justify-center transition-premium shadow-md disabled:bg-border/60 dark:disabled:bg-border-dark/60 disabled:text-txt-muted/50 disabled:shadow-none cursor-pointer"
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

    <!-- Sponsor Modal -->
    <SponsorModal v-model="showSponsorModal" />
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, watch, onBeforeUnmount } from 'vue'
import { marked } from 'marked'

definePageMeta({ layout: 'article' })

const route = useRoute()
const config = useRuntimeConfig()
const apiBase = config.public.apiBase
const { token, isAuthenticated, openAuthModal } = useAuth()

const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')

const article = ref(null)
const requiresAuth = ref(false)
const notFound = ref(false)
const allArticles = ref([])
const renderedContent = ref('')
const parsedBlocks = computed(() => {
  if (!article.value || !article.value.contentJson) return []
  try {
    return JSON.parse(article.value.contentJson)
  } catch (e) {
    console.error('Failed to parse article contentJson', e)
    return []
  }
})
const headings = ref([])
const activeHeading = ref('')
const showBackTop = ref(false)
const readingProgress = ref(0)

function handleScroll() {
  if (!process.client) return
  const scrollTop = window.scrollY || document.documentElement.scrollTop
  const docHeight = document.documentElement.scrollHeight - window.innerHeight
  if (docHeight > 0) {
    readingProgress.value = Math.min(100, Math.max(0, (scrollTop / docHeight) * 100))
  }
  onScroll()
}

const drawerOpen = useState('drawerOpen', () => {
  if (process.client) {
    const saved = localStorage.getItem('drawerOpen')
    if (saved !== null) return saved === 'true'
    return window.innerWidth >= 1024
  }
  return false
})

watch(drawerOpen, (val) => {
  if (process.client) localStorage.setItem('drawerOpen', val)
})

const showAiChat = ref(false)
const showSponsorModal = ref(false)
const copiedLink = ref(false)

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
    setTimeout(() => { copiedLink.value = false }, 2200)
  } catch (err) {
    console.error('Copy failed', err)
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
    window.scrollTo({ top: y, behavior: 'smooth' })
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

function scrollToTop() { window.scrollTo({ top: 0, behavior: 'smooth' }) }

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
        behavior: 'smooth'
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
  return text ? marked.parse(text) : ''
}

async function loadArticle(slug) {
  if (!slug) return
  requiresAuth.value = false
  notFound.value = false
  if (!token.value) {
    article.value = null
    headings.value = []
    requiresAuth.value = true
    return
  }
  try {
    const res = await fetch(`${apiBase}/articles/${slug}`, {
      headers: {
        Authorization: `Bearer ${token.value}`
      }
    })
    if (res.status === 401) {
      article.value = null
      headings.value = []
      requiresAuth.value = true
      return
    }
    if (res.status === 404) {
      article.value = null
      notFound.value = true
      return
    }
    if (res.ok) {
      article.value = await res.json()
      renderedContent.value = renderMarkdownToHtml(article.value.content || '')
    }
  } catch (e) {
    console.error('加载文章失败:', e)
  }
}

function loadChatHistory(slug) {
  if (!process.client) return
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
  window.addEventListener('scroll', handleScroll, { passive: true })
  handleScroll()
  
  loadChatHistory(route.params.slug)
  
  try {
    const [_, listRes] = await Promise.all([
      loadArticle(route.params.slug),
      fetch(`${apiBase}/articles/nav`)
    ])
    if (listRes.ok) {
      const data = await listRes.json()
      allArticles.value = Array.isArray(data) ? data : (data.articles || [])
    }
  } catch (e) { console.error('加载失败:', e) }
})

watch(aiMessages, (newVal) => {
  localStorage.setItem(`echogarden_article_history_${route.params.slug}`, JSON.stringify(newVal))
}, { deep: true })

watch(isAuthenticated, (authed) => {
  if (authed && requiresAuth.value) {
    loadArticle(route.params.slug)
  }
})

watch(token, (val) => {
  if (!val) {
    article.value = null
    headings.value = []
    requiresAuth.value = true
    showAiChat.value = false
  }
})

watch(() => route.params.slug, async (newSlug) => {
  if (newSlug) {
    if (process.client) {
      window.scrollTo({ top: 0, behavior: 'smooth' })
      readingProgress.value = 0
    }
    loadChatHistory(newSlug)
    await loadArticle(newSlug)
  }
})

onBeforeUnmount(() => {
  if (process.client) {
    window.removeEventListener('scroll', handleScroll)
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
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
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

<template>
  <div class="max-w-6xl mx-auto animate-fade-in-up space-y-6">
    <!-- Top Header -->
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
      <div>
        <div class="inline-flex items-center gap-2 px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-wider bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary mb-2">
          <span>STUDIO OVERVIEW</span>
        </div>
        <h1 class="font-sans text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">工作台概览</h1>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary font-mono mt-1">
          全站创作数据、阅读热度、用户生态与存储状态一览
        </p>
      </div>

      <div class="flex flex-wrap items-center gap-2.5">
        <NuxtLink
          to="/admin/media"
          class="px-4 py-2 rounded-full border border-border/90 dark:border-border-dark/90 bg-bg-elevated/85 dark:bg-bg-dark-elevated/85 hover:border-txt/30 dark:hover:border-txt-dark/30 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast"
        >
          图床上传
        </NuxtLink>
        <NuxtLink
          to="/admin/editor/new"
          class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm flex items-center gap-1.5"
        >
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          <span>写新文章</span>
        </NuxtLink>
      </div>
    </div>

    <!-- Storage Warning if any -->
    <div
      v-if="overview.storageWarning"
      class="px-4 py-3 rounded-2xl border border-amber-500/30 bg-amber-500/10 text-amber-700 dark:text-amber-300 text-xs flex items-start gap-2.5"
    >
      <svg class="w-4 h-4 shrink-0 mt-0.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0Z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>
      <span class="[overflow-wrap:anywhere]">{{ overview.storageWarning }}</span>
    </div>

    <!-- 6-Card KPI Bento Grid -->
    <div v-if="loading" class="grid grid-cols-2 lg:grid-cols-3 gap-4">
      <div v-for="i in 6" :key="i" class="tonal-card p-5 h-28 animate-pulse"></div>
    </div>

    <div v-else class="grid grid-cols-2 lg:grid-cols-3 gap-4">
      <NuxtLink to="/admin/articles" class="tonal-card p-5 hover:border-txt/20 dark:hover:border-txt-dark/20 flex flex-col justify-between gap-2">
        <div class="flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>文章总数</span>
          <span class="px-2 py-0.5 rounded-full bg-black/[0.045] dark:bg-white/[0.07] text-[10px]">
            {{ kpis.publishedArticles }} 发布 · {{ kpis.draftArticles }} 草稿
          </span>
        </div>
        <p class="font-sans text-3xl font-bold text-txt dark:text-txt-dark tabular-nums">{{ kpis.totalArticles }}</p>
      </NuxtLink>

      <NuxtLink to="/admin/articles" class="tonal-card p-5 hover:border-txt/20 dark:hover:border-txt-dark/20 flex flex-col justify-between gap-2">
        <div class="flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>累计阅读</span>
          <span class="text-[10px]">全站文章 PV</span>
        </div>
        <p class="font-sans text-3xl font-bold text-txt dark:text-txt-dark tabular-nums">{{ kpis.totalViews }}</p>
      </NuxtLink>

      <div class="tonal-card p-5 flex flex-col justify-between gap-2">
        <div class="flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>文章获赞</span>
          <span class="text-[10px]">正文点赞累计</span>
        </div>
        <p class="font-sans text-3xl font-bold text-txt dark:text-txt-dark tabular-nums">{{ kpis.totalArticleLikes }}</p>
      </div>

      <div class="tonal-card p-5 flex flex-col justify-between gap-2">
        <div class="flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>社区互动</span>
          <span class="text-[10px]">留言 {{ kpis.totalGuestbook }} · 碎念 {{ kpis.totalMoments }}</span>
        </div>
        <p class="font-sans text-3xl font-bold text-txt dark:text-txt-dark tabular-nums">{{ kpis.totalComments }}</p>
        <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">有效文章评论数</p>
      </div>

      <NuxtLink to="/admin/users" class="tonal-card p-5 hover:border-txt/20 dark:hover:border-txt-dark/20 flex flex-col justify-between gap-2">
        <div class="flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>注册用户</span>
          <span class="px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-600 dark:text-emerald-400 text-[10px]">
            {{ kpis.activeUsers }} 正常 · {{ kpis.disabledUsers }} 停用
          </span>
        </div>
        <p class="font-sans text-3xl font-bold text-txt dark:text-txt-dark tabular-nums">{{ kpis.totalUsers }}</p>
      </NuxtLink>

      <NuxtLink to="/admin/media" class="tonal-card p-5 hover:border-txt/20 dark:hover:border-txt-dark/20 flex flex-col justify-between gap-2">
        <div class="flex items-center justify-between text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
          <span>图床资源</span>
          <span
            class="px-2 py-0.5 rounded-full text-[10px] font-semibold"
            :class="overview.storageType === 'r2' ? 'bg-sky-500/10 text-sky-600 dark:text-sky-400' : 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400'"
          >
            {{ overview.storageType === 'r2' ? 'Cloudflare R2' : '本地存储' }}
          </span>
        </div>
        <p class="font-sans text-3xl font-bold text-txt dark:text-txt-dark tabular-nums">{{ kpis.totalMedia }}</p>
      </NuxtLink>
    </div>

    <!-- Lower 2-Column Section -->
    <div class="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
      <!-- Left 7 Cols: Top 5 Articles by Views -->
      <section class="lg:col-span-7 tonal-card p-5 sm:p-6">
        <div class="flex items-center justify-between mb-4">
          <div>
            <h2 class="font-sans text-base font-bold text-txt dark:text-txt-dark">热门文章排行 Top 5</h2>
            <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5">按阅读量降序展示各篇阅读、点赞与评论表现</p>
          </div>
          <NuxtLink to="/admin/articles" class="text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark">
            全部文章 →
          </NuxtLink>
        </div>

        <div v-if="overview.topArticles?.length" class="space-y-3">
          <div
            v-for="(item, idx) in overview.topArticles"
            :key="item.id"
            class="p-3.5 rounded-2xl border border-border/50 dark:border-border-dark/50 bg-black/[0.015] dark:bg-white/[0.02] hover:border-txt/20 dark:hover:border-txt-dark/20 transition-colors"
          >
            <div class="flex items-start justify-between gap-3 mb-2">
              <div class="flex items-center gap-2.5 min-w-0">
                <span class="w-5 h-5 rounded-md bg-black/[0.06] dark:bg-white/[0.09] text-[11px] font-mono font-semibold flex items-center justify-center shrink-0">
                  {{ idx + 1 }}
                </span>
                <NuxtLink :to="`/admin/editor/${item.id}`" class="text-sm font-semibold text-txt dark:text-txt-dark hover:opacity-75 truncate">
                  {{ item.title }}
                </NuxtLink>
              </div>
              <span class="px-2 py-0.5 rounded-md text-[10px] font-mono bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary shrink-0">
                {{ item.channel === 'algo' ? '算法' : '开发调优' }}
              </span>
            </div>

            <!-- Horizontal View Gauge -->
            <div class="h-1.5 w-full rounded-full bg-black/[0.05] dark:bg-white/[0.06] overflow-hidden mb-2.5">
              <div
                class="h-full rounded-full bg-[#141413] dark:bg-[#F4F3EF] transition-all duration-500"
                :style="{ width: `${viewBarWidth(item.viewCount)}%` }"
              ></div>
            </div>

            <div class="flex flex-wrap items-center justify-between gap-2 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              <div class="flex items-center gap-3">
                <span>{{ item.viewCount || 0 }} 阅读</span>
                <span>·</span>
                <span>{{ item.likesCount || 0 }} 点赞</span>
                <span>·</span>
                <span>{{ item.commentCount || 0 }} 评论</span>
              </div>
              <div class="flex items-center gap-2.5">
                <NuxtLink v-if="item.isPublished" :to="`/article/${item.slug}`" target="_blank" class="hover:text-txt dark:hover:text-txt-dark">预览</NuxtLink>
                <NuxtLink :to="`/admin/editor/${item.id}`" class="font-semibold text-txt dark:text-txt-dark hover:underline">编辑</NuxtLink>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="py-10 text-center text-xs text-txt-muted dark:text-txt-dark-muted">
          暂无文章数据，去写第一篇文章吧。
        </div>
      </section>

      <!-- Right 5 Cols: Recent Users & Quick Actions -->
      <div class="lg:col-span-5 space-y-5">
        <section class="tonal-card p-5 sm:p-6">
          <div class="flex items-center justify-between mb-4">
            <div>
              <h2 class="font-sans text-base font-bold text-txt dark:text-txt-dark">最近加入用户</h2>
              <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5">最新注册或活跃账号</p>
            </div>
            <NuxtLink to="/admin/users" class="text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark">
              管理用户 →
            </NuxtLink>
          </div>

          <div v-if="overview.recentUsers?.length" class="space-y-2.5">
            <div
              v-for="u in overview.recentUsers"
              :key="u.id"
              class="flex items-center justify-between gap-3 p-2.5 rounded-xl bg-black/[0.02] dark:bg-white/[0.025]"
            >
              <div class="flex items-center gap-2.5 min-w-0">
                <img v-if="u.avatarUrl" :src="u.avatarUrl" alt="" class="w-8 h-8 rounded-full object-cover border border-border/70 dark:border-border-dark/70 shrink-0" />
                <div v-else class="w-8 h-8 rounded-full bg-black/[0.07] dark:bg-white/[0.1] flex items-center justify-center text-xs font-semibold shrink-0">
                  {{ (u.displayName || u.username || 'U').charAt(0).toUpperCase() }}
                </div>
                <div class="min-w-0">
                  <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate">{{ u.displayName || u.username }}</p>
                  <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">@{{ u.username }}</p>
                </div>
              </div>
              <div class="flex items-center gap-1.5 shrink-0">
                <span v-if="u.role === 'ADMIN'" class="px-1.5 py-0.5 rounded text-[9px] font-mono font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]">ADMIN</span>
                <span
                  class="px-2 py-0.5 rounded-full text-[10px] font-mono"
                  :class="u.status === 'DISABLED' ? 'bg-red-500/10 text-red-500' : 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400'"
                >
                  {{ u.status === 'DISABLED' ? '停用' : '正常' }}
                </span>
              </div>
            </div>
          </div>
          <div v-else class="py-6 text-center text-xs text-txt-muted dark:text-txt-dark-muted">暂无用户</div>
        </section>

        <section class="tonal-card p-5 sm:p-6">
          <h2 class="font-sans text-base font-bold text-txt dark:text-txt-dark mb-3">快捷入口</h2>
          <div class="grid grid-cols-2 gap-2.5 text-xs">
            <NuxtLink to="/admin/editor/new" class="p-3 rounded-xl border border-border/70 dark:border-border-dark/70 hover:border-txt/30 dark:hover:border-txt-dark/30 font-medium text-txt dark:text-txt-dark transition-colors">
              撰写新文章 →
            </NuxtLink>
            <NuxtLink to="/admin/articles" class="p-3 rounded-xl border border-border/70 dark:border-border-dark/70 hover:border-txt/30 dark:hover:border-txt-dark/30 font-medium text-txt dark:text-txt-dark transition-colors">
              文章管理 →
            </NuxtLink>
            <NuxtLink to="/admin/acg" class="p-3 rounded-xl border border-border/70 dark:border-border-dark/70 hover:border-txt/30 dark:hover:border-txt-dark/30 font-medium text-txt dark:text-txt-dark transition-colors">
              二次元档案 ({{ kpis.totalAcg }}) →
            </NuxtLink>
            <NuxtLink to="/admin/settings" class="p-3 rounded-xl border border-border/70 dark:border-border-dark/70 hover:border-txt/30 dark:hover:border-txt-dark/30 font-medium text-txt dark:text-txt-dark transition-colors">
              站点与密码设置 →
            </NuxtLink>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const loading = ref(true)
const overview = ref({
  kpis: {},
  storageType: 'local',
  storageWarning: '',
  topArticles: [],
  recentUsers: []
})

const kpis = computed(() => ({
  totalArticles: 0,
  publishedArticles: 0,
  draftArticles: 0,
  totalViews: 0,
  totalArticleLikes: 0,
  totalComments: 0,
  totalUsers: 0,
  activeUsers: 0,
  disabledUsers: 0,
  totalMedia: 0,
  totalMoments: 0,
  totalGuestbook: 0,
  totalAcg: 0,
  ...(overview.value.kpis || {})
}))

const maxTopViews = computed(() => {
  const list = overview.value.topArticles || []
  const max = Math.max(1, ...list.map(a => a.viewCount || 0))
  return max
})

function viewBarWidth(views) {
  if (!views) return 4
  return Math.max(8, Math.round((views / maxTopViews.value) * 100))
}

onMounted(async () => {
  if (await ensureAuth()) {
    await loadOverview()
  }
})

async function loadOverview() {
  loading.value = true
  try {
    overview.value = await adminFetch('/admin/overview')
  } catch (e) {
    console.error('Load admin overview failed', e)
  } finally {
    loading.value = false
  }
}
</script>

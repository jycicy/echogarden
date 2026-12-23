<template>
  <div class="max-w-6xl mx-auto animate-fade-in-up">
    <!-- Top Header & Actions -->
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
      <div>
        <div class="inline-flex items-center gap-2 px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-wider bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary mb-2">
          <span>CONTENT MANAGER</span>
        </div>
        <h1 class="font-sans text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">文章管理</h1>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary font-mono mt-1">
          查看各篇阅读量、点赞与评论互动 · 支持频道筛选、热度排序与实时检索
        </p>
      </div>

      <div class="flex flex-wrap items-center gap-2.5">
        <button
          type="button"
          @click="importFromNotion"
          :disabled="importing"
          class="px-4 py-2 rounded-full border border-border/90 dark:border-border-dark/90 bg-bg-elevated/85 dark:bg-bg-dark-elevated/85 hover:border-txt/30 dark:hover:border-txt-dark/30 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast flex items-center gap-1.5 cursor-pointer disabled:opacity-60"
          title="手动从 Notion 同步历史文章"
        >
          <svg class="w-3.5 h-3.5" :class="{ 'animate-spin': importing }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23 4 23 10 17 10"/><polyline points="1 20 1 14 7 14"/><path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
          </svg>
          <span>{{ importing ? '导入中...' : '从 Notion 导入' }}</span>
        </button>

        <NuxtLink
          to="/admin/editor/new"
          class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm flex items-center gap-1.5"
        >
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          <span>写新文章</span>
        </NuxtLink>
      </div>
    </div>

    <!-- Compact KPI Summary Strip -->
    <div class="grid grid-cols-3 gap-3 sm:gap-4 mb-6">
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">匹配文章</p>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ total }}</p>
      </div>
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <div class="flex items-center gap-1.5">
          <span class="w-1.5 h-1.5 rounded-full bg-emerald-500" aria-hidden="true"></span>
          <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">当前列表阅读</p>
        </div>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ sumViews }}</p>
      </div>
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <div class="flex items-center gap-1.5">
          <span class="w-1.5 h-1.5 rounded-full bg-rose-500" aria-hidden="true"></span>
          <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">当前列表获赞</p>
        </div>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ sumLikes }}</p>
      </div>
    </div>

    <!-- Filter, Channel, Sort & Debounced Search Bar -->
    <div class="flex flex-col lg:flex-row lg:items-center justify-between gap-3 mb-6">
      <div class="flex flex-wrap items-center gap-2.5">
        <div class="ios-segmented-tray inline-flex items-center gap-1">
          <button
            v-for="tab in statusTabs"
            :key="tab.value"
            type="button"
            @click="statusFilter = tab.value; loadArticles({ silent: true })"
            class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
            :class="statusFilter === tab.value ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            {{ tab.label }}
          </button>
        </div>

        <AdminSelect
          v-model="channelFilter"
          :options="channelOptions"
          variant="pill"
          aria-label="按频道筛选"
          @change="loadArticles({ silent: true })"
        />

        <AdminSelect
          v-model="sortBy"
          :options="sortOptions"
          variant="pill"
          aria-label="排序方式"
          @change="loadArticles({ silent: true })"
        />
      </div>

      <div class="google-search-pill px-4 py-1.5 flex items-center gap-2 lg:w-72">
        <svg class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input
          v-model="queryText"
          type="text"
          placeholder="实时搜索标题或 slug..."
          class="flex-1 bg-transparent text-xs outline-none text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
        />
        <button v-if="queryText" type="button" @click="queryText = ''" class="text-xs text-txt-muted hover:text-txt cursor-pointer">✕</button>
      </div>
    </div>

    <!-- Articles List -->
    <div v-if="loading" class="space-y-3">
      <div v-for="i in 4" :key="i" class="tonal-card p-5 h-24 animate-pulse"></div>
    </div>

    <div v-else-if="articles.length" class="space-y-3">
      <div
        v-for="a in articles"
        :key="a.id"
        class="tonal-card p-5 flex flex-col md:flex-row md:items-center justify-between gap-4 hover:border-txt/20 dark:hover:border-txt-dark/20"
      >
        <div class="min-w-0 flex-1">
          <div class="flex flex-wrap items-center gap-2 mb-1.5">
            <span
              class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[10px] font-semibold font-mono"
              :class="a.isPublished ? 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400' : 'bg-amber-500/10 text-amber-600 dark:text-amber-400'"
            >
              <span class="w-1.5 h-1.5 rounded-full" :class="a.isPublished ? 'bg-emerald-500' : 'bg-amber-500'"></span>
              {{ a.isPublished ? '已发布' : '草稿' }}
            </span>
            <span
              v-if="a.isPinned"
              class="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]"
            >
              置顶
            </span>
            <span class="px-2 py-0.5 rounded-md text-[10px] font-mono bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary">
              {{ a.channel === 'algo' ? '算法' : '开发调优' }}
            </span>
            <span class="px-2 py-0.5 rounded-md text-[10px] font-mono bg-black/[0.03] dark:bg-white/[0.04] text-txt-muted dark:text-txt-dark-muted">
              {{ a.source === 'notion' ? 'Notion' : '本地' }}
            </span>
            <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">
              /{{ a.slug }}
            </span>
          </div>

          <NuxtLink :to="`/admin/editor/${a.id}`" class="font-sans text-lg font-bold text-txt dark:text-txt-dark hover:opacity-75 transition-opacity block truncate">
            {{ a.title }}
          </NuxtLink>

          <div class="flex flex-wrap items-center gap-x-4 gap-y-1 mt-2 text-xs text-txt-muted dark:text-txt-dark-muted font-mono">
            <span>{{ formatDate(a.updatedAt || a.createdAt) }}</span>
            <span>{{ a.wordCount || 0 }} 字</span>
            <span class="inline-flex items-center gap-1 text-txt-secondary dark:text-txt-dark-secondary" title="阅读量">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg>
              {{ a.viewCount || 0 }}
            </span>
            <span class="inline-flex items-center gap-1 text-txt-secondary dark:text-txt-dark-secondary" title="点赞数">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1-1.1a5.5 5.5 0 0 0-7.8 7.8l1 1.1L12 21l7.8-7.5 1-1.1a5.5 5.5 0 0 0 0-7.8Z"/></svg>
              {{ a.likesCount || 0 }}
            </span>
            <span class="inline-flex items-center gap-1 text-txt-secondary dark:text-txt-dark-secondary" title="评论数">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              {{ a.commentCount || 0 }}
            </span>
            <template v-if="a.tags?.length">
              <span class="truncate max-w-xs">{{ a.tags.map(t => `#${t}`).join(' ') }}</span>
            </template>
          </div>
        </div>

        <!-- Actions -->
        <div class="flex flex-wrap items-center gap-2 shrink-0">
          <button
            type="button"
            :disabled="isRowPending(a.id)"
            @click="togglePin(a)"
            class="px-3 py-1.5 rounded-xl border border-border/80 dark:border-border-dark/80 text-xs font-medium hover:border-txt/30 dark:hover:border-txt-dark/30 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {{ a.isPinned ? '取消置顶' : '置顶' }}
          </button>

          <button
            type="button"
            :disabled="isRowPending(a.id)"
            @click="togglePublish(a)"
            class="px-3 py-1.5 rounded-xl border border-border/80 dark:border-border-dark/80 text-xs font-medium hover:border-txt/30 dark:hover:border-txt-dark/30 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {{ a.isPublished ? '转草稿' : '发布' }}
          </button>

          <NuxtLink
            v-if="a.isPublished"
            :to="`/article/${a.slug}`"
            target="_blank"
            class="px-3 py-1.5 rounded-xl border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:border-txt/30 dark:hover:border-txt-dark/30 apple-spring-fast"
          >
            预览
          </NuxtLink>

          <NuxtLink
            :to="`/admin/editor/${a.id}`"
            class="px-3.5 py-1.5 rounded-xl bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast"
          >
            编辑
          </NuxtLink>

          <button
            type="button"
            :disabled="isRowPending(a.id)"
            @click="pendingDelete = a"
            class="px-3 py-1.5 rounded-xl text-xs font-medium text-red-500 hover:bg-red-500/10 apple-spring-fast cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
          >
            删除
          </button>
        </div>
      </div>
    </div>

    <div v-else class="tonal-card p-12 text-center">
      <p class="font-sans text-lg text-txt-secondary dark:text-txt-dark-secondary mb-4">暂无符合条件的文章</p>
      <NuxtLink to="/admin/editor/new" class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90">
        开始写第一篇
      </NuxtLink>
    </div>

    <!-- Delete Confirmation Modal -->
    <Teleport to="body">
      <Transition name="modal-fade">
        <div v-if="pendingDelete" class="fixed inset-0 bg-black/50 backdrop-blur-sm z-[80] flex items-center justify-center p-4" @click.self="pendingDelete = null">
          <div class="w-full max-w-sm p-6 rounded-3xl bg-bg-elevated dark:bg-bg-dark-elevated border border-border/80 dark:border-border-dark/80 shadow-2xl text-center">
            <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mb-2">确认删除文章？</h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-6 leading-relaxed">
              将永久删除「{{ pendingDelete.title }}」及其对应的向量知识库索引，无法恢复。
            </p>
            <div class="flex gap-3">
              <button type="button" @click="pendingDelete = null" class="flex-1 py-2 rounded-xl border border-border dark:border-border-dark text-xs font-semibold cursor-pointer hover:bg-black/[0.03] dark:hover:bg-white/[0.05]">
                取消
              </button>
              <button type="button" @click="confirmDelete" class="flex-1 py-2 rounded-xl bg-red-500 hover:bg-red-600 text-white text-xs font-semibold cursor-pointer">
                确认删除
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const toast = useToast()
const articles = ref([])
const total = ref(0)
const loading = ref(true)
const statusFilter = ref('ALL')
const channelFilter = ref('ALL')
const sortBy = ref('updated')
const queryText = ref('')
const importing = ref(false)
const pendingDelete = ref(null)
const pendingIds = ref(new Set())
let searchTimer = null
let loadSeq = 0

function isRowPending(id) {
  return pendingIds.value.has(id)
}

function setRowPending(id, active) {
  const next = new Set(pendingIds.value)
  if (active) next.add(id)
  else next.delete(id)
  pendingIds.value = next
}

const statusTabs = [
  { label: '全部', value: 'ALL' },
  { label: '已发布', value: 'PUBLISHED' },
  { label: '草稿', value: 'DRAFT' }
]

const channelOptions = [
  { label: '全部频道', value: 'ALL' },
  { label: '开发调优', value: 'dev' },
  { label: '算法笔记', value: 'algo' }
]

const sortOptions = [
  { label: '最近更新', value: 'updated' },
  { label: '阅读最多', value: 'views' },
  { label: '点赞最多', value: 'likes' }
]

const sumViews = computed(() => articles.value.reduce((acc, a) => acc + (a.viewCount || 0), 0))
const sumLikes = computed(() => articles.value.reduce((acc, a) => acc + (a.likesCount || 0), 0))

watch(queryText, () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    loadArticles({ silent: true })
  }, 300)
})

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
})

onMounted(async () => {
  if (await ensureAuth()) {
    await loadArticles()
  }
})

async function loadArticles({ silent = false } = {}) {
  const seq = ++loadSeq
  if (!silent) loading.value = true
  try {
    const params = new URLSearchParams({ page: '1', size: '100', sort: sortBy.value })
    if (statusFilter.value !== 'ALL') params.set('status', statusFilter.value)
    if (channelFilter.value !== 'ALL') params.set('channel', channelFilter.value)
    if (queryText.value.trim()) params.set('q', queryText.value.trim())
    const res = await adminFetch(`/admin/articles?${params.toString()}`)
    if (seq !== loadSeq) return
    articles.value = res.articles || []
    total.value = res.total ?? articles.value.length
  } catch (e) {
    if (seq !== loadSeq) return
    console.error('Load admin articles failed', e)
  } finally {
    if (seq === loadSeq) loading.value = false
  }
}

async function togglePublish(article) {
  if (isRowPending(article.id)) return
  const prev = article.isPublished
  article.isPublished = !prev
  setRowPending(article.id, true)
  try {
    await adminFetch(`/admin/articles/${article.id}/publish`, { method: 'PATCH' })
    toast.success(article.isPublished ? '文章已发布' : '已转为草稿')
    await loadArticles({ silent: true })
  } catch (e) {
    article.isPublished = prev
    toast.error(e?.data?.error || '切换发布状态失败')
  } finally {
    setRowPending(article.id, false)
  }
}

async function togglePin(article) {
  if (isRowPending(article.id)) return
  const prev = article.isPinned
  article.isPinned = !prev
  setRowPending(article.id, true)
  try {
    await adminFetch(`/admin/articles/${article.id}/pin`, { method: 'PATCH' })
    toast.success(article.isPinned ? '已置顶文章' : '已取消置顶')
    await loadArticles({ silent: true })
  } catch (e) {
    article.isPinned = prev
    toast.error(e?.data?.error || '置顶操作失败')
  } finally {
    setRowPending(article.id, false)
  }
}

async function confirmDelete() {
  if (!pendingDelete.value) return
  const target = pendingDelete.value
  pendingDelete.value = null
  const prevArticles = [...articles.value]
  const prevTotal = total.value
  articles.value = articles.value.filter(a => a.id !== target.id)
  total.value = Math.max(0, total.value - 1)
  try {
    await adminFetch(`/admin/articles/${target.id}`, { method: 'DELETE' })
    toast.success('文章已删除')
    await loadArticles({ silent: true })
  } catch (e) {
    articles.value = prevArticles
    total.value = prevTotal
    toast.error(e?.data?.error || '删除失败')
  }
}

async function importFromNotion() {
  importing.value = true
  try {
    const res = await adminFetch('/admin/import/notion', { method: 'POST' })
    toast.success(`Notion 导入完成：新增 ${res.created || 0}，更新 ${res.updated || 0}，跳过 ${res.skipped || 0}`, 4200)
    await loadArticles({ silent: true })
  } catch (e) {
    toast.error(e?.data?.error || 'Notion 导入失败，请检查配置')
  } finally {
    importing.value = false
  }
}

function formatDate(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')}`
}
</script>

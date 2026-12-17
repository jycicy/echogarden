<template>
  <div class="max-w-3xl mx-auto px-4 sm:px-6 pt-6 pb-24">
    <!-- Header -->
    <header class="mb-8 animate-fade-in-up">
      <div class="flex items-center justify-between gap-4">
        <div class="min-w-0">
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-3 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark border border-accent/20 dark:border-accent-dark/25">
            <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark"></span>
            <span>GUESTBOOK · 留言墙</span>
          </div>
          <h1 class="font-sans text-3.5xl font-bold text-txt dark:text-txt-dark">留言板</h1>
          <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary mt-1.5">
            欢迎来花园串门，留下你的想法、问题或者一句问候（共 {{ totalAll }} 条回声）。
          </p>
        </div>

        <NuxtLink to="/moments" class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast shrink-0">
          ← 去谈天说地
        </NuxtLink>
      </div>
    </header>

    <!-- Message Composer Card -->
    <div v-if="isAuthenticated" class="tonal-card p-4 sm:p-6 mb-10 animate-fade-in-up">
      <form @submit.prevent="submitMessage(null)">
        <div class="flex items-center gap-2.5 mb-3 text-xs">
          <img :src="user?.avatarUrl || '/avatar.jpg'" class="w-7 h-7 rounded-full object-cover ring-1 ring-accent/30 shrink-0" />
          <span class="font-semibold text-txt dark:text-txt-dark truncate max-w-[10rem] sm:max-w-none" :title="user?.displayName">{{ user?.displayName }}</span>
          <span class="font-mono text-[10px] text-accent dark:text-accent-dark bg-accent/10 px-2 py-0.5 rounded-full shrink-0">已登录身份</span>
        </div>

        <textarea
          v-model="newContent"
          rows="3"
          required
          maxlength="1000"
          placeholder="写下你的留言..."
          class="w-full px-4 py-3 rounded-2xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark resize-none mb-3"
        ></textarea>

        <div class="flex items-center justify-between">
          <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">{{ newContent.length }}/1000 · 友善交流，欢迎常来</span>
          <button
            type="submit"
            :disabled="submitting || !newContent.trim()"
            class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm disabled:opacity-50 cursor-pointer"
          >
            {{ submitting ? '发送中...' : '贴上留言' }}
          </button>
        </div>
      </form>
    </div>

    <div v-else class="tonal-card p-4 sm:p-6 mb-10 animate-fade-in-up flex flex-col sm:flex-row sm:items-center justify-between gap-3">
      <div>
        <p class="text-sm font-medium text-txt dark:text-txt-dark">登录后留言</p>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-0.5">游客可以浏览全部留言，发表留言和回复需要登录。</p>
      </div>
      <button
        type="button"
        @click="openAuthModal('login')"
        class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm shrink-0 cursor-pointer"
      >
        登录 / 注册
      </button>
    </div>

    <p v-if="actionError" class="mb-6 text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2 [overflow-wrap:anywhere]">
      {{ actionError }}
    </p>

    <!-- Message List -->
    <div v-if="loadError && messages.length" class="mb-5 flex flex-wrap items-center justify-between gap-2 text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2">
      <span class="[overflow-wrap:anywhere]">{{ loadError }}</span>
      <button type="button" :disabled="pending" class="shrink-0 font-semibold hover:underline disabled:opacity-50 cursor-pointer" @click="refresh()">
        {{ pending ? '加载中…' : '重试' }}
      </button>
    </div>
    <div v-if="messages.length" class="space-y-5">
      <div v-for="msg in messages" :key="msg.id" class="tonal-card p-4 sm:p-6 animate-fade-in-up">
        <div class="flex items-start justify-between gap-3 mb-2.5">
          <div class="flex items-center gap-3 min-w-0">
            <img
              v-if="msg.authorAvatar"
              :src="msg.authorAvatar"
              class="w-9 h-9 rounded-full object-cover ring-1 ring-accent/25 shrink-0"
            />
            <div v-else class="w-9 h-9 rounded-full bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark flex items-center justify-center font-sans font-bold text-sm shrink-0">
              {{ (msg.authorName || 'G').charAt(0).toUpperCase() }}
            </div>

            <div class="min-w-0">
              <div class="flex items-center gap-2 min-w-0">
                <span class="text-sm font-semibold text-txt dark:text-txt-dark truncate max-w-[8rem] sm:max-w-[14rem]" :title="msg.authorName">{{ msg.authorName }}</span>
                <span v-if="msg.isAdmin" class="px-2 py-0.5 rounded-full text-[10px] font-mono bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark font-semibold shrink-0">园丁</span>
              </div>
              <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">{{ formatTime(msg.createdAt) }}</span>
            </div>
          </div>

          <div class="flex items-center gap-3 text-xs shrink-0">
            <button
              @click="toggleLike(msg)"
              :disabled="likePending.has(msg.id)"
              class="inline-flex items-center gap-1 hover:text-accent cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
              :class="msg.likedByMe ? 'text-accent dark:text-accent-dark' : 'text-txt-muted'"
              :aria-pressed="Boolean(msg.likedByMe)"
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" :fill="msg.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
              <span class="font-mono">{{ msg.likesCount || 0 }}</span>
            </button>
            <button @click="startReply(msg)" class="text-txt-secondary dark:text-txt-dark-secondary hover:text-accent cursor-pointer">
              回复
            </button>
            <button
              v-if="isAdmin || (user && msg.userId === user.id)"
              @click="deleteMessage(msg)"
              :disabled="deletePending.has(msg.id)"
              class="text-txt-muted hover:text-red-500 cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {{ deletePending.has(msg.id) ? '删除中…' : '删除' }}
            </button>
          </div>
        </div>

        <p class="text-sm leading-relaxed text-txt dark:text-txt-dark whitespace-pre-wrap [overflow-wrap:anywhere] sm:pl-12">
          {{ msg.content }}
        </p>

        <!-- Replies -->
        <div v-if="msg.replies?.length || replyingTo === msg.id" class="mt-4 sm:pl-12 space-y-2.5">
          <div v-for="r in msg.replies" :key="r.id" class="p-3.5 rounded-2xl bg-black/[0.025] dark:bg-white/[0.03] border border-border/40 dark:border-border-dark/40">
            <div class="flex items-center justify-between gap-2 text-xs mb-1">
              <div class="flex items-center gap-1.5 min-w-0">
                <span class="font-semibold text-txt dark:text-txt-dark truncate max-w-[8rem] sm:max-w-[12rem]" :title="r.authorName">{{ r.authorName }}</span>
                <span v-if="r.isAdmin" class="px-1.5 py-0.2 rounded text-[9px] font-mono bg-accent/15 text-accent dark:text-accent-dark font-semibold">园丁</span>
              </div>
              <div class="flex items-center gap-2 shrink-0">
                <button
                  @click="toggleLike(r)"
                  :disabled="likePending.has(r.id)"
                  class="inline-flex items-center gap-0.5 text-[10px] hover:text-accent dark:hover:text-accent-dark cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                  :class="r.likedByMe ? 'text-accent dark:text-accent-dark' : 'text-txt-muted'"
                >
                  <svg class="w-3 h-3" viewBox="0 0 24 24" :fill="r.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
                  <span class="font-mono">{{ r.likesCount || 0 }}</span>
                </button>
                <span class="text-[10px] font-mono text-txt-muted">{{ formatTime(r.createdAt) }}</span>
                <button v-if="isAdmin || (user && r.userId === user.id)" @click="deleteMessage(r)" :disabled="deletePending.has(r.id)" class="text-[10px] text-txt-muted hover:text-red-500 cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed">{{ deletePending.has(r.id) ? '删除中…' : '删' }}</button>
              </div>
            </div>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary leading-relaxed whitespace-pre-wrap [overflow-wrap:anywhere]">{{ r.content }}</p>
          </div>

          <!-- Reply input -->
          <form v-if="replyingTo === msg.id && isAuthenticated" @submit.prevent="submitMessage(msg.id)" class="flex flex-col sm:flex-row gap-2 pt-1">
            <input
              v-model="replyContent"
              type="text"
              required
              maxlength="1000"
              :placeholder="`回复 ${msg.authorName}...`"
              class="flex-1 min-w-0 px-3.5 py-2 rounded-xl text-xs bg-bg dark:bg-bg-dark border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"
            />
            <button type="submit" :disabled="replySubmitting || !replyContent.trim()" class="px-4 py-2 rounded-xl bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 cursor-pointer shrink-0 disabled:opacity-50 disabled:cursor-not-allowed">
              {{ replySubmitting ? '发送中…' : '发送' }}
            </button>
          </form>
        </div>
      </div>
    </div>

    <div v-else-if="loadError" class="tonal-card p-10 sm:p-14 text-center">
      <p class="text-sm text-red-500 mb-3 [overflow-wrap:anywhere]">{{ loadError }}</p>
      <button
        type="button"
        :disabled="pending"
        class="px-4 py-1.5 rounded-full border border-border/70 dark:border-border-dark/70 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast disabled:opacity-50 cursor-pointer"
        @click="refresh()"
      >
        {{ pending ? '加载中…' : '重新加载留言' }}
      </button>
    </div>

    <div v-else class="tonal-card p-10 sm:p-14 text-center">
      <p class="font-sans text-lg text-txt-secondary dark:text-txt-dark-secondary">还没有留言，来抢个沙发吧！</p>
    </div>

    <!-- Pagination -->
    <PaginationBar
      :current-page="currentPage"
      :total-pages="totalPages"
      :total-items="total"
      item-label="条主留言"
      @change="goToPage"
    />
  </div>
</template>

<script setup>
const PAGE_SIZE = 12

const route = useRoute()
const router = useRouter()
const { user, isAuthenticated, isAdmin, openAuthModal, authFetch } = useAuth()

function parsePage(val) {
  const n = Number.parseInt(String(val || '1'), 10)
  return Number.isFinite(n) && n >= 1 ? n : 1
}

const currentPage = ref(parsePage(route.query.page))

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

// Load failure is tracked separately from "no messages yet"; on a failed
// refresh the previously loaded list stays on screen with a retry option.
const loadError = useState('guestbook-load-error', () => '')
let lastGood = null

const { data: guestbookData, pending, refresh } = await useAsyncData(
  () => `guestbook-list-${currentPage.value}`,
  async () => {
    try {
      const res = await authFetch(`/guestbook?page=${currentPage.value}&size=${PAGE_SIZE}`)
      loadError.value = ''
      lastGood = res
      return res
    } catch (e) {
      loadError.value = getErrorMessage(e, '留言加载失败，请稍后重试')
      return lastGood || { items: [], total: 0, totalAll: 0, pages: 1, current: 1 }
    }
  },
  { watch: [currentPage] }
)

// Refresh likedByMe / delete buttons whenever the account identity
// changes (login, logout, or switching to a different account).
watch(() => user.value?.id ?? null, () => refresh())

const messages = computed(() => guestbookData.value?.items || [])
const total = computed(() => Number(guestbookData.value?.total ?? messages.value.length))
const totalAll = computed(() => guestbookData.value?.totalAll || 0)
const totalPages = computed(() => Math.max(1, Number(guestbookData.value?.pages || 1)))

function goToPage(page) {
  if (page === currentPage.value) return
  currentPage.value = page
  syncPageQuery(page)
  if (import.meta.client) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

const newContent = ref('')
const submitting = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')
const replySubmitting = ref(false)
const actionError = ref('')
const likePending = reactive(new Set())
const deletePending = reactive(new Set())

async function submitMessage(parentId) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  if (parentId ? replySubmitting.value : submitting.value) return
  const text = parentId ? replyContent.value : newContent.value
  if (!text.trim()) return
  if (parentId) replySubmitting.value = true
  else submitting.value = true
  actionError.value = ''
  try {
    await authFetch('/guestbook', {
      method: 'POST',
      body: { parentId, content: text.trim() }
    })
    if (parentId) {
      replyContent.value = ''
      replyingTo.value = null
      await refresh()
    } else {
      newContent.value = ''
      if (currentPage.value !== 1) {
        currentPage.value = 1
        syncPageQuery(1)
      } else {
        await refresh()
      }
    }
  } catch (e) {
    actionError.value = getErrorStatus(e) === 401
      ? '登录后即可留言'
      : getErrorMessage(e, '发送失败，请稍后重试')
  } finally {
    submitting.value = false
    replySubmitting.value = false
  }
}

function startReply(msg) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  replyingTo.value = replyingTo.value === msg.id ? null : msg.id
  replyContent.value = ''
}

async function toggleLike(msg) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  if (likePending.has(msg.id)) return
  likePending.add(msg.id)
  try {
    const res = await authFetch(`/guestbook/${msg.id}/like`, { method: 'POST' })
    msg.likedByMe = res.liked
    msg.likesCount = res.likesCount
  } catch (e) {
    actionError.value = getErrorStatus(e) === 401
      ? '登录后即可点赞'
      : getErrorMessage(e, '点赞失败，请稍后重试')
  } finally {
    likePending.delete(msg.id)
  }
}

async function deleteMessage(msg) {
  if (deletePending.has(msg.id)) return
  if (!window.confirm('确定要删除这条留言吗？删除后无法恢复。')) return
  deletePending.add(msg.id)
  actionError.value = ''
  try {
    const isRoot = messages.value.some(m => m.id === msg.id)
    await authFetch(`/guestbook/${msg.id}`, { method: 'DELETE' })
    if (isRoot && messages.value.length <= 1 && currentPage.value > 1) {
      const prev = currentPage.value - 1
      currentPage.value = prev
      syncPageQuery(prev)
    } else {
      await refresh()
    }
  } catch (e) {
    actionError.value = getErrorStatus(e) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(e, '删除失败，请稍后重试')
  } finally {
    deletePending.delete(msg.id)
  }
}

function formatTime(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')} ${String(dt.getHours()).padStart(2, '0')}:${String(dt.getMinutes()).padStart(2, '0')}`
}
</script>

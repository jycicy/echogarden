<template>
  <div class="max-w-3xl mx-auto px-4 sm:px-6 pt-6 pb-24">
    <!-- Header -->
    <header class="mb-8 animate-fade-in-up">
      <div class="flex items-center justify-between gap-4">
        <div class="min-w-0">
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-3 bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.09]">
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
            <span>MOMENTS · 谈天说地</span>
          </div>
          <h1 class="font-sans text-3.5xl font-bold text-txt dark:text-txt-dark">谈天说地</h1>
          <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary mt-1.5">
            不适合写成长文的灵光一现、日常吐槽与生活碎片。
          </p>
        </div>

        <NuxtLink to="/guestbook" class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast shrink-0">
          去留言板 →
        </NuxtLink>
      </div>
    </header>

    <!-- Admin Quick Composer -->
    <div v-if="isAdmin" class="tonal-card p-5 sm:p-6 mb-8 animate-fade-in-up">
      <textarea
        v-model="draft.content"
        rows="3"
        placeholder="记下一段此刻的思考或日常..."
        class="w-full bg-transparent text-sm text-txt dark:text-txt-dark outline-none resize-none placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted mb-3"
      ></textarea>

      <!-- Uploaded Image Thumbnails -->
      <div v-if="draft.images.length" class="flex flex-wrap gap-2 mb-3">
        <div v-for="(img, idx) in draft.images" :key="idx" class="relative w-20 h-20 rounded-xl overflow-hidden border border-border dark:border-border-dark group">
          <img :src="img" class="w-full h-full object-cover" />
          <button @click="draft.images.splice(idx, 1)" class="absolute top-1 right-1 w-5 h-5 rounded-full bg-black/60 text-white text-[10px] flex items-center justify-center cursor-pointer">✕</button>
        </div>
      </div>

      <div class="pt-3 border-t border-border/40 dark:border-border-dark/40 flex flex-wrap items-center justify-between gap-3">
        <div class="flex flex-wrap items-center gap-2">
          <label class="px-3 py-1 rounded-full bg-black/[0.04] dark:bg-white/[0.06] text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-accent cursor-pointer flex items-center gap-1.5">
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
            <span>{{ uploading ? '上传中...' : '配图' }}</span>
            <input type="file" accept="image/*" multiple class="hidden" @change="uploadMomentImages" />
          </label>
          <input
            v-model="draft.mood"
            type="text"
            placeholder="心情/标签 (如: 深夜编码)"
            class="px-3 py-1 rounded-full text-xs bg-black/[0.03] dark:bg-white/[0.05] text-txt dark:text-txt-dark outline-none w-full min-w-0 sm:w-36"
          />
          <label class="inline-flex items-center gap-1 text-xs text-txt-muted cursor-pointer">
            <input type="checkbox" v-model="draft.isPinned" class="accent-accent" />
            <span>置顶</span>
          </label>
        </div>

        <button
          @click="publishMoment"
          :disabled="publishing || !draft.content.trim()"
          class="px-5 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast disabled:opacity-50 cursor-pointer"
        >
          {{ publishing ? '发布中...' : '发布动态' }}
        </button>
      </div>
    </div>

    <!-- Moments Timeline -->
    <div v-if="loadError && moments.length" class="mb-5 flex flex-wrap items-center justify-between gap-2 text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2">
      <span class="[overflow-wrap:anywhere]">{{ loadError }}</span>
      <button type="button" :disabled="pending" class="shrink-0 font-semibold hover:underline disabled:opacity-50 cursor-pointer" @click="refresh()">
        {{ pending ? '加载中…' : '重试' }}
      </button>
    </div>
    <!-- Loading Skeleton -->
    <div v-if="pending && !moments.length" class="space-y-6">
      <div v-for="i in 3" :key="i" class="tonal-card p-5 sm:p-6 animate-pulse space-y-4">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-full bg-border/40 dark:bg-border-dark/40"></div>
          <div class="space-y-1.5 flex-1">
            <div class="h-3.5 w-28 rounded bg-border/40 dark:bg-border-dark/40"></div>
            <div class="h-2.5 w-20 rounded bg-border/30 dark:bg-border-dark/30"></div>
          </div>
        </div>
        <div class="h-4 w-full rounded bg-border/35 dark:bg-border-dark/35"></div>
        <div class="h-4 w-4/5 rounded bg-border/30 dark:bg-border-dark/30"></div>
      </div>
    </div>

    <div v-else-if="moments.length" class="space-y-6" :class="{ 'opacity-65 transition-opacity duration-200': pending }">
      <article v-for="m in moments" :key="m.id" class="tonal-card p-4 sm:p-6 animate-fade-in-up">
        <div class="flex items-start justify-between gap-3 mb-3.5">
          <div class="flex items-center gap-3 min-w-0">
            <img
              :src="m.authorAvatar || '/avatar.jpg'"
              :alt="m.authorName"
              class="w-10 h-10 rounded-full object-cover ring-1 ring-black/10 dark:ring-white/15 shrink-0"
              :class="{ 'pixel-crisp': m.authorAvatar?.startsWith('/avatars/pixel-') }"
            />
            <div class="min-w-0">
              <div class="flex items-center gap-2 min-w-0">
                <span class="text-sm font-semibold text-txt dark:text-txt-dark truncate max-w-[8rem] sm:max-w-[14rem]" :title="m.authorName">{{ m.authorName }}</span>
                <span v-if="m.isPinned" class="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shrink-0">置顶</span>
                <span v-if="m.mood" class="px-2 py-0.5 rounded-full text-[10px] font-mono bg-black/[0.04] dark:bg-white/[0.06] text-txt-secondary dark:text-txt-dark-secondary truncate max-w-[7rem] sm:max-w-[12rem]" :title="m.mood">{{ m.mood }}</span>
              </div>
              <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">{{ formatTime(m.createdAt) }}</span>
            </div>
          </div>

          <button
            v-if="isAdmin"
            @click="deleteMoment(m)"
            :disabled="deletePending.has(`moment-${m.id}`)"
            class="text-xs text-txt-muted hover:text-red-500 cursor-pointer shrink-0 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {{ deletePending.has(`moment-${m.id}`) ? '删除中…' : '删除' }}
          </button>
        </div>

        <p class="text-sm leading-relaxed text-txt dark:text-txt-dark whitespace-pre-wrap [overflow-wrap:anywhere] mb-4">
          {{ m.content }}
        </p>

        <!-- Images Grid -->
        <div
          v-if="m.images?.length"
          class="grid gap-2.5 mb-4"
          :class="m.images.length === 1 ? 'grid-cols-1 max-w-md' : 'grid-cols-2'"
        >
          <img
            v-for="(img, idx) in m.images"
            :key="idx"
            :src="img"
            class="rounded-2xl border border-border/50 dark:border-border-dark/50 w-full max-h-72 object-cover"
          />
        </div>

        <!-- Like & Comment Bar -->
        <div class="pt-3 border-t border-border/35 dark:border-border-dark/35 flex items-center justify-between text-xs text-txt-secondary dark:text-txt-dark-secondary">
          <div class="flex items-center gap-4">
            <button
              @click="toggleLikeMoment(m)"
              :disabled="likePending.has(`moment-${m.id}`)"
              class="inline-flex items-center gap-1.5 hover:text-accent dark:hover:text-accent-dark transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
              :class="m.likedByMe ? 'text-accent dark:text-accent-dark' : ''"
              :aria-pressed="Boolean(m.likedByMe)"
            >
              <svg class="w-4 h-4" viewBox="0 0 24 24" :fill="m.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
              <span class="font-mono">{{ m.likesCount || 0 }}</span>
            </button>
            <button @click="toggleCommentBox(m.id)" class="inline-flex items-center gap-1.5 hover:text-accent dark:hover:text-accent-dark transition-colors cursor-pointer">
              <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              <span class="font-mono">{{ m.comments?.length || 0 }}</span>
            </button>
          </div>
        </div>

        <!-- Comments List -->
        <div v-if="m.comments?.length || activeCommentId === m.id" class="mt-4 pt-3 border-t border-border/30 dark:border-border-dark/30 space-y-2.5">
          <div v-for="c in m.comments" :key="c.id" class="flex items-start justify-between gap-2 text-xs bg-black/[0.02] dark:bg-white/[0.03] px-3.5 py-2.5 rounded-xl">
            <div class="min-w-0 [overflow-wrap:anywhere]">
              <span class="font-semibold text-txt dark:text-txt-dark">{{ c.authorName }}</span>
              <span v-if="c.isAdmin" class="ml-1.5 px-1.5 py-0.2 rounded text-[9px] font-mono font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]">博主</span>
              <span class="text-txt-secondary dark:text-txt-dark-secondary ml-2 whitespace-pre-wrap">{{ c.content }}</span>
            </div>
            <div class="flex items-center gap-2 shrink-0">
              <button
                @click="toggleLikeComment(c)"
                :disabled="likePending.has(`comment-${c.id}`)"
                class="inline-flex items-center gap-0.5 text-[10px] hover:text-accent dark:hover:text-accent-dark cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                :class="c.likedByMe ? 'text-accent dark:text-accent-dark' : 'text-txt-muted'"
              >
                <svg class="w-3 h-3" viewBox="0 0 24 24" :fill="c.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
                <span class="font-mono">{{ c.likesCount || 0 }}</span>
              </button>
              <button
                v-if="canDeleteComment(c)"
                @click="deleteComment(c)"
                :disabled="deletePending.has(`comment-${c.id}`)"
                class="text-[10px] text-txt-muted hover:text-red-500 cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {{ deletePending.has(`comment-${c.id}`) ? '删除中…' : '删' }}
              </button>
            </div>
          </div>

          <form v-if="activeCommentId === m.id && isAuthenticated" @submit.prevent="submitComment(m.id)" class="flex flex-col sm:flex-row gap-2 pt-1">
            <input
              v-model="commentInput"
              type="text"
              required
              maxlength="1000"
              placeholder="说点什么..."
              class="flex-1 min-w-0 px-3 py-1.5 rounded-xl text-xs bg-bg dark:bg-bg-dark border border-border/70 dark:border-border-dark/70 outline-none focus:border-accent"
            />
            <button type="submit" :disabled="commentSubmitting || !commentInput.trim()" class="px-4 py-1.5 rounded-xl bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 disabled:opacity-50 cursor-pointer shrink-0">
              {{ commentSubmitting ? '发送中…' : '发送' }}
            </button>
          </form>
          <div v-else-if="activeCommentId === m.id" class="flex items-center justify-between gap-2 pt-1">
            <span class="text-[11px] text-txt-muted dark:text-txt-dark-muted">登录后才能评论和点赞</span>
            <button @click="openAuthModal('login')" class="text-xs font-medium text-accent dark:text-accent-dark hover:underline cursor-pointer">
              登录 / 注册 →
            </button>
          </div>
        </div>
      </article>
    </div>

    <div v-else-if="loadError" class="tonal-card p-10 sm:p-14 text-center">
      <p class="text-sm text-red-500 mb-3 [overflow-wrap:anywhere]">{{ loadError }}</p>
      <button
        type="button"
        :disabled="pending"
        class="px-4 py-1.5 rounded-full border border-border/70 dark:border-border-dark/70 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast disabled:opacity-50 cursor-pointer"
        @click="refresh()"
      >
        {{ pending ? '加载中…' : '重新加载动态' }}
      </button>
    </div>

    <div v-else class="tonal-card p-10 sm:p-14 text-center">
      <p class="font-sans text-lg text-txt-secondary dark:text-txt-dark-secondary">茶室还很安静，等待第一条日常碎片</p>
    </div>

    <!-- Pagination -->
    <PaginationBar
      :current-page="currentPage"
      :total-pages="totalPages"
      :total-items="total"
      item-label="条动态"
      @change="goToPage"
    />

    <!-- Custom Frosted-Glass Delete Confirmation Modal -->
    <Teleport to="body">
      <Transition name="pop-fade">
        <div
          v-if="pendingDelete"
          class="fixed inset-0 z-[110] flex items-center justify-center p-4 bg-black/35 backdrop-blur-xs"
          role="dialog"
          aria-modal="true"
          aria-labelledby="moment-delete-modal-title"
          @click.self="pendingDelete = null"
        >
          <div class="w-full max-w-sm rounded-3xl apple-glass p-6 shadow-2xl border border-white/60 dark:border-white/10">
            <h3 id="moment-delete-modal-title" class="font-sans text-base font-bold text-txt dark:text-txt-dark">
              {{ pendingDelete.type === 'moment' ? '确认删除这条动态？' : '确认删除这条评论？' }}
            </h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-2 leading-relaxed line-clamp-3">
              「{{ pendingDelete.target.content }}」
            </p>
            <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mt-2">
              删除后无法恢复{{ pendingDelete.type === 'moment' ? '，其下评论也会一并移除' : '' }}。
            </p>
            <div class="flex items-center justify-end gap-2.5 mt-6">
              <button
                type="button"
                @click="pendingDelete = null"
                class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
              >
                取消
              </button>
              <button
                type="button"
                @click="confirmPendingDelete"
                class="px-4 py-2 rounded-full bg-red-500 hover:bg-red-600 text-white text-xs font-semibold active:scale-95 transition-all cursor-pointer"
              >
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
useHead({ title: '谈天说地 | EchoGarden' })

const PAGE_SIZE = 10

const route = useRoute()
const router = useRouter()
const nuxtApp = useNuxtApp()
const { user, isAuthenticated, isAdmin, authFetch, openAuthModal } = useAuth()
const toast = useToast()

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

// Load failure is tracked separately from "no moments yet"; on a failed
// refresh the previously loaded list stays on screen with a retry option.
const loadError = useState('moments-load-error', () => '')
let lastGood = null

const { data: momentsData, pending, refresh } = await useAsyncData(
  () => `moments-list-${currentPage.value}`,
  async () => {
    try {
      const res = await authFetch(`/moments?page=${currentPage.value}&size=${PAGE_SIZE}`)
      loadError.value = ''
      lastGood = res
      return res
    } catch (e) {
      loadError.value = getErrorMessage(e, '动态加载失败，请稍后重试')
      return lastGood || { items: [], total: 0, pages: 1, current: 1 }
    }
  },
  {
    watch: [currentPage],
    lazy: true,
    default: () => nuxtApp.payload.data[`moments-list-${currentPage.value}`] ?? null
  }
)

// Refresh likedByMe / delete buttons whenever the account identity
// changes (login, logout, or switching to a different account).
watch(() => user.value?.id ?? null, () => refresh())

const moments = computed(() => momentsData.value?.items || [])
const total = computed(() => Number(momentsData.value?.total ?? moments.value.length))
const totalPages = computed(() => Math.max(1, Number(momentsData.value?.pages || 1)))

function goToPage(page) {
  if (page === currentPage.value) return
  currentPage.value = page
  syncPageQuery(page)
  if (import.meta.client) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

const draft = reactive({
  content: '',
  images: [],
  mood: '',
  isPinned: false
})
const uploading = ref(false)
const publishing = ref(false)

const activeCommentId = ref(null)
const commentInput = ref('')
const commentSubmitting = ref(false)
const likePending = reactive(new Set())
const deletePending = reactive(new Set())
const pendingDelete = ref(null)

function handleDeleteKeydown(e) {
  if (e.key === 'Escape' && pendingDelete.value) {
    pendingDelete.value = null
  }
}

onMounted(() => {
  if (import.meta.client) {
    window.addEventListener('keydown', handleDeleteKeydown)
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('keydown', handleDeleteKeydown)
  }
})

async function uploadMomentImages(e) {
  const files = Array.from(e.target?.files || [])
  if (!files.length) return
  uploading.value = true
  try {
    const targets = files.slice(0, 4 - draft.images.length)
    for (const f of targets) {
      const fd = new FormData()
      fd.append('file', f)
      const asset = await authFetch('/admin/media/upload', { method: 'POST', body: fd })
      draft.images.push(asset.url)
    }
    if (targets.length) {
      toast.success(`已上传 ${targets.length} 张配图`)
    }
  } catch (err) {
    toast.error(getErrorStatus(err) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(err, '图片上传失败，请稍后重试'))
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}

async function publishMoment() {
  if (!draft.content.trim() || publishing.value) return
  publishing.value = true
  try {
    await authFetch('/admin/moments', {
      method: 'POST',
      body: {
        content: draft.content,
        images: draft.images,
        mood: draft.mood,
        isPinned: draft.isPinned
      }
    })
    draft.content = ''
    draft.images = []
    draft.mood = ''
    draft.isPinned = false
    toast.success('动态已发布')
    if (currentPage.value !== 1) {
      currentPage.value = 1
      syncPageQuery(1)
    } else {
      await refresh()
    }
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(e, '发布失败，请稍后重试'))
  } finally {
    publishing.value = false
  }
}

function deleteMoment(m) {
  const key = `moment-${m.id}`
  if (deletePending.has(key)) return
  pendingDelete.value = { type: 'moment', target: m }
}

async function confirmPendingDelete() {
  const entry = pendingDelete.value
  if (!entry) return
  pendingDelete.value = null
  if (entry.type === 'moment') {
    await executeDeleteMoment(entry.target)
  } else {
    await executeDeleteComment(entry.target)
  }
}

async function executeDeleteMoment(m) {
  const key = `moment-${m.id}`
  if (deletePending.has(key)) return
  deletePending.add(key)
  try {
    await authFetch(`/admin/moments/${m.id}`, { method: 'DELETE' })
    toast.success('动态已删除')
    if (moments.value.length <= 1 && currentPage.value > 1) {
      const prev = currentPage.value - 1
      currentPage.value = prev
      syncPageQuery(prev)
    } else {
      await refresh()
    }
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(e, '删除失败，请稍后重试'))
  } finally {
    deletePending.delete(key)
  }
}

async function toggleLikeMoment(m) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  const key = `moment-${m.id}`
  if (likePending.has(key)) return
  likePending.add(key)
  try {
    const res = await authFetch(`/moments/${m.id}/like`, { method: 'POST' })
    m.likedByMe = res.liked
    m.likesCount = res.likesCount
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录后即可点赞'
      : getErrorMessage(e, '点赞失败，请稍后重试'))
  } finally {
    likePending.delete(key)
  }
}

async function toggleLikeComment(c) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  const key = `comment-${c.id}`
  if (likePending.has(key)) return
  likePending.add(key)
  try {
    const res = await authFetch(`/moments/comments/${c.id}/like`, { method: 'POST' })
    c.likedByMe = res.liked
    c.likesCount = res.likesCount
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录后即可点赞'
      : getErrorMessage(e, '点赞失败，请稍后重试'))
  } finally {
    likePending.delete(key)
  }
}

function canDeleteComment(c) {
  return isAdmin.value || (user.value && c.userId === user.value.id)
}

function toggleCommentBox(id) {
  activeCommentId.value = activeCommentId.value === id ? null : id
  commentInput.value = ''
}

async function submitComment(momentId) {
  if (!commentInput.value.trim() || commentSubmitting.value) return
  commentSubmitting.value = true
  try {
    await authFetch(`/moments/${momentId}/comments`, {
      method: 'POST',
      body: { content: commentInput.value.trim() }
    })
    commentInput.value = ''
    toast.success('评论已发送')
    await refresh()
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录后即可评论'
      : getErrorMessage(e, '发送失败，请稍后重试'))
  } finally {
    commentSubmitting.value = false
  }
}

function deleteComment(c) {
  const key = `comment-${c.id}`
  if (deletePending.has(key)) return
  pendingDelete.value = { type: 'comment', target: c }
}

async function executeDeleteComment(c) {
  const key = `comment-${c.id}`
  if (deletePending.has(key)) return
  deletePending.add(key)
  try {
    await authFetch(`/moments/comments/${c.id}`, { method: 'DELETE' })
    toast.success('评论已删除')
    await refresh()
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(e, '删除失败，请稍后重试'))
  } finally {
    deletePending.delete(key)
  }
}

function formatTime(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')} ${String(dt.getHours()).padStart(2, '0')}:${String(dt.getMinutes()).padStart(2, '0')}`
}
</script>

<style scoped>
.pop-fade-enter-active,
.pop-fade-leave-active {
  transition: all 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}

.pop-fade-enter-from,
.pop-fade-leave-to {
  opacity: 0;
  transform: translateY(4px) scale(0.97);
}
</style>

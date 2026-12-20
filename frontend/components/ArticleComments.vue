<template>
  <section class="mt-14 pt-8 border-t border-border/40 dark:border-border-dark/40">
    <div class="flex items-center justify-between gap-3 mb-5">
      <h2 class="text-base font-semibold text-txt dark:text-txt-dark tracking-tight">
        评论
        <span class="ml-1.5 text-xs font-mono font-normal text-txt-muted dark:text-txt-dark-muted">{{ total }}</span>
      </h2>
      <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">评论发表后直接显示</span>
    </div>

    <!-- Composer -->
    <div v-if="isAuthenticated" class="mb-7">
      <div class="flex items-start gap-3">
        <img
          :src="user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')"
          class="w-8 h-8 rounded-full object-cover ring-1 ring-black/10 dark:ring-white/15 shrink-0"
          :class="{ 'pixel-crisp': (user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')).startsWith('/avatars/pixel-') }"
          alt=""
        />
        <div class="flex-1 min-w-0">
          <textarea
            v-model="draft"
            rows="3"
            maxlength="1000"
            placeholder="写下你的想法，友善交流…"
            class="w-full px-4 py-3 rounded-2xl text-sm bg-bg-elevated/70 dark:bg-bg-dark-elevated/70 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark resize-none placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
            @keydown.ctrl.enter.prevent="submitComment(null)"
            @keydown.meta.enter.prevent="submitComment(null)"
          ></textarea>
          <div class="flex items-center justify-between mt-2">
            <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ draft.length }}/1000 · Ctrl/⌘ + Enter 发送
            </span>
            <button
              type="button"
              :disabled="submitting || !draft.trim()"
              class="px-4 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast disabled:opacity-50 cursor-pointer"
              @click="submitComment(null)"
            >
              {{ submitting ? '发送中…' : '发表评论' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Guest prompt -->
    <div v-else class="mb-7 p-5 rounded-2xl border border-border/60 dark:border-border-dark/60 bg-black/[0.02] dark:bg-white/[0.02] flex flex-col sm:flex-row sm:items-center justify-between gap-3">
      <div>
        <p class="text-sm font-medium text-txt dark:text-txt-dark">登录后参与评论</p>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-0.5">游客可以阅读全部评论，发表和回复需要登录。</p>
      </div>
      <button
        type="button"
        class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shrink-0 cursor-pointer"
        @click="openAuthModal('login')"
      >
        登录 / 注册
      </button>
    </div>

    <!-- Loading -->
    <div v-if="loading && !comments.length" class="space-y-3 py-4">
      <div class="h-16 rounded-2xl bg-border/25 dark:bg-border-dark/25 animate-pulse"></div>
      <div class="h-16 rounded-2xl bg-border/25 dark:bg-border-dark/25 animate-pulse"></div>
    </div>

    <!-- Load error (distinct from empty; old data is kept when present) -->
    <div v-else-if="loadError && !comments.length" class="py-10 text-center">
      <p class="text-sm text-red-500 mb-3 [overflow-wrap:anywhere]">{{ loadError }}</p>
      <button
        type="button"
        :disabled="loading"
        class="px-4 py-1.5 rounded-full border border-border/70 dark:border-border-dark/70 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast disabled:opacity-50 cursor-pointer"
        @click="retryLoad"
      >
        {{ loading ? '加载中…' : '重新加载评论' }}
      </button>
    </div>

    <!-- Empty -->
    <div v-else-if="!comments.length" class="py-10 text-center">
      <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary">还没有评论，来留下第一条回声吧。</p>
    </div>

    <!-- List -->
    <div v-else class="space-y-5">
      <div v-if="loadError" class="flex flex-wrap items-center justify-between gap-2 text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2">
        <span class="[overflow-wrap:anywhere]">{{ loadError }}</span>
        <button type="button" :disabled="loading" class="shrink-0 font-semibold hover:underline disabled:opacity-50 cursor-pointer" @click="retryLoad">
          {{ loading ? '加载中…' : '重试' }}
        </button>
      </div>
      <div v-for="c in comments" :key="c.id">
        <div class="flex items-start gap-3">
          <img
            v-if="c.authorAvatar"
            :src="c.authorAvatar"
            class="w-8 h-8 rounded-full object-cover ring-1 ring-border/60 dark:ring-border-dark/60 shrink-0"
            :class="{ 'pixel-crisp': c.authorAvatar.startsWith('/avatars/pixel-') }"
            alt=""
          />
          <div v-else class="w-8 h-8 rounded-full bg-black/[0.06] dark:bg-white/[0.09] text-txt dark:text-txt-dark flex items-center justify-center text-xs font-semibold shrink-0">
            {{ (c.authorName || 'U').charAt(0).toUpperCase() }}
          </div>

          <div class="flex-1 min-w-0">
            <div class="flex flex-wrap items-center gap-2 text-xs">
              <span class="font-semibold text-txt dark:text-txt-dark truncate max-w-[9rem] sm:max-w-[14rem]" :title="c.authorName">{{ c.authorName }}</span>
              <span v-if="c.isAdmin" class="px-1.5 py-0.5 rounded text-[9px] font-mono bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold">园丁</span>
              <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">{{ formatTime(c.createdAt) }}</span>
            </div>
            <p class="mt-1.5 text-sm leading-relaxed text-txt dark:text-txt-dark whitespace-pre-wrap [overflow-wrap:anywhere]">{{ c.content }}</p>

            <div class="mt-2 flex items-center gap-4 text-[11px] text-txt-muted dark:text-txt-dark-muted">
              <button
                type="button"
                :disabled="likePending.has(c.id)"
                class="inline-flex items-center gap-1 hover:text-accent dark:hover:text-accent-dark transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                :class="c.likedByMe ? 'text-accent dark:text-accent-dark' : ''"
                @click="toggleLike(c)"
              >
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" :fill="c.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
                  <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                </svg>
                <span class="font-mono">{{ c.likesCount || 0 }}</span>
              </button>
              <button
                type="button"
                class="hover:text-accent dark:hover:text-accent-dark transition-colors cursor-pointer"
                @click="startReply(c)"
              >
                回复
              </button>
              <button
                v-if="canDelete(c)"
                type="button"
                :disabled="deletePending.has(c.id)"
                class="hover:text-red-500 transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                @click="removeComment(c)"
              >
                {{ deletePending.has(c.id) ? '删除中…' : '删除' }}
              </button>
            </div>

            <!-- Reply composer -->
            <form
              v-if="replyTo === c.id"
              class="mt-3 flex flex-col sm:flex-row gap-2"
              @submit.prevent="submitComment(c.id)"
            >
              <input
                v-model="replyDraft"
                type="text"
                maxlength="1000"
                required
                :placeholder="`回复 ${c.authorName}…`"
                class="flex-1 min-w-0 px-3.5 py-2 rounded-xl text-xs bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
              <button
                type="submit"
                :disabled="replySubmitting || !replyDraft.trim()"
                class="px-4 py-2 rounded-xl bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 disabled:opacity-50 cursor-pointer shrink-0"
              >
                {{ replySubmitting ? '发送中…' : '发送' }}
              </button>
            </form>

            <!-- Replies -->
            <div v-if="c.replies?.length" class="mt-4 space-y-3 border-l border-border/50 dark:border-border-dark/50 pl-4">
              <div v-for="r in c.replies" :key="r.id" class="flex items-start gap-2.5">
                <img
                  v-if="r.authorAvatar"
                  :src="r.authorAvatar"
                  class="w-6 h-6 rounded-full object-cover shrink-0"
                  :class="{ 'pixel-crisp': r.authorAvatar.startsWith('/avatars/pixel-') }"
                  alt=""
                />
                <div v-else class="w-6 h-6 rounded-full bg-black/[0.06] dark:bg-white/[0.09] text-txt dark:text-txt-dark flex items-center justify-center text-[10px] font-semibold shrink-0">
                  {{ (r.authorName || 'U').charAt(0).toUpperCase() }}
                </div>
                <div class="min-w-0 flex-1">
                  <div class="flex flex-wrap items-center gap-2 text-[11px]">
                    <span class="font-semibold text-txt dark:text-txt-dark truncate max-w-[8rem] sm:max-w-[12rem]" :title="r.authorName">{{ r.authorName }}</span>
                    <span v-if="r.isAdmin" class="px-1.5 py-0.2 rounded text-[9px] font-mono bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold">园丁</span>
                    <span class="font-mono text-txt-muted dark:text-txt-dark-muted">{{ formatTime(r.createdAt) }}</span>
                    <button
                      type="button"
                      :disabled="likePending.has(r.id)"
                      class="inline-flex items-center gap-0.5 hover:text-accent dark:hover:text-accent-dark cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                      :class="r.likedByMe ? 'text-accent dark:text-accent-dark' : 'text-txt-muted'"
                      @click="toggleLike(r)"
                    >
                      <svg class="w-3 h-3" viewBox="0 0 24 24" :fill="r.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
                        <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                      </svg>
                      <span class="font-mono">{{ r.likesCount || 0 }}</span>
                    </button>
                    <button
                      v-if="canDelete(r)"
                      type="button"
                      :disabled="deletePending.has(r.id)"
                      class="text-txt-muted hover:text-red-500 cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                      @click="removeComment(r)"
                    >
                      {{ deletePending.has(r.id) ? '删除中…' : '删除' }}
                    </button>
                  </div>
                  <p class="mt-1 text-sm leading-relaxed text-txt-secondary dark:text-txt-dark-secondary whitespace-pre-wrap [overflow-wrap:anywhere]">{{ r.content }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="page < pages" class="pt-2 text-center">
        <button
          type="button"
          :disabled="loading"
          class="px-4 py-1.5 rounded-full border border-border/70 dark:border-border-dark/70 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast disabled:opacity-50 cursor-pointer"
          @click="loadMore"
        >
          {{ loading ? '加载中…' : '加载更多评论' }}
        </button>
      </div>
    </div>

    <!-- Custom Frosted-Glass Delete Confirmation Modal -->
    <Teleport to="body">
      <Transition name="pop-fade">
        <div
          v-if="pendingDelete"
          class="fixed inset-0 z-[110] flex items-center justify-center p-4 bg-black/35 backdrop-blur-xs"
          role="dialog"
          aria-modal="true"
          aria-labelledby="comment-delete-modal-title"
          @click.self="pendingDelete = null"
        >
          <div class="w-full max-w-sm rounded-3xl apple-glass p-6 shadow-2xl border border-white/60 dark:border-white/10">
            <h3 id="comment-delete-modal-title" class="font-sans text-base font-bold text-txt dark:text-txt-dark">
              确认删除这条评论？
            </h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-2 leading-relaxed line-clamp-3">
              「{{ pendingDelete.content }}」
            </p>
            <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mt-2">
              删除后无法恢复{{ pendingDelete.parentId ? '' : '，其下回复也会一并移除' }}。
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
                @click="confirmDeleteComment"
                class="px-4 py-2 rounded-full bg-red-500 hover:bg-red-600 text-white text-xs font-semibold active:scale-95 transition-all cursor-pointer"
              >
                确认删除
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </section>
</template>

<script setup lang="ts">
const props = defineProps<{ slug: string; articleId?: number }>()

const { user, isAuthenticated, isAdmin, openAuthModal, authFetch } = useAuth()
const toast = useToast()

const comments = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pages = ref(0)
const loading = ref(false)
/** Load failure, kept separate from the empty state. */
const loadError = ref('')

const draft = ref('')
const submitting = ref(false)
const replyTo = ref<number | null>(null)
const replyDraft = ref('')
const replySubmitting = ref(false)
const likePending = reactive(new Set<number>())
const deletePending = reactive(new Set<number>())
const pendingDelete = ref<any>(null)

function handleDeleteKeydown(e: KeyboardEvent) {
  if (e.key === 'Escape' && pendingDelete.value) {
    pendingDelete.value = null
  }
}

let loadSeq = 0
let lastLoadWasReset = true

function formatTime(d: string) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')} ${String(dt.getHours()).padStart(2, '0')}:${String(dt.getMinutes()).padStart(2, '0')}`
}

function canDelete(c: any) {
  return isAdmin.value || (user.value && c.userId === user.value.id)
}

/**
 * Load comments. On failure the previously loaded comments stay on screen
 * and `loadError` offers a retry instead of pretending the list is empty.
 * Returns whether the load succeeded (used to roll back pagination).
 */
async function load(reset = false): Promise<boolean> {
  const seq = ++loadSeq
  lastLoadWasReset = reset
  const targetPage = reset ? 1 : page.value
  loading.value = true
  try {
    const res = await authFetch<any>(`/articles/${props.slug}/comments?page=${targetPage}&size=20`)
    if (seq !== loadSeq) return false
    const items = res?.items || []
    comments.value = reset ? items : [...comments.value, ...items]
    page.value = targetPage
    total.value = res?.total || 0
    pages.value = res?.pages || 0
    loadError.value = ''
    return true
  } catch (e: any) {
    if (seq !== loadSeq) return false
    loadError.value = getErrorMessage(e, '评论加载失败，请稍后重试')
    return false
  } finally {
    if (seq === loadSeq) loading.value = false
  }
}

function retryLoad() {
  // A failed reset (or nothing loaded yet) retries from page 1; a failed
  // "load more" retries that same next page.
  if (!comments.value.length || lastLoadWasReset) {
    load(true)
  } else {
    loadMore()
  }
}

async function loadMore() {
  if (loading.value) return
  const previousPage = page.value
  page.value += 1
  const ok = await load()
  if (!ok) {
    // Roll the page counter back so retrying fetches the same page.
    page.value = previousPage
  }
}

async function submitComment(parentId: number | null) {
  const isReply = parentId !== null
  if (isReply ? replySubmitting.value : submitting.value) return
  const text = isReply ? replyDraft.value : draft.value
  if (!text.trim()) return
  if (isReply) replySubmitting.value = true
  else submitting.value = true
  try {
    await authFetch(`/articles/${props.slug}/comments`, {
      method: 'POST',
      body: { content: text.trim(), parentId }
    })
    if (isReply) {
      replyDraft.value = ''
      replyTo.value = null
      toast.success('回复已发送')
    } else {
      draft.value = ''
      toast.success('评论已发表')
    }
    await load(true)
  } catch (e: any) {
    if (getErrorStatus(e) === 401) {
      toast.error('登录后即可发表评论')
    } else {
      toast.error(getErrorMessage(e, '发送失败，请稍后重试'))
    }
  } finally {
    submitting.value = false
    replySubmitting.value = false
  }
}

async function toggleLike(c: any) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  if (likePending.has(c.id)) return
  likePending.add(c.id)
  try {
    const res = await authFetch<any>(`/articles/${props.slug}/comments/${c.id}/like`, { method: 'POST' })
    c.likedByMe = res.liked
    c.likesCount = res.likesCount
  } catch (e: any) {
    toast.error(getErrorStatus(e) === 401
      ? '登录后即可点赞'
      : getErrorMessage(e, '点赞失败，请稍后重试'))
  } finally {
    likePending.delete(c.id)
  }
}

function startReply(c: any) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  replyTo.value = replyTo.value === c.id ? null : c.id
  replyDraft.value = ''
}

function removeComment(c: any) {
  if (deletePending.has(c.id)) return
  pendingDelete.value = c
}

async function confirmDeleteComment() {
  const c = pendingDelete.value
  if (!c || deletePending.has(c.id)) return
  pendingDelete.value = null
  deletePending.add(c.id)
  try {
    await authFetch(`/articles/${props.slug}/comments/${c.id}`, { method: 'DELETE' })
    toast.success('评论已删除')
    await load(true)
  } catch (e: any) {
    toast.error(getErrorStatus(e) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(e, '删除失败，请稍后重试'))
  } finally {
    deletePending.delete(c.id)
  }
}

function resetForSlug() {
  // Drafts are per-article: never carry text/reply state across slugs.
  draft.value = ''
  replyDraft.value = ''
  replyTo.value = null
  loadError.value = ''
  comments.value = []
  total.value = 0
  page.value = 1
  pages.value = 0
}

onMounted(() => {
  load(true)
  if (import.meta.client) {
    window.addEventListener('keydown', handleDeleteKeydown)
  }
})
onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('keydown', handleDeleteKeydown)
  }
})
watch(() => props.slug, () => {
  resetForSlug()
  load(true)
})
// Refresh likedByMe / delete buttons whenever the account identity
// changes (login, logout, or switching to a different account).
watch(() => user.value?.id ?? null, () => load(true))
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

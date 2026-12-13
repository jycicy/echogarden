<template>
  <div class="max-w-3xl mx-auto px-6 pt-6 pb-24">
    <!-- Header -->
    <header class="mb-8 animate-fade-in-up">
      <div class="flex items-center justify-between gap-4">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-3 bg-emerald-500/10 text-emerald-600 dark:text-emerald-400 border border-emerald-500/20">
            <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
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
    <div v-if="isAuthenticated" class="tonal-card p-6 mb-10 animate-fade-in-up">
      <form @submit.prevent="submitMessage(null)">
        <div class="flex items-center gap-2.5 mb-3 text-xs">
          <img :src="user?.avatarUrl || '/avatar.jpg'" class="w-7 h-7 rounded-full object-cover ring-1 ring-accent/30" />
          <span class="font-semibold text-txt dark:text-txt-dark">{{ user?.displayName }}</span>
          <span class="font-mono text-[10px] text-accent dark:text-accent-dark bg-accent/10 px-2 py-0.5 rounded-full">已登录身份</span>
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
            class="px-5 py-2 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm disabled:opacity-50 cursor-pointer"
          >
            {{ submitting ? '发送中...' : '贴上留言' }}
          </button>
        </div>
      </form>
    </div>

    <div v-else class="tonal-card p-6 mb-10 animate-fade-in-up flex flex-col sm:flex-row sm:items-center justify-between gap-3">
      <div>
        <p class="text-sm font-medium text-txt dark:text-txt-dark">登录后留言</p>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-0.5">游客可以浏览全部留言，发表留言和回复需要登录。</p>
      </div>
      <button
        type="button"
        @click="openAuthModal('login')"
        class="px-5 py-2 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm shrink-0 cursor-pointer"
      >
        登录 / 注册
      </button>
    </div>

    <!-- Message List -->
    <div v-if="messages.length" class="space-y-5">
      <div v-for="msg in messages" :key="msg.id" class="tonal-card p-6 animate-fade-in-up">
        <div class="flex items-start justify-between gap-3 mb-2.5">
          <div class="flex items-center gap-3">
            <img
              v-if="msg.authorAvatar"
              :src="msg.authorAvatar"
              class="w-9 h-9 rounded-full object-cover ring-1 ring-accent/25"
            />
            <div v-else class="w-9 h-9 rounded-full bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark flex items-center justify-center font-sans font-bold text-sm">
              {{ (msg.authorName || 'G').charAt(0).toUpperCase() }}
            </div>

            <div>
              <div class="flex items-center gap-2">
                <span class="text-sm font-semibold text-txt dark:text-txt-dark">{{ msg.authorName }}</span>
                <span v-if="msg.isAdmin" class="px-2 py-0.5 rounded-full text-[10px] font-mono bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark font-semibold">园丁</span>
              </div>
              <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">{{ formatTime(msg.createdAt) }}</span>
            </div>
          </div>

          <div class="flex items-center gap-3 text-xs">
            <button
              @click="toggleLike(msg)"
              class="inline-flex items-center gap-1 hover:text-accent cursor-pointer"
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
              @click="deleteMessage(msg.id)"
              class="text-txt-muted hover:text-red-500 cursor-pointer"
            >
              删除
            </button>
          </div>
        </div>

        <p class="text-sm leading-relaxed text-txt dark:text-txt-dark whitespace-pre-wrap pl-12">
          {{ msg.content }}
        </p>

        <!-- Replies -->
        <div v-if="msg.replies?.length || replyingTo === msg.id" class="mt-4 pl-12 space-y-2.5">
          <div v-for="r in msg.replies" :key="r.id" class="p-3.5 rounded-2xl bg-black/[0.025] dark:bg-white/[0.03] border border-border/40 dark:border-border-dark/40">
            <div class="flex items-center justify-between text-xs mb-1">
              <div class="flex items-center gap-1.5">
                <span class="font-semibold text-txt dark:text-txt-dark">{{ r.authorName }}</span>
                <span v-if="r.isAdmin" class="px-1.5 py-0.2 rounded text-[9px] font-mono bg-accent/15 text-accent dark:text-accent-dark font-semibold">园丁</span>
              </div>
              <div class="flex items-center gap-2">
                <button
                  @click="toggleLike(r)"
                  class="inline-flex items-center gap-0.5 text-[10px] hover:text-accent dark:hover:text-accent-dark cursor-pointer"
                  :class="r.likedByMe ? 'text-accent dark:text-accent-dark' : 'text-txt-muted'"
                >
                  <svg class="w-3 h-3" viewBox="0 0 24 24" :fill="r.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
                  <span class="font-mono">{{ r.likesCount || 0 }}</span>
                </button>
                <span class="text-[10px] font-mono text-txt-muted">{{ formatTime(r.createdAt) }}</span>
                <button v-if="isAdmin || (user && r.userId === user.id)" @click="deleteMessage(r.id)" class="text-[10px] text-txt-muted hover:text-red-500 cursor-pointer">删</button>
              </div>
            </div>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">{{ r.content }}</p>
          </div>

          <!-- Reply input -->
          <form v-if="replyingTo === msg.id && isAuthenticated" @submit.prevent="submitMessage(msg.id)" class="flex gap-2 pt-1">
            <input
              v-model="replyContent"
              type="text"
              required
              :placeholder="`回复 ${msg.authorName}...`"
              class="flex-1 px-3.5 py-2 rounded-xl text-xs bg-bg dark:bg-bg-dark border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"
            />
            <button type="submit" class="px-4 py-2 rounded-xl bg-accent dark:bg-accent-dark text-white text-xs font-semibold cursor-pointer">
              发送
            </button>
          </form>
        </div>
      </div>
    </div>

    <div v-else class="tonal-card p-14 text-center">
      <p class="font-sans text-lg text-txt-secondary dark:text-txt-dark-secondary">还没有留言，来抢个沙发吧！</p>
    </div>
  </div>
</template>

<script setup>
const { token, user, isAuthenticated, isAdmin, openAuthModal, authFetch } = useAuth()

const { data: guestbookData, refresh } = await useAsyncData('guestbook-list', async () => {
  try {
    return await $fetch(useApiUrl('/guestbook?page=1&size=40'), {
      headers: token.value ? { Authorization: `Bearer ${token.value}` } : {}
    })
  } catch {
    return { items: [], totalAll: 0 }
  }
})

watch(isAuthenticated, () => refresh())

const messages = computed(() => guestbookData.value?.items || [])
const totalAll = computed(() => guestbookData.value?.totalAll || 0)

const newContent = ref('')
const submitting = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')

async function submitMessage(parentId) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  const text = parentId ? replyContent.value : newContent.value
  if (!text.trim()) return
  submitting.value = true
  try {
    await authFetch('/guestbook', {
      method: 'POST',
      body: { parentId, content: text.trim() }
    })
    if (parentId) {
      replyContent.value = ''
      replyingTo.value = null
    } else {
      newContent.value = ''
    }
    await refresh()
  } catch (e) {
    if (e?.status === 401 || e?.response?.status === 401) openAuthModal('login')
  } finally {
    submitting.value = false
  }
}

function startReply(msg) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  replyingTo.value = replyingTo.value === msg.id ? null : msg.id
}

async function toggleLike(msg) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  try {
    const res = await authFetch(`/guestbook/${msg.id}/like`, { method: 'POST' })
    msg.likedByMe = res.liked
    msg.likesCount = res.likesCount
  } catch (e) {
    if (e?.status === 401 || e?.response?.status === 401) openAuthModal('login')
  }
}

async function deleteMessage(id) {
  await authFetch(`/guestbook/${id}`, { method: 'DELETE' })
  await refresh()
}

function formatTime(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')} ${String(dt.getHours()).padStart(2, '0')}:${String(dt.getMinutes()).padStart(2, '0')}`
}
</script>

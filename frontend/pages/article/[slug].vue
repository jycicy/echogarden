<template>
  <div class="article-page bg-bg dark:bg-bg-dark text-txt dark:text-txt-dark min-h-screen transition-colors duration-300">

    <!-- Left drawer (List of all articles) -->
    <aside
      :class="['fixed left-0 top-14 z-40 border-r overflow-y-auto transition-transform duration-300 shadow-sm bg-bg-elevated/95 dark:bg-bg-dark-elevated/95 backdrop-blur-md w-[260px] h-[calc(100vh-56px)] border-border/50 dark:border-border-dark/50', drawerOpen ? 'translate-x-0' : '-translate-x-full']"
    >
      <div class="p-4 pt-6">
        <p class="text-[10px] uppercase tracking-wider font-semibold mb-4 text-txt-muted dark:text-txt-dark-muted pl-3">文章导航</p>
        <nav class="flex flex-col gap-1">
          <NuxtLink
            v-for="a in allArticles"
            :key="a.slug"
            :to="`/article/${a.slug}`"
            class="block px-3 py-2 text-sm rounded-xl transition-all duration-200 leading-snug border border-transparent hover:bg-bg/40 dark:hover:bg-bg-dark/40"
            :class="[
              a.slug === route.params.slug
                ? 'text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/10 font-semibold border-accent/10'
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
      class="fixed z-50 w-10 h-10 rounded-xl border flex items-center justify-center transition-all duration-300 hover:scale-105 shadow-md bg-bg-elevated dark:bg-bg-dark-elevated border-border/80 dark:border-border-dark/80 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
      :style="{ left: drawerOpen ? '276px' : '16px', top: '72px', transition: 'left 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)' }"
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
    <div :style="{ marginLeft: drawerOpen ? '260px' : '0', marginRight: headings.length > 0 ? '224px' : '0', transition: 'margin 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)' }">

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
          <div class="flex items-center justify-center gap-4 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
            <time>{{ formatDate(article.createdAt) }}</time>
            <span>·</span>
            <span>{{ article.viewCount || 0 }} 阅读</span>
          </div>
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
      <div class="max-w-4xl mx-auto px-6 py-10">
        <article class="max-w-3xl mx-auto">
          <div v-if="article" class="animate-fade-in-up">
            <NotionRenderer v-if="article.contentJson" :blocks="parsedBlocks" />
            <div v-else class="prose-article" v-html="renderedContent"></div>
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
      </div>

      <!-- TOC fixed to right edge -->
      <aside class="hidden lg:block fixed right-0 top-14 w-56 overflow-y-auto border-l border-border/40 dark:border-border-dark/40 bg-bg/40 dark:bg-bg-dark/40 backdrop-blur-sm h-[calc(100vh-56px-120px)]" v-if="headings.length > 0">
        <div class="p-4 pt-8">
          <p class="text-[10px] uppercase tracking-wider font-semibold mb-4 text-txt-muted dark:text-txt-dark-muted pl-3">本页目录</p>
          <nav class="flex flex-col gap-0.5 border-l border-border/50 dark:border-border-dark/50">
            <a
              v-for="h in headings"
              :key="h.id"
              :href="'#' + h.id"
              :class="['toc-item transition-all duration-200 pl-3 border-l-2 -ml-[1.5px]', activeHeading === h.id ? 'border-accent dark:border-accent-dark font-medium text-accent dark:text-accent-dark' : 'border-transparent text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark']"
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
    <footer class="border-t border-border/60 dark:border-border-dark/60 mt-24 bg-bg-elevated/10 dark:bg-bg-dark-elevated/10 transition-all duration-300" :style="{ marginLeft: drawerOpen ? '260px' : '0', transition: 'margin-left 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)' }">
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
      v-if="!showAiChat"
      class="fixed bottom-6 right-6 w-12 h-12 rounded-full flex items-center justify-center cursor-pointer shadow-lg transition-premium hover:scale-110 active:scale-95 bg-accent dark:bg-accent-dark text-white border-transparent animate-pulse-glow z-35"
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
          <div class="w-10 h-10 rounded-2xl bg-accent/10 dark:bg-accent-dark/10 text-accent dark:text-accent-dark text-xl flex items-center justify-center mx-auto mb-4 animate-float">
            📖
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

const article = ref(null)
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
const drawerOpen = useState('drawerOpen', () => {
  if (process.client) {
    const saved = localStorage.getItem('drawerOpen')
    return saved !== null ? saved === 'true' : true
  }
  return true
})

watch(drawerOpen, (val) => {
  if (process.client) localStorage.setItem('drawerOpen', val)
})

const showAiChat = ref(false)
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

onMounted(async () => {
  window.addEventListener('scroll', onScroll)
  
  // Load chat history for this specific article
  const saved = localStorage.getItem(`echogarden_article_history_${route.params.slug}`)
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
    }
  }
  
  try {
    const [articleRes, listRes] = await Promise.all([
      fetch(`${apiBase}/articles/${route.params.slug}`),
      fetch(`${apiBase}/articles`)
    ])
    if (articleRes.ok) {
      article.value = await articleRes.json()
      renderedContent.value = renderMarkdownToHtml(article.value.content || '')
    }
    if (listRes.ok) {
      const data = await listRes.json()
      allArticles.value = (data.articles || []).sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
    }
  } catch (e) { console.error('加载失败:', e) }
})

watch(aiMessages, (newVal) => {
  localStorage.setItem(`echogarden_article_history_${route.params.slug}`, JSON.stringify(newVal))
}, { deep: true })

watch(() => route.params.slug, (newSlug) => {
  if (newSlug) {
    const saved = localStorage.getItem(`echogarden_article_history_${newSlug}`)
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
})

onBeforeUnmount(() => {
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

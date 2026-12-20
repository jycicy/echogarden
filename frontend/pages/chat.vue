<template>
  <div class="relative flex flex-col bg-transparent h-[calc(100dvh-5rem)] overflow-hidden transition-colors duration-300">
    <!-- Header with clear action: Transparent flow without blocking background grid -->
    <div class="w-full max-w-3xl mx-auto px-6 py-2.5 flex items-center justify-between z-10">
      <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.09] shadow-xs">
        <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
        <span>AI MENTOR · 全站文章分身</span>
      </div>
      <button
        v-if="messages.length > 0"
        @click="clearHistory"
        class="apple-chip flex items-center gap-1.5 px-3 py-1 rounded-full text-xs border border-border/60 dark:border-border-dark/60 hover:border-red-400 dark:hover:border-red-500 hover:text-red-500 dark:hover:text-red-400 bg-white/70 dark:bg-bg-dark-elevated/70 backdrop-blur-md cursor-pointer shadow-xs"
        title="清空对话历史"
      >
        <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <polyline points="3 6 5 6 21 6"></polyline>
          <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
          <line x1="10" y1="11" x2="10" y2="17"></line>
          <line x1="14" y1="11" x2="14" y2="17"></line>
        </svg>
        <span>清空对话</span>
      </button>
    </div>

    <!-- Messages -->
    <div class="flex-1 overflow-y-auto px-6 py-8 chat-scrollbar" ref="messagesRef" @scroll="checkScroll">
      <div class="max-w-3xl mx-auto flex flex-col gap-6">
        <!-- Welcome -->
        <div v-if="messages.length === 0" class="text-center py-16 animate-fade-in-up">
          <div class="inline-flex items-center gap-1.5 px-3.5 py-1 rounded-full text-[10px] font-mono tracking-widest mb-6 bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.09] shadow-sm">
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
            ECHOGARDEN AI
          </div>
          <h2 class="font-sans text-2xl font-bold mb-3 text-txt dark:text-txt-dark">你好，我是 AI 导师</h2>
          <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary mb-8 max-w-md mx-auto">
            我是您的博客分身，已经学习了全站的所有文章。您可以向我提问关于文章内容、技术概念或项目实现细节。
          </p>
          <div class="flex flex-wrap justify-center gap-3">
            <button
              v-for="s in suggestions"
              :key="s"
              @click="sendMessage(s)"
              class="px-4 py-2.5 text-xs font-medium rounded-xl border border-border dark:border-border-dark bg-bg-elevated/40 dark:bg-bg-dark-elevated/40 hover:border-accent dark:hover:border-accent-dark hover:text-accent dark:hover:text-accent-dark hover:bg-bg-elevated dark:hover:bg-bg-dark-elevated transition-premium text-txt-secondary dark:text-txt-dark-secondary shadow-sm cursor-pointer"
            >
              {{ s }}
            </button>
          </div>
        </div>

        <!-- Messages -->
        <div
          v-for="(msg, i) in messages"
          :key="i"
          :class="['flex w-full', msg.role === 'user' ? 'justify-end' : 'justify-start']"
        >
          <!-- User message bubble -->
          <div
            v-if="msg.role === 'user'"
            class="max-w-[80%] px-4 py-3 rounded-2xl text-sm leading-relaxed shadow-sm bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] border border-transparent animate-fade-in-up rounded-br-sm"
          >
            <div v-html="renderMarkdown(msg.text)"></div>
          </div>
          <!-- AI message bubble -->
          <div
            v-else
            class="max-w-[85%] px-5 py-4 rounded-2xl text-sm leading-relaxed shadow-sm bg-bg-elevated dark:bg-bg-dark-elevated text-txt dark:text-txt-dark border border-border/60 dark:border-border-dark/60 animate-fade-in-up rounded-bl-sm prose-markdown"
          >
            <div v-if="msg.text" v-html="renderMarkdown(msg.text)"></div>
            <div v-else class="flex items-center gap-1.5 py-1">
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
              <span class="typing-dot"></span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Scroll to bottom button -->
    <button
      v-show="showScrollBottom"
      @click="scrollToBottom"
      class="absolute bottom-28 right-8 w-10 h-10 rounded-full border shadow-md flex items-center justify-center transition-premium hover:scale-105 bg-bg-elevated dark:bg-bg-dark-elevated border-border dark:border-border-dark text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer z-20"
    >
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="12" y1="5" x2="12" y2="19"/><polyline points="19 12 12 19 5 12"/>
      </svg>
    </button>

    <!-- Floating Google Gemini / Apple Dynamic Island Input Deck -->
    <div class="px-4 pb-4 pt-2">
      <div class="max-w-3xl mx-auto">
        <div class="apple-glass rounded-[28px] p-2 pl-5 flex items-end gap-3 shadow-xl">
          <textarea
            v-model="input"
            @keydown.enter.exact.prevent="handleSend"
            :disabled="typing"
            placeholder="问 AI 导师关于文章的一切... (Enter 发送)"
            ref="inputRef"
            rows="1"
            class="flex-1 bg-transparent text-sm outline-none border-none text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted resize-none h-[42px] max-h-32 py-[10px] overflow-y-hidden"
            @input="autoResize"
          ></textarea>

          <!-- Send Button / Stop Button -->
          <button
            v-if="!typing"
            @click="handleSend"
            :disabled="!input.trim()"
            class="w-10 h-10 rounded-full bg-[#141413] dark:bg-[#F4F3EF] hover:opacity-90 active:scale-95 text-[#FAF9F7] dark:text-[#111113] flex items-center justify-center apple-spring-fast shadow-md disabled:bg-black/10 dark:disabled:bg-white/10 disabled:text-txt-muted/50 disabled:shadow-none disabled:pointer-events-none cursor-pointer flex-shrink-0"
            aria-label="Send message"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <line x1="12" y1="19" x2="12" y2="5"/><polyline points="5 12 12 5 19 12"/>
            </svg>
          </button>
          <button
            v-else
            @click="stopTyping"
            class="w-10 h-10 rounded-full bg-red-500/10 dark:bg-red-500/20 text-red-500 flex items-center justify-center apple-spring-fast cursor-pointer flex-shrink-0"
            aria-label="Stop typing"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor">
              <rect x="6" y="6" width="12" height="12" rx="2"/>
            </svg>
          </button>
        </div>
        <p class="text-center text-[10px] font-mono mt-2 text-txt-muted dark:text-txt-dark-muted">
          EchoGarden AI · 由全站文章知识库驱动 · 回答仅供参考
        </p>
      </div>
    </div>

    <!-- Custom Clear Confirmation Modal -->
    <Transition name="modal-fade">
      <div v-if="showClearModal" class="fixed inset-0 bg-black/45 backdrop-blur-sm z-50 flex items-center justify-center p-4">
        <div class="w-full max-w-sm p-6 rounded-3xl bg-bg-elevated dark:bg-bg-dark-elevated border border-border/60 dark:border-border-dark/60 shadow-2xl flex flex-col items-center text-center scale-up-anim">
          <div class="w-12 h-12 rounded-2xl bg-red-500/10 dark:bg-red-500/15 text-red-500 flex items-center justify-center mb-4">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
              <line x1="12" y1="9" x2="12" y2="13"></line>
              <line x1="12" y1="17" x2="12.01" y2="17"></line>
            </svg>
          </div>
          <h3 class="font-semibold text-base text-txt dark:text-txt-dark">确认清空所有对话？</h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-2 mb-6 max-w-[240px]">
            此操作将永久抹除当前所有的 AI 导师对话历史，清空后无法恢复。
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
definePageMeta({ layout: 'article' })
useHead({ title: 'AI 导师 | EchoGarden' })

import { ref, nextTick, computed, onMounted, watch, onBeforeUnmount } from 'vue'
import { marked } from 'marked'

const config = useRuntimeConfig()
const apiBase = config.public.apiBase
const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')
const { scrollBehavior } = useReducedMotion()

const messages = ref([])
const input = ref('')
const typing = ref(false)
const thinking = ref(false)
const showScrollBottom = ref(false)
const messagesRef = ref(null)
const inputRef = ref(null)
let typewriterTimer = null
let activeAbortController = null

const suggestions = [
  '这个博客是关于什么的？',
  'Notion 博客是如何自动同步的？',
  '介绍一下后端 Spring AI 和 RAG 的实现'
]

marked.setOptions({ breaks: true, gfm: true })

function renderMarkdown(text) {
  // Chat bubbles go through v-html: sanitize the markdown output.
  return text ? sanitizeHtml(marked.parse(text)) : ''
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTo({
        top: messagesRef.value.scrollHeight,
        behavior: scrollBehavior.value
      })
      showScrollBottom.value = false
    }
  })
}

function stopTyping() {
  if (activeAbortController) {
    activeAbortController.abort()
    activeAbortController = null
  }
  if (typewriterTimer) { clearInterval(typewriterTimer); typewriterTimer = null }
  typing.value = false
  thinking.value = false
  nextTick(() => inputRef.value?.focus())
}

function checkScroll() {
  if (!messagesRef.value) return
  const { scrollTop, scrollHeight, clientHeight } = messagesRef.value
  showScrollBottom.value = scrollHeight - scrollTop - clientHeight > 100
}

function autoResize(e) {
  const el = e.target
  el.style.height = 'auto'
  const scrollH = el.scrollHeight
  if (scrollH <= 42) {
    el.style.height = '42px'
    el.style.overflowY = 'hidden'
  } else if (scrollH <= 140) {
    el.style.height = scrollH + 'px'
    el.style.overflowY = 'hidden'
  } else {
    el.style.height = '140px'
    el.style.overflowY = 'auto'
  }
}

function typewriterEffect(idx, fullText, speed = 15) {
  return new Promise((resolve) => {
    let i = 0
    typewriterTimer = setInterval(() => {
      if (i < fullText.length) {
        messages.value[idx].text += fullText[i]
        i++
        // Avoid aggressive scrolling by throttling or scrolling only when needed
        if (i % 2 === 0 || i === fullText.length) {
          scrollToBottom()
        }
      } else {
        clearInterval(typewriterTimer)
        typewriterTimer = null
        resolve()
      }
    }, speed)
  })
}

function handleSend() {
  if (typing.value) return
  sendMessage()
}

async function sendMessage(text) {
  const msg = typeof text === 'string' ? text : input.value.trim()
  if (!msg) return
  messages.value.push({ role: 'user', text: msg })
  input.value = ''
  nextTick(() => { if (inputRef.value) inputRef.value.style.height = '42px' })
  typing.value = true
  thinking.value = true
  scrollToBottom()
  const idx = messages.value.length
  messages.value.push({ role: 'assistant', text: '' })
  
  // 只保留最近 10 条（5轮）对话历史发送给后端，防止 Token 超限与上下文过载
  const historyPayload = messages.value
    .slice(0, -2)
    .slice(-10)
    .map(m => ({
      role: m.role,
      text: m.text
    }))
  
  activeAbortController = new AbortController()
  try {
    const res = await fetch(`${apiBase}/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      signal: activeAbortController.signal,
      body: JSON.stringify({ 
        message: msg, 
        sessionId: 'web-chat',
        history: historyPayload
      })
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    activeAbortController = null
    thinking.value = false
    await typewriterEffect(idx, data.message || '暂无回复')
  } catch (err) {
    if (err.name === 'AbortError') {
      messages.value[idx].text = '已停止解答'
    } else {
      messages.value[idx].text = '请求失败，请稍后重试。'
    }
    thinking.value = false
  } finally {
    typing.value = false
    scrollToBottom()
    nextTick(() => inputRef.value?.focus())
  }
}

const showClearModal = ref(false)

function clearHistory() {
  showClearModal.value = true
}

function confirmClear() {
  messages.value = []
  showClearModal.value = false
}

onMounted(() => {
  const saved = localStorage.getItem('echogarden_mentor_history')
  if (saved) {
    try {
      let parsed = JSON.parse(saved)
      if (parsed.length > 0) {
        const lastMsg = parsed[parsed.length - 1]
        if (lastMsg.role === 'assistant' && (!lastMsg.text || !lastMsg.text.trim())) {
          parsed.pop()
        }
      }
      messages.value = parsed
    } catch (e) {
      console.error('Failed to parse chat history', e)
    }
  }
  scrollToBottom()

  // Handle query parameter 'q' from homepage search capsule. Clear it before
  // sending so refresh/back/forward cannot submit the same question again.
  const route = useRoute()
  const router = useRouter()
  const rawQ = Array.isArray(route.query.q) ? route.query.q[0] : route.query.q
  if (rawQ && typeof rawQ === 'string' && rawQ.trim()) {
    const question = rawQ.trim()
    router.replace({ path: '/chat', query: {} })
    nextTick(() => {
      sendMessage(question)
    })
  }
})

let saveHistoryTimer = null

onBeforeUnmount(() => {
  if (saveHistoryTimer) {
    clearTimeout(saveHistoryTimer)
    saveHistoryTimer = null
  }
  if (activeAbortController) {
    activeAbortController.abort()
  }
  if (typewriterTimer) {
    clearInterval(typewriterTimer)
  }
})

watch(messages, (newVal) => {
  if (!import.meta.client) return
  if (saveHistoryTimer) clearTimeout(saveHistoryTimer)
  saveHistoryTimer = setTimeout(() => {
    try {
      localStorage.setItem('echogarden_mentor_history', JSON.stringify(newVal.slice(-40)))
    } catch {
      // Ignore QuotaExceededError gracefully
    }
  }, 350)
}, { deep: true })
</script>

<style scoped>
.chat-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.chat-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.chat-scrollbar::-webkit-scrollbar-thumb {
  background: var(--border);
  border-radius: 3px;
}
.chat-scrollbar::-webkit-scrollbar-thumb:hover {
  background: var(--text-muted);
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
  width: 6px;
  height: 6px;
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

/* Prose Markdown custom styling overrides */
.prose-markdown :deep(pre) {
  background: var(--bg) !important;
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 0.85rem;
  overflow-x: auto;
  font-size: 0.8125rem;
  margin: 0.75rem 0;
}
.prose-markdown :deep(code) {
  font-family: SFMono-Regular, Menlo, Consolas, ui-monospace, "Liberation Mono", monospace;
  font-size: 0.85em;
  padding: 0.15em 0.35em;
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
  padding-left: 1.25rem;
  margin-bottom: 0.75rem;
}
.prose-markdown :deep(ol) {
  list-style-type: decimal;
  padding-left: 1.25rem;
  margin-bottom: 0.75rem;
}
.prose-markdown :deep(li) {
  margin-bottom: 0.25rem;
}
.prose-markdown :deep(p) {
  margin-bottom: 0.75rem;
}
.prose-markdown :deep(p:last-child) {
  margin-bottom: 0;
}
.prose-markdown :deep(a) {
  color: var(--accent);
  text-decoration: underline;
  text-underline-offset: 2px;
}
.prose-markdown :deep(strong) {
  font-weight: 600;
}
.prose-markdown :deep(blockquote) {
  border-left: 3px solid var(--accent);
  padding-left: 1rem;
  color: var(--text-secondary);
  font-style: normal;
  margin: 0.75rem 0;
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

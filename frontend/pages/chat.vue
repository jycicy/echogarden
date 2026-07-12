<template>
  <div class="relative" :style="{ height: 'calc(100vh - 56px)', background: isDark ? '#141210' : '#FAF8F5' }">
    <!-- Messages -->
    <div class="overflow-y-auto px-6 pt-8 pb-8 chat-scrollbar" ref="messagesRef" @scroll="checkScroll" :style="{ height: 'calc(100vh - 56px - 100px)' }">
      <div class="max-w-3xl mx-auto flex flex-col gap-4">
        <!-- Welcome -->
        <div v-if="messages.length === 0" class="text-center py-16">
          <p class="text-3xl mb-3">🌱</p>
          <h2 class="font-serif text-xl font-semibold mb-2" :style="{ color: isDark ? '#F0ECE6' : '#1A1613' }">你好，我是 AI 导师</h2>
          <p class="text-sm mb-6" :style="{ color: isDark ? '#A89E91' : '#7A7168' }">基于全站文章知识库为你解答问题</p>
          <div class="flex flex-wrap justify-center gap-2">
            <button
              v-for="s in suggestions"
              :key="s"
              @click="sendMessage(s)"
              class="px-4 py-2 text-sm rounded-full border transition-all"
              :style="{ borderColor: isDark ? '#F0ECE6' : '#1A1613', color: isDark ? '#F0ECE6' : '#1A1613' }"
              @mouseenter="$event.target.style.borderColor = isDark ? '#7A9A70' : '#5B7553'; $event.target.style.color = isDark ? '#7A9A70' : '#5B7553'"
              @mouseleave="$event.target.style.borderColor = isDark ? '#F0ECE6' : '#1A1613'; $event.target.style.color = isDark ? '#F0ECE6' : '#1A1613'"
            >
              {{ s }}
            </button>
          </div>
        </div>

        <!-- Messages -->
        <div
          v-for="(msg, i) in messages"
          :key="i"
          :class="['flex', msg.role === 'user' ? 'justify-end' : 'justify-start']"
        >
          <!-- User message bubble -->
          <div
            v-if="msg.role === 'user'"
            class="max-w-[85%] px-3.5 py-2.5 rounded-2xl text-sm leading-relaxed"
            :style="{
              background: isDark ? '#2A2723' : '#F0ECE6',
              color: isDark ? '#F0ECE6' : '#1A1613',
              borderBottomRightRadius: '4px'
            }"
          >
            <div v-html="renderMarkdown(msg.text)"></div>
          </div>
          <!-- AI message - no bubble -->
          <div
            v-else
            class="max-w-[85%] text-sm leading-relaxed"
            :style="{ color: isDark ? '#F0ECE6' : '#1A1613' }"
          >
            <div v-html="renderMarkdown(msg.text)"></div>
          </div>
        </div>

        <!-- Typing indicator -->
        <div v-if="thinking" class="flex justify-start">
          <span class="inline-flex gap-1 py-2.5">
            <span class="typing-dot">·</span>
            <span class="typing-dot">·</span>
            <span class="typing-dot">·</span>
          </span>
        </div>
      </div>
    </div>

    <!-- Scroll to bottom button -->
    <button
      v-show="showScrollBottom"
      @click="scrollToBottom"
      class="absolute bottom-28 left-1/2 -translate-x-1/2 w-8 h-8 rounded-full border flex items-center justify-center transition-all hover:opacity-70"
      :style="{ background: isDark ? '#1E1C19' : '#FFFFFF', borderColor: isDark ? '#2A2723' : '#E8E2DA', color: isDark ? '#A89E91' : '#7A7168' }"
    >
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="6 9 12 15 18 9"/>
      </svg>
    </button>

    <!-- Input -->
    <div class="absolute bottom-0 left-0 right-0 px-6 py-1" :style="{ background: isDark ? '#141210' : '#FAF8F5' }">
      <div class="max-w-3xl mx-auto flex gap-2 items-end">
        <textarea
          v-model="input"
          @keyup.enter.exact="handleSend"
          :disabled="typing"
          placeholder="输入你的问题..."
          ref="inputRef"
          rows="1"
          class="flex-1 px-3.5 py-2.5 rounded-xl text-sm outline-none border resize-none"
          :style="{ background: isDark ? '#1E1C19' : '#FFFFFF', borderColor: isDark ? '#2A2723' : '#E8E2DA', color: isDark ? '#F0ECE6' : '#1A1613', height: '5rem', transition: 'height 0.2s ease' }"
          @input="autoResize"
        ></textarea>
        <button
          v-if="!typing"
          @click="handleSend"
          :disabled="!input.trim()"
          class="w-10 h-10 rounded-full border flex items-center justify-center transition-opacity"
          :style="{ background: isDark ? '#141210' : '#FAF8F5', borderColor: isDark ? '#F0ECE6' : '#1A1613', color: isDark ? '#F0ECE6' : '#1A1613', opacity: input.trim() ? 1 : 0.4 }"
        >
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/>
          </svg>
        </button>
        <button
          v-else
          @click="stopTyping"
          class="w-10 h-10 rounded-full border flex items-center justify-center"
          :style="{ background: isDark ? '#141210' : '#FAF8F5', borderColor: isDark ? '#F0ECE6' : '#1A1613', color: isDark ? '#F0ECE6' : '#1A1613' }"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
            <rect x="6" y="6" width="12" height="12" rx="2"/>
          </svg>
        </button>
      </div>
      <p class="max-w-3xl mx-auto text-center text-xs mt-2" :style="{ color: isDark ? '#6B6058' : '#B5A99A' }">
        按 Enter 发送 · 内容由 AI 生成，仅供参考
      </p>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'article' })

import { ref, nextTick } from 'vue'
import { marked } from 'marked'

const config = useRuntimeConfig()
const apiBase = config.public.apiBase
const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')

const messages = ref([])
const input = ref('')
const typing = ref(false)
const thinking = ref(false)
const showScrollBottom = ref(false)
const messagesRef = ref(null)
const inputRef = ref(null)
let typewriterTimer = null

const suggestions = [
  '如何建立一个可持续的花园？',
  '最近有什么有趣的项目？',
  '能推荐一些学习资源吗？'
]

marked.setOptions({ breaks: true, gfm: true })

function renderMarkdown(text) {
  return text ? marked.parse(text) : ''
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
      showScrollBottom.value = false
    }
  })
}

function stopTyping() {
  if (typewriterTimer) { clearInterval(typewriterTimer); typewriterTimer = null }
  typing.value = false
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
  if (scrollH <= 80) {
    el.style.height = '5rem'
    el.style.overflowY = 'hidden'
  } else if (scrollH <= 160) {
    el.style.height = scrollH + 'px'
    el.style.overflowY = 'hidden'
  } else {
    el.style.height = '10rem'
    el.style.overflowY = 'auto'
  }
}

function typewriterEffect(idx, fullText, speed = 18) {
  return new Promise((resolve) => {
    let i = 0
    typewriterTimer = setInterval(() => {
      if (i < fullText.length) {
        messages.value[idx].text += fullText[i]
        i++
        scrollToBottom()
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
  nextTick(() => { if (inputRef.value) inputRef.value.style.height = '5rem' })
  typing.value = true
  thinking.value = true
  scrollToBottom()
  const idx = messages.value.length
  messages.value.push({ role: 'assistant', text: '' })
  try {
    const res = await fetch(`${apiBase}/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: msg, sessionId: 'web-chat' })
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    thinking.value = false
    await typewriterEffect(idx, data.message || '暂无回复')
  } catch {
    messages.value[idx].text = '请求失败，请稍后重试。'
    thinking.value = false
  } finally {
    typing.value = false
    scrollToBottom()
    nextTick(() => inputRef.value?.focus())
  }
}
</script>

<style scoped>
.chat-scrollbar::-webkit-scrollbar {
  width: 8px;
  margin-right: 4px;
  cursor: default;
}
.chat-scrollbar::-webkit-scrollbar-track {
  background: transparent;
  margin: 8px 0;
}
.chat-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(128, 128, 128, 0.3);
  border-radius: 2px;
}
.chat-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(128, 128, 128, 0.6);
}
.chat-scrollbar::-webkit-scrollbar-button {
  display: none;
}

textarea::-webkit-scrollbar {
  width: 4px;
  margin-right: 6px;
  cursor: default;
}
textarea::-webkit-scrollbar-track {
  background: transparent;
  margin: 8px 0;
}
textarea::-webkit-scrollbar-thumb {
  background: rgba(128, 128, 128, 0.3);
  border-radius: 2px;
}
textarea::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.5);
}
textarea::-webkit-scrollbar-thumb:active {
  background: rgba(0, 0, 0, 0.7);
}
textarea::-webkit-scrollbar-button {
  display: none;
}

.typing-dot {
  animation: typingBlink 1.4s infinite both;
  font-size: 1.2rem;
  line-height: 1;
}
.typing-dot:nth-child(2) { animation-delay: 0.2s; }
.typing-dot:nth-child(3) { animation-delay: 0.4s; }
@keyframes typingBlink {
  0%, 60%, 100% { opacity: 0.2; }
  30% { opacity: 1; }
}

:deep(pre) {
  background: var(--bg) !important;
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 0.75rem;
  overflow-x: auto;
  font-size: 0.8125rem;
  margin: 0.5rem 0;
}

:deep(code) {
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
  font-size: 0.875em;
}

:deep(ul), :deep(ol) {
  padding-left: 1.25rem;
  margin-bottom: 0.5rem;
}

:deep(p) {
  margin-bottom: 0.5rem;
}

:deep(p:last-child) {
  margin-bottom: 0;
}
</style>

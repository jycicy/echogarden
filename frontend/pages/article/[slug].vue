<template>
  <div class="article-page" :style="{ background: isDark ? '#141210' : '#FAF8F5', color: isDark ? '#F0ECE6' : '#1A1613', minHeight: '100vh' }">

    <!-- Left drawer -->
    <aside
      :class="['fixed left-0 top-14 z-40 border-r overflow-y-auto transition-transform duration-300', drawerOpen ? 'translate-x-0' : '-translate-x-full']"
      :style="{ width: '260px', height: 'calc(100vh - 56px)', borderColor: isDark ? '#2A2723' : '#E8E2DA', background: isDark ? '#141210' : '#FAF8F5' }"
    >
      <div class="p-4">
        <nav class="flex flex-col gap-0.5">
          <NuxtLink
            v-for="a in allArticles"
            :key="a.slug"
            :to="`/article/${a.slug}`"
            class="block px-3 py-2 text-sm rounded-lg transition-colors leading-snug"
            :style="{
              color: a.slug === route.params.slug ? (isDark ? '#7A9A70' : '#5B7553') : (isDark ? '#A89E91' : '#7A7168'),
              background: a.slug === route.params.slug ? (isDark ? 'rgba(122,154,112,0.1)' : 'rgba(91,117,83,0.08)') : 'transparent',
              fontWeight: a.slug === route.params.slug ? 600 : 400
            }"
          >
            {{ a.title }}
          </NuxtLink>
        </nav>
      </div>
    </aside>

    <!-- Drawer toggle button -->
    <button
      @click="drawerOpen = !drawerOpen"
      class="fixed z-50 w-9 h-9 rounded-lg border flex items-center justify-center transition-all hover:opacity-70"
      :style="{ left: drawerOpen ? '264px' : '12px', top: '72px', background: isDark ? '#1E1C19' : '#FFFFFF', borderColor: isDark ? '#2A2723' : '#E8E2DA', color: isDark ? '#A89E91' : '#7A7168' }"
    >
      <svg v-if="drawerOpen" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <polyline points="15 18 9 12 15 6"/>
      </svg>
      <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
      </svg>
    </button>

    <!-- Main content area -->
    <div :style="{ marginLeft: drawerOpen ? '260px' : '0', marginRight: headings.length > 0 ? '224px' : '0', transition: 'margin 0.3s ease' }">

      <!-- Article header -->
      <header class="max-w-5xl mx-auto px-6 pt-16 pb-10 text-center">
        <div v-if="article">
          <h1 class="font-serif text-3xl md:text-4xl font-bold leading-tight mb-3" :style="{ color: isDark ? '#F0ECE6' : '#1A1613' }">
            {{ article.title }}
          </h1>
          <div class="flex flex-wrap gap-2 mb-4 justify-center" v-if="article.tags?.length">
            <span
              v-for="tag in article.tags"
              :key="tag"
              class="px-2.5 py-0.5 text-xs rounded-full border"
              :style="{ borderColor: isDark ? '#7A9A70' : '#5B7553', color: isDark ? '#7A9A70' : '#5B7553' }"
            >
              {{ tag }}
            </span>
          </div>
          <div class="flex items-center justify-center gap-3 text-sm" :style="{ color: isDark ? '#6B6058' : '#B5A99A' }">
            <time>{{ formatDate(article.createdAt) }}</time>
            <span>·</span>
            <span>{{ article.viewCount || 0 }} 阅读</span>
          </div>
        </div>
        <div v-else>
          <div class="h-8 w-24 rounded mb-4" :style="{ background: isDark ? '#2A2723' : '#E8E2DA' }"></div>
          <div class="h-10 w-3/4 rounded mb-4" :style="{ background: isDark ? '#2A2723' : '#E8E2DA' }"></div>
          <div class="h-4 w-1/3 rounded" :style="{ background: isDark ? '#2A2723' : '#E8E2DA' }"></div>
        </div>
      </header>

      <!-- Divider -->
      <div class="max-w-5xl mx-auto px-6">
        <div class="border-t" :style="{ borderColor: isDark ? '#2A2723' : '#E8E2DA' }"></div>
      </div>

      <!-- Article content -->
      <div class="max-w-5xl mx-auto px-6 py-10">
        <article class="max-w-3xl mx-auto">
          <div v-if="article" class="prose-article" v-html="renderedContent"></div>
        </article>
      </div>

      <!-- TOC fixed to right edge -->
      <aside class="hidden lg:block fixed right-0 top-14 w-56 overflow-y-auto" v-if="headings.length > 0"
        :style="{ height: 'calc(100vh - 56px - 140px)', borderColor: isDark ? '#2A2723' : '#E8E2DA', background: isDark ? '#141210' : '#FAF8F5' }">
        <div class="p-4 pt-8">
          <p class="text-sm font-medium tracking-wide mb-4 pl-3" :style="{ color: isDark ? '#A89E91' : '#7A7168' }">本页内容</p>
          <nav class="flex flex-col">
            <a
              v-for="h in headings"
              :key="h.id"
              :href="'#' + h.id"
              :class="['toc-item', `toc-level-${h.level}`]"
              :style="{
                color: activeHeading === h.id
                  ? (isDark ? '#F0ECE6' : '#1A1613')
                  : (isDark ? '#6B6058' : '#B5A99A')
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
    <footer class="border-t mt-24" :style="{ marginLeft: drawerOpen ? '260px' : '0', borderColor: isDark ? '#2A2723' : '#E8E2DA', transition: 'margin-left 0.3s ease' }">
      <div class="max-w-5xl mx-auto px-6 py-10">
        <div class="flex flex-col md:flex-row items-center justify-between gap-4">
          <div class="flex items-center gap-2">
            <span class="font-serif font-semibold" :style="{ color: isDark ? '#F0ECE6' : '#1A1613' }">Echo</span>
            <span class="font-serif font-semibold" style="color: var(--accent);">Garden</span>
          </div>
          <p class="text-sm" :style="{ color: isDark ? '#6B6058' : '#B5A99A' }">在知识的花园里，播种与收获</p>
          <p class="text-xs" :style="{ color: isDark ? '#6B6058' : '#B5A99A' }">© {{ new Date().getFullYear() }}</p>
        </div>
      </div>
    </footer>

    <!-- Back to top -->
    <button
      v-show="showBackTop"
      @click="scrollToTop"
      class="fixed bottom-6 left-6 w-10 h-10 rounded-full border flex items-center justify-center transition-all hover:opacity-70"
      :style="{ background: isDark ? '#1E1C19' : '#FFFFFF', borderColor: isDark ? '#2A2723' : '#E8E2DA', color: isDark ? '#F0ECE6' : '#1A1613' }"
    >
      ↑
    </button>

    <!-- AI FAB -->
    <div
      v-if="!showAiChat"
      class="fixed bottom-6 right-6 w-12 h-12 rounded-full flex items-center justify-center cursor-pointer backdrop-blur-md border transition-transform hover:scale-105"
      :style="{ background: isDark ? 'rgba(20,18,16,0.6)' : 'rgba(250,248,245,0.6)', borderColor: isDark ? '#2A2723' : '#E8E2DA', color: isDark ? '#F0ECE6' : '#1A1613' }"
      @click="showAiChat = true"
    >
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
      </svg>
    </div>

    <!-- AI Chat Panel -->
    <div
      v-if="showAiChat"
      class="fixed top-14 right-0 bottom-0 w-full md:w-96 flex flex-col z-40 border-l shadow-xl"
      :style="{ background: isDark ? '#141210' : '#FAF8F5', borderColor: isDark ? '#2A2723' : '#E8E2DA' }"
    >
      <div class="flex items-center justify-between px-4 py-3 border-b" :style="{ borderColor: isDark ? '#2A2723' : '#E8E2DA' }">
        <div class="flex items-center gap-2">
          <div class="w-2 h-2 rounded-full" style="background: var(--accent);"></div>
          <span class="text-sm font-medium" :style="{ color: isDark ? '#F0ECE6' : '#1A1613' }">AI 助手</span>
        </div>
        <button @click="showAiChat = false" class="p-1 rounded hover:opacity-70" :style="{ color: isDark ? '#6B6058' : '#B5A99A' }">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
        </button>
      </div>
      <div class="flex-1 overflow-y-auto p-4 flex flex-col gap-3" ref="aiMessagesRef">
        <div
          v-for="(msg, i) in aiMessages"
          :key="i"
          :class="['flex', msg.role === 'user' ? 'justify-end' : 'justify-start']"
        >
          <div
            class="max-w-[85%] px-3.5 py-2.5 rounded-2xl text-sm leading-relaxed"
            :style="{
              background: msg.role === 'user' ? (isDark ? '#7A9A70' : '#5B7553') : (isDark ? '#1E1C19' : '#FFFFFF'),
              color: msg.role === 'user' ? '#fff' : (isDark ? '#F0ECE6' : '#1A1613'),
              border: msg.role === 'user' ? 'none' : `1px solid ${isDark ? '#2A2723' : '#E8E2DA'}`,
              borderBottomRightRadius: msg.role === 'user' ? '4px' : '16px',
              borderBottomLeftRadius: msg.role === 'assistant' ? '4px' : '16px'
            }"
          >
            <div v-html="renderMarkdown(msg.text)"></div>
          </div>
        </div>
        <div v-if="aiThinking" class="flex justify-start">
          <span class="inline-flex gap-1 py-2.5">
            <span class="typing-dot">·</span>
            <span class="typing-dot">·</span>
            <span class="typing-dot">·</span>
          </span>
        </div>
      </div>
      <div class="p-3 border-t" :style="{ borderColor: isDark ? '#2A2723' : '#E8E2DA' }">
        <div class="flex gap-2">
          <input
            v-model="aiInput"
            @keyup.enter="handleAiSend"
            :disabled="aiTyping"
            placeholder="问点什么..."
            class="flex-1 px-3.5 py-2.5 rounded-xl text-sm outline-none border transition-colors"
            :style="{ background: isDark ? '#1E1C19' : '#FFFFFF', borderColor: isDark ? '#2A2723' : '#E8E2DA', color: isDark ? '#F0ECE6' : '#1A1613' }"
          />
          <button
            v-if="!aiTyping"
            @click="handleAiSend"
            :disabled="!aiInput.trim()"
            class="w-10 h-10 rounded-full border flex items-center justify-center transition-opacity"
            :style="{ background: isDark ? '#141210' : '#FAF8F5', borderColor: isDark ? '#F0ECE6' : '#1A1613', color: isDark ? '#F0ECE6' : '#1A1613', opacity: aiInput.trim() ? 1 : 0.4 }"
          >
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/>
            </svg>
          </button>
          <button
            v-else
            @click="stopAiTyping"
            class="w-10 h-10 rounded-full border flex items-center justify-center"
            :style="{ background: isDark ? '#141210' : '#FAF8F5', borderColor: isDark ? '#F0ECE6' : '#1A1613', color: isDark ? '#F0ECE6' : '#1A1613' }"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
              <rect x="6" y="6" width="12" height="12" rx="2"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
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
let typewriterTimer = null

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

function scrollToHeading(id) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  activeHeading.value = id
}

function scrollToTop() { window.scrollTo({ top: 0, behavior: 'smooth' }) }

function onScroll() {
  showBackTop.value = window.scrollY > 300
  for (let i = headings.value.length - 1; i >= 0; i--) {
    const el = document.getElementById(headings.value[i].id)
    if (el && el.getBoundingClientRect().top <= 100) {
      activeHeading.value = headings.value[i].id
      break
    }
  }
}

function scrollToAiBottom() {
  nextTick(() => { if (aiMessagesRef.value) aiMessagesRef.value.scrollTop = aiMessagesRef.value.scrollHeight })
}

function stopAiTyping() {
  if (typewriterTimer) { clearInterval(typewriterTimer); typewriterTimer = null }
  aiTyping.value = false
  aiThinking.value = false
}

function typewriterEffect(msgIndex, fullText, speed = 18) {
  return new Promise((resolve) => {
    let i = 0
    typewriterTimer = setInterval(() => {
      if (i < fullText.length) {
        aiMessages.value[msgIndex].text += fullText[i]
        i++
        scrollToAiBottom()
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
  aiTyping.value = true
  aiThinking.value = true
  scrollToAiBottom()
  try {
    const res = await fetch(`${apiBase}/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: `关于文章《${article.value?.title}》：${msg}`, sessionId: `article-${route.params.slug}` })
    })
    if (!res.ok) throw new Error(`HTTP ${res.status}`)
    const data = await res.json()
    aiThinking.value = false
    aiMessages.value.push({ role: 'assistant', text: '' })
    const idx = aiMessages.value.length - 1
    await typewriterEffect(idx, data.message || '暂无回复')
    aiTyping.value = false
  } catch {
    aiMessages.value.push({ role: 'assistant', text: '请求失败，请稍后重试。' })
    aiThinking.value = false
    aiTyping.value = false
  } finally {
    scrollToAiBottom()
  }
}

function renderMarkdown(text) {
  return text ? marked.parse(text) : ''
}

onMounted(async () => {
  window.addEventListener('scroll', onScroll)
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
</script>

<style scoped>
.toc-item {
  display: block;
  padding: 0.3rem 0.75rem;
  font-size: 0.8125rem;
  text-decoration: none;
  border-radius: 6px;
  transition: all 0.15s;
  line-height: 1.5;
}
.toc-level-2 { padding-left: 1.25rem; }
.toc-level-3 { padding-left: 1.75rem; font-size: 0.75rem; }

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
</style>

<template>
  <div class="prose-article">
    <template v-for="(seg, idx) in segments" :key="idx">
      <ClientOnly v-if="seg.type === 'mermaid'">
        <MermaidDiagram :code="seg.code" />
      </ClientOnly>

      <div v-else-if="seg.type === 'code'" class="my-7 rounded-2xl border border-black/[0.09] dark:border-white/[0.11] bg-[#FFFFFF] dark:bg-[#111115] overflow-hidden shadow-[0_6px_24px_-10px_rgba(20,20,19,0.09)] dark:shadow-[0_14px_36px_-12px_rgba(0,0,0,0.65)]">
        <div class="flex items-center justify-between px-4 py-2.5 bg-[#F3F2EE] dark:bg-[#18181E] border-b border-black/[0.07] dark:border-white/[0.08]">
          <div class="flex items-center gap-2.5">
            <span class="inline-flex items-center gap-1.5" aria-hidden="true">
              <span class="w-2.5 h-2.5 rounded-full bg-[#E06C65]/75 dark:bg-[#E06C65]/65"></span>
              <span class="w-2.5 h-2.5 rounded-full bg-[#E5B85C]/75 dark:bg-[#E5B85C]/65"></span>
              <span class="w-2.5 h-2.5 rounded-full bg-[#68B67A]/75 dark:bg-[#68B67A]/65"></span>
            </span>
            <span class="px-2 py-0.5 rounded-md bg-black/[0.05] dark:bg-white/[0.08] text-[10px] text-txt-secondary dark:text-txt-dark-secondary uppercase font-mono tracking-wider select-none font-semibold">
              {{ seg.lang || 'text' }}
            </span>
          </div>
          <button
            type="button"
            @click="copyCode(idx, seg.code)"
            class="px-2.5 py-1 rounded-lg border border-transparent hover:border-black/10 dark:hover:border-white/10 hover:bg-white/80 dark:hover:bg-white/[0.06] text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-all flex items-center gap-1.5 focus:outline-none cursor-pointer"
            title="复制代码"
          >
            <template v-if="copiedIndex === idx">
              <svg class="w-3.5 h-3.5 text-emerald-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
              <span class="text-[11px] text-emerald-500 font-medium">已复制</span>
            </template>
            <template v-else>
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>
              <span class="text-[11px] font-medium">复制</span>
            </template>
          </button>
        </div>
        <pre class="code-scroll bg-transparent p-5 pb-4 overflow-x-auto text-[13.5px] font-mono leading-[1.7] !mb-0 !border-0 !rounded-none"><code class="text-txt dark:text-txt-dark">{{ seg.code }}</code></pre>
      </div>

      <div
        v-else-if="seg.type === 'math'"
        class="my-6 overflow-x-auto py-3 px-4 flex justify-center bg-accent-light/25 dark:bg-white/[0.02] rounded-xl border border-border/50 dark:border-border-dark/60"
        v-html="seg.html"
      ></div>

      <div v-else v-html="seg.html"></div>
    </template>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { Marked } from 'marked'
import katex from 'katex'
import 'katex/dist/katex.min.css'

const props = defineProps({
  content: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['headings'])
const copiedIndex = ref(null)
let copyTimer = null

function escapeHtml(raw) {
  return String(raw)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
}

function slugify(text) {
  return String(text || '')
    .toLowerCase()
    .replace(/<[^>]*>/g, '')
    .replace(/[`*_~]/g, '')
    .replace(/[^\w\u4e00-\u9fff]+/g, '-')
    .replace(/^-|-$/g, '') || 'section'
}

function renderMathString(expr, displayMode) {
  try {
    return katex.renderToString(expr, { displayMode, throwOnError: false })
  } catch {
    const safe = escapeHtml(expr)
    return displayMode ? `<pre>$$${safe}$$</pre>` : `<code>$${safe}$</code>`
  }
}

/**
 * Only transform inline $...$ math outside <code>...</code> tags so shell variables
 * like `$HOME ... $PATH` inside inline code are never corrupted.
 */
function renderInlineMathSafe(html) {
  const parts = html.split(/(<code\b[^>]*>[\s\S]*?<\/code>)/gi)
  return parts
    .map((part, idx) => {
      if (idx % 2 === 1) return part
      return part.replace(/(?<!\$)\$(?!\$)([^$\n<]+?)\$(?!\$)/g, (_, expr) => {
        return renderMathString(expr.trim(), false)
      })
    })
    .join('')
}

const parsed = computed(() => {
  const md = props.content || ''
  if (!md.trim()) {
    return { segments: [], headings: [] }
  }

  const headings = []
  const slugCounts = new Map()
  const uniqueSlug = (text) => {
    const base = slugify(text)
    const count = (slugCounts.get(base) || 0) + 1
    slugCounts.set(base, count)
    return count === 1 ? base : `${base}-${count}`
  }

  const mdInstance = new Marked({ breaks: true, gfm: true })
  mdInstance.use({
    renderer: {
      heading({ tokens, depth, text }) {
        const inner = this.parser.parseInline(tokens)
        if (depth <= 3) {
          const id = uniqueSlug(text)
          headings.push({ level: depth, text: text.trim(), id })
          return `<h${depth} id="${id}">${inner}</h${depth}>\n`
        }
        return `<h${depth}>${inner}</h${depth}>\n`
      }
    }
  })

  const tokens = mdInstance.lexer(md)
  const segments = []
  let htmlChunkTokens = []

  const flushHtml = () => {
    if (!htmlChunkTokens.length) return
    let html = mdInstance.parser(htmlChunkTokens)
    // Sanitize raw markdown HTML BEFORE injecting KaTeX markup.
    html = sanitizeHtml(html)
    html = html.replace(/\$\$([\s\S]+?)\$\$/g, (_, expr) => {
      return `<div class="my-4 overflow-x-auto py-2 flex justify-center">${renderMathString(expr.trim(), true)}</div>`
    })
    html = renderInlineMathSafe(html)
    html = html.replace(/<table(\b[^>]*)>([\s\S]*?)<\/table>/g, '<div class="prose-table-wrap"><table$1>$2</table></div>')
    segments.push({ type: 'html', html })
    htmlChunkTokens = []
  }

  for (const token of tokens) {
    if (token.type === 'code') {
      flushHtml()
      const lang = (token.lang || '').trim().toLowerCase()
      if (lang === 'mermaid') {
        segments.push({ type: 'mermaid', code: token.text })
      } else {
        segments.push({ type: 'code', lang: token.lang || '', code: token.text })
      }
    } else if (token.type === 'paragraph' && /^\$\$[\s\S]+\$\$$/.test(token.text.trim())) {
      flushHtml()
      const expr = token.text.trim().slice(2, -2).trim()
      segments.push({ type: 'math', html: renderMathString(expr, true) })
    } else {
      htmlChunkTokens.push(token)
    }
  }
  flushHtml()

  return { segments, headings }
})

const segments = computed(() => parsed.value.segments)

watch(
  () => parsed.value.headings,
  (val) => {
    emit('headings', val)
  },
  { immediate: true }
)

async function copyCode(idx, code) {
  try {
    await navigator.clipboard.writeText(code)
    copiedIndex.value = idx
    if (copyTimer) clearTimeout(copyTimer)
    copyTimer = setTimeout(() => {
      if (copiedIndex.value === idx) copiedIndex.value = null
      copyTimer = null
    }, 2000)
  } catch (e) {
    console.error('Copy failed', e)
  }
}

onBeforeUnmount(() => {
  if (copyTimer) {
    clearTimeout(copyTimer)
    copyTimer = null
  }
})
</script>

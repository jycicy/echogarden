<template>
  <div class="prose-article">
    <template v-for="(seg, idx) in segments" :key="idx">
      <ClientOnly v-if="seg.type === 'mermaid'">
        <MermaidDiagram :code="seg.code" />
      </ClientOnly>

      <div v-else-if="seg.type === 'code'" class="my-6 border border-border dark:border-border-dark rounded-xl overflow-hidden shadow-sm">
        <div class="flex items-center justify-between px-4 py-2 bg-accent-light/30 dark:bg-white/[0.03] border-b border-border dark:border-border-dark">
          <span class="text-[10px] text-txt-muted dark:text-txt-dark-muted uppercase font-mono tracking-wider select-none font-semibold">
            {{ seg.lang || 'text' }}
          </span>
          <button
            type="button"
            @click="copyCode(idx, seg.code)"
            class="text-xs text-txt-muted dark:text-txt-dark-muted hover:text-accent dark:hover:text-accent-dark transition-colors flex items-center gap-1.5 focus:outline-none cursor-pointer"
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
        <pre class="bg-bg-elevated dark:bg-bg-dark-elevated p-4 overflow-x-auto text-[13px] font-mono leading-relaxed !mb-0 !border-0 !rounded-none"><code class="text-txt dark:text-txt-dark">{{ seg.code }}</code></pre>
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
import { computed, ref, watch } from 'vue'
import { marked } from 'marked'
import katex from 'katex'

const props = defineProps({
  content: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['headings'])
const copiedIndex = ref(null)

function slugify(text) {
  return text
    .toLowerCase()
    .replace(/<[^>]*>/g, '')
    .replace(/[^\w\u4e00-\u9fff]+/g, '-')
    .replace(/^-|-$/g, '')
}

function renderMathString(expr, displayMode) {
  try {
    return katex.renderToString(expr, { displayMode, throwOnError: false })
  } catch {
    return displayMode ? `<pre>$$${expr}$$</pre>` : `<code>$${expr}$</code>`
  }
}

function renderInlineMath(html) {
  return html.replace(/(?<!\$)\$(?!\$)([^$\n]+?)\$(?!\$)/g, (_, expr) => {
    return renderMathString(expr.trim(), false)
  })
}

const parsed = computed(() => {
  const md = props.content || ''
  if (!md.trim()) {
    return { segments: [], headings: [] }
  }

  marked.setOptions({ breaks: true, gfm: true })
  const tokens = marked.lexer(md)
  const segments = []
  const headings = []
  let htmlChunkTokens = []

  const flushHtml = () => {
    if (!htmlChunkTokens.length) return
    // Extract headings before parsing
    for (const tok of htmlChunkTokens) {
      if (tok.type === 'heading' && tok.depth <= 3) {
        headings.push({
          level: tok.depth,
          text: tok.text.trim(),
          id: slugify(tok.text.trim())
        })
      }
    }
    let html = marked.parser(htmlChunkTokens)
    for (const h of headings) {
      const safe = h.text.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
      html = html.replace(new RegExp(`(<h${h.level})(>)(${safe})`), `$1 id="${h.id}"$2$3`)
    }
    // Render block math $$...$$ inside paragraphs if present
    html = html.replace(/\$\$([\s\S]+?)\$\$/g, (_, expr) => {
      return `<div class="my-4 overflow-x-auto py-2 flex justify-center">${renderMathString(expr.trim(), true)}</div>`
    })
    html = renderInlineMath(html)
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
    setTimeout(() => {
      if (copiedIndex.value === idx) copiedIndex.value = null
    }, 2000)
  } catch (e) {
    console.error('Copy failed', e)
  }
}
</script>

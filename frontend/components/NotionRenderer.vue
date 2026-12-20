<template>
  <div class="prose-article">
    <template v-for="(block, index) in groupedBlocks" :key="block.id || index">
      <!-- 1. Paragraph -->
      <p 
        v-if="block.type === 'paragraph'" 
        v-html="renderParagraph(block)"
        :class="{ 'my-4': true, 'opacity-0 select-none': isParagraphEmpty(block) }"
      ></p>

      <!-- 2. Headings -->
      <h1 v-else-if="block.type === 'heading_1'" :id="getHeadingId(block)" class="font-bold" v-html="renderRichText(block.heading_1.rich_text)"></h1>
      <h2 v-else-if="block.type === 'heading_2'" :id="getHeadingId(block)" class="font-bold" v-html="renderRichText(block.heading_2.rich_text)"></h2>
      <h3 v-else-if="block.type === 'heading_3'" :id="getHeadingId(block)" class="font-bold" v-html="renderRichText(block.heading_3.rich_text)"></h3>

      <!-- 3. Bulleted List Container -->
      <ul v-else-if="block.type === 'bulleted_list'" class="list-disc pl-6 my-4 space-y-1">
        <li v-for="item in block.items" :key="item.id" class="leading-relaxed">
          <span v-html="renderRichText(item.bulleted_list_item.rich_text)"></span>
          <!-- Recursive Children rendering -->
          <div v-if="item.children && item.children.length" class="mt-1">
            <NotionRenderer :blocks="item.children" />
          </div>
        </li>
      </ul>

      <!-- 4. Numbered List Container -->
      <ol v-else-if="block.type === 'numbered_list'" class="list-decimal pl-6 my-4 space-y-1">
        <li v-for="item in block.items" :key="item.id" class="leading-relaxed">
          <span v-html="renderRichText(item.numbered_list_item.rich_text)"></span>
          <!-- Recursive Children rendering -->
          <div v-if="item.children && item.children.length" class="mt-1">
            <NotionRenderer :blocks="item.children" />
          </div>
        </li>
      </ol>

      <!-- 5. Code Block (with Mermaid Diagram support) -->
      <template v-else-if="block.type === 'code'">
        <ClientOnly v-if="block.code.language === 'mermaid'">
          <MermaidDiagram :code="getCodeContent(block)" />
        </ClientOnly>
        <div v-else class="my-7 rounded-2xl border border-black/[0.09] dark:border-white/[0.11] bg-[#FFFFFF] dark:bg-[#111115] overflow-hidden shadow-[0_6px_24px_-10px_rgba(20,20,19,0.09)] dark:shadow-[0_14px_36px_-12px_rgba(0,0,0,0.65)]">
          <!-- Code Block Header -->
          <div class="flex items-center justify-between px-4 py-2.5 bg-[#F3F2EE] dark:bg-[#18181E] border-b border-black/[0.07] dark:border-white/[0.08]">
            <div class="flex items-center gap-2.5">
              <span class="inline-flex items-center gap-1.5" aria-hidden="true">
                <span class="w-2.5 h-2.5 rounded-full bg-[#E06C65]/75 dark:bg-[#E06C65]/65"></span>
                <span class="w-2.5 h-2.5 rounded-full bg-[#E5B85C]/75 dark:bg-[#E5B85C]/65"></span>
                <span class="w-2.5 h-2.5 rounded-full bg-[#68B67A]/75 dark:bg-[#68B67A]/65"></span>
              </span>
              <span class="px-2 py-0.5 rounded-md bg-black/[0.05] dark:bg-white/[0.08] text-[10px] text-txt-secondary dark:text-txt-dark-secondary uppercase font-mono tracking-wider select-none font-semibold">
                {{ block.code.language }}
              </span>
            </div>
            <button 
              @click="copyCode(block)" 
              class="px-2.5 py-1 rounded-lg border border-transparent hover:border-black/10 dark:hover:border-white/10 hover:bg-white/80 dark:hover:bg-white/[0.06] text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-all flex items-center gap-1.5 focus:outline-none cursor-pointer"
              title="复制代码"
            >
              <template v-if="copiedBlockId === block.id">
                <svg class="w-3.5 h-3.5 text-emerald-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>
                <span class="text-[11px] text-emerald-500 font-medium">已复制</span>
              </template>
              <template v-else>
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>
                <span class="text-[11px] font-medium">复制</span>
              </template>
            </button>
          </div>
          <!-- Code Content -->
          <pre class="code-scroll bg-transparent p-5 pb-4 overflow-x-auto text-[13.5px] font-mono leading-[1.7] !mb-0 !border-0 !rounded-none"><code class="text-txt dark:text-txt-dark">{{ getCodeContent(block) }}</code></pre>
        </div>
      </template>

      <!-- 6. Quote Block -->
      <blockquote 
        v-else-if="block.type === 'quote'" 
        class="border-l-4 border-accent dark:border-accent-dark pl-4 my-6 not-italic text-txt-secondary dark:text-txt-dark-secondary leading-relaxed"
        v-html="renderRichText(block.quote.rich_text)"
      ></blockquote>

      <!-- 7. Callout Block -->
      <div 
        v-else-if="block.type === 'callout'" 
        class="flex items-start gap-3.5 p-4 my-6 rounded-xl bg-accent-light/40 dark:bg-accent-dark/10 border border-accent/20 dark:border-accent-dark/25 backdrop-blur-[2px]"
      >
        <span class="text-xl flex-shrink-0 select-none" v-if="block.callout.icon?.emoji">
          {{ block.callout.icon.emoji }}
        </span>
        <div class="flex-grow text-[15px] leading-relaxed text-txt dark:text-txt-dark" v-html="renderRichText(block.callout.rich_text)"></div>
      </div>

      <!-- 8. Divider -->
      <hr v-else-if="block.type === 'divider'" class="my-8 border-border dark:border-border-dark" />

      <!-- 8.5 Math Equation Block -->
      <div 
        v-else-if="block.type === 'equation'" 
        class="my-6 overflow-x-auto py-3 px-4 flex justify-center bg-accent-light/25 dark:bg-white/[0.02] rounded-xl border border-border/50 dark:border-border-dark/60"
        v-html="renderMath(block.equation.expression, true)"
      ></div>

      <!-- 9. Image Block -->
      <figure v-else-if="block.type === 'image'" class="my-6 flex flex-col items-center">
        <img 
          :src="getImageUrl(block)" 
          alt="Article Image" 
          class="rounded-xl border border-border dark:border-border-dark max-w-full h-auto max-h-[550px] shadow-sm object-contain"
        />
        <figcaption 
          v-if="block.image.caption && block.image.caption.length" 
          class="text-xs text-txt-muted dark:text-txt-dark-muted mt-2 text-center"
          v-html="renderRichText(block.image.caption)"
        ></figcaption>
      </figure>

      <!-- 10. Table Block -->
      <div v-else-if="block.type === 'table'" class="my-7 overflow-x-auto rounded-2xl border border-black/[0.09] dark:border-white/[0.10] bg-[#FFFFFF] dark:bg-[#141418] shadow-[0_6px_24px_-12px_rgba(20,20,19,0.08)] dark:shadow-[0_12px_32px_-12px_rgba(0,0,0,0.58)]">
        <table class="w-full text-left text-sm border-collapse m-0">
          <thead v-if="block.table?.has_column_header && block.children && block.children.length" class="bg-[#F4F3EF] dark:bg-[#1B1B22] border-b border-black/[0.10] dark:border-white/[0.10]">
            <tr>
              <th 
                v-for="(cell, cIndex) in block.children[0].table_row.cells" 
                :key="cIndex" 
                class="px-4 py-3 text-[13px] font-semibold text-txt dark:text-txt-dark whitespace-nowrap border-0"
                v-html="renderRichText(cell)"
              ></th>
            </tr>
          </thead>
          <tbody>
            <tr 
              v-for="(row, rIndex) in getTableBodyRows(block)" 
              :key="row.id || rIndex"
              class="border-b border-black/[0.065] dark:border-white/[0.065] last:border-0 hover:bg-black/[0.025] dark:hover:bg-white/[0.03] transition-colors"
            >
              <td 
                v-for="(cell, cIndex) in row.table_row.cells" 
                :key="cIndex" 
                class="px-4 py-3 align-top text-txt-secondary dark:text-txt-dark-secondary first:text-txt dark:first:text-txt-dark first:font-medium border-0"
                v-html="renderRichText(cell)"
              ></td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 11. To-Do Block -->
      <div v-else-if="block.type === 'to_do'" class="flex items-center gap-2.5 my-2.5 leading-relaxed">
        <input 
          type="checkbox" 
          :checked="block.to_do.checked" 
          disabled 
          class="w-4 h-4 rounded border-border dark:border-border-dark text-accent dark:text-accent-dark focus:ring-accent accent-accent flex-shrink-0 cursor-not-allowed"
        />
        <span :class="{ 'line-through text-txt-muted dark:text-txt-dark-muted': block.to_do.checked }" v-html="renderRichText(block.to_do.rich_text)"></span>
      </div>

      <!-- 12. Toggle Block -->
      <details v-else-if="block.type === 'toggle'" class="my-4 border border-border/60 dark:border-border-dark/60 rounded-xl p-4 bg-accent-light/5">
        <summary class="font-medium cursor-pointer focus:outline-none select-none hover:text-accent dark:hover:text-accent-dark transition-colors" v-html="renderRichText(block.toggle.rich_text)"></summary>
        <div class="mt-3 pl-4 border-l border-border/80 dark:border-border-dark/80">
          <NotionRenderer v-if="block.children" :blocks="block.children" />
        </div>
      </details>

      <!-- 13. Bookmark Block -->
      <div v-else-if="block.type === 'bookmark'" class="my-4">
        <a 
          :href="safeHref(block.bookmark.url)" 
          target="_blank" 
          rel="noopener noreferrer"
          class="flex flex-col sm:flex-row items-stretch justify-between border border-border dark:border-border-dark hover:border-accent/40 dark:hover:border-accent-dark/40 rounded-xl overflow-hidden bg-bg-elevated dark:bg-bg-dark-elevated hover:bg-accent-light/20 dark:hover:bg-white/[0.03] transition-all duration-200"
        >
          <div class="p-4 flex flex-col justify-between flex-grow min-w-0">
            <div class="text-[14px] font-semibold truncate text-txt dark:text-txt-dark" v-html="renderRichText(block.bookmark.caption || [{ plain_text: block.bookmark.url }])"></div>
            <div class="text-[11px] text-accent dark:text-accent-dark mt-2 flex items-center gap-1.5 font-mono">
              <svg class="w-3.5 h-3.5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg>
              <span class="truncate">{{ block.bookmark.url }}</span>
            </div>
          </div>
        </a>
      </div>

      <!-- 14. Embed Block -->
      <div v-else-if="block.type === 'embed'" class="my-6 flex justify-center">
        <a 
          :href="safeHref(block.embed.url)" 
          target="_blank" 
          rel="noopener noreferrer"
          class="inline-flex items-center gap-2 px-4 py-2 border border-border dark:border-border-dark rounded-xl hover:bg-accent-light/25 dark:hover:bg-white/[0.04] text-sm text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark transition-all duration-200"
        >
          <svg class="w-4 h-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></svg>
          <span>查看外部嵌入内容 ({{ block.embed.url }})</span>
        </a>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, inject, provide, ref, watch } from 'vue'
import katex from 'katex'
import 'katex/dist/katex.min.css'

const props = defineProps({
  blocks: {
    type: Array,
    required: true,
    default: () => []
  }
})

const emit = defineEmits(['headings'])
const copiedBlockId = ref(null)

// The root renderer owns heading IDs for the whole recursive tree, so nested
// headings in lists/toggles get the same unique IDs that the TOC receives.
const parentHeadingContext = inject('echogardenNotionHeadings', null)
const isHeadingRoot = !parentHeadingContext
const headingContext = parentHeadingContext || { ids: new Map(), headings: [] }
if (isHeadingRoot) {
  provide('echogardenNotionHeadings', headingContext)
}

function headingText(block) {
  const richText = block[block.type]?.rich_text
  if (!richText || !richText.length) return ''
  return richText.map(t => t.plain_text || '').join('').trim()
}

function slugifyHeading(text) {
  return text.toLowerCase().replace(/<[^>]*>/g, '').replace(/[^\w一-鿿]+/g, '-').replace(/^-|-$/g, '') || 'heading'
}

function collectHeadings(blocks, context, counts) {
  for (const block of blocks || []) {
    const level = { heading_1: 1, heading_2: 2, heading_3: 3 }[block.type]
    if (level) {
      const text = headingText(block)
      if (text) {
        const base = slugifyHeading(text)
        const seen = counts.get(base) || 0
        counts.set(base, seen + 1)
        const id = seen === 0 ? base : `${base}-${seen + 1}`
        context.ids.set(block.id || block, id)
        context.headings.push({ id, text, level })
      }
    }
    if (Array.isArray(block.children)) {
      // Table children are rows, not rendered heading blocks.
      if (block.type !== 'table') collectHeadings(block.children, context, counts)
    }
    if (Array.isArray(block.items)) {
      for (const item of block.items) {
        if (Array.isArray(item.children)) collectHeadings(item.children, context, counts)
      }
    }
  }
}

function refreshHeadings() {
  if (!isHeadingRoot) return
  headingContext.ids = new Map()
  headingContext.headings = []
  collectHeadings(props.blocks, headingContext, new Map())
  emit('headings', [...headingContext.headings])
}

if (isHeadingRoot) {
  watch(() => props.blocks, refreshHeadings, { immediate: true })
}


async function copyCode(block) {
  const code = getCodeContent(block)
  try {
    await navigator.clipboard.writeText(code)
    copiedBlockId.value = block.id
    setTimeout(() => {
      if (copiedBlockId.value === block.id) {
        copiedBlockId.value = null
      }
    }, 2000)
  } catch (err) {
    console.error('Failed to copy code block:', err)
  }
}

// Group adjacent list items together to wrap them nicely in <ul> / <ol>
const groupedBlocks = computed(() => {
  const result = []
  let currentList = null

  for (const block of props.blocks) {
    if (block.type === 'bulleted_list_item') {
      if (!currentList || currentList.type !== 'bulleted_list') {
        currentList = { type: 'bulleted_list', items: [] }
        result.push(currentList)
      }
      currentList.items.push(block)
    } else if (block.type === 'numbered_list_item') {
      if (!currentList || currentList.type !== 'numbered_list') {
        currentList = { type: 'numbered_list', items: [] }
        result.push(currentList)
      }
      currentList.items.push(block)
    } else {
      currentList = null
      result.push(block)
    }
  }

  return result
})

// Helper to check if a paragraph block is empty (Notion blank line)
function isParagraphEmpty(block) {
  const richText = block.paragraph?.rich_text
  return !richText || richText.length === 0
}

// Render paragraph text, using non-breaking space for empty lines to preserve height
function renderParagraph(block) {
  if (isParagraphEmpty(block)) {
    return '&nbsp;'
  }
  return renderRichText(block.paragraph.rich_text)
}

// Extract plain text for code blocks
function getCodeContent(block) {
  const richText = block.code?.rich_text
  if (!richText || !richText.length) return ''
  return richText.map(t => t.plain_text).join('')
}

// Handle Notion Image URL localization
function getImageUrl(block) {
  const type = block.image?.type
  if (type === 'external') {
    return block.image.external?.url || ''
  } else if (type === 'file') {
    return block.image.file?.url || ''
  }
  return ''
}

// Render Notion's rich text annotation mapping (bold, italic, strikethrough, code, href, etc.)
function renderRichText(richText) {
  if (!richText || !richText.length) return ''

  return richText.map(t => {
    if (t.type === 'equation') {
      return renderMath(t.equation?.expression || '', false)
    }

    let text = escapeHtml(t.plain_text)
    const ann = t.annotations

    if (ann) {
      if (ann.bold) text = `<strong>${text}</strong>`
      if (ann.italic) text = `<em>${text}</em>`
      if (ann.strikethrough) text = `<del>${text}</del>`
      if (ann.underline) text = `<u>${text}</u>`
      if (ann.code) {
        text = `<code class="px-1.5 py-0.5 rounded-md bg-black/[0.068] dark:bg-white/[0.11] border border-black/[0.11] dark:border-white/[0.16] text-txt dark:text-txt-dark text-[0.85em] font-medium font-mono">${text}</code>`
      }
      if (ann.color && ann.color !== 'default') {
        const colorClass = getColorClass(ann.color)
        text = `<span class="${colorClass}">${text}</span>`
      }
    }

    if (t.href && isSafeUrl(t.href)) {
      text = `<a href="${escapeHtml(t.href)}" target="_blank" rel="noopener noreferrer" class="text-accent dark:text-accent-dark underline hover:opacity-80 transition-colors duration-200">${text}</a>`
    }

    return text
  }).join('')
}

// Simple HTML escaping helper
function escapeHtml(unsafe) {
  return unsafe
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;")
}

// Generate matching anchor ID for TOC links
function getHeadingId(block) {
  return headingContext.ids.get(block.id || block) || slugifyHeading(headingText(block))
}

// Slice body rows from column header if configured
function getTableBodyRows(block) {
  if (!block.children || !block.children.length) return []
  if (block.table?.has_column_header) {
    return block.children.slice(1)
  }
  return block.children
}

// Map Notion rich text colors to Tailwind CSS classes
function getColorClass(color) {
  switch (color) {
    case 'gray': return 'text-txt-muted dark:text-txt-dark-muted'
    case 'brown': return 'text-amber-800 dark:text-amber-300'
    case 'orange': return 'text-orange-500 dark:text-orange-400'
    case 'yellow': return 'text-yellow-600 dark:text-yellow-400'
    case 'green': return 'text-green-600 dark:text-green-400'
    case 'blue': return 'text-blue-500 dark:text-blue-400'
    case 'purple': return 'text-purple-500 dark:text-purple-400'
    case 'pink': return 'text-pink-500 dark:text-pink-400'
    case 'red': return 'text-red-500 dark:text-red-400'
    
    case 'gray_background': return 'bg-gray-100 dark:bg-gray-800 px-1 py-0.5 rounded text-[14px]'
    case 'brown_background': return 'bg-amber-100/50 dark:bg-amber-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'orange_background': return 'bg-orange-100/50 dark:bg-orange-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'yellow_background': return 'bg-yellow-100/50 dark:bg-yellow-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'green_background': return 'bg-green-100/50 dark:bg-green-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'blue_background': return 'bg-blue-100/50 dark:bg-blue-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'purple_background': return 'bg-purple-100/50 dark:bg-purple-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'pink_background': return 'bg-pink-100/50 dark:bg-pink-950/30 px-1 py-0.5 rounded text-[14px]'
    case 'red_background': return 'bg-red-100/50 dark:bg-red-950/30 px-1 py-0.5 rounded text-[14px]'
    default: return ''
  }
}

// Render LaTeX formula using KaTeX (supports inline and display modes)
function renderMath(expression, displayMode = false) {
  try {
    return katex.renderToString(expression, {
      displayMode,
      throwOnError: false
    })
  } catch (e) {
    console.error('KaTeX rendering error:', e)
    return displayMode
      ? `<pre class="text-xs text-red-500 font-mono">$$${escapeHtml(expression)}$$</pre>`
      : `<code class="text-red-500">$${escapeHtml(expression)}$$</code>`
  }
}
</script>

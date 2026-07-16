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
        <div v-else class="my-6 border border-border dark:border-border-dark rounded-xl overflow-hidden shadow-sm">
          <!-- Code Block Header -->
          <div class="flex items-center justify-between px-4 py-2 bg-accent-light/10 border-b border-border dark:border-border-dark">
            <span class="text-[10px] text-muted uppercase font-mono tracking-wider select-none font-semibold">
              {{ block.code.language }}
            </span>
            <button 
              @click="copyCode(block)" 
              class="text-xs text-muted hover:text-accent dark:hover:text-accent-dark transition-colors flex items-center gap-1 focus:outline-none"
              title="复制代码"
            >
              <template v-if="copiedBlockId === block.id">
                <span class="text-green-500">✓</span>
                <span class="text-[11px] text-green-500 font-medium">已复制</span>
              </template>
              <template v-else>
                <span>📋</span>
                <span class="text-[11px] font-medium">复制</span>
              </template>
            </button>
          </div>
          <!-- Code Content -->
          <pre class="bg-bg-elevated dark:bg-bg-dark-elevated p-4 overflow-x-auto text-[13px] font-mono leading-relaxed"><code class="text-txt dark:text-txt-dark">{{ getCodeContent(block) }}</code></pre>
        </div>
      </template>

      <!-- 6. Quote Block -->
      <blockquote 
        v-else-if="block.type === 'quote'" 
        class="border-l-4 border-accent pl-4 my-6 italic text-muted leading-relaxed"
        v-html="renderRichText(block.quote.rich_text)"
      ></blockquote>

      <!-- 7. Callout Block -->
      <div 
        v-else-if="block.type === 'callout'" 
        class="flex items-start gap-3.5 p-4 my-6 rounded-xl bg-accent-light/10 border border-accent/20 backdrop-blur-[2px]"
      >
        <span class="text-xl flex-shrink-0 select-none" v-if="block.callout.icon?.emoji">
          {{ block.callout.icon.emoji }}
        </span>
        <div class="flex-grow text-[15px] leading-relaxed text-txt dark:text-txt-dark" v-html="renderRichText(block.callout.rich_text)"></div>
      </div>

      <!-- 8. Divider -->
      <hr v-else-if="block.type === 'divider'" class="my-8 border-border" />

      <!-- 8.5 Math Equation Block -->
      <div 
        v-else-if="block.type === 'equation'" 
        class="my-6 overflow-x-auto py-3 px-4 flex justify-center bg-accent-light/5 rounded-xl border border-border/40"
        v-html="renderMath(block.equation.expression, true)"
      ></div>

      <!-- 9. Image Block -->
      <figure v-else-if="block.type === 'image'" class="my-6 flex flex-col items-center">
        <img 
          :src="getImageUrl(block)" 
          alt="Article Image" 
          class="rounded-xl border border-border max-w-full h-auto max-h-[550px] shadow-sm object-contain"
        />
        <figcaption 
          v-if="block.image.caption && block.image.caption.length" 
          class="text-xs text-muted mt-2 text-center"
          v-html="renderRichText(block.image.caption)"
        ></figcaption>
      </figure>

      <!-- 10. Table Block -->
      <div v-else-if="block.type === 'table'" class="my-6 overflow-x-auto border border-border rounded-xl">
        <table class="w-full text-left text-sm border-collapse">
          <thead v-if="block.table?.has_column_header && block.children && block.children.length" class="bg-accent-light/10 border-b border-border">
            <tr>
              <th 
                v-for="(cell, cIndex) in block.children[0].table_row.cells" 
                :key="cIndex" 
                class="px-4 py-3 font-semibold text-txt dark:text-txt-dark"
                v-html="renderRichText(cell)"
              ></th>
            </tr>
          </thead>
          <tbody>
            <tr 
              v-for="(row, rIndex) in getTableBodyRows(block)" 
              :key="row.id || rIndex"
              class="border-b border-border last:border-0 hover:bg-accent-light/5 transition-colors"
            >
              <td 
                v-for="(cell, cIndex) in row.table_row.cells" 
                :key="cIndex" 
                class="px-4 py-3 text-txt-secondary dark:text-txt-dark-secondary"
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
          class="w-4 h-4 rounded border-border text-accent focus:ring-accent accent-accent flex-shrink-0 cursor-not-allowed"
        />
        <span :class="{ 'line-through text-muted dark:text-txt-dark-muted': block.to_do.checked }" v-html="renderRichText(block.to_do.rich_text)"></span>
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
          :href="block.bookmark.url" 
          target="_blank" 
          class="flex flex-col sm:flex-row items-stretch justify-between border border-border dark:border-border-dark hover:border-accent/40 rounded-xl overflow-hidden bg-bg-elevated dark:bg-bg-elevated-dark hover:bg-accent-light/5 transition-all duration-200"
        >
          <div class="p-4 flex flex-col justify-between flex-grow min-w-0">
            <div class="text-[14px] font-semibold truncate text-txt dark:text-txt-dark" v-html="renderRichText(block.bookmark.caption || [{ plain_text: block.bookmark.url }])"></div>
            <div class="text-[11px] text-accent dark:text-accent-dark mt-2 flex items-center gap-1">
              <span>🔗</span>
              <span class="truncate">{{ block.bookmark.url }}</span>
            </div>
          </div>
        </a>
      </div>

      <!-- 14. Embed Block -->
      <div v-else-if="block.type === 'embed'" class="my-6 flex justify-center">
        <a 
          :href="block.embed.url" 
          target="_blank" 
          class="inline-flex items-center gap-2 px-4 py-2 border border-border rounded-xl hover:bg-accent-light/10 text-sm text-txt-secondary hover:text-accent transition-all duration-200"
        >
          <span>📦</span>
          <span>查看外部嵌入内容 ({{ block.embed.url }})</span>
        </a>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import katex from 'katex'

const props = defineProps({
  blocks: {
    type: Array,
    required: true,
    default: () => []
  }
})

const copiedBlockId = ref(null)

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
        text = `<code class="px-1.5 py-0.5 rounded bg-accent-light/60 dark:bg-accent-light/5 text-txt dark:text-txt-dark text-xs font-mono">${text}</code>`
      }
      if (ann.color && ann.color !== 'default') {
        const colorClass = getColorClass(ann.color)
        text = `<span class="${colorClass}">${text}</span>`
      }
    }

    if (t.href) {
      text = `<a href="${t.href}" target="_blank" class="text-accent underline hover:text-accent/80 transition-colors duration-200">${text}</a>`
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
  const type = block.type
  const richText = block[type]?.rich_text
  if (!richText || !richText.length) return ''
  const text = richText.map(t => t.plain_text).join('')
  return text.toLowerCase().replace(/<[^>]*>/g, '').replace(/[^\w一-鿿]+/g, '-').replace(/^-|-$/g, '')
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
    case 'gray': return 'text-muted'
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

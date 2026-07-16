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

      <!-- 5. Code Block -->
      <div v-else-if="block.type === 'code'" class="my-6 relative group">
        <div class="absolute right-3 top-3 text-[10px] text-muted uppercase font-mono tracking-wider select-none opacity-50 group-hover:opacity-100 transition-opacity">
          {{ block.code.language }}
        </div>
        <pre class="bg-card border border-border rounded-lg p-4 overflow-x-auto text-[13px] font-mono leading-relaxed"><code class="text-txt">{{ getCodeContent(block) }}</code></pre>
      </div>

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
        <div class="flex-grow text-[15px] leading-relaxed text-txt" v-html="renderRichText(block.callout.rich_text)"></div>
      </div>

      <!-- 8. Divider -->
      <hr v-else-if="block.type === 'divider'" class="my-8 border-border" />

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
                class="px-4 py-3 font-semibold text-txt"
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
    </template>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  blocks: {
    type: Array,
    required: true,
    default: () => []
  }
})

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
    let text = escapeHtml(t.plain_text)
    const ann = t.annotations

    if (ann) {
      if (ann.bold) text = `<strong>${text}</strong>`
      if (ann.italic) text = `<em>${text}</em>`
      if (ann.strikethrough) text = `<del>${text}</del>`
      if (ann.underline) text = `<u>${text}</u>`
      if (ann.code) {
        text = `<code class="px-1.5 py-0.5 rounded bg-accent-light text-txt text-xs font-mono">${text}</code>`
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
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 animate-fade-in-up">
    <!-- Top Action Bar -->
    <div class="flex flex-wrap items-center justify-between gap-3 mb-5">
      <div class="flex items-center gap-3">
        <NuxtLink
          to="/admin/articles"
          class="px-3.5 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark flex items-center gap-1.5 apple-spring-fast"
        >
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><polyline points="15 18 9 12 15 6"/></svg>
          <span>返回列表</span>
        </NuxtLink>
        <button
          type="button"
          @click="metaCollapsed = !metaCollapsed"
          class="px-3 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer transition-colors"
        >
          {{ metaCollapsed ? '展开元信息' : '收起元信息' }}
        </button>
        <span class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
          {{ isNew ? '新建文章' : `编辑文章 #${route.params.id}` }} · {{ wordCount }} 字 · 约 {{ readingMinutes }} 分钟
        </span>
      </div>

      <div class="flex items-center gap-2.5">
        <span v-if="saveMsg" class="text-xs font-mono text-emerald-600 dark:text-emerald-400">{{ saveMsg }}</span>
        <span v-if="errorMsg" class="text-xs font-mono text-red-500">{{ errorMsg }}</span>

        <button
          type="button"
          @click="saveArticle(false)"
          :disabled="saving"
          class="px-4 py-2 rounded-full border border-border dark:border-border-dark bg-bg-elevated dark:bg-bg-dark-elevated text-xs font-semibold text-txt dark:text-txt-dark hover:border-txt/35 dark:hover:border-txt-dark/35 apple-spring-fast cursor-pointer disabled:opacity-60"
        >
          {{ saving ? '保存中...' : '存为草稿' }}
        </button>

        <button
          type="button"
          @click="saveArticle(true)"
          :disabled="saving"
          class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm cursor-pointer disabled:opacity-60"
        >
          {{ saving ? '保存中...' : (form.isPublished ? '更新发布' : '发布文章') }}
        </button>
      </div>
    </div>

    <!-- Metadata Card -->
    <div v-show="!metaCollapsed" class="tonal-card p-5 sm:p-6 mb-5">
      <div class="grid grid-cols-1 md:grid-cols-12 gap-4">
        <div class="md:col-span-4">
          <label class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">文章标题 *</label>
          <input
            v-model="form.title"
            type="text"
            placeholder="输入文章标题..."
            class="w-full px-3.5 py-2 rounded-xl text-sm font-sans font-semibold bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
          />
        </div>

        <div class="md:col-span-2">
          <label class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">所属频道 *</label>
          <select
            v-model="form.channel"
            class="w-full px-3 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
          >
            <option value="dev">开发调优</option>
            <option value="algo">算法笔记</option>
          </select>
        </div>

        <div class="md:col-span-3">
          <label class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">URL Slug（留空自动生成）</label>
          <input
            v-model="form.slug"
            type="text"
            placeholder="my-article-slug"
            class="w-full px-3.5 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
          />
        </div>

        <div class="md:col-span-3">
          <label class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">标签（英文逗号分隔）</label>
          <input
            v-model="tagsInput"
            type="text"
            placeholder="Java, Spring Boot, AI"
            class="w-full px-3.5 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
          />
        </div>

        <div class="md:col-span-7">
          <label class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">文章摘要（留空自动截取正文）</label>
          <input
            v-model="form.summary"
            type="text"
            placeholder="简短概括这篇文章的核心思考..."
            class="w-full px-3.5 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
          />
        </div>

        <div class="md:col-span-3">
          <label class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mb-1">封面图 URL（可选）</label>
          <div class="flex gap-1.5">
            <input
              v-model="form.coverImage"
              type="text"
              placeholder="/api/images/..."
              class="flex-1 min-w-0 px-3 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
            />
            <label class="px-3 py-2 rounded-xl border border-border dark:border-border-dark bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 text-xs font-medium text-txt dark:text-txt-dark cursor-pointer hover:border-txt/35 dark:hover:border-txt-dark/35 shrink-0 transition-colors">
              {{ uploadingCover ? '上传中...' : '上传' }}
              <input type="file" accept="image/*" class="hidden" @change="uploadCoverImage" />
            </label>
          </div>
        </div>

        <div class="md:col-span-2 flex items-end pb-1">
          <label class="inline-flex items-center gap-2 text-xs text-txt-secondary dark:text-txt-dark-secondary cursor-pointer select-none">
            <input type="checkbox" v-model="form.isPinned" class="rounded accent-accent" />
            <span>置顶到首页</span>
          </label>
        </div>
      </div>
    </div>

    <!-- Dual-Pane Markdown Editor & Live Preview -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-5 items-stretch">
      <!-- Left: Editor -->
      <div class="tonal-card flex flex-col overflow-hidden min-h-[540px]" :class="metaCollapsed ? 'h-[80vh]' : 'h-[72vh]'">
        <div class="px-4 py-2.5 border-b border-border/50 dark:border-border-dark/50 flex flex-wrap items-center justify-between gap-2 bg-black/[0.015] dark:bg-white/[0.02] shrink-0">
          <div class="flex items-center gap-1.5">
            <button type="button" @click="wrapSelection('**', '**')" class="px-2 py-1 rounded-lg text-xs font-bold hover:bg-black/[0.05] dark:hover:bg-white/[0.08] cursor-pointer" title="加粗">B</button>
            <button type="button" @click="insertPrefix('## ')" class="px-2 py-1 rounded-lg text-xs font-mono hover:bg-black/[0.05] dark:hover:bg-white/[0.08] cursor-pointer" title="二级标题">H2</button>
            <button type="button" @click="insertPrefix('> ')" class="px-2 py-1 rounded-lg text-xs font-mono hover:bg-black/[0.05] dark:hover:bg-white/[0.08] cursor-pointer" title="引用">&gt;</button>
            <button type="button" @click="wrapSelection('\n```\n', '\n```\n')" class="px-2 py-1 rounded-lg text-xs font-mono hover:bg-black/[0.05] dark:hover:bg-white/[0.08] cursor-pointer" title="代码块">{ }</button>

            <!-- Interactive Table Picker -->
            <div ref="tablePickerRef" class="relative" @keydown.esc.stop.prevent="tablePickerOpen = false">
              <button
                type="button"
                @click="toggleTablePicker"
                class="px-2.5 py-1 rounded-lg text-xs font-medium hover:bg-black/[0.05] dark:hover:bg-white/[0.08] cursor-pointer flex items-center gap-1 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark"
                :class="{ 'bg-black/[0.06] dark:bg-white/[0.09] text-txt dark:text-txt-dark': tablePickerOpen }"
                title="插入 Markdown 表格"
                :aria-expanded="tablePickerOpen"
              >
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
                  <rect x="3" y="4" width="18" height="16" rx="2" />
                  <line x1="3" y1="10" x2="21" y2="10" />
                  <line x1="3" y1="15" x2="21" y2="15" />
                  <line x1="9" y1="4" x2="9" y2="20" />
                  <line x1="15" y1="4" x2="15" y2="20" />
                </svg>
                <span>表格</span>
              </button>

              <Transition name="dropdown-fade">
                <div
                  v-if="tablePickerOpen"
                  class="absolute left-0 top-full mt-2 z-30 p-3 rounded-2xl apple-glass shadow-xl border border-border/80 dark:border-border-dark/80 w-44"
                >
                  <div class="flex items-center justify-between text-[11px] font-mono text-txt-secondary dark:text-txt-dark-secondary mb-2">
                    <span>插入 {{ hoverRows }} × {{ hoverCols }} 表格</span>
                  </div>
                  <div class="grid grid-cols-6 gap-1" @mouseleave="hoverRows = 3; hoverCols = 3">
                    <template v-for="r in 6" :key="`r-${r}`">
                      <button
                        v-for="c in 6"
                        :key="`c-${r}-${c}`"
                        type="button"
                        @mouseenter="hoverRows = r; hoverCols = c"
                        @click="insertTable(r, c)"
                        class="w-5 h-5 rounded-[4px] border transition-colors cursor-pointer"
                        :class="r <= hoverRows && c <= hoverCols
                          ? 'bg-[#141413] dark:bg-[#F4F3EF] border-[#141413] dark:border-[#F4F3EF]'
                          : 'bg-black/[0.04] dark:bg-white/[0.06] border-border/70 dark:border-border-dark/70 hover:border-txt/40'"
                        :aria-label="`插入 ${r} 行 ${c} 列表格`"
                      ></button>
                    </template>
                  </div>
                </div>
              </Transition>
            </div>

            <label class="px-2.5 py-1 rounded-lg text-xs font-medium text-txt dark:text-txt-dark bg-black/[0.045] dark:bg-white/[0.07] hover:opacity-80 cursor-pointer flex items-center gap-1 transition-opacity">
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
              <span>{{ uploadingImg ? '上传中...' : '插入图片' }}</span>
              <input type="file" accept="image/*" class="hidden" @change="handleFileInput" />
            </label>
          </div>
          <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">支持 Ctrl+V 粘贴 / 拖拽传图</span>
        </div>

        <textarea
          ref="editorRef"
          v-model="form.content"
          @input="syncPreviewToCursor"
          @keyup="syncPreviewToCursor"
          @click="syncPreviewToCursor"
          @scroll="handleEditorScroll"
          @paste="handlePaste"
          @drop.prevent="handleDrop"
          @dragover.prevent
          placeholder="使用 Markdown 开始写作... 支持 KaTeX 公式 ($...$)、Mermaid 图表 (```mermaid)、GFM 表格与直接粘贴图片"
          class="flex-1 min-h-0 w-full p-5 bg-transparent text-sm font-mono leading-relaxed text-txt dark:text-txt-dark outline-none resize-none overflow-y-auto placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
        ></textarea>
      </div>

      <!-- Right: Live Preview -->
      <div class="tonal-card flex flex-col overflow-hidden min-h-[540px]" :class="metaCollapsed ? 'h-[80vh]' : 'h-[72vh]'">
        <div class="px-5 py-2.5 border-b border-border/50 dark:border-border-dark/50 flex items-center justify-between gap-3 bg-black/[0.015] dark:bg-white/[0.02] shrink-0">
          <div class="flex items-center gap-2 min-w-0">
            <span class="text-[11px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted shrink-0">实时预览 · Preview</span>
            <span class="text-[11px] font-mono text-txt-secondary dark:text-txt-dark-secondary truncate">{{ form.title || '未命名文章' }}</span>
          </div>
          <button
            type="button"
            @click="syncPreview = !syncPreview"
            class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full border text-[11px] font-mono transition-colors cursor-pointer shrink-0"
            :class="syncPreview
              ? 'border-txt/25 dark:border-txt-dark/25 bg-black/[0.045] dark:bg-white/[0.08] text-txt dark:text-txt-dark'
              : 'border-border/70 dark:border-border-dark/70 text-txt-muted dark:text-txt-dark-muted'"
            :title="syncPreview ? '点击关闭编辑自动跟随' : '点击开启编辑自动跟随'"
          >
            <span class="w-1.5 h-1.5 rounded-full" :class="syncPreview ? 'bg-emerald-500' : 'bg-txt-muted/50'" aria-hidden="true"></span>
            <span>跟随编辑</span>
          </button>
        </div>
        <div ref="previewRef" class="flex-1 min-h-0 p-6 overflow-y-auto scroll-smooth">
          <MarkdownRenderer :content="form.content" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const route = useRoute()
const router = useRouter()
const { adminFetch, ensureAuth } = useAdminAuth()

const isNew = computed(() => route.params.id === 'new')
const editorRef = ref(null)
const previewRef = ref(null)
const tablePickerRef = ref(null)
const tablePickerOpen = ref(false)
const hoverRows = ref(3)
const hoverCols = ref(3)
const syncPreview = ref(true)
const metaCollapsed = ref(false)
const saving = ref(false)
const uploadingImg = ref(false)
const uploadingCover = ref(false)
const saveMsg = ref('')
const errorMsg = ref('')
let scrollRaf = null

const form = reactive({
  title: '',
  channel: 'dev',
  slug: '',
  summary: '',
  content: '',
  coverImage: '',
  isPublished: false,
  isPinned: false
})

const tagsInput = ref('')

const wordCount = computed(() => {
  const txt = (form.content || '').replace(/\s+/g, '')
  return txt.length
})

const readingMinutes = computed(() => Math.max(1, Math.ceil(wordCount.value / 350)))

onMounted(async () => {
  if (import.meta.client) {
    window.addEventListener('click', handleGlobalClick)
    window.addEventListener('keydown', handleEditorShortcut)
  }
  const ok = await ensureAuth()
  if (!ok) return

  if (!isNew.value) {
    try {
      const data = await adminFetch(`/admin/articles/${route.params.id}`)
      form.title = data.title || ''
      form.channel = data.channel === 'algo' ? 'algo' : 'dev'
      form.slug = data.slug || ''
      form.summary = data.summary || ''
      form.content = data.content || ''
      form.coverImage = data.coverImage || ''
      form.isPublished = Boolean(data.isPublished)
      form.isPinned = Boolean(data.isPinned)
      tagsInput.value = Array.isArray(data.tags) ? data.tags.join(', ') : ''
    } catch (e) {
      errorMsg.value = '加载文章失败'
    }
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('click', handleGlobalClick)
    window.removeEventListener('keydown', handleEditorShortcut)
  }
  if (scrollRaf !== null) {
    window.cancelAnimationFrame(scrollRaf)
    scrollRaf = null
  }
})

function handleEditorShortcut(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 's') {
    e.preventDefault()
    if (!saving.value) {
      saveArticle(form.isPublished)
    }
  }
}

function handleGlobalClick(e) {
  if (tablePickerOpen.value && tablePickerRef.value && !tablePickerRef.value.contains(e.target)) {
    tablePickerOpen.value = false
  }
}

function toggleTablePicker() {
  tablePickerOpen.value = !tablePickerOpen.value
  if (tablePickerOpen.value) {
    hoverRows.value = 3
    hoverCols.value = 3
  }
}

function insertTable(rows, cols) {
  const headerCells = Array.from({ length: cols }, (_, i) => `列 ${i + 1}`)
  const sepCells = Array.from({ length: cols }, () => '---')
  const bodyRows = Array.from({ length: Math.max(1, rows - 1) }, (_, r) =>
    `| ${Array.from({ length: cols }, (_, c) => `内容 ${r + 1}-${c + 1}`).join(' | ')} |`
  )
  const markdownTable = `\n\n| ${headerCells.join(' | ')} |\n| ${sepCells.join(' | ')} |\n${bodyRows.join('\n')}\n\n`
  tablePickerOpen.value = false
  insertAtCursor(markdownTable)
}

function handleEditorScroll() {
  if (!syncPreview.value || !editorRef.value || !previewRef.value) return
  if (scrollRaf !== null) return
  scrollRaf = window.requestAnimationFrame(() => {
    scrollRaf = null
    const ed = editorRef.value
    const pv = previewRef.value
    if (!ed || !pv) return
    const edMax = ed.scrollHeight - ed.clientHeight
    const pvMax = pv.scrollHeight - pv.clientHeight
    if (edMax <= 0 || pvMax <= 0) return
    const ratio = ed.scrollTop / edMax
    pv.scrollTo({ top: ratio * pvMax, behavior: 'auto' })
  })
}

function syncPreviewToCursor() {
  if (!syncPreview.value || !editorRef.value || !previewRef.value) return
  nextTick(() => {
    const ed = editorRef.value
    const pv = previewRef.value
    if (!ed || !pv) return
    const pvMax = pv.scrollHeight - pv.clientHeight
    if (pvMax <= 0) return

    const pos = ed.selectionStart ?? form.content.length
    const totalLines = form.content.split('\n').length
    const currentLine = form.content.slice(0, pos).split('\n').length

    if (currentLine >= totalLines - 2) {
      pv.scrollTo({ top: pv.scrollHeight, behavior: 'smooth' })
      return
    }
    const lineRatio = (currentLine - 1) / Math.max(1, totalLines - 1)
    const target = Math.max(0, Math.min(pvMax, lineRatio * pv.scrollHeight - pv.clientHeight * 0.35))
    pv.scrollTo({ top: target, behavior: 'smooth' })
  })
}

async function saveArticle(publishFlag) {
  errorMsg.value = ''
  saveMsg.value = ''
  if (!form.title.trim()) {
    errorMsg.value = '请输入文章标题'
    return
  }

  saving.value = true
  try {
    const payload = {
      title: form.title.trim(),
      channel: form.channel,
      slug: form.slug.trim(),
      summary: form.summary.trim(),
      content: form.content,
      coverImage: form.coverImage.trim(),
      tags: tagsInput.value.split(',').map(s => s.trim()).filter(Boolean),
      isPublished: publishFlag,
      isPinned: form.isPinned,
      clearNotionJson: true
    }

    if (isNew.value) {
      const created = await adminFetch('/admin/articles', { method: 'POST', body: payload })
      form.isPublished = Boolean(created.isPublished)
      form.slug = created.slug
      saveMsg.value = publishFlag ? '已发布并触发知识库索引' : '草稿已保存'
      router.replace(`/admin/editor/${created.id}`)
    } else {
      const updated = await adminFetch(`/admin/articles/${route.params.id}`, { method: 'PUT', body: payload })
      form.isPublished = Boolean(updated.isPublished)
      form.slug = updated.slug
      saveMsg.value = publishFlag ? '已更新发布并同步向量索引' : '草稿已更新'
    }
  } catch (e) {
    errorMsg.value = e?.data?.error || '保存失败'
  } finally {
    saving.value = false
  }
}

async function uploadImageFile(file) {
  uploadingImg.value = true
  errorMsg.value = ''
  try {
    const fd = new FormData()
    fd.append('file', file)
    const asset = await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    insertAtCursor(`\n![${file.name || 'image'}](${asset.url})\n`)
  } catch (e) {
    errorMsg.value = e?.data?.error || '图片上传失败'
  } finally {
    uploadingImg.value = false
  }
}

async function uploadCoverImage(e) {
  const file = e.target?.files?.[0]
  if (!file) return
  uploadingCover.value = true
  errorMsg.value = ''
  try {
    const fd = new FormData()
    fd.append('file', file)
    const asset = await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    form.coverImage = asset.url
    saveMsg.value = '封面图已上传'
  } catch (err) {
    errorMsg.value = err?.data?.error || '封面上传失败'
  } finally {
    uploadingCover.value = false
    e.target.value = ''
  }
}

function handleFileInput(e) {
  const file = e.target?.files?.[0]
  if (file) uploadImageFile(file)
  e.target.value = ''
}

function handlePaste(e) {
  const items = e.clipboardData?.items
  if (!items) return
  for (const item of items) {
    if (item.type.startsWith('image/')) {
      e.preventDefault()
      const file = item.getAsFile()
      if (file) uploadImageFile(file)
      return
    }
  }
}

function handleDrop(e) {
  const file = e.dataTransfer?.files?.[0]
  if (file && file.type.startsWith('image/')) {
    uploadImageFile(file)
  }
}

function insertAtCursor(snippet) {
  const el = editorRef.value
  if (!el) {
    form.content += snippet
    return
  }
  const start = el.selectionStart
  const end = el.selectionEnd
  form.content = form.content.slice(0, start) + snippet + form.content.slice(end)
  nextTick(() => {
    el.focus()
    el.selectionStart = el.selectionEnd = start + snippet.length
    syncPreviewToCursor()
  })
}

function wrapSelection(before, after) {
  const el = editorRef.value
  if (!el) return
  const start = el.selectionStart
  const end = el.selectionEnd
  const selected = form.content.slice(start, end) || '内容'
  const replacement = `${before}${selected}${after}`
  form.content = form.content.slice(0, start) + replacement + form.content.slice(end)
  nextTick(() => {
    el.focus()
    el.selectionStart = start + before.length
    el.selectionEnd = start + before.length + selected.length
  })
}

function insertPrefix(prefix) {
  insertAtCursor(`\n${prefix}`)
}
</script>

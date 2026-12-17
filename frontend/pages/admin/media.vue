<template>
  <div class="max-w-6xl mx-auto px-6 animate-fade-in-up">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
      <div>
        <div class="flex items-center gap-2 mb-2">
          <span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-wider bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary">
            MEDIA VAULT
          </span>
          <span
            class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[10px] font-mono font-semibold"
            :class="storageType === 'r2' ? 'bg-sky-500/10 text-sky-600 dark:text-sky-400' : 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400'"
          >
            <span class="w-1.5 h-1.5 rounded-full" :class="storageType === 'r2' ? 'bg-sky-500' : 'bg-emerald-500'"></span>
            {{ storageType === 'r2' ? 'Cloudflare R2' : '本地文件存储' }}
          </span>
        </div>
        <h1 class="font-sans text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">图床管理</h1>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary font-mono mt-1">
          共 {{ totalAssets }} 份图片资源 · {{ publicBaseUrl ? `公开前缀 ${publicBaseUrl}` : '上传后可直接复制 Markdown 链接' }}
        </p>
      </div>

      <label class="px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm cursor-pointer inline-flex items-center gap-2 self-start">
        <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
        <span>{{ uploading ? '上传中...' : '上传图片' }}</span>
        <input type="file" accept="image/*" multiple class="hidden" @change="handleUpload" />
      </label>
    </div>

    <!-- R2 Fallback Diagnostic Banner -->
    <div
      v-if="storageWarning"
      class="mb-5 px-4 py-3 rounded-2xl border border-amber-500/30 bg-amber-500/10 text-amber-700 dark:text-amber-300 text-xs flex items-start gap-2.5"
    >
      <svg class="w-4 h-4 shrink-0 mt-0.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
        <path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0Z"/>
        <line x1="12" y1="9" x2="12" y2="13"/>
        <line x1="12" y1="17" x2="12.01" y2="17"/>
      </svg>
      <div class="[overflow-wrap:anywhere] leading-relaxed">
        <strong class="font-semibold">当前已回退到本地存储：</strong>{{ storageWarning }}
      </div>
    </div>

    <!-- Tactile Drag & Drop Upload Zone -->
    <label
      @dragover.prevent="dragging = true"
      @dragleave.prevent="dragging = false"
      @drop.prevent="handleDrop"
      class="mb-6 flex flex-col sm:flex-row items-center justify-between gap-4 px-6 py-5 rounded-2xl border border-dashed transition-all cursor-pointer"
      :class="dragging
        ? 'border-txt dark:border-txt-dark bg-black/[0.045] dark:bg-white/[0.07]'
        : 'border-border/90 dark:border-border-dark/90 bg-bg-elevated/60 dark:bg-bg-dark-elevated/50 hover:border-txt/35 dark:hover:border-txt-dark/35'"
    >
      <div class="flex items-center gap-3.5 text-center sm:text-left">
        <div class="w-10 h-10 rounded-2xl bg-black/[0.045] dark:bg-white/[0.07] flex items-center justify-center text-txt dark:text-txt-dark shrink-0">
          <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <rect x="3" y="3" width="18" height="18" rx="3" />
            <circle cx="8.5" cy="8.5" r="1.5" />
            <polyline points="21 15 16 10 5 21" />
          </svg>
        </div>
        <div>
          <p class="text-sm font-semibold text-txt dark:text-txt-dark">
            {{ dragging ? '松开鼠标即可上传' : '拖拽图片到这里，或点击选择文件' }}
          </p>
          <p class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5">
            支持 PNG / JPG / WEBP / GIF / SVG，单张最大 10MB，可批量上传
          </p>
        </div>
      </div>
      <span class="px-3.5 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary shrink-0">
        选择文件
      </span>
      <input type="file" accept="image/*" multiple class="hidden" @change="handleUpload" />
    </label>

    <!-- Notice / Error Banner -->
    <div
      v-if="notice"
      class="mb-6 px-4 py-3 rounded-2xl border text-xs flex items-center justify-between"
      :class="noticeType === 'error'
        ? 'bg-red-500/10 border-red-500/25 text-red-600 dark:text-red-400'
        : 'bg-black/[0.04] dark:bg-white/[0.06] border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark'"
    >
      <span class="[overflow-wrap:anywhere]">{{ notice }}</span>
      <button type="button" @click="notice = ''" class="cursor-pointer opacity-70 hover:opacity-100 px-1 shrink-0">✕</button>
    </div>

    <!-- Filter & Search Bar -->
    <div v-if="assets.length" class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-5">
      <div class="ios-segmented-tray inline-flex items-center gap-1 self-start">
        <button
          v-for="tab in storageTabs"
          :key="tab.value"
          type="button"
          @click="storageFilter = tab.value"
          class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
          :class="storageFilter === tab.value ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
        >
          {{ tab.label }}
        </button>
      </div>

      <div class="google-search-pill px-4 py-1.5 flex items-center gap-2 sm:w-64">
        <svg class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input
          v-model="queryText"
          type="text"
          placeholder="搜索文件名..."
          class="flex-1 bg-transparent text-xs outline-none text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
        />
        <button v-if="queryText" type="button" @click="queryText = ''" class="text-xs text-txt-muted hover:text-txt cursor-pointer">✕</button>
      </div>
    </div>

    <!-- Loading Skeleton -->
    <div v-if="loading" class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
      <div v-for="i in 8" :key="i" class="tonal-card h-60 animate-pulse"></div>
    </div>

    <!-- Assets Grid -->
    <div v-else-if="filteredAssets.length" class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
      <div v-for="item in filteredAssets" :key="item.id" class="tonal-card overflow-hidden flex flex-col group hover:border-txt/20 dark:hover:border-txt-dark/20">
        <button
          type="button"
          @click="lightboxItem = item"
          class="aspect-[4/3] bg-black/[0.03] dark:bg-white/[0.03] flex items-center justify-center overflow-hidden border-b border-border/40 dark:border-border-dark/40 cursor-zoom-in"
        >
          <img :src="item.url" :alt="item.originalName" loading="lazy" decoding="async" class="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300" />
        </button>
        <div class="p-3.5 flex-1 flex flex-col justify-between gap-2.5">
          <div>
            <p class="text-xs font-semibold text-txt dark:text-txt-dark truncate" :title="item.originalName">{{ item.originalName || item.fileKey }}</p>
            <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5">
              {{ formatBytes(item.sizeBytes) }} · {{ item.storageType }}
            </p>
          </div>
          <div class="flex items-center justify-between gap-1.5 pt-2.5 border-t border-border/40 dark:border-border-dark/40">
            <button type="button" @click="copyText(`![${item.originalName || 'image'}](${item.url})`, '已复制 Markdown')" class="px-2 py-1 rounded-lg bg-black/[0.045] dark:bg-white/[0.07] text-[11px] font-semibold text-txt dark:text-txt-dark hover:opacity-80 cursor-pointer">
              复制 MD
            </button>
            <button type="button" @click="copyText(item.url, '已复制 URL')" class="text-[11px] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer">
              复制链接
            </button>
            <button type="button" @click="pendingDelete = item" class="text-[11px] text-red-500 hover:underline cursor-pointer">
              删除
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="tonal-card p-14 text-center">
      <p class="font-sans text-lg font-medium text-txt-secondary dark:text-txt-dark-secondary">{{ assets.length ? '没有匹配的图片' : '还没有上传过图片' }}</p>
      <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-1">在文章编辑器里直接 Ctrl+V 粘贴图片也会自动进入这里</p>
    </div>

    <!-- Lightbox Modal -->
    <Transition name="modal-fade">
      <div v-if="lightboxItem" class="fixed inset-0 bg-black/75 backdrop-blur-md z-50 flex items-center justify-center p-4" @click.self="lightboxItem = null">
        <div class="max-w-4xl w-full flex flex-col items-center gap-3">
          <img :src="lightboxItem.url" :alt="lightboxItem.originalName" class="max-h-[78vh] w-auto rounded-2xl shadow-2xl border border-white/10" />
          <div class="flex items-center gap-3 px-4 py-2 rounded-full bg-white/10 text-white text-xs font-mono">
            <span class="truncate max-w-xs">{{ lightboxItem.originalName || lightboxItem.fileKey }}</span>
            <span>·</span>
            <span>{{ formatBytes(lightboxItem.sizeBytes) }}</span>
            <button type="button" @click="copyText(lightboxItem.url, '已复制 URL')" class="px-2.5 py-0.5 rounded-full bg-white text-black font-semibold cursor-pointer">复制链接</button>
            <button type="button" @click="lightboxItem = null" class="px-2 py-0.5 rounded-full bg-white/15 hover:bg-white/25 cursor-pointer">关闭</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Delete Confirmation Modal -->
    <Transition name="modal-fade">
      <div v-if="pendingDelete" class="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4" @click.self="pendingDelete = null">
        <div class="w-full max-w-sm p-6 rounded-3xl bg-bg-elevated dark:bg-bg-dark-elevated border border-border/80 dark:border-border-dark/80 shadow-2xl text-center">
          <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mb-2">确认删除图片？</h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-6 leading-relaxed [overflow-wrap:anywhere]">
            将从存储空间与图床索引中移除「{{ pendingDelete.originalName || pendingDelete.fileKey }}」，引用该链接的文章图片将失效。
          </p>
          <div class="flex gap-3">
            <button type="button" @click="pendingDelete = null" class="flex-1 py-2 rounded-xl border border-border dark:border-border-dark text-xs font-semibold cursor-pointer">
              取消
            </button>
            <button type="button" @click="confirmRemoveAsset" class="flex-1 py-2 rounded-xl bg-red-500 hover:bg-red-600 text-white text-xs font-semibold cursor-pointer">
              确认删除
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const assets = ref([])
const totalAssets = ref(0)
const storageType = ref('local')
const publicBaseUrl = ref('')
const storageWarning = ref('')
const loading = ref(true)
const uploading = ref(false)
const dragging = ref(false)
const notice = ref('')
const noticeType = ref('info')
const storageFilter = ref('ALL')
const queryText = ref('')
const lightboxItem = ref(null)
const pendingDelete = ref(null)

const storageTabs = [
  { label: '全部', value: 'ALL' },
  { label: 'Cloudflare R2', value: 'r2' },
  { label: '本地存储', value: 'local' }
]

const filteredAssets = computed(() => {
  return assets.value.filter((item) => {
    if (storageFilter.value !== 'ALL' && (item.storageType || 'local').toLowerCase() !== storageFilter.value) {
      return false
    }
    if (queryText.value.trim()) {
      const q = queryText.value.trim().toLowerCase()
      const name = `${item.originalName || ''} ${item.fileKey || ''}`.toLowerCase()
      return name.includes(q)
    }
    return true
  })
})

onMounted(async () => {
  if (await ensureAuth()) {
    await loadAssets()
  }
})

async function loadAssets() {
  loading.value = true
  try {
    const res = await adminFetch('/admin/media?page=1&size=60')
    assets.value = res.items || []
    totalAssets.value = res.total ?? assets.value.length
    if (res.storageType) storageType.value = res.storageType
    if (res.publicBaseUrl) publicBaseUrl.value = res.publicBaseUrl
    storageWarning.value = res.storageWarning || ''
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function uploadFiles(files) {
  if (!files.length) return
  uploading.value = true
  notice.value = ''
  try {
    for (const file of files) {
      const fd = new FormData()
      fd.append('file', file)
      await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    }
    noticeType.value = 'info'
    notice.value = `成功上传 ${files.length} 张图片`
    await loadAssets()
  } catch (err) {
    noticeType.value = 'error'
    notice.value = err?.data?.error || '上传失败，请检查文件或存储配置'
  } finally {
    uploading.value = false
  }
}

async function handleUpload(e) {
  const files = Array.from(e.target?.files || [])
  try {
    await uploadFiles(files)
  } finally {
    e.target.value = ''
  }
}

async function handleDrop(e) {
  dragging.value = false
  const files = Array.from(e.dataTransfer?.files || []).filter(f => f.type.startsWith('image/'))
  if (!files.length) {
    noticeType.value = 'error'
    notice.value = '请拖入图片格式的文件'
    return
  }
  await uploadFiles(files)
}

async function confirmRemoveAsset() {
  if (!pendingDelete.value) return
  const item = pendingDelete.value
  pendingDelete.value = null
  try {
    await adminFetch(`/admin/media/${item.id}`, { method: 'DELETE' })
    noticeType.value = 'info'
    notice.value = `已删除 ${item.originalName || item.fileKey}`
    await loadAssets()
  } catch (err) {
    noticeType.value = 'error'
    notice.value = err?.data?.error || '删除失败'
  }
}

async function copyText(text, msg) {
  try {
    await navigator.clipboard.writeText(text)
    noticeType.value = 'info'
    notice.value = msg
  } catch {
    noticeType.value = 'error'
    notice.value = '复制失败，请手动复制'
  }
}

function formatBytes(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`
}
</script>

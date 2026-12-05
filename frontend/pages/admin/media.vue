<template>
  <div class="max-w-6xl mx-auto px-6 animate-fade-in-up">
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
      <div>
        <h1 class="font-serif text-3xl font-bold text-txt dark:text-txt-dark">图床管理</h1>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary font-mono mt-1">
          当前使用本地文件系统存储（StorageProvider 已抽象，后续可无缝切换 Cloudflare R2）
        </p>
      </div>

      <label class="px-5 py-2.5 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm cursor-pointer inline-flex items-center gap-2 self-start">
        <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
        <span>{{ uploading ? '上传中...' : '上传图片' }}</span>
        <input type="file" accept="image/*" multiple class="hidden" @change="handleUpload" />
      </label>
    </div>

    <div v-if="notice" class="mb-6 px-4 py-3 rounded-2xl bg-accent/10 dark:bg-accent-dark/15 border border-accent/25 text-xs text-accent dark:text-accent-dark flex items-center justify-between">
      <span>{{ notice }}</span>
      <button @click="notice = ''" class="cursor-pointer">✕</button>
    </div>

    <div v-if="loading" class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
      <div v-for="i in 8" :key="i" class="tonal-card h-56 animate-pulse"></div>
    </div>

    <div v-else-if="assets.length" class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
      <div v-for="item in assets" :key="item.id" class="tonal-card overflow-hidden flex flex-col">
        <div class="h-40 bg-black/[0.03] dark:bg-white/[0.03] flex items-center justify-center overflow-hidden border-b border-border/40 dark:border-border-dark/40">
          <img :src="item.url" :alt="item.originalName" class="w-full h-full object-cover" />
        </div>
        <div class="p-3.5 flex-1 flex flex-col justify-between gap-2">
          <div>
            <p class="text-xs font-medium text-txt dark:text-txt-dark truncate" :title="item.originalName">{{ item.originalName || item.fileKey }}</p>
            <p class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5">
              {{ formatBytes(item.sizeBytes) }} · {{ item.storageType }}
            </p>
          </div>
          <div class="flex items-center justify-between gap-1.5 pt-2 border-t border-border/30 dark:border-border-dark/30">
            <button @click="copyText(`![${item.originalName || 'image'}](${item.url})`, '已复制 Markdown')" class="text-[11px] font-medium text-accent dark:text-accent-dark hover:underline cursor-pointer">
              复制 MD
            </button>
            <button @click="copyText(item.url, '已复制 URL')" class="text-[11px] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt cursor-pointer">
              复制链接
            </button>
            <button @click="removeAsset(item)" class="text-[11px] text-red-500 hover:underline cursor-pointer">
              删除
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="tonal-card p-14 text-center">
      <p class="font-serif text-lg text-txt-secondary dark:text-txt-dark-secondary">还没有上传过图片</p>
      <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-1">在文章编辑器里直接 Ctrl+V 粘贴图片也会自动进入这里</p>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const assets = ref([])
const loading = ref(true)
const uploading = ref(false)
const notice = ref('')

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
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function handleUpload(e) {
  const files = Array.from(e.target?.files || [])
  if (!files.length) return
  uploading.value = true
  try {
    for (const file of files) {
      const fd = new FormData()
      fd.append('file', file)
      await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    }
    notice.value = `成功上传 ${files.length} 张图片`
    await loadAssets()
  } catch (err) {
    notice.value = err?.data?.error || '上传失败'
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}

async function removeAsset(item) {
  try {
    await adminFetch(`/admin/media/${item.id}`, { method: 'DELETE' })
    notice.value = `已删除 ${item.originalName || item.fileKey}`
    await loadAssets()
  } catch (err) {
    notice.value = err?.data?.error || '删除失败'
  }
}

async function copyText(text, msg) {
  try {
    await navigator.clipboard.writeText(text)
    notice.value = msg
  } catch {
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

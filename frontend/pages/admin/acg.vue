<template>
  <div class="max-w-6xl mx-auto px-6 animate-fade-in-up">
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
      <div>
        <div class="inline-flex items-center gap-2 px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-wider bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary mb-2">
          <span>ACG ARCHIVE</span>
        </div>
        <h1 class="font-sans text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">二次元管理</h1>
        <p class="text-xs font-mono text-txt-secondary dark:text-txt-dark-secondary mt-1">
          维护番剧、游戏、漫画与音乐的个人评分和短评档案
        </p>
      </div>
      <button
        type="button"
        @click="openForm(null)"
        class="px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm cursor-pointer self-start sm:self-auto"
      >
        + 添加作品记录
      </button>
    </div>

    <div v-if="statusMsg" class="mb-6 px-4 py-3 rounded-2xl border text-xs flex items-center justify-between" :class="statusIsError ? 'bg-red-500/10 border-red-500/25 text-red-600 dark:text-red-400' : 'bg-black/[0.04] dark:bg-white/[0.06] border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark'">
      <span>{{ statusMsg }}</span>
      <button type="button" @click="statusMsg = ''" class="cursor-pointer opacity-70 hover:opacity-100 px-1">✕</button>
    </div>

    <!-- Form Card -->
    <div v-if="editing" class="tonal-card p-6 mb-8 space-y-4">
      <div class="flex items-center justify-between">
        <h2 class="font-sans text-lg font-bold text-txt dark:text-txt-dark">{{ editingId ? '编辑作品' : '新增作品' }}</h2>
        <button @click="editing = false" class="text-xs text-txt-muted hover:text-txt cursor-pointer">取消</button>
      </div>

      <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="sm:col-span-2">
          <label class="block text-[11px] font-mono text-txt-muted mb-1">作品名称 *</label>
          <input v-model="form.title" type="text" required class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">分类</label>
          <select v-model="form.category" class="w-full px-3 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none">
            <option value="ANIME">番剧 ANIME</option>
            <option value="GAME">游戏 GAME</option>
            <option value="MANGA">漫画/小说 MANGA</option>
            <option value="MUSIC">音乐 MUSIC</option>
          </select>
        </div>
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">状态 & 评分 (1-10)</label>
          <div class="flex gap-2">
            <select v-model="form.status" class="flex-1 px-2.5 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none">
              <option value="WATCHING">进行中</option>
              <option value="COMPLETED">已完结</option>
              <option value="WISH">想看</option>
            </select>
            <input v-model.number="form.rating" type="number" min="1" max="10" class="w-16 px-2.5 py-2 rounded-xl text-xs text-center bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none" />
          </div>
        </div>
      </div>

      <div class="grid sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">封面图 URL</label>
          <div class="flex gap-2">
            <input v-model="form.coverUrl" type="text" placeholder="/api/images/... 或外链" class="flex-1 min-w-0 px-3 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none" />
            <label class="px-3 py-2 rounded-xl border border-border dark:border-border-dark bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 text-xs font-medium text-txt dark:text-txt-dark hover:border-txt/35 dark:hover:border-txt-dark/35 cursor-pointer shrink-0 transition-colors">
              {{ uploadingCover ? '上传中...' : '上传' }}
              <input type="file" accept="image/*" class="hidden" @change="uploadCover" />
            </label>
          </div>
          <img v-if="form.coverUrl" :src="form.coverUrl" alt="封面预览" class="mt-2 h-20 w-auto rounded-xl border border-border/70 dark:border-border-dark/70 object-cover" />
        </div>
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">标签（逗号分隔）</label>
          <input v-model="tagsText" type="text" placeholder="科幻, 催泪, 京阿尼" class="w-full px-3.5 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none" />
        </div>
      </div>

      <div>
        <label class="block text-[11px] font-mono text-txt-muted mb-1">短评 / 感想</label>
        <textarea v-model="form.comment" rows="3" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none"></textarea>
      </div>

      <div class="flex items-center justify-between pt-2">
        <label class="inline-flex items-center gap-2 text-xs text-txt-secondary cursor-pointer">
          <input type="checkbox" v-model="form.isFeatured" class="accent-accent" />
          <span>推荐展示到首页</span>
        </label>
        <button type="button" @click="saveItem" class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 cursor-pointer">
          保存条目
        </button>
      </div>
    </div>

    <!-- List -->
    <div v-if="items.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <div v-for="item in items" :key="item.id" class="tonal-card p-5 flex flex-col justify-between gap-3">
        <div>
          <div class="flex items-center justify-between text-[11px] font-mono mb-2">
            <span class="px-2 py-0.5 rounded-full bg-amber-500/15 text-amber-600 dark:text-amber-400 font-semibold">★ {{ item.rating }}/10</span>
            <span class="text-txt-muted">{{ item.category }} · {{ item.status }}</span>
          </div>
          <h3 class="font-sans text-base font-bold text-txt dark:text-txt-dark mb-1">{{ item.title }}</h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary line-clamp-2">{{ item.comment }}</p>
        </div>

        <div class="flex items-center justify-end gap-2 pt-2 border-t border-border/30 dark:border-border-dark/30 text-xs">
          <button type="button" @click="openForm(item)" class="px-3 py-1 rounded-lg bg-black/[0.045] dark:bg-white/[0.07] text-txt dark:text-txt-dark font-medium hover:opacity-80 cursor-pointer">编辑</button>
          <button type="button" @click="removeItem(item.id)" class="px-3 py-1 rounded-lg text-red-500 hover:bg-red-500/10 cursor-pointer">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const items = ref([])
const editing = ref(false)
const editingId = ref(null)
const tagsText = ref('')
const uploadingCover = ref(false)
const statusMsg = ref('')
const statusIsError = ref(false)

const form = reactive({
  title: '',
  category: 'ANIME',
  status: 'COMPLETED',
  rating: 9,
  coverUrl: '',
  comment: '',
  isFeatured: false
})

onMounted(async () => {
  if (await ensureAuth()) {
    await loadItems()
  }
})

async function loadItems() {
  const res = await adminFetch('/acg')
  items.value = res.items || []
}

function openForm(item) {
  editing.value = true
  if (item) {
    editingId.value = item.id
    form.title = item.title
    form.category = item.category
    form.status = item.status
    form.rating = item.rating
    form.coverUrl = item.coverUrl || ''
    form.comment = item.comment || ''
    form.isFeatured = Boolean(item.isFeatured)
    tagsText.value = Array.isArray(item.tags) ? item.tags.join(', ') : ''
  } else {
    editingId.value = null
    form.title = ''
    form.category = 'ANIME'
    form.status = 'COMPLETED'
    form.rating = 9
    form.coverUrl = ''
    form.comment = ''
    form.isFeatured = false
    tagsText.value = ''
  }
}

async function uploadCover(e) {
  const file = e.target?.files?.[0]
  if (!file) return
  uploadingCover.value = true
  statusMsg.value = ''
  statusIsError.value = false
  try {
    const fd = new FormData()
    fd.append('file', file)
    const asset = await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    form.coverUrl = asset.url
    statusMsg.value = '封面图已上传'
  } catch (err) {
    statusIsError.value = true
    statusMsg.value = err?.data?.error || '封面上传失败'
  } finally {
    uploadingCover.value = false
    e.target.value = ''
  }
}

async function saveItem() {
  if (!form.title.trim()) return
  const payload = {
    ...form,
    tags: tagsText.value.split(',').map(s => s.trim()).filter(Boolean)
  }
  if (editingId.value) {
    await adminFetch(`/admin/acg/${editingId.value}`, { method: 'PUT', body: payload })
  } else {
    await adminFetch('/admin/acg', { method: 'POST', body: payload })
  }
  editing.value = false
  await loadItems()
}

async function removeItem(id) {
  await adminFetch(`/admin/acg/${id}`, { method: 'DELETE' })
  await loadItems()
}
</script>

<template>
  <div class="max-w-6xl mx-auto px-6 animate-fade-in-up">
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
      <div>
        <div class="inline-flex items-center gap-2 px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-wider bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary mb-2">
          <span>ACG ARCHIVE</span>
        </div>
        <h1 class="font-sans text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">二次元管理</h1>
        <p class="text-xs font-mono text-txt-secondary dark:text-txt-dark-secondary mt-1">
          维护番剧、游戏、漫画与音乐的个人评分、短评、长评关联与外链档案
        </p>
      </div>
      <div class="flex items-center gap-2.5 self-start sm:self-auto">
        <NuxtLink
          to="/acg"
          target="_blank"
          class="px-4 py-2.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/70 dark:bg-white/[0.05] text-xs font-medium text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.1] apple-spring-fast"
        >
          查看前台画廊 ↗
        </NuxtLink>
        <button
          type="button"
          @click="openForm(null)"
          class="px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm cursor-pointer"
        >
          + 添加作品记录
        </button>
      </div>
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
          <img v-if="form.coverUrl" :src="form.coverUrl" alt="封面预览" class="mt-2 h-24 w-16 rounded-xl border border-border/70 dark:border-border-dark/70 object-cover" />
        </div>
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">标签（逗号分隔）</label>
          <input v-model="tagsText" type="text" placeholder="科幻, 催泪, 京阿尼" class="w-full px-3.5 py-2 rounded-xl text-xs bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none" />
        </div>
      </div>

      <div class="grid sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">关联站内长评（articleSlug，可选）</label>
          <input
            v-model="form.articleSlug"
            type="text"
            list="acg-article-slugs"
            placeholder="从已发布文章中选择或手动输入 slug"
            class="w-full px-3.5 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"
          />
          <datalist id="acg-article-slugs">
            <option v-for="art in articleOptions" :key="art.id" :value="art.slug">
              {{ art.title }}
            </option>
          </datalist>
        </div>
        <div>
          <label class="block text-[11px] font-mono text-txt-muted mb-1">外部条目链接（Bangumi / Steam / 网易云，可选）</label>
          <input
            v-model="form.linkUrl"
            type="url"
            placeholder="https://bgm.tv/subject/..."
            class="w-full px-3.5 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"
          />
        </div>
      </div>

      <!-- Multi-Image Artbook Gallery Manager -->
      <div class="rounded-2xl border border-border/70 dark:border-border-dark/70 bg-black/[0.02] dark:bg-white/[0.025] p-4 space-y-3">
        <div class="flex flex-wrap items-center justify-between gap-2">
          <div>
            <label class="block text-[11px] font-mono font-semibold text-txt dark:text-txt-dark">
              作品图集（{{ form.gallery.length }} 张 · 详情页瀑布流展示并支持原图下载）
            </label>
            <p class="text-[10px] text-txt-muted dark:text-txt-dark-muted mt-0.5">
              支持一次选择多张图片批量上传，也可粘贴外链逐张添加。
            </p>
          </div>
          <label class="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 cursor-pointer shrink-0 transition-opacity">
            <span>{{ uploadingGallery ? `上传中 ${galleryUploadDone}/${galleryUploadTotal}...` : '+ 批量上传图片' }}</span>
            <input type="file" accept="image/*" multiple class="hidden" :disabled="uploadingGallery" @change="uploadGalleryFiles" />
          </label>
        </div>

        <div class="flex gap-2">
          <input
            v-model="galleryUrlInput"
            type="text"
            placeholder="或粘贴图片 URL（支持 https://... / /api/images/...），回车添加"
            @keydown.enter.prevent="addGalleryUrl"
            class="flex-1 min-w-0 px-3 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"
          />
          <button
            type="button"
            @click="addGalleryUrl"
            class="px-3.5 py-2 rounded-xl border border-border dark:border-border-dark bg-bg-elevated/80 dark:bg-bg-dark-elevated/80 text-xs font-medium text-txt dark:text-txt-dark hover:opacity-80 cursor-pointer shrink-0"
          >
            添加
          </button>
        </div>

        <div v-if="form.gallery.length" class="grid grid-cols-2 sm:grid-cols-4 md:grid-cols-5 gap-3 pt-1">
          <div
            v-for="(url, idx) in form.gallery"
            :key="`${url}-${idx}`"
            class="group relative rounded-xl overflow-hidden border border-border/80 dark:border-border-dark/80 bg-bg/80 dark:bg-bg-dark/80 flex flex-col"
          >
            <div class="aspect-[4/3] relative overflow-hidden">
              <img :src="url" :alt="`图集 ${idx + 1}`" class="w-full h-full object-cover" />
              <span class="absolute top-1.5 left-1.5 px-1.5 py-0.5 rounded-full text-[9px] font-mono bg-black/60 text-white">
                {{ String(idx + 1).padStart(2, '0') }}
              </span>
              <span
                v-if="form.coverUrl === url"
                class="absolute top-1.5 right-1.5 px-1.5 py-0.5 rounded-full text-[9px] font-mono bg-rose-500 text-white"
              >
                封面
              </span>
            </div>
            <div class="p-1.5 flex items-center justify-between gap-1 text-[10px] border-t border-border/40 dark:border-border-dark/40">
              <button
                type="button"
                @click="setAsCover(url)"
                class="px-1.5 py-0.5 rounded hover:bg-black/[0.06] dark:hover:bg-white/[0.1] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer truncate"
                title="设为封面"
              >
                {{ form.coverUrl === url ? '当前封面' : '设封面' }}
              </button>
              <div class="flex items-center gap-0.5 shrink-0">
                <button
                  type="button"
                  :disabled="idx === 0"
                  @click="moveGalleryItem(idx, -1)"
                  class="w-5 h-5 rounded hover:bg-black/[0.06] dark:hover:bg-white/[0.1] disabled:opacity-30 cursor-pointer"
                  title="前移"
                >←</button>
                <button
                  type="button"
                  :disabled="idx === form.gallery.length - 1"
                  @click="moveGalleryItem(idx, 1)"
                  class="w-5 h-5 rounded hover:bg-black/[0.06] dark:hover:bg-white/[0.1] disabled:opacity-30 cursor-pointer"
                  title="后移"
                >→</button>
                <button
                  type="button"
                  @click="removeGalleryItem(idx)"
                  class="w-5 h-5 rounded text-red-500 hover:bg-red-500/10 cursor-pointer"
                  title="移除"
                >×</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div>
        <label class="block text-[11px] font-mono text-txt-muted mb-1">短评 / 感想</label>
        <textarea v-model="form.comment" rows="3" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none"></textarea>
      </div>

      <div class="flex items-center justify-between pt-2">
        <label class="inline-flex items-center gap-2 text-xs text-txt-secondary cursor-pointer">
          <input type="checkbox" v-model="form.isFeatured" class="accent-[#141413] dark:accent-[#F4F3EF]" />
          <span>设为本命策展（前台顶部 Spotlight 优先展示）</span>
        </label>
        <button type="button" @click="saveItem" class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 cursor-pointer">
          保存条目
        </button>
      </div>
    </div>

    <!-- List -->
    <div v-if="items.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <div v-for="item in items" :key="item.id" class="tonal-card p-4 flex flex-col justify-between gap-3">
        <div class="flex gap-3.5">
          <!-- Portrait Thumbnail -->
          <div class="w-12 h-16 rounded-xl overflow-hidden shrink-0 border border-border/70 dark:border-border-dark/70 bg-black/[0.04] dark:bg-white/[0.06] flex items-center justify-center">
            <img
              v-if="item.coverUrl"
              :src="item.coverUrl"
              :alt="item.title"
              class="w-full h-full object-cover"
            />
            <span v-else class="text-xs font-mono font-bold text-txt-muted dark:text-txt-dark-muted">
              {{ item.title.slice(0, 1) }}
            </span>
          </div>

          <div class="flex-1 min-w-0">
            <div class="flex flex-wrap items-center justify-between gap-1 text-[10px] font-mono mb-1.5">
              <div class="flex items-center gap-1.5">
                <span class="px-2 py-0.5 rounded-full bg-black/[0.06] dark:bg-white/[0.1] text-txt dark:text-txt-dark font-semibold tabular-nums">
                  <span class="text-amber-500">★</span> {{ item.rating }}/10
                </span>
                <span
                  v-if="item.isFeatured"
                  class="px-2 py-0.5 rounded-full bg-[#141413] text-[#FAF9F7] dark:bg-[#F4F3EF] dark:text-[#111113] font-semibold"
                >
                  ✦ 本命
                </span>
              </div>
              <span class="text-txt-muted">{{ categoryLabel(item.category) }} · {{ statusLabel(item.status) }}</span>
            </div>
            <h3 class="font-sans text-[15px] font-bold text-txt dark:text-txt-dark truncate mb-0.5">{{ item.title }}</h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary line-clamp-2">{{ item.comment || '暂无短评' }}</p>
            <div v-if="item.tags?.length" class="flex flex-wrap gap-1 mt-1.5">
              <span
                v-for="tag in item.tags.slice(0, 3)"
                :key="tag"
                class="text-[10px] px-1.5 py-0.5 rounded bg-black/[0.045] dark:bg-white/[0.07] text-txt-muted dark:text-txt-dark-muted"
              >
                #{{ tag }}
              </span>
            </div>
          </div>
        </div>

        <div class="flex items-center justify-between gap-2 pt-2 border-t border-border/30 dark:border-border-dark/30 text-xs">
          <div class="flex items-center gap-2 text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted truncate">
            <span v-if="item.gallery?.length" class="px-1.5 py-0.5 rounded bg-black/[0.045] dark:bg-white/[0.07] shrink-0">图集 {{ item.gallery.length }}</span>
            <span v-if="item.articleSlug" class="truncate" :title="item.articleSlug">长评:{{ item.articleSlug }}</span>
            <NuxtLink :to="`/acg/${item.id}`" target="_blank" class="hover:text-txt dark:hover:text-txt-dark shrink-0">详情↗</NuxtLink>
          </div>
          <div class="flex items-center gap-1.5 shrink-0">
            <button type="button" @click="openForm(item)" class="px-3 py-1 rounded-lg bg-black/[0.045] dark:bg-white/[0.07] text-txt dark:text-txt-dark font-medium hover:opacity-80 cursor-pointer">编辑</button>
            <button type="button" @click="removeItem(item.id)" class="px-3 py-1 rounded-lg text-red-500 hover:bg-red-500/10 cursor-pointer">删除</button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="tonal-card p-12 text-center">
      <p class="font-sans text-base font-semibold text-txt dark:text-txt-dark mb-1">暂无二次元条目</p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">点击右上角「+ 添加作品记录」录入第一部收藏吧。</p>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const items = ref([])
const articleOptions = ref([])
const editing = ref(false)
const editingId = ref(null)
const tagsText = ref('')
const toast = useToast()
const uploadingCover = ref(false)
const uploadingGallery = ref(false)
const galleryUploadDone = ref(0)
const galleryUploadTotal = ref(0)
const galleryUrlInput = ref('')

const form = reactive({
  title: '',
  category: 'ANIME',
  status: 'COMPLETED',
  rating: 9,
  coverUrl: '',
  gallery: [],
  articleSlug: '',
  linkUrl: '',
  comment: '',
  isFeatured: false
})

onMounted(async () => {
  if (await ensureAuth()) {
    await Promise.all([loadItems(), loadArticleOptions()])
  }
})

async function loadItems() {
  const res = await adminFetch('/acg')
  items.value = res.items || []
}

async function loadArticleOptions() {
  try {
    const res = await adminFetch('/admin/articles?page=1&size=100&status=PUBLISHED')
    articleOptions.value = (res.articles || []).filter(a => a.slug)
  } catch {
    articleOptions.value = []
  }
}

function openForm(item) {
  editing.value = true
  galleryUrlInput.value = ''
  if (item) {
    editingId.value = item.id
    form.title = item.title
    form.category = item.category
    form.status = item.status
    form.rating = item.rating
    form.coverUrl = item.coverUrl || ''
    form.gallery = Array.isArray(item.gallery) ? [...item.gallery] : []
    form.articleSlug = item.articleSlug || ''
    form.linkUrl = item.linkUrl || ''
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
    form.gallery = []
    form.articleSlug = ''
    form.linkUrl = ''
    form.comment = ''
    form.isFeatured = false
    tagsText.value = ''
  }
}

async function uploadGalleryFiles(e) {
  const files = Array.from(e.target?.files || [])
  if (!files.length) return
  uploadingGallery.value = true
  galleryUploadDone.value = 0
  galleryUploadTotal.value = files.length
  let successCount = 0
  try {
    for (const file of files) {
      try {
        const fd = new FormData()
        fd.append('file', file)
        const asset = await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
        if (asset?.url && !form.gallery.includes(asset.url)) {
          form.gallery.push(asset.url)
          if (!form.coverUrl) {
            form.coverUrl = asset.url
          }
          successCount++
        }
      } catch (err) {
        toast.error(err?.data?.error || `上传 ${file.name} 失败`)
      } finally {
        galleryUploadDone.value++
      }
    }
    if (successCount > 0) {
      toast.success(`已上传 ${successCount} 张图片到图集`)
    }
  } finally {
    uploadingGallery.value = false
    e.target.value = ''
  }
}

function addGalleryUrl() {
  const url = galleryUrlInput.value.trim()
  if (!url) return
  if (!form.gallery.includes(url)) {
    form.gallery.push(url)
    if (!form.coverUrl) {
      form.coverUrl = url
    }
    toast.success('已添加到图集')
  } else {
    toast.info('该图片已在图集中')
  }
  galleryUrlInput.value = ''
}

function setAsCover(url) {
  form.coverUrl = url
  toast.success('已设为作品封面')
}

function moveGalleryItem(idx, delta) {
  const target = idx + delta
  if (target < 0 || target >= form.gallery.length) return
  const next = [...form.gallery]
  const [moved] = next.splice(idx, 1)
  next.splice(target, 0, moved)
  form.gallery = next
}

function removeGalleryItem(idx) {
  form.gallery.splice(idx, 1)
}

async function uploadCover(e) {
  const file = e.target?.files?.[0]
  if (!file) return
  uploadingCover.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const asset = await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    form.coverUrl = asset.url
    toast.success('封面图已上传')
  } catch (err) {
    toast.error(err?.data?.error || '封面上传失败')
  } finally {
    uploadingCover.value = false
    e.target.value = ''
  }
}

async function saveItem() {
  if (!form.title.trim()) return
  const payload = {
    ...form,
    gallery: form.gallery.map(u => String(u || '').trim()).filter(Boolean),
    articleSlug: form.articleSlug.trim() || null,
    linkUrl: form.linkUrl.trim() || null,
    tags: tagsText.value.split(',').map(s => s.trim()).filter(Boolean)
  }
  const isUpdate = Boolean(editingId.value)
  try {
    if (isUpdate) {
      await adminFetch(`/admin/acg/${editingId.value}`, { method: 'PUT', body: payload })
    } else {
      await adminFetch('/admin/acg', { method: 'POST', body: payload })
    }
    editing.value = false
    toast.success(isUpdate ? '作品信息已更新' : '已添加作品记录')
    await loadItems()
  } catch (err) {
    toast.error(err?.data?.error || '保存作品失败')
  }
}

async function removeItem(id) {
  try {
    await adminFetch(`/admin/acg/${id}`, { method: 'DELETE' })
    toast.success('已删除该作品记录')
    await loadItems()
  } catch (err) {
    toast.error(err?.data?.error || '删除作品失败')
  }
}

function categoryLabel(cat) {
  const map = { ANIME: '番剧', GAME: '游戏', MANGA: '漫画', MUSIC: '音乐' }
  return map[cat] || cat
}

function statusLabel(st) {
  const map = { WATCHING: '进行中', COMPLETED: '已完结', WISH: '想看' }
  return map[st] || st
}
</script>

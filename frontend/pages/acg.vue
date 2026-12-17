<template>
  <div class="max-w-5xl mx-auto px-6 pt-6 pb-24">
    <!-- Header -->
    <header class="mb-8 animate-fade-in-up">
      <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-4 bg-amber-500/10 text-amber-600 dark:text-amber-400 border border-amber-500/20">
            <span class="w-1.5 h-1.5 rounded-full bg-amber-500"></span>
            <span>ACG ARCHIVE · 二次元私藏</span>
          </div>
          <h1 class="font-sans text-3.5xl sm:text-4xl font-bold mb-2.5 text-txt dark:text-txt-dark">二次元花园</h1>
          <p class="text-sm sm:text-base text-txt-secondary dark:text-txt-dark-secondary">
            番剧、游戏、漫画与原声音乐的个人打分档案与碎碎念简评。
          </p>
        </div>

        <NuxtLink
          v-if="isAdmin"
          to="/admin/acg"
          class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm self-start sm:self-auto"
        >
          管理二次元条目
        </NuxtLink>
      </div>
    </header>

    <!-- Stats + Filters -->
    <section class="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-8 pb-5 border-b border-border/40 dark:border-border-dark/40">
      <div class="ios-segmented-tray inline-flex flex-wrap items-center gap-1 self-start">
        <button
          v-for="cat in categories"
          :key="cat.value"
          type="button"
          :aria-pressed="selectedCategory === cat.value"
          @click="selectCategory(cat.value)"
          class="px-3.5 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
          :class="selectedCategory === cat.value ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary'"
        >
          {{ cat.label }}
        </button>
      </div>

      <div class="flex items-center gap-3 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
        <span>共 {{ total }} 部</span>
        <span>·</span>
        <span>在追 {{ watchingCount }}</span>
        <span>·</span>
        <span>已阅 {{ completedCount }}</span>
      </div>
    </section>

    <!-- Poster Grid -->
    <div v-if="paginatedItems.length" class="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
      <div
        v-for="item in paginatedItems"
        :key="item.id"
        class="tonal-card overflow-hidden flex flex-col justify-between group"
      >
        <div>
          <!-- Cover Image or Stylized Banner -->
          <div class="h-44 relative overflow-hidden bg-gradient-to-br from-accent/15 via-amber-500/10 to-sky-500/10 border-b border-border/40 dark:border-border-dark/40">
            <img
              v-if="item.coverUrl"
              :src="item.coverUrl"
              :alt="item.title"
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
            />
            <div v-else class="w-full h-full flex flex-col items-center justify-center p-4 text-center">
              <span class="font-sans text-xl font-bold text-txt/70 dark:text-txt-dark/70 line-clamp-2">{{ item.title }}</span>
            </div>

            <!-- Status & Rating Badges -->
            <div class="absolute top-3 left-3 flex items-center gap-1.5">
              <span class="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-semibold backdrop-blur-md bg-black/55 text-white">
                {{ categoryLabel(item.category) }}
              </span>
              <span class="px-2.5 py-0.5 rounded-full text-[10px] font-medium backdrop-blur-md" :class="statusClass(item.status)">
                {{ statusLabel(item.status) }}
              </span>
            </div>

            <div class="absolute top-3 right-3 px-2.5 py-0.5 rounded-full text-[11px] font-mono font-bold backdrop-blur-md bg-amber-400/90 text-amber-950 shadow-xs">
              ★ {{ item.rating }}/10
            </div>
          </div>

          <div class="p-5">
            <h2 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mb-2 line-clamp-1">
              {{ item.title }}
            </h2>
            <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed line-clamp-3 mb-3">
              {{ item.comment || '暂无简评，待补充观后感。' }}
            </p>
            <div v-if="item.tags?.length" class="flex flex-wrap gap-1.5">
              <span
                v-for="tag in item.tags"
                :key="tag"
                class="text-[10px] px-2 py-0.5 rounded-full bg-black/[0.04] dark:bg-white/[0.05] text-txt-secondary dark:text-txt-dark-secondary"
              >
                #{{ tag }}
              </span>
            </div>
          </div>
        </div>

        <div
          v-if="item.articleSlug || item.linkUrl"
          class="px-5 py-3 border-t border-border/30 dark:border-border-dark/30 flex items-center justify-between text-xs font-mono"
        >
          <NuxtLink
            v-if="item.articleSlug"
            :to="`/article/${item.articleSlug}`"
            class="text-accent dark:text-accent-dark font-semibold hover:underline"
          >
            查看长评 →
          </NuxtLink>
          <span v-else></span>
          <a
            v-if="item.linkUrl"
            :href="item.linkUrl"
            target="_blank"
            rel="noopener noreferrer"
            class="text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark"
          >
            外部条目 ↗
          </a>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else class="tonal-card p-14 text-center animate-fade-in-up">
      <p class="font-sans text-lg font-semibold text-txt dark:text-txt-dark mb-2">二次元书架还是空的</p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-5">
        在后台「二次元管理」中添加你看过的番剧、玩过的游戏或喜欢的音乐吧！
      </p>
      <NuxtLink v-if="isAdmin" to="/admin/acg" class="inline-flex px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast">
        去添加第一部作品
      </NuxtLink>
    </div>

    <!-- Pagination -->
    <PaginationBar
      :current-page="currentPage"
      :total-pages="totalPages"
      :total-items="filteredItems.length"
      item-label="部作品"
      @change="goToPage"
    />
  </div>
</template>

<script setup>
const PAGE_SIZE = 9

const route = useRoute()
const router = useRouter()
const { isAdmin } = useAuth()

const categories = [
  { label: '全部', value: 'ALL' },
  { label: '番剧', value: 'ANIME' },
  { label: '游戏', value: 'GAME' },
  { label: '漫画/小说', value: 'MANGA' },
  { label: '音乐', value: 'MUSIC' }
]

function parsePage(val) {
  const n = Number.parseInt(String(val || '1'), 10)
  return Number.isFinite(n) && n >= 1 ? n : 1
}

const selectedCategory = ref('ALL')
const currentPage = ref(parsePage(route.query.page))

watch(() => route.query.page, (qPage) => {
  const nextPage = parsePage(qPage)
  if (nextPage !== currentPage.value) {
    currentPage.value = nextPage
  }
})

function syncPageQuery(page) {
  const query = { ...route.query }
  if (page > 1) query.page = String(page)
  else delete query.page
  router.replace({ query })
}

const { data: acgData } = await useAsyncData('acg-list', async () => {
  try {
    return await $fetch(useApiUrl('/acg'))
  } catch {
    return { items: [], total: 0, watchingCount: 0, completedCount: 0 }
  }
})

const items = computed(() => acgData.value?.items || [])
const total = computed(() => acgData.value?.total || items.value.length)
const watchingCount = computed(() => acgData.value?.watchingCount || 0)
const completedCount = computed(() => acgData.value?.completedCount || 0)

const filteredItems = computed(() => {
  if (selectedCategory.value === 'ALL') return items.value
  return items.value.filter(i => i.category === selectedCategory.value)
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredItems.value.length / PAGE_SIZE)))

const paginatedItems = computed(() => {
  const page = Math.min(currentPage.value, totalPages.value)
  const start = (page - 1) * PAGE_SIZE
  return filteredItems.value.slice(start, start + PAGE_SIZE)
})

function selectCategory(cat) {
  if (selectedCategory.value === cat) return
  selectedCategory.value = cat
  if (currentPage.value !== 1) {
    currentPage.value = 1
    syncPageQuery(1)
  }
}

function goToPage(page) {
  if (page === currentPage.value) return
  currentPage.value = page
  syncPageQuery(page)
  if (import.meta.client) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

function categoryLabel(cat) {
  const map = { ANIME: '番剧', GAME: '游戏', MANGA: '漫画/小说', MUSIC: '音乐' }
  return map[cat] || 'ACG'
}

function statusLabel(st) {
  const map = { WATCHING: '进行中', COMPLETED: '已完结', WISH: '想看' }
  return map[st] || '已收藏'
}

function statusClass(st) {
  if (st === 'WATCHING') return 'bg-emerald-500/85 text-white'
  if (st === 'WISH') return 'bg-sky-500/85 text-white'
  return 'bg-white/85 text-gray-800'
}
</script>

<template>
  <div>
    <!-- Hero: Editorial pull-quote -->
    <section class="max-w-5xl mx-auto px-6 pt-20 pb-16">
      <div class="max-w-2xl">
        <p class="text-xs font-medium uppercase tracking-widest mb-6" style="color: var(--accent);">个人技术笔记</p>
        <h1 class="font-serif text-4xl md:text-5xl font-bold leading-tight mb-6" style="color: var(--text);">
          把想法种进土里，<br>等它长出回声。
        </h1>
        <p class="text-lg leading-relaxed" style="color: var(--text-secondary);">
          关于代码、系统设计和 AI 的思考碎片。不追求完美，只追求真实。
        </p>
      </div>
      <!-- Divider line -->
      <div class="mt-12 border-t" style="border-color: var(--border);"></div>
    </section>

    <!-- Stats -->
    <section class="max-w-5xl mx-auto px-6 pb-12" v-if="articles.length">
      <div class="flex gap-10">
        <div>
          <span class="font-serif text-3xl font-bold" style="color: var(--text);">{{ articles.length }}</span>
          <span class="text-sm ml-1.5" style="color: var(--text-muted);">篇文章</span>
        </div>
        <div>
          <span class="font-serif text-3xl font-bold" style="color: var(--text);">{{ allTags.length }}</span>
          <span class="text-sm ml-1.5" style="color: var(--text-muted);">个标签</span>
        </div>
      </div>
    </section>

    <!-- Tag filter -->
    <section class="max-w-5xl mx-auto px-6 pb-8" v-if="allTags.length">
      <div class="flex flex-wrap gap-2">
        <button
          @click="selectedTag = ''"
          class="px-3.5 py-1 text-sm rounded-full border transition-all"
          :style="tagStyle(selectedTag === '')"
        >
          全部
        </button>
        <button
          v-for="tag in allTags"
          :key="tag"
          @click="selectedTag = selectedTag === tag ? '' : tag"
          class="px-3.5 py-1 text-sm rounded-full border transition-all"
          :style="tagStyle(selectedTag === tag)"
        >
          {{ tag }}
        </button>
      </div>
    </section>

    <!-- Articles: Editorial two-column grid -->
    <section class="max-w-5xl mx-auto px-6 pb-20" v-if="filteredArticles.length">
      <!-- Featured: first article large -->
      <div class="grid md:grid-cols-2 gap-x-12 gap-y-10">
        <!-- Left: Featured article -->
        <NuxtLink
          v-if="filteredArticles[0]"
          :to="`/article/${filteredArticles[0].slug}`"
          class="group block"
        >
          <div class="mb-4">
            <span class="text-xs font-medium uppercase tracking-wider" style="color: var(--accent);">最新</span>
          </div>
          <h2 class="font-serif text-2xl md:text-3xl font-bold leading-snug mb-3 group-hover:opacity-70 transition-opacity" style="color: var(--text);">
            {{ filteredArticles[0].title }}
          </h2>
          <p class="text-base leading-relaxed mb-4" style="color: var(--text-secondary);">
            {{ filteredArticles[0].summary || filteredArticles[0].description || '' }}
          </p>
          <div class="flex items-center gap-3 text-sm" style="color: var(--text-muted);">
            <time>{{ formatDate(filteredArticles[0].createdAt) }}</time>
            <span v-if="filteredArticles[0].tags?.length">
              · {{ filteredArticles[0].tags[0] }}
            </span>
            <span>· {{ filteredArticles[0].viewCount || 0 }} 阅读</span>
          </div>
        </NuxtLink>

        <!-- Right: Stacked smaller articles -->
        <div class="flex flex-col divide-y" style="--tw-divide-opacity: 1; --tw-divide-color: var(--border);">
          <NuxtLink
            v-for="article in filteredArticles.slice(1, 5)"
            :key="article.id"
            :to="`/article/${article.slug}`"
            class="group py-5 first:pt-0"
          >
            <div class="flex items-start justify-between gap-4">
              <div class="flex-1 min-w-0">
                <h3 class="font-serif text-lg font-semibold leading-snug mb-1.5 group-hover:opacity-70 transition-opacity" style="color: var(--text);">
                  {{ article.title }}
                </h3>
                <div class="flex items-center gap-2 text-xs" style="color: var(--text-muted);">
                  <time>{{ formatDate(article.createdAt) }}</time>
                  <span v-if="article.tags?.length">· {{ article.tags[0] }}</span>
                </div>
              </div>
              <span class="text-lg flex-shrink-0 group-hover:translate-x-1 transition-transform" style="color: var(--text-muted);">→</span>
            </div>
          </NuxtLink>
        </div>
      </div>

      <!-- Remaining articles in a list -->
      <div v-if="filteredArticles.length > 5" class="mt-12 border-t pt-8" style="border-color: var(--border);">
        <h3 class="text-xs font-medium uppercase tracking-widest mb-6" style="color: var(--text-muted);">更多文章</h3>
        <div class="grid md:grid-cols-2 gap-x-12 gap-y-1">
          <NuxtLink
            v-for="article in filteredArticles.slice(5)"
            :key="article.id"
            :to="`/article/${article.slug}`"
            class="group flex items-center justify-between py-3.5 border-b transition-colors"
            style="border-color: var(--border);"
          >
            <div class="flex-1 min-w-0">
              <span class="text-sm font-medium group-hover:opacity-70 transition-opacity" style="color: var(--text);">{{ article.title }}</span>
            </div>
            <span class="text-xs ml-4 flex-shrink-0" style="color: var(--text-muted);">{{ formatDate(article.createdAt) }}</span>
          </NuxtLink>
        </div>
      </div>
    </section>

    <!-- Empty state -->
    <section class="max-w-5xl mx-auto px-6 py-24 text-center" v-else-if="!pending">
      <p class="font-serif text-xl" style="color: var(--text-muted);">花园还在准备中，第一颗种子即将种下。</p>
    </section>
  </div>
</template>

<script setup>
const articles = ref([])
const pending = ref(true)

onMounted(async () => {
  try {
    const res = await $fetch('/api/articles')
    if (Array.isArray(res)) {
      articles.value = res
    } else {
      articles.value = res?.articles || []
    }
  } catch (e) {
    console.error('加载文章失败:', e)
  } finally {
    pending.value = false
  }
})

const selectedTag = ref('')

const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')

function tagStyle(selected) {
  if (selected) {
    return {
      background: isDark.value ? '#F0ECE6' : '#1A1613',
      borderColor: isDark.value ? '#F0ECE6' : '#1A1613',
      color: isDark.value ? '#141210' : '#FAF8F5'
    }
  }
  return {
    background: 'transparent',
    borderColor: isDark.value ? '#F0ECE6' : '#1A1613',
    color: isDark.value ? '#F0ECE6' : '#1A1613'
  }
}

const allTags = computed(() => {
  const tags = new Set()
  articles.value.forEach(a => {
    if (a.tags) a.tags.forEach(t => tags.add(t))
  })
  return [...tags]
})

const filteredArticles = computed(() => {
  if (!selectedTag.value) return articles.value
  return articles.value.filter(a => a.tags?.includes(selectedTag.value))
})

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}
</script>

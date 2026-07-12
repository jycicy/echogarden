<template>
  <div class="max-w-5xl mx-auto px-6 pt-16 pb-24">
    <!-- Header -->
    <header class="mb-12">
      <h1 class="font-serif text-3xl font-bold mb-2" style="color: var(--text);">所有文章</h1>
      <p style="color: var(--text-secondary);">记录代码、设计和生活的碎片</p>
    </header>

    <!-- Tag filter -->
    <div class="flex flex-wrap gap-2 mb-10" v-if="allTags.length">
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

    <!-- Articles list -->
    <div v-if="filteredArticles.length">
      <NuxtLink
        v-for="article in filteredArticles"
        :key="article.id"
        :to="`/article/${article.slug}`"
        class="group block py-6 border-b transition-colors"
        style="border-color: var(--border);"
      >
        <div class="flex items-start justify-between gap-6">
          <div class="flex-1 min-w-0">
            <h2 class="font-serif text-xl font-semibold mb-1.5 group-hover:opacity-70 transition-opacity" style="color: var(--text);">
              {{ article.title }}
            </h2>
            <p class="text-sm leading-relaxed mb-2 line-clamp-2" style="color: var(--text-secondary);">
              {{ article.summary || article.description || '' }}
            </p>
            <div class="flex items-center gap-2 text-xs" style="color: var(--text-muted);">
              <time>{{ formatDate(article.createdAt) }}</time>
              <span v-if="article.tags?.length">· {{ article.tags.join(', ') }}</span>
              <span>· {{ article.viewCount || 0 }} 阅读</span>
            </div>
          </div>
          <span class="text-lg mt-1 flex-shrink-0 group-hover:translate-x-1 transition-transform" style="color: var(--text-muted);">→</span>
        </div>
      </NuxtLink>
    </div>

    <!-- Empty -->
    <div v-else class="py-20 text-center">
      <p class="font-serif text-lg" style="color: var(--text-muted);">暂无文章</p>
    </div>
  </div>
</template>

<script setup>
const articles = ref([])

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
  }
})

const selectedTag = ref('')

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

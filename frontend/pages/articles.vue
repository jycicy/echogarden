<template>
  <div class="max-w-5xl mx-auto px-6 pt-4 pb-24">
    <!-- Header -->
    <header class="mb-10 animate-fade-in-up">
      <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-4 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark">
        <span>ARCHIVE · 文章沉淀库</span>
      </div>
      <h1 class="font-sans text-3.5xl font-bold mb-3 text-txt dark:text-txt-dark">所有文章</h1>
      <p class="text-txt-secondary dark:text-txt-dark-secondary font-sans">记录代码、系统设计与思想的微观回声</p>
    </header>

    <!-- Tag filter: iOS Segmented Tray -->
    <div class="ios-segmented-tray inline-flex flex-wrap items-center gap-1 mb-10 animate-fade-in-up" v-if="allTags.length">
      <button
        type="button"
        :aria-pressed="selectedTag === ''"
        @click="selectedTag = ''"
        class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
        :class="[
          selectedTag === ''
            ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold'
            : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
        ]"
      >
        全部
      </button>
      <button
        v-for="tag in allTags"
        :key="tag"
        type="button"
        :aria-pressed="selectedTag === tag"
        @click="selectedTag = selectedTag === tag ? '' : tag"
        class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast cursor-pointer"
        :class="[
          selectedTag === tag
            ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm font-semibold'
            : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
        ]"
      >
        {{ tag }}
      </button>
    </div>

    <!-- Articles list -->
    <div v-if="filteredArticles.length" class="space-y-2">
      <NuxtLink
        v-for="(article, idx) in filteredArticles"
        :key="article.id"
        :to="`/article/${article.slug}`"
        class="group block py-6 border border-transparent border-b-border/50 dark:border-b-border-dark/50 hover:bg-white/75 dark:hover:bg-white/[0.04] hover:border-border/80 dark:hover:border-border-dark/80 rounded-2xl px-5 -mx-5 transition-premium animate-fade-in-up"
        :style="{ animationDelay: `${idx * 0.05}s` }"
      >
        <div class="flex items-start justify-between gap-6">
          <div class="flex-1 min-w-0">
            <h2 class="font-sans text-xl font-semibold mb-2 text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark transition-colors duration-200">
              {{ article.title }}
            </h2>
            <p class="text-sm leading-relaxed mb-3 text-txt-secondary dark:text-txt-dark-secondary line-clamp-2">
              {{ article.summary || article.description || '点击阅读全文...' }}
            </p>
            <div class="flex items-center gap-3 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
              <time>{{ formatDate(article.createdAt) }}</time>
              <span v-if="article.tags?.length">· {{ article.tags.join(', ') }}</span>
              <span>· {{ article.viewCount || 0 }} 阅读</span>
            </div>
          </div>
          <span class="text-lg mt-1 text-txt-muted dark:text-txt-dark-muted group-hover:translate-x-1.5 group-hover:text-accent dark:group-hover:text-accent-dark transition-all duration-300 flex-shrink-0">→</span>
        </div>
      </NuxtLink>
    </div>

    <!-- Empty -->
    <div v-else class="py-20 text-center animate-fade-in-up">
      <p class="font-sans text-lg text-txt-muted dark:text-txt-dark-muted">暂无文章</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const { data: articleData } = await useAsyncData('archive-articles', async () => {
  try {
    const res = await $fetch(useApiUrl('/articles'))
    return Array.isArray(res) ? res : (res?.articles || [])
  } catch (e) {
    console.error('加载文章失败:', e)
    return []
  }
})

const articles = computed(() => articleData.value || [])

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

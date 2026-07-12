<template>
  <div>
    <!-- Hero: Editorial pull-quote -->
    <section class="max-w-5xl mx-auto px-6 pt-24 pb-16 relative overflow-hidden">
      <!-- Glow element in the background -->
      <div class="absolute -top-40 -left-40 w-96 h-96 bg-accent/10 dark:bg-accent-dark/5 rounded-full blur-3xl -z-10 animate-float"></div>
      <div class="max-w-2xl animate-fade-in-up">
        <p class="text-xs font-semibold uppercase tracking-widest mb-4 text-accent dark:text-accent-dark">个人技术数字花园</p>
        <h1 class="font-serif text-4xl md:text-5xl lg:text-6xl font-bold leading-tight mb-6 text-txt dark:text-txt-dark">
          把想法种进土里，<br>等它长出<span class="text-accent dark:text-accent-dark relative inline-block">回声<span class="absolute bottom-1.5 left-0 w-full h-[6px] bg-accent/20 dark:bg-accent-dark/20 -z-10"></span></span>。
        </h1>
        <p class="text-lg md:text-xl leading-relaxed text-txt-secondary dark:text-txt-dark-secondary font-serif italic">
          关于代码、系统设计和 AI 的思考碎片。不追求完美，只追求真实。
        </p>
      </div>
      <!-- Divider line -->
      <div class="mt-14 border-t border-border/80 dark:border-border-dark/80"></div>
    </section>

    <!-- Stats -->
    <section class="max-w-5xl mx-auto px-6 pb-12 animate-fade-in-up" style="animation-delay: 0.1s;" v-if="articles.length">
      <div class="flex gap-12">
        <div class="group">
          <span class="font-serif text-4xl font-bold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark transition-colors duration-300">{{ articles.length }}</span>
          <span class="text-xs uppercase tracking-wider ml-2 text-txt-muted dark:text-txt-dark-muted font-medium">Articles</span>
        </div>
        <div class="group">
          <span class="font-serif text-4xl font-bold text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark transition-colors duration-300">{{ allTags.length }}</span>
          <span class="text-xs uppercase tracking-wider ml-2 text-txt-muted dark:text-txt-dark-muted font-medium">Tags</span>
        </div>
      </div>
    </section>

    <!-- Tag filter -->
    <section class="max-w-5xl mx-auto px-6 pb-10 animate-fade-in-up" style="animation-delay: 0.15s;" v-if="allTags.length">
      <div class="flex flex-wrap gap-2.5">
        <button
          @click="selectedTag = ''"
          class="px-4 py-1.5 text-xs rounded-full border font-medium transition-all duration-300 cursor-pointer"
          :class="[
            selectedTag === ''
              ? 'bg-txt dark:bg-txt-dark border-txt dark:border-txt-dark text-bg dark:text-bg-dark shadow-sm'
              : 'bg-transparent border-border dark:border-border-dark hover:border-txt-secondary dark:hover:border-txt-dark-secondary text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
          ]"
        >
          全部
        </button>
        <button
          v-for="tag in allTags"
          :key="tag"
          @click="selectedTag = selectedTag === tag ? '' : tag"
          class="px-4 py-1.5 text-xs rounded-full border font-medium transition-all duration-300 cursor-pointer"
          :class="[
            selectedTag === tag
              ? 'bg-txt dark:bg-txt-dark border-txt dark:border-txt-dark text-bg dark:text-bg-dark shadow-sm'
              : 'bg-transparent border-border dark:border-border-dark hover:border-txt-secondary dark:hover:border-txt-dark-secondary text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
          ]"
        >
          {{ tag }}
        </button>
      </div>
    </section>

    <!-- Articles: Editorial two-column grid -->
    <section class="max-w-5xl mx-auto px-6 pb-20" v-if="filteredArticles.length">
      <div class="grid md:grid-cols-2 gap-x-12 gap-y-10">
        <!-- Left: Featured article -->
        <NuxtLink
          v-if="filteredArticles[0]"
          :to="`/article/${filteredArticles[0].slug}`"
          class="group block p-6 md:p-8 rounded-2xl border border-border/80 dark:border-border-dark/80 bg-bg-elevated/40 dark:bg-bg-dark-elevated/40 hover-card-premium animate-fade-in-up"
          style="animation-delay: 0.2s;"
        >
          <div class="mb-5 flex items-center justify-between">
            <span class="text-xs font-semibold uppercase tracking-widest text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/10 px-2.5 py-0.5 rounded-full">最新发布</span>
            <span class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">{{ formatDate(filteredArticles[0].createdAt) }}</span>
          </div>
          <h2 class="font-serif text-2xl md:text-3xl font-bold leading-snug mb-4 text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark transition-colors duration-300">
            {{ filteredArticles[0].title }}
          </h2>
          <p class="text-base leading-relaxed mb-6 text-txt-secondary dark:text-txt-dark-secondary line-clamp-3">
            {{ filteredArticles[0].summary || filteredArticles[0].description || '点击阅读全文...' }}
          </p>
          <div class="flex items-center justify-between mt-auto pt-4 border-t border-border/40 dark:border-border-dark/40">
            <div class="flex items-center gap-2">
              <span v-for="tag in (filteredArticles[0].tags || []).slice(0, 2)" :key="tag" class="text-[10px] px-2.5 py-0.5 rounded bg-bg/50 dark:bg-bg-dark/50 text-txt-secondary dark:text-txt-dark-secondary border border-border/40 dark:border-border-dark/40">{{ tag }}</span>
            </div>
            <div class="flex items-center gap-1 text-sm font-medium text-accent dark:text-accent-dark group-hover:translate-x-1 transition-transform duration-300">
              <span>阅读全文</span>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/>
              </svg>
            </div>
          </div>
        </NuxtLink>

        <!-- Right: Stacked smaller articles -->
        <div class="flex flex-col divide-y divide-border/60 dark:divide-border-dark/60 animate-fade-in-up" style="animation-delay: 0.25s;">
          <NuxtLink
            v-for="article in filteredArticles.slice(1, 5)"
            :key="article.id"
            :to="`/article/${article.slug}`"
            class="group py-6 first:pt-0 hover:bg-bg-elevated/20 dark:hover:bg-bg-dark-elevated/20 rounded-xl px-4 -mx-4 transition-premium"
          >
            <div class="flex items-start justify-between gap-4">
              <div class="flex-1 min-w-0">
                <div class="flex items-center gap-2 mb-2">
                  <time class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">{{ formatDate(article.createdAt) }}</time>
                  <span v-if="article.tags?.length" class="text-[10px] uppercase tracking-wider font-semibold text-accent dark:text-accent-dark">{{ article.tags[0] }}</span>
                </div>
                <h3 class="font-serif text-lg font-semibold leading-snug text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark transition-colors duration-300">
                  {{ article.title }}
                </h3>
              </div>
              <span class="text-lg text-txt-muted dark:text-txt-dark-muted group-hover:translate-x-1.5 group-hover:text-accent dark:group-hover:text-accent-dark transition-all duration-300 flex-shrink-0">→</span>
            </div>
          </NuxtLink>
        </div>
      </div>

      <!-- Remaining articles in a list -->
      <div v-if="filteredArticles.length > 5" class="mt-16 border-t border-border/80 dark:border-border-dark/80 pt-10 animate-fade-in-up" style="animation-delay: 0.3s;">
        <h3 class="text-xs font-semibold uppercase tracking-widest mb-6 text-txt-muted dark:text-txt-dark-muted">更多文章</h3>
        <div class="grid md:grid-cols-2 gap-x-12 gap-y-1">
          <NuxtLink
            v-for="article in filteredArticles.slice(5)"
            :key="article.id"
            :to="`/article/${article.slug}`"
            class="group flex items-center justify-between py-4 border-b border-border/40 dark:border-border-dark/40 hover:bg-bg-elevated/10 dark:hover:bg-bg-dark-elevated/10 px-3 -mx-3 rounded-lg transition-premium"
          >
            <div class="flex-1 min-w-0">
              <span class="text-sm font-medium text-txt dark:text-txt-dark group-hover:text-accent dark:group-hover:text-accent-dark transition-colors duration-200">{{ article.title }}</span>
            </div>
            <span class="text-xs text-txt-muted dark:text-txt-dark-muted ml-4 font-mono flex-shrink-0">{{ formatDate(article.createdAt) }}</span>
          </NuxtLink>
        </div>
      </div>
    </section>

    <!-- Empty state -->
    <section class="max-w-5xl mx-auto px-6 py-24 text-center animate-fade-in-up" v-else-if="!pending">
      <p class="font-serif text-xl text-txt-muted dark:text-txt-dark-muted">花园还在准备中，第一颗种子即将种下。</p>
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

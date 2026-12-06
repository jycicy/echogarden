<template>
  <div class="flex flex-col items-center justify-center min-h-[calc(100dvh-6rem)] px-6 pb-16">
    <section class="w-full max-w-2xl mx-auto text-center flex flex-col items-center animate-fade-in-up">
      <h1 class="font-serif text-3xl sm:text-4xl md:text-[2.75rem] font-bold leading-[1.2] mb-10 text-txt dark:text-txt-dark tracking-tight">
        把想法种进土里，<br class="hidden sm:inline">等它长出<span class="text-accent dark:text-accent-dark relative inline-block mx-0.5">回声<span class="absolute bottom-1 left-0 w-full h-[5px] bg-accent/20 dark:bg-accent-dark/25 -z-10 rounded-full"></span></span>
      </h1>

      <div class="w-full max-w-xl">
        <form
          @submit.prevent="handleQuickAsk"
          class="google-search-pill px-4 py-2.5 sm:px-5 sm:py-3 flex items-center gap-2.5"
        >
          <svg
            class="w-4 h-4 text-txt-muted dark:text-txt-dark-muted flex-shrink-0"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            stroke-linecap="round"
            stroke-linejoin="round"
            aria-hidden="true"
          >
            <circle cx="11" cy="11" r="8" />
            <line x1="21" y1="21" x2="16.65" y2="16.65" />
          </svg>
          <input
            v-model="searchQuery"
            type="text"
            placeholder="问问花园里的笔记…"
            class="flex-1 min-w-0 bg-transparent border-none outline-none text-sm text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
            aria-label="向花园提问"
          />
          <button
            v-if="searchQuery"
            type="button"
            @click="searchQuery = ''"
            class="w-6 h-6 rounded-full hover:bg-black/[0.05] dark:hover:bg-white/[0.08] text-txt-muted flex items-center justify-center cursor-pointer"
            aria-label="清空"
          >
            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>
          <button
            type="submit"
            class="w-8 h-8 rounded-full flex items-center justify-center text-txt-muted dark:text-txt-dark-muted hover:text-accent dark:hover:text-accent-dark hover:bg-accent/10 dark:hover:bg-accent-dark/15 apple-spring-fast cursor-pointer shrink-0"
            aria-label="提问"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/>
            </svg>
          </button>
        </form>

        <div class="mt-5 flex flex-wrap items-center justify-center gap-x-4 gap-y-2 text-[13px] text-txt-muted/80 dark:text-txt-dark-muted/80">
          <button
            v-for="prompt in quietSuggestions"
            :key="prompt"
            type="button"
            @click="askPreset(prompt)"
            class="hover:text-txt-secondary dark:hover:text-txt-dark-secondary transition-colors cursor-pointer underline-offset-4 hover:underline decoration-border/60 dark:decoration-border-dark/60"
          >
            {{ prompt }}
          </button>
        </div>
      </div>

      <nav class="mt-14 flex items-center gap-3 text-xs text-txt-muted/70 dark:text-txt-dark-muted/70">
        <NuxtLink to="/channel/dev" class="hover:text-accent dark:hover:text-accent-dark transition-colors">笔记</NuxtLink>
        <span aria-hidden="true">·</span>
        <NuxtLink to="/about" class="hover:text-accent dark:hover:text-accent-dark transition-colors">关于</NuxtLink>
      </nav>
    </section>
  </div>
</template>

<script setup>
const router = useRouter()
const searchQuery = ref('')

const quietSuggestions = [
  '博客架构是如何实现的',
  '什么是 pgvector RAG',
  '介绍一下博主'
]

function handleQuickAsk() {
  const q = searchQuery.value.trim()
  if (!q) return
  router.push({ path: '/chat', query: { q } })
}

function askPreset(promptText) {
  router.push({ path: '/chat', query: { q: promptText } })
}
</script>

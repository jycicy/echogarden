<template>
  <div class="min-h-screen bg-bg dark:bg-bg-dark text-txt dark:text-txt-dark flex items-center justify-center px-6 py-16">
    <div class="w-full max-w-md tonal-card p-8 sm:p-10 text-center space-y-5">
      <div class="flex justify-center">
        <BrandMark :size="40" />
      </div>
      <p class="text-xs font-mono uppercase tracking-[0.2em] text-txt-muted dark:text-txt-dark-muted">
        {{ statusCode }} · {{ statusCode === 404 ? 'NOT FOUND' : 'ERROR' }}
      </p>
      <h1 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight">
        {{ statusCode === 404 ? '这片花园小径暂时迷路了' : '页面遇到了一点小问题' }}
      </h1>
      <p class="text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">
        {{ statusCode === 404 ? '你要找的内容可能已被移动、设为草稿或链接有误。' : (error?.message || '请稍后重试，或返回首页继续浏览。') }}
      </p>
      <div class="pt-2 flex flex-wrap items-center justify-center gap-3">
        <button
          type="button"
          @click="handleGoHome"
          class="px-6 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs sm:text-sm font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer"
        >
          返回首页
        </button>
        <button
          type="button"
          @click="handleReload"
          class="px-5 py-2.5 rounded-full border border-border dark:border-border-dark text-xs sm:text-sm font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer"
        >
          刷新重试
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  error: {
    statusCode?: number
    message?: string
  }
}>()

const statusCode = computed(() => props.error?.statusCode || 500)

function handleGoHome() {
  clearError({ redirect: '/' })
}

function handleReload() {
  clearError()
  if (import.meta.client) {
    window.location.reload()
  }
}
</script>

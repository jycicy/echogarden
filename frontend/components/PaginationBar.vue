<template>
  <nav
    v-if="totalPages > 1"
    aria-label="分页导航"
    class="mt-10 flex flex-col sm:flex-row items-center justify-between gap-3 pt-6 border-t border-border/40 dark:border-border-dark/40 animate-fade-in-up"
  >
    <p class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
      第 <span class="text-txt dark:text-txt-dark font-semibold">{{ safeCurrentPage }}</span> / {{ totalPages }} 页
      <template v-if="totalItems > 0">
        <span class="mx-1.5" aria-hidden="true">·</span>
        <span>共 {{ totalItems }} {{ itemLabel }}</span>
      </template>
    </p>

    <div class="inline-flex items-center gap-1 p-1 rounded-full apple-glass">
      <button
        type="button"
        aria-label="上一页"
        :disabled="safeCurrentPage <= 1"
        @click="selectPage(safeCurrentPage - 1)"
        class="w-8 h-8 rounded-full flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.05] dark:hover:bg-white/[0.08] disabled:opacity-35 disabled:pointer-events-none apple-spring-fast cursor-pointer"
      >
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
          <path d="m15 18-6-6 6-6" />
        </svg>
      </button>

      <template v-for="(token, idx) in pageTokens" :key="`${token}-${idx}`">
        <span
          v-if="token === '...'"
          class="w-7 h-8 flex items-center justify-center text-xs font-mono text-txt-muted dark:text-txt-dark-muted select-none"
          aria-hidden="true"
        >
          …
        </span>
        <button
          v-else
          type="button"
          :aria-label="`第 ${token} 页`"
          :aria-current="token === safeCurrentPage ? 'page' : undefined"
          @click="selectPage(token)"
          class="min-w-[2rem] h-8 px-2.5 rounded-full text-xs font-mono apple-spring-fast cursor-pointer"
          :class="
            token === safeCurrentPage
              ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold shadow-xs'
              : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.05] dark:hover:bg-white/[0.08]'
          "
        >
          {{ token }}
        </button>
      </template>

      <button
        type="button"
        aria-label="下一页"
        :disabled="safeCurrentPage >= totalPages"
        @click="selectPage(safeCurrentPage + 1)"
        class="w-8 h-8 rounded-full flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.05] dark:hover:bg-white/[0.08] disabled:opacity-35 disabled:pointer-events-none apple-spring-fast cursor-pointer"
      >
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
          <path d="m9 18 6-6-6-6" />
        </svg>
      </button>
    </div>
  </nav>
</template>

<script setup>
const props = defineProps({
  currentPage: {
    type: Number,
    required: true
  },
  totalPages: {
    type: Number,
    required: true
  },
  totalItems: {
    type: Number,
    default: 0
  },
  itemLabel: {
    type: String,
    default: '项'
  }
})

const emit = defineEmits(['update:currentPage', 'change'])

const safeCurrentPage = computed(() => {
  const max = Math.max(1, Number(props.totalPages) || 1)
  const cur = Math.max(1, Number(props.currentPage) || 1)
  return Math.min(cur, max)
})

const pageTokens = computed(() => {
  const total = Math.max(1, Number(props.totalPages) || 1)
  const cur = safeCurrentPage.value

  if (total <= 7) {
    return Array.from({ length: total }, (_, i) => i + 1)
  }

  if (cur <= 4) {
    return [1, 2, 3, 4, 5, '...', total]
  }

  if (cur >= total - 3) {
    return [1, '...', total - 4, total - 3, total - 2, total - 1, total]
  }

  return [1, '...', cur - 1, cur, cur + 1, '...', total]
})

function selectPage(page) {
  const max = Math.max(1, Number(props.totalPages) || 1)
  const target = Math.min(Math.max(1, Number(page) || 1), max)
  if (target === safeCurrentPage.value) return
  emit('update:currentPage', target)
  emit('change', target)
}
</script>

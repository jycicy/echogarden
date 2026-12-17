<template>
  <div class="tonal-card p-7 sm:p-8 flex flex-col justify-between group relative overflow-hidden h-full">
    <!-- Top Ambient Dual Glow -->
    <div class="absolute -right-12 -bottom-12 w-48 h-48 bg-gradient-to-tr from-[#6366F1]/12 to-[#E07A5F]/12 dark:from-[#818CF8]/15 dark:to-[#E07A5F]/14 rounded-full blur-2xl group-hover:scale-125 apple-spring pointer-events-none"></div>

    <div>
      <!-- Status Badge & Avatar Row -->
      <div class="flex items-start justify-between gap-4 mb-5">
        <div class="relative">
          <img
            :src="settings.authorAvatar || '/avatar.jpg'"
            :alt="`${settings.authorName} avatar`"
            class="w-14 h-14 sm:w-16 sm:h-16 rounded-full object-cover ring-2 ring-accent/25 dark:ring-accent-dark/30 shadow-md group-hover:scale-105 apple-spring-fast"
          />
          <span class="absolute -bottom-0.5 -right-0.5 w-4 h-4 rounded-full bg-emerald-500 ring-2 ring-white dark:ring-bg-dark-elevated flex items-center justify-center shadow-xs" title="在线 · Online" aria-hidden="true">
            <span class="w-1.5 h-1.5 rounded-full bg-white"></span>
          </span>
        </div>

        <div class="inline-flex items-center gap-1.5 text-[11px] font-mono font-medium text-accent dark:text-accent-dark bg-accent/10 dark:bg-accent-dark/15 px-3 py-1 rounded-full border border-accent/20 dark:border-accent-dark/25">
          <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark" aria-hidden="true"></span>
          <span>持续更新中</span>
        </div>
      </div>

      <!-- Identity -->
      <div class="mb-4">
        <div class="flex items-center gap-2 mb-1">
          <h3 class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark">{{ settings.authorName }}</h3>
          <span class="text-[10px] uppercase tracking-wider font-mono px-2 py-0.5 rounded-md bg-black/[0.04] dark:bg-white/[0.06] text-txt-muted dark:text-txt-dark-muted font-semibold">Curator</span>
        </div>
        <p class="text-xs font-mono text-accent dark:text-accent-dark font-medium">{{ settings.authorRole }}</p>
      </div>

      <!-- Bio Quote -->
      <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary leading-relaxed mb-6">
        {{ settings.authorBio }}
      </p>

      <!-- Garden Notes -->
      <ul class="space-y-2.5 mb-2">
        <li class="flex items-start gap-2 text-xs text-txt-secondary dark:text-txt-dark-secondary">
          <span class="mt-1.5 w-1 h-1 rounded-full bg-accent dark:bg-accent-dark shrink-0" aria-hidden="true"></span>
          <span>工程调优、数据结构与 AI 架构，都写进分频道笔记</span>
        </li>
        <li class="flex items-start gap-2 text-xs text-txt-secondary dark:text-txt-dark-secondary">
          <span class="mt-1.5 w-1 h-1 rounded-full bg-accent dark:bg-accent-dark shrink-0" aria-hidden="true"></span>
          <span>番剧、游戏与生活碎片，收在二次元和谈天说地</span>
        </li>
        <li class="flex items-start gap-2 text-xs text-txt-secondary dark:text-txt-dark-secondary">
          <span class="mt-1.5 w-1 h-1 rounded-full bg-accent dark:bg-accent-dark shrink-0" aria-hidden="true"></span>
          <span>每条评论和留言都会认真读完并回复</span>
        </li>
      </ul>

      <!-- Quick Entry -->
      <div class="mt-5 grid grid-cols-3 gap-2">
        <NuxtLink
          v-for="entry in quickEntries"
          :key="entry.to"
          :to="entry.to"
          class="group/link px-3 py-2.5 rounded-xl bg-black/[0.025] dark:bg-white/[0.04] border border-border/50 dark:border-border-dark/50 hover:border-accent/40 dark:hover:border-accent-dark/40 apple-spring-fast"
        >
          <span class="block text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">{{ entry.tag }}</span>
          <span class="mt-0.5 flex items-center justify-between text-xs font-medium text-txt dark:text-txt-dark">
            {{ entry.label }}
            <span class="text-txt-muted dark:text-txt-dark-muted group-hover/link:text-accent dark:group-hover/link:text-accent-dark transition-colors">→</span>
          </span>
        </NuxtLink>
      </div>
    </div>

    <!-- Social Action & Sponsor Matrix -->
    <div class="pt-5 border-t border-border/40 dark:border-border-dark/40 flex items-center justify-between gap-3">
      <!-- Social links -->
      <div class="flex items-center gap-2">
        <!-- GitHub -->
        <a
          v-if="settings.githubUrl"
          :href="settings.githubUrl"
          target="_blank"
          rel="noopener"
          class="w-9 h-9 rounded-full bg-black/[0.03] dark:bg-white/[0.05] hover:bg-accent/10 dark:hover:bg-accent-dark/20 text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark flex items-center justify-center apple-spring-fast"
          title="GitHub"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
            <path fill-rule="evenodd" clip-rule="evenodd" d="M12 2C6.477 2 2 6.484 2 12.017c0 4.425 2.865 8.18 6.839 9.504.5.092.682-.217.682-.483 0-.237-.008-.868-.013-1.703-2.782.605-3.369-1.343-3.369-1.343-.454-1.158-1.11-1.466-1.11-1.466-.908-.62.069-.608.069-.608 1.003.07 1.53 1.032 1.53 1.032.892 1.53 2.341 1.088 2.91.832.092-.647.35-1.088.636-1.338-2.22-.253-4.555-1.113-4.555-4.951 0-1.093.39-1.988 1.029-2.688-.103-.253-.446-1.272.098-2.65 0 0 .84-.27 2.75 1.026A9.564 9.564 0 0112 6.844c.85.004 1.705.115 2.504.337 1.909-1.296 2.747-1.027 2.747-1.027.546 1.379.202 2.398.1 2.651.64.7 1.028 1.595 1.028 2.688 0 3.848-2.339 4.695-4.566 4.943.359.309.678.92.678 1.855 0 1.338-.012 2.419-.012 2.747 0 .268.18.58.688.482A10.019 10.019 0 0022 12.017C22 6.484 17.522 2 12 2z"></path>
          </svg>
        </a>

        <!-- Mail -->
        <a
          v-if="settings.email"
          :href="`mailto:${settings.email}`"
          class="w-9 h-9 rounded-full bg-black/[0.03] dark:bg-white/[0.05] hover:bg-accent/10 dark:hover:bg-accent-dark/20 text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark flex items-center justify-center apple-spring-fast"
          title="发送邮件"
        >
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
            <polyline points="22,6 12,13 2,6"></polyline>
          </svg>
        </a>
      </div>

      <!-- Sponsor / Coffee Button -->
      <button
        type="button"
        @click="$emit('open-sponsor')"
        class="px-3.5 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] hover:opacity-90 text-xs font-semibold apple-spring-fast flex items-center gap-1.5 cursor-pointer shadow-xs active:scale-95"
      >
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M18 8h1a4 4 0 0 1 0 8h-1"></path>
          <path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z"></path>
          <line x1="6" y1="1" x2="6" y2="4"></line>
          <line x1="10" y1="1" x2="10" y2="4"></line>
        </svg>
        <span>投喂咖啡</span>
      </button>
    </div>
  </div>
</template>

<script setup>
defineEmits(['open-sponsor'])
const { settings, refreshSettings } = useSiteSettings()

const quickEntries = [
  { label: '开发调优', tag: 'Dev', to: '/channel/dev' },
  { label: '谈天说地', tag: 'Talk', to: '/moments' },
  { label: '留言板', tag: 'Wall', to: '/guestbook' }
]
onMounted(() => {
  refreshSettings()
})
</script>

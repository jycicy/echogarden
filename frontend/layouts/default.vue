<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative">
    <!-- Ambient Tri-Tone Luminous Halo (Apple / Claude / Muse Aesthetic) -->
    <div class="fixed inset-x-0 top-0 h-[420px] overflow-hidden pointer-events-none -z-10" aria-hidden="true">
      <div class="absolute -top-28 left-1/2 -translate-x-1/2 w-[920px] max-w-[120vw] h-[340px] rounded-full bg-gradient-to-r from-[#E07A5F]/10 via-[#6366F1]/11 to-[#38BDF8]/10 dark:from-[#E07A5F]/10 dark:via-[#818CF8]/12 dark:to-[#38BDF8]/8 blur-3xl"></div>
    </div>

    <AppNavbar @open-sponsor="openSponsor" />

    <!-- Content -->
    <main class="pt-24 flex-1">
      <slot />
    </main>

    <!-- Footer: Clean Apple/Google Tone -->
    <footer class="mt-16 border-t border-border/40 dark:border-border-dark/40 py-12 transition-colors duration-300">
      <div class="max-w-5xl mx-auto px-6">
        <div class="flex flex-col md:flex-row items-center justify-between gap-6">
          <div class="flex items-center gap-2">
            <div class="w-6 h-6 rounded-full border border-border/80 dark:border-border-dark/80 bg-white/75 dark:bg-white/[0.06] flex items-center justify-center text-txt dark:text-txt-dark">
              <svg width="13" height="13" viewBox="0 0 28 28" fill="none" aria-hidden="true">
                <circle cx="14" cy="14" r="11" stroke="currentColor" stroke-width="1.35" stroke-opacity="0.28" />
                <circle cx="14" cy="14" r="7" stroke="currentColor" stroke-width="1.5" stroke-opacity="0.65" stroke-dasharray="16 8" />
                <circle cx="14" cy="14" r="2.6" fill="currentColor" />
              </svg>
            </div>
            <span class="font-sans text-sm font-semibold tracking-tight text-txt dark:text-txt-dark">EchoGarden</span>
          </div>

          <div class="flex flex-wrap items-center justify-center gap-x-4 gap-y-2 text-xs text-txt-secondary dark:text-txt-dark-secondary">
            <NuxtLink to="/articles" class="hover:text-accent dark:hover:text-accent-dark transition-colors">全部文章</NuxtLink>
            <NuxtLink to="/channel/dev" class="hover:text-accent dark:hover:text-accent-dark transition-colors">开发调优</NuxtLink>
            <NuxtLink to="/channel/algo" class="hover:text-accent dark:hover:text-accent-dark transition-colors">算法</NuxtLink>
            <NuxtLink to="/acg" class="hover:text-accent dark:hover:text-accent-dark transition-colors">二次元</NuxtLink>
            <NuxtLink to="/moments" class="hover:text-accent dark:hover:text-accent-dark transition-colors">谈天说地</NuxtLink>
            <NuxtLink to="/guestbook" class="hover:text-accent dark:hover:text-accent-dark transition-colors">留言板</NuxtLink>
            <NuxtLink to="/about" class="hover:text-accent dark:hover:text-accent-dark transition-colors">关于</NuxtLink>
            <NuxtLink to="/login" class="hover:text-accent dark:hover:text-accent-dark transition-colors">登录</NuxtLink>
            <NuxtLink to="/register" class="hover:text-accent dark:hover:text-accent-dark transition-colors">注册</NuxtLink>
          </div>

          <div class="flex items-center gap-3 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
            <span>© {{ new Date().getFullYear() }} Jycicy</span>
            <span>·</span>
            <span class="flex items-center gap-1.5">
              <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark" aria-hidden="true"></span>
              持续更新中
            </span>
          </div>
        </div>
      </div>
    </footer>

    <!-- Global Sponsor Modal -->
    <SponsorModal v-model="isSponsorOpen" />
  </div>
</template>

<script setup>
const { isSponsorOpen, openSponsor } = useSponsorModal()
</script>

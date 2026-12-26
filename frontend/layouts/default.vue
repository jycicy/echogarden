<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative">
    <!-- Interactive Echo Dot-Field & Drifting Light Wash Backdrop -->
    <AmbientBackground variant="default" />

    <AppNavbar @open-sponsor="openSponsor" />

    <!-- Content -->
    <main class="pt-24 flex-1">
      <slot />
    </main>

    <!-- Footer: Editorial Linear/Vercel Colophon -->
    <footer class="mt-20 border-t border-border/50 dark:border-border-dark/50 py-14 transition-colors duration-300">
      <div class="max-w-6xl mx-auto px-6">
        <div class="grid grid-cols-1 md:grid-cols-12 gap-10 pb-10 border-b border-border/40 dark:border-border-dark/40">
          <!-- Brand Colophon -->
          <div class="md:col-span-5 space-y-3.5">
            <NuxtLink to="/" class="inline-flex items-center gap-2.5 group">
              <BrandMark :size="26" />
              <span class="font-sans text-[15px] font-semibold tracking-tight text-txt dark:text-txt-dark">EchoGarden</span>
            </NuxtLink>
            <p class="text-xs leading-relaxed text-txt-secondary dark:text-txt-dark-secondary max-w-xs">
              把想法种进土里，等它长出回声。记录后端工程调优、数据结构、二次元视觉与生活碎片。
            </p>
            <div class="flex items-center gap-2 pt-1">
              <button
                type="button"
                @click="openCommandPalette"
                class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg-elevated/70 dark:bg-bg-dark-elevated/70 text-[11px] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer"
              >
                <span>按</span>
                <kbd class="kbd-cap !h-4 !text-[9px]">⌘K</kbd>
                <span>快速检索全站</span>
              </button>
            </div>
          </div>

          <!-- Content Channels -->
          <div class="md:col-span-3 space-y-3">
            <p class="text-[10px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
              内容频道
            </p>
            <nav class="flex flex-col gap-2 text-xs text-txt-secondary dark:text-txt-dark-secondary" aria-label="页脚频道导航">
              <NuxtLink to="/channel/dev" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">开发调优</NuxtLink>
              <NuxtLink to="/channel/algo" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">算法笔记</NuxtLink>
              <NuxtLink to="/acg" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">二次元档案</NuxtLink>
              <NuxtLink to="/chat" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">AI 导师</NuxtLink>
            </nav>
          </div>

          <!-- Community & Account -->
          <div class="md:col-span-4 space-y-3">
            <p class="text-[10px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
              社区与站点
            </p>
            <nav class="grid grid-cols-2 gap-x-4 gap-y-2 text-xs text-txt-secondary dark:text-txt-dark-secondary" aria-label="页脚社区导航">
              <NuxtLink to="/moments" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">谈天说地</NuxtLink>
              <NuxtLink to="/guestbook" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">留言板</NuxtLink>
              <NuxtLink to="/about" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">关于博主</NuxtLink>
              <button type="button" @click="openSponsor" class="text-left hover:text-txt dark:hover:text-txt-dark transition-colors w-fit cursor-pointer">赞赏支持</button>
              <template v-if="isAuthenticated">
                <NuxtLink to="/profile" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">我的主页</NuxtLink>
                <NuxtLink v-if="isAdmin" to="/admin" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">EchoStudio 后台</NuxtLink>
              </template>
              <template v-else>
                <NuxtLink to="/login" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">登录</NuxtLink>
                <NuxtLink to="/register" class="hover:text-txt dark:hover:text-txt-dark transition-colors w-fit">注册</NuxtLink>
              </template>
            </nav>
          </div>
        </div>

        <div class="pt-6 flex flex-col sm:flex-row items-center justify-between gap-3 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
          <div class="flex items-center gap-2.5">
            <span>© {{ new Date().getFullYear() }} Jycicy · EchoGarden</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="inline-flex items-center gap-1.5">
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500" aria-hidden="true"></span>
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
const { isAuthenticated, isAdmin } = useAuth()
const { open: openCommandPalette } = useCommandPalette()
</script>

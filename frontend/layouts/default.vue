<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative">
    <!-- Interactive Echo Dot-Field & Drifting Light Wash Backdrop -->
    <AmbientBackground variant="default" />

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
            <BrandMark :size="24" />
            <span class="font-sans text-sm font-semibold tracking-tight text-txt dark:text-txt-dark">EchoGarden</span>
          </div>

          <div class="flex flex-wrap items-center justify-center gap-x-4 gap-y-2 text-xs text-txt-secondary dark:text-txt-dark-secondary">
            <NuxtLink to="/channel/dev" class="hover:text-txt dark:hover:text-txt-dark transition-colors">开发调优</NuxtLink>
            <NuxtLink to="/channel/algo" class="hover:text-txt dark:hover:text-txt-dark transition-colors">算法</NuxtLink>
            <NuxtLink to="/acg" class="hover:text-txt dark:hover:text-txt-dark transition-colors">二次元</NuxtLink>
            <NuxtLink to="/moments" class="hover:text-txt dark:hover:text-txt-dark transition-colors">谈天说地</NuxtLink>
            <NuxtLink to="/guestbook" class="hover:text-txt dark:hover:text-txt-dark transition-colors">留言板</NuxtLink>
            <NuxtLink to="/about" class="hover:text-txt dark:hover:text-txt-dark transition-colors">关于</NuxtLink>
            <template v-if="isAuthenticated">
              <NuxtLink to="/profile" class="hover:text-txt dark:hover:text-txt-dark transition-colors">个人资料</NuxtLink>
              <NuxtLink v-if="isAdmin" to="/admin" class="hover:text-txt dark:hover:text-txt-dark transition-colors">后台管理</NuxtLink>
            </template>
            <template v-else>
              <NuxtLink to="/login" class="hover:text-txt dark:hover:text-txt-dark transition-colors">登录</NuxtLink>
              <NuxtLink to="/register" class="hover:text-txt dark:hover:text-txt-dark transition-colors">注册</NuxtLink>
            </template>
          </div>

          <div class="flex items-center gap-3 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
            <span>© {{ new Date().getFullYear() }} Jycicy</span>
            <span>·</span>
            <span class="flex items-center gap-1.5">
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
</script>

<template>
  <div class="min-h-screen" :style="{ background: isDark ? '#141210' : '#FAF8F5', color: isDark ? '#F0ECE6' : '#1A1613' }">
    <!-- Nav -->
    <nav class="fixed top-0 left-0 right-0 z-50 backdrop-blur-md border-b" :style="{ background: isDark ? 'rgba(20,18,16,0.85)' : 'rgba(250,248,245,0.85)', borderColor: isDark ? '#2A2723' : '#E8E2DA' }">
      <div class="max-w-5xl mx-auto px-6 h-14 flex items-center justify-between">
        <NuxtLink to="/" class="font-serif text-lg font-semibold tracking-tight" style="color: var(--text);">
          Echo<span style="color: var(--accent);">Garden</span>
        </NuxtLink>

        <div class="flex items-center gap-6">
          <NuxtLink to="/" class="nav-link">首页</NuxtLink>
          <NuxtLink to="/chat" class="nav-link">AI 导师</NuxtLink>
          <button
            @click="toggleDark"
            class="w-8 h-8 flex items-center justify-center rounded-lg transition-colors hover:opacity-70"
          >
            <svg v-if="isDark" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
            <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>
        </div>
      </div>
    </nav>

    <!-- Content -->
    <main class="pt-14">
      <slot />
    </main>

    <!-- Footer -->
    <footer class="border-t mt-24" style="border-color: var(--border);">
      <div class="max-w-5xl mx-auto px-6 py-10">
        <div class="flex flex-col md:flex-row items-center justify-between gap-4">
          <div class="flex items-center gap-2">
            <span class="font-serif font-semibold" style="color: var(--text);">Echo</span>
            <span class="font-serif font-semibold" style="color: var(--accent);">Garden</span>
          </div>
          <p class="text-sm" style="color: var(--text-muted);">在知识的花园里，播种与收获</p>
          <p class="text-xs" style="color: var(--text-muted);">© {{ new Date().getFullYear() }}</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')
const toggleDark = () => {
  colorMode.preference = colorMode.value === 'dark' ? 'light' : 'dark'
}
</script>

<style scoped>
.nav-link {
  font-size: 0.875rem;
  color: var(--text-secondary);
  text-decoration: none;
  transition: color 0.15s;
}
.nav-link:hover {
  color: var(--text);
}
.router-link-exact-active {
  color: var(--accent);
  font-weight: 500;
}
</style>

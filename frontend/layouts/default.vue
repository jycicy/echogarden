<template>
  <div class="min-h-screen bg-bg dark:bg-bg-dark text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col">
    <!-- Nav -->
    <nav class="fixed top-0 left-0 right-0 z-50 bg-bg/75 dark:bg-bg-dark/75 backdrop-blur-md border-b border-border/50 dark:border-border-dark/50 shadow-sm transition-all duration-300">
      <div class="max-w-5xl mx-auto px-6 h-14 flex items-center justify-between">
        <NuxtLink to="/" class="font-serif text-lg font-semibold tracking-tight text-txt dark:text-txt-dark flex items-center gap-1 group transition-colors duration-200">
          <span>Echo</span><span class="text-accent dark:text-accent-dark group-hover:opacity-80 transition-opacity">Garden</span>
        </NuxtLink>

        <div class="flex items-center gap-6">
          <NuxtLink to="/" class="nav-link">首页</NuxtLink>
          <NuxtLink to="/chat" class="nav-link">AI 导师</NuxtLink>
          <button
            @click="toggleDark"
            class="w-8 h-8 flex items-center justify-center rounded-lg border border-transparent hover:border-border/60 dark:hover:border-border-dark/60 hover:bg-bg-elevated/40 dark:hover:bg-bg-dark-elevated/40 transition-all duration-300 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark"
            aria-label="Toggle dark mode"
          >
            <svg v-if="isDark" class="w-4 h-4 transform rotate-0 hover:rotate-45 transition-transform duration-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
            <svg v-else class="w-4 h-4 transform rotate-0 hover:-rotate-12 transition-transform duration-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>

          <!-- User Profile -->
          <div class="flex items-center gap-2.5 pl-4 border-l border-border/60 dark:border-border-dark/60">
            <div class="relative flex-shrink-0">
              <img src="/avatar.jpg" alt="jycicy avatar" class="w-7 h-7 rounded-full object-cover border border-accent/20 dark:border-accent-dark/20" />
              <span class="absolute bottom-0 right-0 w-2 h-2 rounded-full bg-accent dark:bg-accent-dark border border-bg dark:border-bg-dark"></span>
            </div>
            <span class="text-xs font-semibold text-txt-secondary dark:text-txt-dark-secondary font-mono tracking-wider">jycicy</span>
          </div>
        </div>
      </div>
    </nav>

    <!-- Content -->
    <main class="pt-14 flex-1">
      <slot />
    </main>

    <!-- Footer -->
    <footer class="border-t border-border/80 dark:border-border-dark/80 bg-bg-elevated/10 dark:bg-bg-dark-elevated/10 transition-colors duration-300">
      <div class="max-w-5xl mx-auto px-6 py-10">
        <div class="flex flex-col md:flex-row items-center justify-between gap-4">
          <div class="flex items-center gap-1 font-serif font-semibold">
            <span class="text-txt dark:text-txt-dark">Echo</span>
            <span class="text-accent dark:text-accent-dark">Garden</span>
          </div>
          <p class="text-sm text-txt-muted dark:text-txt-dark-muted font-serif italic">在知识的花园里，播种与收获</p>
          <p class="text-xs text-txt-muted dark:text-txt-dark-muted font-mono">© {{ new Date().getFullYear() }}</p>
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
  transition: all 0.2s ease;
  position: relative;
  padding: 0.25rem 0;
}
.nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: var(--accent);
  transform: scaleX(0);
  transform-origin: right;
  transition: transform 0.25s ease-out;
}
.nav-link:hover {
  color: var(--text);
}
.nav-link:hover::after {
  transform: scaleX(1);
  transform-origin: left;
}
.router-link-exact-active {
  color: var(--accent);
  font-weight: 500;
}
.router-link-exact-active::after {
  transform: scaleX(1);
}
</style>

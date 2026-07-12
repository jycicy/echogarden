<template>
  <div class="min-h-screen bg-white dark:bg-dark-bg text-gray-900 dark:text-dark-text transition-colors duration-300">
    <!-- Nav -->
    <nav class="fixed top-0 left-0 right-0 z-50 bg-white/80 dark:bg-dark-bg/80 backdrop-blur-lg border-b border-gray-200 dark:border-dark-border">
      <div class="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between">
        <NuxtLink to="/" class="text-xl font-semibold tracking-tight">
          Echo<span class="text-primary-500">Garden</span>
        </NuxtLink>
        <div class="flex items-center gap-8">
          <NuxtLink to="/" class="text-sm text-gray-600 dark:text-dark-text-2 hover:text-gray-900 dark:hover:text-dark-text transition-colors">首页</NuxtLink>
          <NuxtLink to="/chat" class="text-sm text-gray-600 dark:text-dark-text-2 hover:text-gray-900 dark:hover:text-dark-text transition-colors">AI 导师</NuxtLink>
          <button @click="toggleDark()" class="w-8 h-8 flex items-center justify-center rounded-lg hover:bg-gray-100 dark:hover:bg-dark-elevated transition-colors">
            <svg v-if="isDark" class="w-4 h-4 text-dark-text-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z" />
            </svg>
            <svg v-else class="w-4 h-4 text-gray-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z" />
            </svg>
          </button>
        </div>
      </div>
    </nav>

    <!-- Content (no footer) -->
    <main class="pt-16">
      <slot />
    </main>
  </div>
</template>

<script setup>
const colorMode = useColorMode()
const isDark = computed(() => colorMode.value === 'dark')
const toggleDark = () => {
  colorMode.preference = colorMode.value === 'dark' ? 'light' : 'dark'
}
</script>

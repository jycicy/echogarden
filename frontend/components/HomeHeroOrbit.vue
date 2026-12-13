<template>
  <div class="relative w-56 h-56 sm:w-64 sm:h-64 flex items-center justify-center select-none pointer-events-none">
    <!-- Ambient Soft Radial Aura -->
    <div class="absolute inset-4 rounded-full bg-gradient-to-tr from-accent/20 via-accent/10 to-sky-400/10 dark:from-accent-dark/20 dark:via-accent-dark/10 dark:to-sky-400/10 blur-2xl animate-pulse"></div>

    <!-- Echo Ripples (3 staggered concentric waves) -->
    <span class="absolute w-36 h-36 sm:w-40 sm:h-40 rounded-full border border-accent/35 dark:border-accent-dark/35 animate-echo-ripple"></span>
    <span class="absolute w-36 h-36 sm:w-40 sm:h-40 rounded-full border border-accent/25 dark:border-accent-dark/25 animate-echo-ripple" style="animation-delay: 1.25s;"></span>
    <span class="absolute w-36 h-36 sm:w-40 sm:h-40 rounded-full border border-accent/20 dark:border-accent-dark/20 animate-echo-ripple" style="animation-delay: 2.5s;"></span>

    <!-- Outer Dashed Blueprint Orbit (CCW) -->
    <div class="absolute inset-1 rounded-full border border-dashed border-accent/25 dark:border-accent-dark/25 animate-orbit-ccw">
      <!-- Orbiting Satellite Dot 1 -->
      <span class="absolute -top-1.5 left-1/2 -translate-x-1/2 w-3 h-3 rounded-full bg-bg-elevated dark:bg-bg-dark-elevated border-2 border-accent dark:border-accent-dark shadow-sm"></span>
      <!-- Orbiting Satellite Dot 2 -->
      <span class="absolute -bottom-1 left-1/2 -translate-x-1/2 w-2 h-2 rounded-full bg-sky-500/80"></span>
    </div>

    <!-- Inner Precision Ring (CW) -->
    <div class="absolute inset-7 sm:inset-8 rounded-full border border-border/80 dark:border-border-dark/80 animate-orbit-cw">
      <span class="absolute top-1/2 -right-1.5 -translate-y-1/2 w-2.5 h-2.5 rounded-full bg-accent dark:bg-accent-dark shadow-sm"></span>
      <span class="absolute top-3 left-4 w-1.5 h-1.5 rounded-full bg-amber-500/80"></span>
    </div>

    <!-- Floating Micro Tag Chips around the Orbit -->
    <div class="absolute left-0 sm:-left-10 top-8 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary shadow-sm animate-float">
      Java · Spring
    </div>
    <div class="absolute right-0 sm:-right-10 bottom-10 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-accent dark:text-accent-dark shadow-sm animate-float" style="animation-delay: 1.4s;">
      AI · RAG
    </div>
    <div class="hidden sm:block absolute -right-8 top-6 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-amber-600 dark:text-amber-400 shadow-sm animate-float" style="animation-delay: 0.7s;">
      ACG
    </div>
    <div class="hidden sm:block absolute -left-8 bottom-8 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-sky-600 dark:text-sky-400 shadow-sm animate-float" style="animation-delay: 2.1s;">
      Algorithm
    </div>

    <!-- Center Floating Avatar Core -->
    <div class="relative z-10 w-24 h-24 sm:w-28 sm:h-28 rounded-full p-1.5 apple-glass shadow-xl animate-float">
      <img
        :src="avatarUrl || '/avatar.jpg'"
        alt="Jycicy Avatar"
        class="w-full h-full rounded-full object-cover ring-2 ring-accent/25 dark:ring-accent-dark/30"
      />
      <span
        class="absolute bottom-1 right-1 w-5 h-5 rounded-full bg-accent dark:bg-accent-dark ring-2 ring-white dark:ring-bg-dark-elevated flex items-center justify-center shadow-sm"
        title="数字花园"
        aria-hidden="true"
      >
        <span class="w-2 h-2 rounded-full bg-white"></span>
      </span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  avatarUrl: {
    type: String,
    default: '/avatar.jpg'
  }
})
</script>

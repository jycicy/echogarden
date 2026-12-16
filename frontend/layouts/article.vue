<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative">
    <!-- Whisper-Quiet Reading Mist Backdrop -->
    <div class="fixed top-0 left-1/2 -translate-x-1/2 w-[780px] max-w-[100vw] h-[300px] bg-gradient-to-b from-black/[0.03] via-transparent to-transparent dark:from-white/[0.03] dark:via-transparent dark:to-transparent blur-3xl pointer-events-none -z-10"></div>

    <AppNavbar @open-sponsor="openSponsor" />

    <!-- Content (No Footer for clean reading & full-height app) -->
    <main class="pt-20 flex-1">
      <slot />
    </main>

    <!-- Global Sponsor Modal -->
    <SponsorModal v-model="isSponsorOpen" />
  </div>
</template>

<script setup>
const { isSponsorOpen, openSponsor } = useSponsorModal()
</script>

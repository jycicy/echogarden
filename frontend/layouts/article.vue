<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative selection:bg-accent/20 selection:text-accent dark:selection:text-accent-dark">
    <!-- Ambient Background Light Orb -->
    <div class="fixed top-0 left-1/2 -translate-x-1/2 w-[700px] max-w-[100vw] h-[320px] bg-gradient-to-b from-accent/10 via-accent/5 to-transparent dark:from-accent-dark/8 dark:via-accent-dark/3 dark:to-transparent blur-3xl pointer-events-none -z-10"></div>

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

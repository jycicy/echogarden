<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative">
    <!-- Whisper-Quiet Interactive Reading Backdrop -->
    <AmbientBackground variant="reading" />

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

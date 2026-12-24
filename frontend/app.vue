<template>
  <div>
    <NuxtLoadingIndicator color="#141413" :height="2" :throttle="120" />
    <ToastHost />
    <CommandPalette />
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </div>
</template>

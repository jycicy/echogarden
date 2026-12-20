<template>
  <div>
    <NuxtLoadingIndicator color="#141413" :height="2" :throttle="120" />
    <ToastHost />
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </div>
</template>

<template>
  <Teleport to="body">
    <Transition name="modal-fade">
      <div
        v-if="modelValue"
        class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 dark:bg-black/70 backdrop-blur-md"
        @click.self="$emit('update:modelValue', false)"
      >
        <div class="w-full max-w-sm rounded-[32px] apple-glass p-7 border border-white/60 dark:border-white/10 shadow-2xl relative scale-up-anim overflow-hidden" role="dialog" aria-modal="true" aria-label="赞赏投喂">
          <!-- Close button -->
          <button
            type="button"
            @click="$emit('update:modelValue', false)"
            class="absolute top-5 right-5 w-8 h-8 rounded-full bg-black/[0.04] dark:bg-white/[0.08] hover:bg-black/[0.08] dark:hover:bg-white/[0.15] flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer"
            aria-label="关闭赞赏弹窗"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>

          <!-- Header -->
          <div class="text-center mb-6">
            <div class="w-12 h-12 rounded-2xl bg-black/[0.05] dark:bg-white/[0.08] text-txt dark:text-txt-dark flex items-center justify-center mx-auto mb-3 border border-black/[0.05] dark:border-white/[0.08]">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M18 8h1a4 4 0 0 1 0 8h-1"></path>
                <path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z"></path>
                <line x1="6" y1="1" x2="6" y2="4"></line>
                <line x1="10" y1="1" x2="10" y2="4"></line>
                <line x1="14" y1="1" x2="14" y2="4"></line>
              </svg>
            </div>
            <h3 class="font-sans text-xl font-bold text-txt dark:text-txt-dark">赞赏投喂</h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1">
              感谢每一杯支持数字花园持续生长的热咖啡
            </p>
          </div>

          <!-- iOS Segmented Control -->
          <div class="ios-segmented-tray flex items-center p-1 mb-6">
            <button
              type="button"
              :aria-pressed="activeMethod === 'wechat'"
              @click="activeMethod = 'wechat'"
              class="flex-1 py-1.5 text-xs font-semibold rounded-full apple-spring-fast flex items-center justify-center gap-1.5 cursor-pointer"
              :class="activeMethod === 'wechat' ? 'bg-white dark:bg-bg-dark-elevated text-emerald-600 dark:text-emerald-400 shadow-sm' : 'text-txt-secondary dark:text-txt-dark-secondary'"
            >
              <span>微信支付</span>
            </button>
            <button
              type="button"
              :aria-pressed="activeMethod === 'alipay'"
              @click="activeMethod = 'alipay'"
              class="flex-1 py-1.5 text-xs font-semibold rounded-full apple-spring-fast flex items-center justify-center gap-1.5 cursor-pointer"
              :class="activeMethod === 'alipay' ? 'bg-white dark:bg-bg-dark-elevated text-sky-600 dark:text-sky-400 shadow-sm' : 'text-txt-secondary dark:text-txt-dark-secondary'"
            >
              <span>支付宝</span>
            </button>
          </div>

          <!-- QR Code Container -->
          <div class="bg-bg/80 dark:bg-bg-dark/60 p-5 rounded-2xl border border-border/60 dark:border-border-dark/60 shadow-sm flex flex-col items-center justify-center mb-4 min-h-[220px]">
            <!-- WeChat QR Visual -->
            <div v-if="activeMethod === 'wechat'" class="text-center animate-fade-in-up">
              <div v-if="settings.wechatQrUrl" class="w-44 h-44 rounded-xl bg-white p-2 border border-emerald-200/70 shadow-xs overflow-hidden">
                <img :src="settings.wechatQrUrl" alt="微信赞赏码" class="w-full h-full object-contain rounded-lg" />
              </div>
              <div v-else class="w-44 h-44 rounded-xl bg-gradient-to-tr from-emerald-50 to-emerald-100/60 dark:from-emerald-950/50 dark:to-emerald-900/30 p-3 flex flex-col items-center justify-center border border-emerald-200/60 dark:border-emerald-700/40 relative overflow-hidden">
                <div class="w-full h-full flex flex-col items-center justify-center border-2 border-dashed border-emerald-300/80 dark:border-emerald-700/60 rounded-lg bg-white/95 dark:bg-bg-dark-elevated/95 p-4">
                  <div class="w-10 h-10 rounded-full bg-emerald-500 text-white flex items-center justify-center mb-2 shadow-sm">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                      <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
                    </svg>
                  </div>
                  <span class="text-xs font-bold text-emerald-800 dark:text-emerald-300">微信扫码投喂</span>
                  <span class="text-[10px] text-emerald-600/80 dark:text-emerald-400/80 mt-1 font-mono">可在后台设置中上传收款码</span>
                </div>
              </div>
              <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-2 font-mono">打开微信 [扫一扫]</p>
            </div>

            <!-- Alipay QR Visual -->
            <div v-else class="text-center animate-fade-in-up">
              <div v-if="settings.alipayQrUrl" class="w-44 h-44 rounded-xl bg-white p-2 border border-sky-200/70 shadow-xs overflow-hidden">
                <img :src="settings.alipayQrUrl" alt="支付宝赞赏码" class="w-full h-full object-contain rounded-lg" />
              </div>
              <div v-else class="w-44 h-44 rounded-xl bg-gradient-to-tr from-sky-50 to-sky-100/60 dark:from-sky-950/50 dark:to-sky-900/30 p-3 flex flex-col items-center justify-center border border-sky-200/60 dark:border-sky-700/40 relative overflow-hidden">
                <div class="w-full h-full flex flex-col items-center justify-center border-2 border-dashed border-sky-300/80 dark:border-sky-700/60 rounded-lg bg-white/95 dark:bg-bg-dark-elevated/95 p-4">
                  <div class="w-10 h-10 rounded-full bg-sky-500 text-white flex items-center justify-center mb-2 shadow-sm">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                      <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path>
                      <polyline points="22,6 12,13 2,6"></polyline>
                    </svg>
                  </div>
                  <span class="text-xs font-bold text-sky-800 dark:text-sky-300">支付宝扫码投喂</span>
                  <span class="text-[10px] text-sky-600/80 dark:text-sky-400/80 mt-1 font-mono">可在后台设置中上传收款码</span>
                </div>
              </div>
              <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-2 font-mono">打开支付宝 [扫一扫]</p>
            </div>
          </div>

          <div class="text-center" v-if="settings.email">
            <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
              博主邮箱: {{ settings.email }}
            </span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const activeMethod = ref('wechat')
const { settings, refreshSettings } = useSiteSettings()
let previousOverflow = ''

function handleEscape(e) {
  if (e.key === 'Escape' && props.modelValue) {
    emit('update:modelValue', false)
  }
}

watch(() => props.modelValue, (open) => {
  if (!import.meta.client) return
  if (open) {
    previousOverflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    window.addEventListener('keydown', handleEscape)
  } else {
    document.body.style.overflow = previousOverflow
    window.removeEventListener('keydown', handleEscape)
  }
})

onMounted(() => {
  refreshSettings()
})

onBeforeUnmount(() => {
  if (!import.meta.client) return
  window.removeEventListener('keydown', handleEscape)
  if (props.modelValue) {
    document.body.style.overflow = previousOverflow
  }
})
</script>

<style scoped>
.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.25s ease;
}
.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}

.scale-up-anim {
  animation: scaleUp 0.3s cubic-bezier(0.16, 1, 0.3, 1) both;
}

@keyframes scaleUp {
  from {
    transform: scale(0.92) translateY(8px);
    opacity: 0;
  }
  to {
    transform: scale(1) translateY(0);
    opacity: 1;
  }
}
</style>

<template>
  <Teleport to="body">
    <Transition name="auth-modal-fade">
      <div
        v-if="showAuthModal"
        class="auth-overlay"
        @click.self="close"
        @keydown.esc.stop.prevent="close"
        @keydown.tab="trapFocus"
      >
        <div ref="dialogRef" class="auth-dialog" role="dialog" aria-modal="true" aria-label="登录或注册 EchoGarden">
          <AuthPanel
            :initial-tab="authModalTab"
            variant="modal"
            show-close
            @close="close"
            @success="close"
            @tab-change="authModalTab = $event"
          />
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
const { showAuthModal, authModalTab } = useAuth()
const dialogRef = ref<HTMLElement | null>(null)
let previousOverflow = ''

function close() {
  showAuthModal.value = false
}

function trapFocus(event: KeyboardEvent) {
  const root = dialogRef.value
  if (!root) return
  const focusable = Array.from(root.querySelectorAll<HTMLElement>(
    'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'
  )).filter((element) => element.offsetParent !== null)
  if (!focusable.length) return

  const first = focusable[0]
  const last = focusable[focusable.length - 1]
  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

watch(showAuthModal, (open) => {
  if (!import.meta.client) return
  if (open) {
    previousOverflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = previousOverflow
  }
})

onBeforeUnmount(() => {
  if (import.meta.client && showAuthModal.value) {
    document.body.style.overflow = previousOverflow
  }
})
</script>

<style scoped>
.auth-dialog {
  width: min(29.5rem, 100%);
}

.auth-overlay {
  position: fixed;
  z-index: 70;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  background:
    radial-gradient(circle at 50% 18%, rgba(255, 255, 255, 0.05), transparent 36rem),
    rgba(13, 13, 15, 0.56);
  backdrop-filter: blur(16px) saturate(140%);
  -webkit-backdrop-filter: blur(16px) saturate(140%);
}

.auth-modal-fade-enter-active,
.auth-modal-fade-leave-active {
  transition: opacity 0.24s ease;
}

.auth-modal-fade-enter-from,
.auth-modal-fade-leave-to {
  opacity: 0;
}

@media (max-width: 480px) {
  .auth-dialog {
    width: min(29.5rem, 100%);
  }

.auth-overlay {
    align-items: flex-end;
    padding: 0.65rem;
  }
}
</style>

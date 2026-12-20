<template>
  <div ref="rootRef" class="relative" :class="variant === 'field' ? 'w-full' : 'inline-block'">
    <button
      ref="triggerRef"
      type="button"
      :aria-label="ariaLabel"
      :aria-expanded="open"
      aria-haspopup="listbox"
      @click="toggle"
      @keydown="handleTriggerKeydown"
      class="inline-flex items-center justify-between gap-2 text-xs font-medium text-txt dark:text-txt-dark border transition-all duration-150 cursor-pointer outline-none select-none"
      :class="[
        variant === 'pill'
          ? 'px-3.5 py-2 rounded-full bg-bg-elevated/85 dark:bg-bg-dark-elevated/85 hover:bg-bg-elevated dark:hover:bg-bg-dark-elevated border-border/80 dark:border-border-dark/80 shadow-xs'
          : 'w-full px-3 py-2 rounded-xl bg-bg/70 dark:bg-bg-dark/60 hover:bg-bg dark:hover:bg-bg-dark/80 border-border/80 dark:border-border-dark/80',
        open ? 'border-txt/35 dark:border-txt-dark/35 ring-2 ring-black/[0.05] dark:ring-white/[0.08]' : 'hover:border-txt/25 dark:hover:border-txt-dark/25'
      ]"
    >
      <span class="truncate">{{ selectedLabel }}</span>
      <svg
        class="w-3.5 h-3.5 shrink-0 text-txt-muted dark:text-txt-dark-muted transition-transform duration-200 ease-[cubic-bezier(0.2,0.9,0.25,1)]"
        :class="{ 'rotate-180': open }"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="2.2"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <polyline points="6 9 12 15 18 9" />
      </svg>
    </button>

    <Teleport to="body">
      <Transition name="admin-select-pop">
        <div
          v-if="open"
          ref="menuRef"
          role="listbox"
          :aria-label="ariaLabel"
          :style="menuStyle"
          class="fixed z-[90] p-1.5 rounded-2xl bg-bg-elevated/95 dark:bg-[#19191d]/95 backdrop-blur-2xl border border-border/80 dark:border-border-dark/80 shadow-[0_18px_42px_-12px_rgba(0,0,0,0.24)] flex flex-col gap-0.5 max-h-64 overflow-y-auto"
        >
          <button
            v-for="(opt, idx) in options"
            :key="String(opt.value)"
            type="button"
            role="option"
            :aria-selected="opt.value === modelValue"
            @mouseenter="activeIdx = idx"
            @click="selectOption(opt)"
            class="w-full px-3 py-2 rounded-xl text-left text-xs flex items-center justify-between gap-3 transition-colors duration-100 cursor-pointer outline-none"
            :class="[
              opt.value === modelValue
                ? 'bg-black/[0.06] dark:bg-white/[0.1] text-txt dark:text-txt-dark font-semibold'
                : activeIdx === idx
                  ? 'bg-black/[0.04] dark:bg-white/[0.06] text-txt dark:text-txt-dark font-medium'
                  : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark font-medium'
            ]"
          >
            <span class="truncate">{{ opt.label }}</span>
            <svg
              v-if="opt.value === modelValue"
              class="w-3.5 h-3.5 shrink-0 text-txt dark:text-txt-dark"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2.4"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <polyline points="20 6 9 17 4 12" />
            </svg>
          </button>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: {
    type: [String, Number],
    default: ''
  },
  options: {
    type: Array,
    default: () => []
  },
  variant: {
    type: String,
    default: 'pill',
    validator: (v) => v === 'pill' || v === 'field'
  },
  ariaLabel: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '请选择'
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const rootRef = ref(null)
const triggerRef = ref(null)
const menuRef = ref(null)
const open = ref(false)
const activeIdx = ref(-1)
const menuStyle = ref({})

const selectedLabel = computed(() => {
  const found = props.options.find(o => o.value === props.modelValue)
  return found ? found.label : props.placeholder
})

function updatePosition() {
  if (!import.meta.client || !triggerRef.value) return
  const rect = triggerRef.value.getBoundingClientRect()
  const estimatedHeight = Math.min(props.options.length * 36 + 14, 260)
  const spaceBelow = window.innerHeight - rect.bottom - 10
  const openAbove = spaceBelow < estimatedHeight && rect.top > estimatedHeight + 10
  const minWidth = Math.max(rect.width, props.variant === 'pill' ? 128 : rect.width)
  const maxLeft = Math.max(8, window.innerWidth - minWidth - 8)
  const left = Math.min(Math.max(8, rect.left), maxLeft)

  if (openAbove) {
    menuStyle.value = {
      left: `${left}px`,
      bottom: `${window.innerHeight - rect.top + 6}px`,
      minWidth: `${minWidth}px`,
      transformOrigin: 'bottom center'
    }
  } else {
    menuStyle.value = {
      left: `${left}px`,
      top: `${rect.bottom + 6}px`,
      minWidth: `${minWidth}px`,
      transformOrigin: 'top center'
    }
  }
}

function toggle() {
  if (open.value) {
    close()
  } else {
    const idx = props.options.findIndex(o => o.value === props.modelValue)
    activeIdx.value = idx >= 0 ? idx : 0
    updatePosition()
    open.value = true
  }
}

function close() {
  open.value = false
}

function selectOption(opt) {
  const changed = opt.value !== props.modelValue
  emit('update:modelValue', opt.value)
  close()
  if (changed) {
    emit('change', opt.value)
  }
  triggerRef.value?.focus()
}

function handleTriggerKeydown(e) {
  if (!open.value) {
    if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
      e.preventDefault()
      toggle()
    }
    return
  }
  if (e.key === 'Escape') {
    e.preventDefault()
    close()
  } else if (e.key === 'ArrowDown') {
    e.preventDefault()
    if (props.options.length) {
      activeIdx.value = (activeIdx.value + 1) % props.options.length
    }
  } else if (e.key === 'ArrowUp') {
    e.preventDefault()
    if (props.options.length) {
      activeIdx.value = (activeIdx.value - 1 + props.options.length) % props.options.length
    }
  } else if (e.key === 'Enter' || e.key === ' ') {
    if (activeIdx.value >= 0 && activeIdx.value < props.options.length) {
      e.preventDefault()
      selectOption(props.options[activeIdx.value])
    }
  }
}

function handleOutsideClick(e) {
  if (!open.value) return
  const target = e.target
  if (rootRef.value?.contains(target) || menuRef.value?.contains(target)) {
    return
  }
  close()
}

function handleViewportChange() {
  if (open.value) {
    close()
  }
}

onMounted(() => {
  if (import.meta.client) {
    window.addEventListener('pointerdown', handleOutsideClick)
    window.addEventListener('scroll', handleViewportChange, { passive: true, capture: true })
    window.addEventListener('resize', handleViewportChange, { passive: true })
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('pointerdown', handleOutsideClick)
    window.removeEventListener('scroll', handleViewportChange, { capture: true })
    window.removeEventListener('resize', handleViewportChange)
  }
})
</script>

<style scoped>
.admin-select-pop-enter-active,
.admin-select-pop-leave-active {
  transition:
    opacity 0.16s cubic-bezier(0.2, 0.9, 0.25, 1),
    transform 0.18s cubic-bezier(0.2, 0.9, 0.25, 1);
}

.admin-select-pop-enter-from,
.admin-select-pop-leave-to {
  opacity: 0;
  transform: translateY(-4px) scale(0.97);
}
</style>

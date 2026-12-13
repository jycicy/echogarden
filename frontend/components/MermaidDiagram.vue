<template>
  <div class="mermaid-diagram flex flex-col items-center my-6 p-4 border border-border/60 dark:border-border-dark/60 bg-accent-light/20 dark:bg-white/[0.02] rounded-xl overflow-x-auto">
    <div v-if="loading" class="flex items-center gap-2 text-xs text-txt-muted dark:text-txt-dark-muted animate-pulse font-mono">
      <svg class="w-4 h-4 animate-spin" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M21 12a9 9 0 1 1-6.219-8.56"/>
      </svg>
      <span>正在渲染图表...</span>
    </div>
    <div v-show="!loading" ref="container" class="w-full flex justify-center"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'

const props = defineProps({
  code: {
    type: String,
    required: true
  }
})

const colorMode = useColorMode()
const container = ref(null)
const loading = ref(true)
let mermaidInstance = null

onMounted(async () => {
  try {
    mermaidInstance = (await import('mermaid')).default
    await renderDiagram()
  } catch (e) {
    console.error('Failed to render Mermaid diagram', e)
    loading.value = false
  }
})

watch(() => colorMode.value, async () => {
  if (mermaidInstance) {
    await renderDiagram()
  }
})

async function renderDiagram() {
  if (!container.value || !mermaidInstance) return
  loading.value = true
  try {
    mermaidInstance.initialize({
      startOnLoad: false,
      theme: colorMode.value === 'dark' ? 'dark' : 'neutral',
      securityLevel: 'loose',
      fontFamily: 'system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Noto Sans SC", sans-serif'
    })
    const id = `mermaid-${Math.floor(Math.random() * 1000000)}`
    const { svg } = await mermaidInstance.render(id, props.code)
    container.value.innerHTML = svg
    loading.value = false
  } catch (e) {
    console.error(e)
    container.value.innerHTML = `<pre class="text-xs text-red-500 font-mono">${escapeHtml(props.code)}</pre>`
    loading.value = false
  }
}

function escapeHtml(unsafe) {
  return unsafe
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;")
}
</script>

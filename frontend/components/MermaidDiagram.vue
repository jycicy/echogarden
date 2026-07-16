<template>
  <div class="mermaid-diagram flex flex-col items-center my-6 p-4 border border-border/60 bg-accent-light/5 rounded-xl overflow-x-auto">
    <div v-if="loading" class="flex items-center gap-2 text-xs text-muted animate-pulse">
      <span>⚙️</span> 正在渲染图表...
    </div>
    <div v-show="!loading" ref="container" class="w-full flex justify-center"></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const props = defineProps({
  code: {
    type: String,
    required: true
  }
})

const container = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const mermaid = (await import('mermaid')).default
    mermaid.initialize({
      startOnLoad: false,
      theme: 'neutral',
      securityLevel: 'loose',
      fontFamily: 'system-ui, sans-serif'
    })
    
    await renderDiagram(mermaid)
  } catch (e) {
    console.error('Failed to render Mermaid diagram', e)
    loading.value = false
  }
})

async function renderDiagram(mermaid) {
  if (!container.value) return
  loading.value = true
  try {
    const id = `mermaid-${Math.floor(Math.random() * 1000000)}`
    const { svg } = await mermaid.render(id, props.code)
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

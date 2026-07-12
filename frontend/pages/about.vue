<template>
  <div class="max-w-3xl mx-auto px-6 pt-16 pb-24">
    <header class="mb-12">
      <h1 class="font-serif text-3xl font-bold mb-2" style="color: var(--text);">关于</h1>
    </header>

    <div class="space-y-12">
      <section>
        <h2 class="font-serif text-xl font-semibold mb-3" style="color: var(--text);">这是什么</h2>
        <p class="leading-relaxed" style="color: var(--text-secondary);">
          Echo Garden 是一个个人博客，记录代码、设计和生活中的想法。名字来源于 "Echo"（回声）和 "Garden"（花园）——文字像种子一样种下，等待回响。
        </p>
      </section>

      <section>
        <h2 class="font-serif text-xl font-semibold mb-4" style="color: var(--text);">技术栈</h2>
        <div class="grid grid-cols-2 gap-3">
          <div v-for="tech in techs" :key="tech.name" class="px-4 py-3 rounded-lg border" style="border-color: var(--border);">
            <span class="text-sm font-medium" style="color: var(--text);">{{ tech.name }}</span>
            <span class="text-xs block mt-0.5" style="color: var(--text-muted);">{{ tech.desc }}</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
const techs = [
  { name: 'Nuxt 3', desc: '前端框架' },
  { name: 'Spring Boot', desc: '后端服务' },
  { name: 'Notion', desc: '内容管理' },
  { name: 'PostgreSQL', desc: '数据存储' }
]
</script>

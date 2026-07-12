<template>
  <div class="max-w-3xl mx-auto px-6 pt-20 pb-24 animate-fade-in-up">
    <header class="mb-12">
      <h1 class="font-serif text-3.5xl font-bold mb-3 text-txt dark:text-txt-dark">关于</h1>
      <p class="text-txt-secondary dark:text-txt-dark-secondary font-serif italic">播种想法，聆听知识流淌的回响</p>
    </header>

    <div class="space-y-12">
      <section>
        <h2 class="font-serif text-xl font-semibold mb-3.5 text-txt dark:text-txt-dark">这是什么</h2>
        <p class="leading-relaxed text-txt-secondary dark:text-txt-dark-secondary font-serif">
          Echo Garden 是一个个人数字花园，专注于记录代码、系统架构设计以及关于人工智能的思考碎片。我们坚信“想法就像种子，写下来才能生根发芽，在与读者的互动（AI 分身）中碰撞出持续的回声”。
        </p>
      </section>

      <section>
        <h2 class="font-serif text-xl font-semibold mb-4 text-txt dark:text-txt-dark">系统设计与技术栈</h2>
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div v-for="tech in techs" :key="tech.name" class="px-5 py-4 rounded-2xl border border-border/80 dark:border-border-dark/80 bg-bg-elevated/40 dark:bg-bg-dark-elevated/40 hover-card-premium transition-premium">
            <span class="text-sm font-semibold text-txt dark:text-txt-dark block">{{ tech.name }}</span>
            <span class="text-xs block mt-1 text-txt-muted dark:text-txt-dark-muted font-serif italic">{{ tech.desc }}</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
const techs = [
  { name: 'Nuxt 3 & Tailwind CSS', desc: '采用 Vue 3 组合式 API 的现代前端框架，配以高度自定义的设计系统' },
  { name: 'Spring Boot 3.3 & Spring AI', desc: '企业级 Java 后端，提供定时与 Notion 自动同步与 AI 对话流式接口' },
  { name: 'Notion Database CMS', desc: '作为无头内容管理系统 (Headless CMS)，直接在 Notion 书写并即时发布' },
  { name: 'PostgreSQL & pgvector RAG', desc: '底层数据库，具备向量相似度检索（RAG），支持知识库精准问答' }
]
</script>

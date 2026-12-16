<template>
  <div class="max-w-5xl mx-auto px-6 pt-6 pb-24 space-y-10 animate-fade-in-up">
    <!-- Top Bento Identity Row -->
    <div class="grid lg:grid-cols-12 gap-6 items-stretch">
      <div class="lg:col-span-7 tonal-card p-7 sm:p-9 flex flex-col justify-between">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono font-medium mb-4 bg-accent/10 dark:bg-accent-dark/15 text-accent dark:text-accent-dark border border-accent/20">
            <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark"></span>
            <span>ABOUT ME · 关于园丁</span>
          </div>
          <h1 class="font-sans text-3.5xl font-bold mb-4 text-txt dark:text-txt-dark">
            你好，我是 {{ settings.authorName }}
          </h1>
          <p class="text-sm sm:text-base leading-relaxed text-txt-secondary dark:text-txt-dark-secondary mb-4">
            {{ settings.authorBio }}
          </p>
          <p class="text-sm leading-relaxed text-txt-secondary dark:text-txt-dark-secondary">
            EchoGarden 是我亲手搭建的数字花园：在这里沉淀后端工程调优、算法与大模型实践，也记录喜欢的二次元作品与生活里的碎碎念。相信每一次真诚的记录，都会在未来某个时刻长出意想不到的回声。
          </p>
        </div>

        <div class="pt-6 mt-6 border-t border-border/40 dark:border-border-dark/40 flex flex-wrap items-center gap-3">
          <NuxtLink to="/chat" class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 apple-spring-fast">
            和我的 AI 分身聊聊 →
          </NuxtLink>
          <NuxtLink to="/guestbook" class="px-4 py-2 rounded-full border border-border dark:border-border-dark text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-accent dark:hover:text-accent-dark apple-spring-fast">
            在留言板打个招呼
          </NuxtLink>
        </div>
      </div>

      <div class="lg:col-span-5">
        <AuthorBentoCard @open-sponsor="openSponsor" />
      </div>
    </div>

    <!-- Tech Stack Grid -->
    <section v-scroll-reveal>
      <h2 class="font-sans text-2xl font-bold mb-5 text-txt dark:text-txt-dark">工程与技术栈</h2>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div v-for="(tech, techIndex) in techs" :key="tech.name" v-scroll-reveal="techIndex * 70" class="tonal-card p-5">
          <span class="text-[10px] font-mono uppercase tracking-wider text-accent dark:text-accent-dark font-semibold">{{ tech.layer }}</span>
          <h3 class="text-sm font-bold text-txt dark:text-txt-dark mt-1.5">{{ tech.name }}</h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1.5 leading-relaxed">{{ tech.desc }}</p>
        </div>
      </div>
    </section>

    <!-- Live Garden Snapshot -->
    <section v-scroll-reveal class="grid md:grid-cols-2 gap-6" v-if="overview">
      <div class="tonal-card p-6">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark">最近技术沉淀</h3>
          <NuxtLink to="/channel/dev" class="text-xs font-mono text-accent dark:text-accent-dark hover:underline">查看频道 →</NuxtLink>
        </div>
        <div class="space-y-2.5">
          <NuxtLink
            v-for="a in (overview.recentArticles || []).slice(0, 3)"
            :key="a.id"
            :to="`/article/${a.slug}`"
            class="block p-3 rounded-xl bg-black/[0.02] dark:bg-white/[0.03] hover:bg-accent/10 transition-colors"
          >
            <p class="text-xs sm:text-sm font-semibold text-txt dark:text-txt-dark truncate">{{ a.title }}</p>
            <p class="text-[10px] font-mono text-txt-muted mt-1">{{ a.readingTime || 1 }} min · {{ a.viewCount || 0 }} 阅读</p>
          </NuxtLink>
        </div>
      </div>

      <div class="tonal-card p-6">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark">最近私藏与碎碎念</h3>
          <NuxtLink to="/acg" class="text-xs font-mono text-accent dark:text-accent-dark hover:underline">二次元 →</NuxtLink>
        </div>
        <div class="space-y-2.5">
          <div
            v-for="m in (overview.recentMoments || []).slice(0, 2)"
            :key="m.id"
            class="p-3 rounded-xl bg-black/[0.02] dark:bg-white/[0.03]"
          >
            <p class="text-xs text-txt dark:text-txt-dark line-clamp-2">{{ m.content }}</p>
          </div>
          <div v-if="overview.recentAcg?.length" class="flex flex-wrap gap-2 pt-2">
            <span
              v-for="item in overview.recentAcg"
              :key="item.id"
              class="px-3 py-1 rounded-full text-[11px] bg-amber-500/10 text-amber-600 dark:text-amber-400 font-medium"
            >
              ★ {{ item.title }}
            </span>
          </div>
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
const { openSponsor } = useSponsorModal()
const { settings, refreshSettings } = useSiteSettings()

const { data: overview } = await useAsyncData('about-overview', async () => {
  try {
    return await $fetch(useApiUrl('/portal/overview'))
  } catch {
    return null
  }
})

onMounted(() => {
  refreshSettings()
})

const techs = [
  { layer: 'Frontend', name: 'Nuxt 3 + Tailwind CSS', desc: 'SSR 首屏直出、Apple/Google 混合设计语言与双栏 Markdown 创作台' },
  { layer: 'Backend', name: 'Spring Boot 3.3 + Java 17', desc: '分层业务架构、Caffeine 本地缓存、JWT 双角色鉴权与异步索引' },
  { layer: 'AI & RAG', name: 'Spring AI + pgvector', desc: '全站文章向量检索与流式问答分身，支持文章精读上下文' },
  { layer: 'Storage', name: 'PostgreSQL + Local/R2', desc: '关系与向量融合存储，图片存储抽象后续可无缝切换 Cloudflare R2' }
]
</script>

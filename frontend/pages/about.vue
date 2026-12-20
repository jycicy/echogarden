<template>
  <div class="max-w-5xl mx-auto px-6 pt-6 pb-24 space-y-12 animate-fade-in-up">
    <!-- Top Bento Identity Row -->
    <div class="grid lg:grid-cols-12 gap-6 items-stretch">
      <div class="lg:col-span-7 tonal-card p-7 sm:p-9 flex flex-col justify-between">
        <div>
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-[11px] font-mono font-medium mb-4 bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.09]">
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
            <span>ABOUT ME · 关于园丁</span>
          </div>
          <h1 class="font-sans text-3xl sm:text-4xl font-bold tracking-tight mb-4 text-txt dark:text-txt-dark">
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
          <NuxtLink to="/guestbook" class="px-4 py-2 rounded-full border border-border dark:border-border-dark text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast">
            在留言板打个招呼
          </NuxtLink>
        </div>
      </div>

      <div class="lg:col-span-5">
        <AuthorBentoCard @open-sponsor="openSponsor" />
      </div>
    </div>

    <!-- Garden Principles & Philosophy -->
    <section v-scroll-reveal aria-label="花园理念">
      <div class="mb-5">
        <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1.5">
          PRINCIPLES · 花园理念
        </p>
        <h2 class="font-sans text-2xl font-bold tracking-tight text-txt dark:text-txt-dark">
          我如何打理这座数字花园
        </h2>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div
          v-for="(principle, idx) in principles"
          :key="principle.no"
          v-scroll-reveal="idx * 70"
          class="tonal-card p-6 flex flex-col justify-between gap-4"
        >
          <div>
            <span class="text-[11px] font-mono font-semibold text-txt-muted dark:text-txt-dark-muted tabular-nums">
              {{ principle.no }}
            </span>
            <h3 class="font-sans text-base font-bold text-txt dark:text-txt-dark mt-2 mb-2">
              {{ principle.title }}
            </h3>
            <p class="text-xs sm:text-[13px] text-txt-secondary dark:text-txt-dark-secondary leading-relaxed">
              {{ principle.desc }}
            </p>
          </div>
          <span class="text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted pt-3 border-t border-border/35 dark:border-border-dark/35">
            {{ principle.tag }}
          </span>
        </div>
      </div>
    </section>

    <!-- Tech Stack Grid -->
    <section v-scroll-reveal aria-label="工程与技术栈">
      <div class="mb-5">
        <p class="text-[11px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted mb-1.5">
          STACK · 工程架构
        </p>
        <h2 class="font-sans text-2xl font-bold tracking-tight text-txt dark:text-txt-dark">
          工程与技术栈
        </h2>
      </div>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div v-for="(tech, techIndex) in techs" :key="tech.name" v-scroll-reveal="techIndex * 60" class="tonal-card p-5">
          <span class="text-[10px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted font-semibold">{{ tech.layer }}</span>
          <h3 class="text-sm font-bold text-txt dark:text-txt-dark mt-1.5">{{ tech.name }}</h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1.5 leading-relaxed">{{ tech.desc }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
useHead({ title: '关于园丁 | EchoGarden' })

const { openSponsor } = useSponsorModal()
const { settings, refreshSettings } = useSiteSettings()

onMounted(() => {
  refreshSettings()
})

const principles = [
  {
    no: '01',
    title: '长期主义记录',
    desc: '把零散的技术踩坑、算法推导与生活观察沉淀为可检索、可演进的数字笔记，让每一次思考都有迹可循。',
    tag: 'Evergreen Notes'
  },
  {
    no: '02',
    title: '工程与审美并重',
    desc: '追求清晰的系统边界与克制的交互质感，在性能调优与极简视觉之间寻找平衡，让阅读与创作都成为愉悦体验。',
    tag: 'Craft & Restraint'
  },
  {
    no: '03',
    title: '听得见回声的花园',
    desc: '这里不止单向输出。欢迎在留言板留下足迹、在文章下交流想法，或者随时向基于全站笔记的 AI 分身提问。',
    tag: 'Echo & Dialogue'
  }
]

const techs = [
  { layer: 'Frontend', name: 'Nuxt 3 + Tailwind CSS', desc: 'SSR 首屏直出、Apple / Linear 极简黑白设计语言与双栏 Markdown 创作台' },
  { layer: 'Backend', name: 'Spring Boot 3.3 + Java 17', desc: '分层业务架构、Caffeine 本地缓存、JWT 双角色鉴权与异步索引' },
  { layer: 'AI & RAG', name: 'Spring AI + pgvector', desc: '全站文章向量检索与流式问答分身，支持文章精读上下文' },
  { layer: 'Storage', name: 'PostgreSQL + Local/R2', desc: '关系与向量融合存储，已接入 Cloudflare R2 对象存储与本地回退' }
]
</script>

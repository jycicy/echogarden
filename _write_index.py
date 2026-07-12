import os

path = r"D:\claude\jycicy\echogarden\frontend\pages\index.vue"

content = """<template>
  <div class="homepage">
    <!-- Hero Section -->
    <section class="hero">
      <div class="hero-container">
        <div class="hero-content">
          <p class="hero-eyebrow">EchoGarden</p>
          <h1 class="hero-heading">
            数字花园
          </h1>
          <p class="hero-subtitle">
            关于 AI、设计与创意编程的个人知识库<br class="desktop-only" />
            想法如种子，经过思考与迭代，逐渐生长
          </p>
          <div class="hero-actions">
            <button class="hero-btn primary" @click="scrollToArticles">
              浏览文章
            </button>
            <button class="hero-btn ghost" @click="navigateTo('/chat')">
              AI 对话
            </button>
          </div>
        </div>
        <div class="hero-decoration">
          <div class="deco-ring deco-ring-1"></div>
          <div class="deco-ring deco-ring-2"></div>
          <div class="deco-ring deco-ring-3"></div>
        </div>
      </div>
    </section>

    <!-- Articles Section -->
    <section id="articles-section" class="articles-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">最新文章</h2>
          <div class="section-line"></div>
        </div>

        <!-- Tags -->
        <div class="tags-container">
          <button
            :class="['tag-pill', { active: selectedTag === tag }]"
            v-for="tag in tags"
            :key="tag"
            @click="handleTagChange(tag)"
          >
            {{ tag }}
          </button>
        </div>

        <!-- Article List -->
        <div class="article-list">
          <article
            v-for="article in filteredArticles"
            :key="article.id"
            class="article-row"
            @click="handleArticleClick(article)"
          >
            <div class="article-row-date">
              {{ formatDate(article.publishedAt || article.createdAt) }}
            </div>
            <div class="article-row-divider"></div>
            <div class="article-row-body">
              <h3 class="article-row-title">{{ article.title }}</h3>
              <p v-if="article.summary" class="article-row-excerpt">{{ article.summary }}</p>
              <div class="article-row-meta">
                <div class="article-row-tags">
                  <span v-for="tag in (article.tags || []).slice(0, 3)" :key="tag" class="row-tag">{{ tag }}</span>
                </div>
                <span class="article-row-arrow">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M5 12h14M12 5l7 7-7 7"/>
                  </svg>
                </span>
              </div>
            </div>
          </article>

          <!-- Empty State -->
          <div v-if="filteredArticles.length === 0" class="empty-state">
            <p>暂无文章</p>
            <span>敬请期待</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
const config = useRuntimeConfig()
const apiBase = config.public.apiBase

const articles = ref([])
const tags = ref([])
const selectedTag = ref("")
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await fetch(`${apiBase}/articles?page=1&size=100`)
    if (res.ok) {
      const data = await res.json()
      const list = data.data || data.records || data || []
      articles.value = Array.isArray(list) ? list : []
      const tagSet = new Set()
      articles.value.forEach(a => {
        if (a.tags) a.tags.forEach(t => tagSet.add(t))
        if (a.category) tagSet.add(a.category)
      })
      tags.value = ["全部", ...Array.from(tagSet)]
    }
  } catch (e) {
    console.warn("Failed to fetch articles:", e)
    tags.value = ["全部"]
  } finally {
    loading.value = false
  }
})

const filteredArticles = computed(() => {
  if (!selectedTag.value || selectedTag.value === "全部") return articles.value
  return articles.value.filter(a =>
    (a.tags || []).includes(selectedTag.value) || a.category === selectedTag.value
  )
})

function handleTagChange(tag) {
  selectedTag.value = selectedTag.value === tag ? "" : tag
}

function formatDate(dateStr) {
  if (!dateStr) return ""
  const d = new Date(dateStr)
  if (isNaN(d)) return String(dateStr).slice(0, 10)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`
}

function scrollToArticles() {
  document.getElementById("articles-section")?.scrollIntoView({ behavior: "smooth" })
}

function handleArticleClick(article) {
  if (article.slug) {
    navigateTo(`/article/${article.slug}`)
  } else if (article.id) {
    navigateTo(`/article/${article.id}`)
  }
}
</script>

<style scoped>
.homepage {
  min-height: 100vh;
}

/* ===== Hero ===== */
.hero {
  position: relative;
  min-height: calc(100vh - 64px);
  display: flex;
  align-items: center;
  overflow: hidden;
}

.hero-container {
  position: relative;
  width: 100%;
  max-width: 960px;
  margin: 0 auto;
  padding: 0 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 3rem;
}

.hero-content {
  flex: 1;
  z-index: 1;
}

.hero-eyebrow {
  font-size: 0.8rem;
  font-weight: 500;
  letter-spacing: 0.15em;
  text-transform: uppercase;
  color: var(--color-accent);
  margin: 0 0 1.5rem;
}

.hero-heading {
  font-size: clamp(3rem, 6vw, 5rem);
  font-weight: 700;
  line-height: 1.1;
  letter-spacing: -0.03em;
  color: var(--color-text);
  margin: 0 0 1.5rem;
}

.hero-subtitle {
  font-size: 1.1rem;
  line-height: 1.8;
  color: var(--color-text-secondary);
  margin: 0 0 2.5rem;
  max-width: 480px;
}

.hero-actions {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.hero-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0.85rem 2rem;
  border-radius: 100px;
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s ease;
  text-decoration: none;
}

.hero-btn.primary {
  background: var(--color-text);
  color: var(--color-bg);
  border: 1px solid var(--color-text);
}

.hero-btn.primary:hover {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: #fff;
  transform: translateY(-1px);
}

.hero-btn.ghost {
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.hero-btn.ghost:hover {
  border-color: var(--color-text-secondary);
  color: var(--color-text);
}

/* Decorative rings */
.hero-decoration {
  position: relative;
  width: 280px;
  height: 280px;
  flex-shrink: 0;
}

.deco-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid var(--color-border);
}

.deco-ring-1 {
  inset: 0;
  animation: spin 30s linear infinite;
}

.deco-ring-2 {
  inset: 30px;
  animation: spin 25s linear infinite reverse;
}

.deco-ring-3 {
  inset: 60px;
  border-color: var(--color-accent);
  opacity: 0.2;
  animation: spin 20s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ===== Articles Section ===== */
.articles-section {
  padding: 4rem 0 6rem;
}

.container {
  max-width: 720px;
  margin: 0 auto;
  padding: 0 2rem;
}

.section-header {
  margin-bottom: 2.5rem;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: var(--color-text);
  margin: 0 0 0.75rem;
  letter-spacing: -0.01em;
}

.section-line {
  width: 40px;
  height: 2px;
  background: var(--color-accent);
  border-radius: 1px;
}

/* Tags */
.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 2.5rem;
}

.tag-pill {
  padding: 0.4rem 1rem;
  border-radius: 100px;
  font-size: 0.82rem;
  font-weight: 500;
  border: 1px solid var(--color-border);
  background: transparent;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.tag-pill:hover {
  border-color: var(--color-text-secondary);
  color: var(--color-text);
}

/* Light mode: active = dark bg, white text (反色) */
.tag-pill.active {
  background: var(--color-text);
  border-color: var(--color-text);
  color: var(--color-bg);
}

/* Dark mode: active = white bg, dark text (反色) */
.dark .tag-pill.active {
  background: #fff;
  border-color: #fff;
  color: #111;
}

/* Article List */
.article-list {
  display: flex;
  flex-direction: column;
}

.article-row {
  display: grid;
  grid-template-columns: 100px 1px 1fr;
  gap: 1.5rem;
  align-items: start;
  padding: 1.5rem 0;
  cursor: pointer;
  transition: all 0.2s ease;
}

.article-row:first-child {
  padding-top: 0;
}

.article-row:hover .article-row-title {
  color: var(--color-accent);
}

.article-row:hover .article-row-divider {
  background: var(--color-accent);
}

.article-row-date {
  font-size: 0.82rem;
  color: var(--color-text-secondary);
  padding-top: 0.25rem;
  font-variant-numeric: tabular-nums;
  line-height: 1.5;
}

.article-row-divider {
  background: var(--color-border);
  border-radius: 1px;
  width: 1px;
  min-height: 100%;
}

.article-row-body {
  min-width: 0;
}

.article-row-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--color-text);
  margin: 0 0 0.5rem;
  line-height: 1.5;
  transition: color 0.2s ease;
}

.article-row-excerpt {
  font-size: 0.88rem;
  color: var(--color-text-secondary);
  margin: 0 0 0.75rem;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-row-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.article-row-tags {
  display: flex;
  gap: 0.4rem;
  flex-wrap: wrap;
}

.row-tag {
  font-size: 0.75rem;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
  background: var(--color-card);
  color: var(--color-text-secondary);
  font-weight: 500;
}

.article-row-arrow {
  color: var(--color-text-secondary);
  opacity: 0;
  transform: translateX(-4px);
  transition: all 0.2s ease;
}

.article-row:hover .article-row-arrow {
  opacity: 1;
  transform: translateX(0);
  color: var(--color-accent);
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 4rem 1rem;
  color: var(--color-text-secondary);
}

.empty-state p {
  font-size: 1rem;
  font-weight: 500;
  color: var(--color-text);
  margin: 0 0 0.25rem;
}

.empty-state span {
  font-size: 0.85rem;
}

/* Responsive */
@media (max-width: 768px) {
  .hero-container {
    flex-direction: column;
    text-align: center;
    padding: 2rem 1.5rem;
  }

  .hero-subtitle {
    margin-left: auto;
    margin-right: auto;
  }

  .hero-actions {
    justify-content: center;
  }

  .hero-decoration {
    display: none;
  }

  .desktop-only {
    display: none;
  }

  .article-row {
    grid-template-columns: 80px 1fr;
    gap: 1rem;
  }

  .article-row-divider {
    display: none;
  }

  .container {
    padding: 0 1.5rem;
  }
}
</style>"""

with open(path, "w", encoding="utf-8") as f:
    f.write(content)
print(f"Done: {len(content)} chars written")

<template>
  <div class="about-canvas -mt-24 pt-24 pb-28">
    <!-- Isolated Fixed Hatch Backdrop (rasterized once, zero repaint on scroll) -->
    <div class="about-canvas__hatch" aria-hidden="true"></div>

    <!-- Wide 1140px Paper Artboard Framed by Diagonal-Hatched Drafting Gutters -->
    <div class="about-canvas__frame mx-auto max-w-[1140px] min-h-[100dvh] px-6 sm:px-12 lg:px-16 py-14 sm:py-20">
      <!-- =========================================================
           SECTION 1: HERO — 5 Cursors Parallel Build (Ada, Sam, Evan, Mia, Leo)
           ========================================================= -->
      <section
        ref="heroSectionRef"
        data-section="hero"
        aria-label="关于作者"
        class="about-sec relative pb-24 sm:pb-28"
      >
        <div class="grid grid-cols-1 lg:grid-cols-12 gap-10 lg:gap-12 items-start">
          <!-- Left 8 Cols: Editorial Headline, Authentic Identity, Typewriter Bio & Actions -->
          <div class="lg:col-span-8">
            <div
              :ref="(el) => setEl('hero:eyebrow', el)"
              class="inline-flex items-center gap-2 text-[11px] font-mono uppercase tracking-[0.15em] text-[var(--ac-muted)] mb-7"
            >
              <span class="w-1.5 h-1.5 rounded-full bg-[var(--ac-ink)] opacity-40" aria-hidden="true"></span>
              <span>ABOUT · SHENYANG / GARDEN DOSSIER</span>
            </div>

            <!-- Display Serif Headline (Layout-contained reserved box -> zero page reflow) -->
            <div class="about-h1-box mb-6 min-h-[62px] sm:min-h-[82px] flex items-center">
              <h1
                :ref="(el) => setEl('hero:title', el)"
                class="about-serif font-semibold tracking-[-0.026em] leading-[1.15] text-[var(--ac-ink)] inline-block"
              >
                你好，我是 {{ authorName }}
              </h1>
            </div>

            <!-- Authentic Identity Line (Revealed left->right glued to Ada's cursor tip) -->
            <p
              :ref="(el) => setEl('hero:identity', el)"
              class="text-[16px] sm:text-[17.5px] leading-[1.78] font-medium text-[var(--ac-ink)] max-w-[680px] mb-5"
            >
              Java 后端开发，在沈阳。在东软实习做过日本交通系统的业务开发，现在在做 Excel VBA + Service + JSP 的新业务功能。
            </p>

            <!-- Crisp Fast Typewriter Bio with Trailing Mia I-Beam -->
            <div class="relative max-w-[680px] mb-9 min-h-[5.6em]">
              <p
                :ref="(el) => setEl('hero:bio', el)"
                class="text-[15.5px] sm:text-[16px] leading-[1.85] text-[var(--ac-secondary)] invisible pointer-events-none select-none"
                aria-hidden="true"
              >
                {{ COPY.heroBio }}
              </p>
              <p
                :ref="(el) => setEl('typeWrap:heroBio', el)"
                class="absolute inset-0 text-[15.5px] sm:text-[16px] leading-[1.85] text-[var(--ac-secondary)]"
              >
                <span :ref="(el) => setEl('typeText:heroBio', el)">{{ COPY.heroBio }}</span>
                <span
                  :ref="(el) => setEl('typeBeam:heroBio', el)"
                  class="about-ibeam"
                  style="display: none;"
                  :style="{ backgroundColor: TYPE_CFG.heroBio.color }"
                  aria-hidden="true"
                >
                  <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.heroBio.color }">
                    {{ TYPE_CFG.heroBio.name }}
                  </span>
                </span>
              </p>
            </div>

            <!-- Single Primary Button + Quiet Text Links (Tapped one by one by Leo) -->
            <div
              :ref="(el) => setEl('hero:actions', el)"
              class="inline-flex flex-wrap items-center gap-x-6 gap-y-3"
            >
              <NuxtLink
                to="/guestbook"
                :ref="(el) => setEl('hero:act0', el)"
                class="about-primary-btn inline-flex items-center gap-2 px-5 py-2.5 rounded-full text-[13px] font-medium"
              >
                <span>去留言板打个招呼</span>
                <span aria-hidden="true">→</span>
              </NuxtLink>

              <div class="flex flex-wrap items-center gap-x-5 gap-y-2 text-[13px] text-[var(--ac-secondary)]">
                <NuxtLink
                  to="/chat"
                  :ref="(el) => setEl('hero:act1', el)"
                  class="about-text-link inline-block"
                >
                  和 AI 分身聊聊
                </NuxtLink>
                <a
                  v-if="settings.githubUrl"
                  :href="settings.githubUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  :ref="(el) => setEl('hero:act2', el)"
                  class="about-text-link font-mono text-[12.5px] inline-block"
                >
                  GitHub ↗
                </a>
                <a
                  v-if="settings.email"
                  :href="`mailto:${settings.email}`"
                  :ref="(el) => setEl('hero:act3', el)"
                  class="about-text-link font-mono text-[12.5px] inline-block"
                >
                  Email ↗
                </a>
                <button
                  type="button"
                  :ref="(el) => setEl('hero:act4', el)"
                  @click="openSponsor"
                  class="about-text-link cursor-pointer inline-block"
                >
                  投喂咖啡
                </button>
              </div>
            </div>
          </div>

          <!-- Right 4 Cols: Compact Avatar + Paper Field Spec Card -->
          <div class="lg:col-span-4 flex flex-col gap-4 lg:pt-10">
            <div class="flex items-center gap-4">
              <div
                :ref="(el) => setEl('hero:avatar', el)"
                class="relative shrink-0 w-16 h-16 sm:w-[74px] sm:h-[74px]"
              >
                <div
                  :ref="(el) => setEl('hero:avatarShell', el)"
                  class="w-full h-full rounded-xl overflow-hidden border border-[var(--ac-hairline-strong)] bg-[var(--ac-surface)]"
                >
                  <img
                    :src="authorAvatar"
                    :alt="authorName"
                    class="w-full h-full object-cover"
                    :class="{ 'pixel-crisp': authorAvatar.startsWith('/avatars/pixel-') }"
                  />
                </div>
              </div>
              <div class="min-w-0">
                <p
                  :ref="(el) => setEl('hero:avRow0', el)"
                  class="font-mono text-[12px] font-semibold text-[var(--ac-ink)] truncate"
                >
                  @{{ authorName }}
                </p>
                <p
                  :ref="(el) => setEl('hero:avRow1', el)"
                  class="text-[12px] text-[var(--ac-muted)] mt-0.5"
                >
                  Java Backend · 沈阳
                </p>
                <p
                  :ref="(el) => setEl('hero:avRow2', el)"
                  class="font-mono text-[11px] text-[var(--ac-muted)] mt-0.5"
                >
                  jycicy.cn
                </p>
              </div>
            </div>

            <!-- Compact Paper Spec Card (Dragged by Evan, rows swept vertically by Evan's Y) -->
            <div
              :ref="(el) => setEl('hero:spec', el)"
              class="about-card rounded-lg p-4 space-y-2.5"
            >
              <div class="space-y-2.5">
                <div
                  :ref="(el) => setEl('hero:spRow0', el)"
                  class="flex items-center justify-between text-[11px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)] pb-2 border-b border-[var(--ac-hairline)]"
                >
                  <span>FIELD SPEC</span>
                  <span>2026–2027</span>
                </div>
                <dl class="space-y-2 text-[12.5px]">
                  <div
                    :ref="(el) => setEl('hero:spRow1', el)"
                    class="flex items-baseline justify-between gap-3"
                  >
                    <dt class="font-mono text-[11px] text-[var(--ac-muted)]">坐标</dt>
                    <dd class="text-[var(--ac-ink)] font-medium">沈阳 · UTC+8</dd>
                  </div>
                  <div
                    :ref="(el) => setEl('hero:spRow2', el)"
                    class="flex items-baseline justify-between gap-3"
                  >
                    <dt class="font-mono text-[11px] text-[var(--ac-muted)]">实习</dt>
                    <dd class="text-[var(--ac-ink)]">东软 · 日本交通系统</dd>
                  </div>
                  <div
                    :ref="(el) => setEl('hero:spRow3', el)"
                    class="flex items-baseline justify-between gap-3"
                  >
                    <dt class="font-mono text-[11px] text-[var(--ac-muted)]">现任务</dt>
                    <dd class="text-[var(--ac-ink)]">Excel VBA + Service + JSP</dd>
                  </div>
                  <div
                    :ref="(el) => setEl('hero:spRow4', el)"
                    class="flex items-baseline justify-between gap-3"
                  >
                    <dt class="font-mono text-[11px] text-[var(--ac-muted)]">部署</dt>
                    <dd class="text-[var(--ac-ink)]">首尔服务器 · 独立维护</dd>
                  </div>
                </dl>
              </div>
            </div>
          </div>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('hero', el)" />
      </section>

      <hr class="about-divider" />

      <!-- =========================================================
           SECTION 2: 小鱼是谁 — Dual Dossier (园丁与小鱼) + 4 Working Iron Rules
           ========================================================= -->
      <section
        ref="partnersSectionRef"
        data-section="partners"
        aria-label="园丁与小鱼"
        class="about-sec relative py-24 sm:py-28"
      >
        <div class="max-w-[680px] mb-12">
          <p
            :ref="(el) => setEl('partners:eyebrow', el)"
            class="text-[11px] font-mono uppercase tracking-[0.15em] text-[var(--ac-muted)] mb-3.5 inline-block"
          >
            01 / CO-MAINTAINERS · 园丁与小鱼
          </p>
          <div>
            <h2
              :ref="(el) => setEl('partners:title', el)"
              class="about-serif inline-block text-[28px] sm:text-[36px] font-semibold tracking-[-0.022em] leading-[1.26] text-[var(--ac-ink)] mb-5"
            >
              这座花园不是我一个人在打理，还有小鱼
            </h2>
          </div>

          <!-- Typewriter Xiaoyu Intro (Mia I-Beam) -->
          <div class="relative min-h-[4.8em]">
            <p
              :ref="(el) => setEl('partners:lead', el)"
              class="text-[15.5px] sm:text-[16px] leading-[1.85] text-[var(--ac-secondary)] invisible pointer-events-none select-none"
              aria-hidden="true"
            >
              {{ COPY.partnersLead }}
            </p>
            <p
              :ref="(el) => setEl('typeWrap:partnersLead', el)"
              class="absolute inset-0 text-[15.5px] sm:text-[16px] leading-[1.85] text-[var(--ac-secondary)]"
            >
              <span :ref="(el) => setEl('typeText:partnersLead', el)">{{ COPY.partnersLead }}</span>
              <span
                :ref="(el) => setEl('typeBeam:partnersLead', el)"
                class="about-ibeam"
                style="display: none;"
                :style="{ backgroundColor: TYPE_CFG.partnersLead.color }"
                aria-hidden="true"
              >
                <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.partnersLead.color }">
                  {{ TYPE_CFG.partnersLead.name }}
                </span>
              </span>
            </p>
          </div>
        </div>

        <!-- Dual Dossier Cards with Center Bridge "园丁与小鱼" -->
        <div class="grid grid-cols-1 lg:grid-cols-11 gap-5 items-stretch mb-6">
          <!-- Left: 园丁 (jycicy) -->
          <article
            :ref="(el) => setEl('partners:gardener', el)"
            class="about-card rounded-xl p-6 sm:p-7 lg:col-span-5 flex flex-col justify-between gap-6"
          >
            <div class="space-y-5">
              <div
                :ref="(el) => setEl('partners:gRow0', el)"
                class="flex items-center gap-4"
              >
                <div class="w-16 h-16 rounded-xl overflow-hidden border border-[var(--ac-hairline-strong)] bg-[var(--ac-paper)] shrink-0">
                  <img
                    :src="authorAvatar"
                    :alt="authorName"
                    class="w-full h-full object-cover"
                    :class="{ 'pixel-crisp': authorAvatar.startsWith('/avatars/pixel-') }"
                  />
                </div>
                <div class="min-w-0">
                  <span class="block text-[10.5px] font-mono uppercase tracking-[0.12em] text-[var(--ac-muted)]">
                    GARDENER · 园丁
                  </span>
                  <h3 class="about-serif text-[22px] font-semibold text-[var(--ac-ink)] leading-snug">
                    {{ authorName }}
                  </h3>
                </div>
              </div>

              <div
                :ref="(el) => setEl('partners:gRow1', el)"
                class="rounded-lg border border-dashed border-[var(--ac-hairline-strong)] px-3.5 py-2.5 text-[12px] font-mono text-[var(--ac-secondary)]"
              >
                <span class="text-[var(--ac-muted)]">形象设定 / </span>
                <span>蜡笔风男孩 · 乱发 · 眼镜 · 白 T · 黑裤</span>
              </div>

              <!-- Typewriter Gardener Bio (Ada I-Beam) -->
              <div class="relative min-h-[4.6em]">
                <p
                  :ref="(el) => setEl('partners:gBio', el)"
                  class="text-[14.5px] leading-[1.82] text-[var(--ac-secondary)] invisible pointer-events-none select-none"
                  aria-hidden="true"
                >
                  {{ COPY.gardenerBio }}
                </p>
                <p
                  :ref="(el) => setEl('typeWrap:gardenerBio', el)"
                  class="absolute inset-0 text-[14.5px] leading-[1.82] text-[var(--ac-secondary)]"
                >
                  <span :ref="(el) => setEl('typeText:gardenerBio', el)">{{ COPY.gardenerBio }}</span>
                  <span
                    :ref="(el) => setEl('typeBeam:gardenerBio', el)"
                    class="about-ibeam"
                    style="display: none;"
                    :style="{ backgroundColor: TYPE_CFG.gardenerBio.color }"
                    aria-hidden="true"
                  >
                    <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.gardenerBio.color }">
                      {{ TYPE_CFG.gardenerBio.name }}
                    </span>
                  </span>
                </p>
              </div>
            </div>

            <!-- Gardener Chips: Tapped sequentially by Ada (scale 0.8 -> 1) -->
            <div class="pt-4 border-t border-[var(--ac-hairline)] flex flex-wrap gap-1.5">
              <span
                v-for="(chip, ci) in gardenerChips"
                :key="chip"
                :ref="(el) => setEl(`partners:gChip${ci}`, el)"
                class="about-chip"
              >
                {{ chip }}
              </span>
            </div>
          </article>

          <!-- Center Bridge: 园丁与小鱼 -->
          <div
            :ref="(el) => setEl('partners:bridge', el)"
            class="lg:col-span-1 flex lg:flex-col items-center justify-center gap-2 py-1"
          >
            <span class="flex-1 h-px lg:h-auto lg:w-px bg-[var(--ac-hairline)]" aria-hidden="true"></span>
            <span class="px-2.5 py-1.5 rounded-full border border-[var(--ac-hairline-strong)] bg-[var(--ac-surface)] font-mono text-[10.5px] tracking-[0.1em] text-[var(--ac-ink)] whitespace-nowrap lg:[writing-mode:vertical-rl]">
              园丁与小鱼
            </span>
            <span class="flex-1 h-px lg:h-auto lg:w-px bg-[var(--ac-hairline)]" aria-hidden="true"></span>
          </div>

          <!-- Right: 小鱼 (AI Partner — dragged by Sam, 6 tasks swept down by Sam's Y) -->
          <article
            :ref="(el) => setEl('partners:xiaoyu', el)"
            class="about-card rounded-xl p-6 sm:p-7 lg:col-span-5 flex flex-col justify-between gap-6"
          >
            <div class="space-y-5">
              <div
                :ref="(el) => setEl('partners:xRow0', el)"
                class="flex items-center gap-4"
              >
                <div class="w-16 h-16 rounded-xl overflow-hidden border border-[var(--ac-hairline-strong)] bg-white shrink-0">
                  <img
                    src="/xiaoyu-avatar.jpg"
                    alt="小鱼"
                    class="w-full h-full object-cover"
                    style="transform: scale(1.85); transform-origin: 49% 0%;"
                  />
                </div>
                <div class="min-w-0">
                  <span class="block text-[10.5px] font-mono uppercase tracking-[0.12em] text-[var(--ac-muted)]">
                    AI PARTNER · 花园搭档
                  </span>
                  <h3 class="about-serif text-[22px] font-semibold text-[var(--ac-ink)] leading-snug">
                    小鱼
                  </h3>
                </div>
              </div>

              <div
                :ref="(el) => setEl('partners:xRow1', el)"
                class="rounded-lg border border-dashed border-[var(--ac-hairline-strong)] px-3.5 py-2.5 text-[12px] font-mono text-[var(--ac-secondary)]"
              >
                <span class="text-[var(--ac-muted)]">形象设定 / </span>
                <span>蜡笔风女孩 · 橙色长发 · 白裙 · 蓝蝴蝶结</span>
              </div>

              <ul class="grid grid-cols-1 sm:grid-cols-2 gap-x-4 gap-y-2 text-[13.5px] leading-[1.65] text-[var(--ac-secondary)]">
                <li
                  v-for="(task, ti) in xiaoyuTasks"
                  :key="task"
                  :ref="(el) => setEl(`partners:xTask${ti}`, el)"
                  class="flex items-baseline gap-2"
                >
                  <span class="font-mono text-[10px] text-[var(--ac-muted)]">—</span>
                  <span>{{ task }}</span>
                </li>
              </ul>
            </div>

            <div
              :ref="(el) => setEl('partners:xFoot', el)"
              class="pt-4 border-t border-[var(--ac-hairline)] flex items-center justify-between text-[11.5px] font-mono text-[var(--ac-muted)]"
            >
              <span>7 × 24 ON CALL</span>
              <span>REVIEW · DEPLOY · CHAT</span>
            </div>
          </article>
        </div>

        <!-- Working Iron Rules (4 Compact Paper Rule Cards — swept down by Nora & Zoe) -->
        <div class="pt-3">
          <p
            :ref="(el) => setEl('partners:rulesHeader', el)"
            class="text-[11px] font-mono uppercase tracking-[0.14em] text-[var(--ac-muted)] mb-3.5 inline-block"
          >
            WORKING IRON RULES · 我们定下的四条工作铁律
          </p>
          <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3.5">
            <div
              v-for="(rule, idx) in ironRules"
              :key="rule.no"
              :ref="(el) => setEl(`partners:rule${idx}`, el)"
              class="about-card rounded-lg px-4 py-4 flex flex-col justify-between gap-2"
            >
              <div>
                <span
                  :ref="(el) => setEl(`partners:r${idx}l0`, el)"
                  class="block font-mono text-[10.5px] text-[var(--ac-muted)] mb-1.5"
                >
                  {{ rule.no }}
                </span>
                <p
                  :ref="(el) => setEl(`partners:r${idx}l1`, el)"
                  class="text-[14.5px] font-semibold text-[var(--ac-ink)] mb-1"
                >
                  {{ rule.title }}
                </p>
                <p
                  :ref="(el) => setEl(`partners:r${idx}l2`, el)"
                  class="text-[13px] leading-[1.7] text-[var(--ac-secondary)]"
                >
                  {{ rule.detail }}
                </p>
              </div>
            </div>
          </div>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('partners', el)" />
      </section>

      <hr class="about-divider" />

      <!-- =========================================================
           SECTION 3: 这座花园里有什么 — 8-Card Full-Width Bento Wall
           ========================================================= -->
      <section
        ref="bentoSectionRef"
        data-section="bento"
        aria-label="这座花园里有什么"
        class="about-sec relative py-24 sm:py-28"
      >
        <div class="max-w-[680px] mb-12">
          <p
            :ref="(el) => setEl('bento:eyebrow', el)"
            class="text-[11px] font-mono uppercase tracking-[0.15em] text-[var(--ac-muted)] mb-3.5 inline-block"
          >
            02 / INSIDE THE GARDEN · 这座花园里有什么
          </p>
          <div>
            <h2
              :ref="(el) => setEl('bento:title', el)"
              class="about-serif inline-block text-[28px] sm:text-[36px] font-semibold tracking-[-0.022em] leading-[1.26] text-[var(--ac-ink)] mb-4"
            >
              放得下技术笔记、力扣题解，也放得下番剧和留言
            </h2>
          </div>

          <!-- Typewriter Bento Lead (Mia I-Beam) -->
          <div class="relative min-h-[2.2em]">
            <p
              :ref="(el) => setEl('bento:lead', el)"
              class="text-[15.5px] sm:text-[16px] leading-[1.85] text-[var(--ac-secondary)] invisible pointer-events-none select-none"
              aria-hidden="true"
            >
              {{ COPY.bentoLead }}
            </p>
            <p
              :ref="(el) => setEl('typeWrap:bentoLead', el)"
              class="absolute inset-0 text-[15.5px] sm:text-[16px] leading-[1.85] text-[var(--ac-secondary)]"
            >
              <span :ref="(el) => setEl('typeText:bentoLead', el)">{{ COPY.bentoLead }}</span>
              <span
                :ref="(el) => setEl('typeBeam:bentoLead', el)"
                class="about-ibeam"
                style="display: none;"
                :style="{ backgroundColor: TYPE_CFG.bentoLead.color }"
                aria-hidden="true"
              >
                <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.bentoLead.color }">
                  {{ TYPE_CFG.bentoLead.name }}
                </span>
              </span>
            </p>
          </div>
        </div>

        <!-- 8-Card Asymmetric 12-Col Bento Grid (Full 1140px Width) -->
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-12 gap-4">
          <!-- Card 0: 技术文章 (Ada drags + sweeps down rows) -->
          <NuxtLink
            to="/channel/dev"
            :ref="(el) => setEl('bento:card0', el)"
            class="about-card about-card--interactive rounded-xl p-5 lg:col-span-4 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3">
              <div
                :ref="(el) => setEl('bento:c0r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>01 · DEV NOTES</span>
                <span>→</span>
              </div>
              <div
                :ref="(el) => setEl('bento:c0r1', el)"
                class="flex items-baseline justify-between gap-2"
              >
                <h3 class="text-[16px] font-semibold text-[var(--ac-ink)]">技术文章</h3>
                <span class="font-mono text-[22px] font-semibold text-[var(--ac-ink)] tabular-nums">
                  {{ statsAvailable ? stats.devCount : '—' }}<span class="text-[11px] font-normal text-[var(--ac-muted)] ml-1">篇</span>
                </span>
              </div>
              <div class="space-y-1.5 pt-1 text-[12px] text-[var(--ac-secondary)]">
                <div
                  :ref="(el) => setEl('bento:c0r2', el)"
                  class="flex items-center justify-between py-1.5 px-2.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="truncate">Spring Boot 缓存与事务排查</span>
                  <span class="font-mono text-[10px] text-[var(--ac-muted)] shrink-0 ml-2">Java</span>
                </div>
                <div
                  :ref="(el) => setEl('bento:c0r3', el)"
                  class="flex items-center justify-between py-1.5 px-2.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="truncate">Nuxt 3 SSR 与高帧率交互</span>
                  <span class="font-mono text-[10px] text-[var(--ac-muted)] shrink-0 ml-2">Web</span>
                </div>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c0r4', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              只记真踩过的坑和复盘结论
            </p>
          </NuxtLink>

          <!-- Card 1: 力扣题解 (Sam drags + sweeps down rows) -->
          <NuxtLink
            to="/channel/algo"
            :ref="(el) => setEl('bento:card1', el)"
            class="about-card about-card--interactive rounded-xl p-5 lg:col-span-4 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3">
              <div
                :ref="(el) => setEl('bento:c1r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>02 · LEETCODE</span>
                <span>→</span>
              </div>
              <div
                :ref="(el) => setEl('bento:c1r1', el)"
                class="flex items-baseline justify-between gap-2"
              >
                <h3 class="text-[16px] font-semibold text-[var(--ac-ink)]">力扣题解</h3>
                <span class="font-mono text-[22px] font-semibold text-[var(--ac-ink)] tabular-nums">
                  {{ statsAvailable ? stats.algoCount : '—' }}<span class="text-[11px] font-normal text-[var(--ac-muted)] ml-1">篇</span>
                </span>
              </div>
              <div class="space-y-1.5 pt-1 text-[12px]">
                <div
                  :ref="(el) => setEl('bento:c1r2', el)"
                  class="flex items-center justify-between gap-2 py-1.5 px-2.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="text-[var(--ac-ink)] truncate">
                    <span class="font-mono text-[11px] text-[var(--ac-muted)] mr-1.5">437</span>路径总和 III
                  </span>
                  <span class="about-chip shrink-0">中等</span>
                </div>
                <div
                  :ref="(el) => setEl('bento:c1r3', el)"
                  class="flex items-center justify-between gap-2 py-1.5 px-2.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="text-[var(--ac-ink)] truncate">
                    <span class="font-mono text-[11px] text-[var(--ac-muted)] mr-1.5">3727</span>最大交替平方和
                  </span>
                  <span class="about-chip shrink-0">中等</span>
                </div>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c1r4', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              前缀和、树形 DFS 与贪心推导
            </p>
          </NuxtLink>

          <!-- Card 2: 实时统计 (Mia drags -> numbers roll -> Mia clicks confirm!) -->
          <div
            :ref="(el) => setEl('bento:card2', el)"
            class="about-card rounded-xl p-5 lg:col-span-4 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3">
              <div
                :ref="(el) => setEl('bento:c2r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>03 · LIVE STATS</span>
                <span>/portal/overview</span>
              </div>
              <h3
                :ref="(el) => setEl('bento:c2r1', el)"
                class="text-[16px] font-semibold text-[var(--ac-ink)]"
              >
                实时统计
              </h3>
              <div
                :ref="(el) => setEl('bento:c2stats', el)"
                class="grid grid-cols-3 gap-2 pt-1"
              >
                <div class="rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)] px-2.5 py-2.5 text-center">
                  <span
                    :ref="(el) => setEl('bento:statArticles', el)"
                    class="block font-mono text-[22px] font-semibold leading-none text-[var(--ac-ink)] tabular-nums"
                  >{{ statsAvailable ? targetArticles : '—' }}</span>
                  <span class="block text-[10.5px] text-[var(--ac-muted)] mt-1.5">文章</span>
                </div>
                <div class="rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)] px-2.5 py-2.5 text-center">
                  <span
                    :ref="(el) => setEl('bento:statAcg', el)"
                    class="block font-mono text-[22px] font-semibold leading-none text-[var(--ac-ink)] tabular-nums"
                  >{{ statsAvailable ? targetAcg : '—' }}</span>
                  <span class="block text-[10.5px] text-[var(--ac-muted)] mt-1.5">收藏</span>
                </div>
                <div class="rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)] px-2.5 py-2.5 text-center">
                  <span
                    :ref="(el) => setEl('bento:statEchoes', el)"
                    class="block font-mono text-[22px] font-semibold leading-none text-[var(--ac-ink)] tabular-nums"
                  >{{ statsAvailable ? targetEchoes : '—' }}</span>
                  <span class="block text-[10.5px] text-[var(--ac-muted)] mt-1.5">留言</span>
                </div>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c2r3', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              接口直读真实条目数，不凑假指标
            </p>
          </div>

          <!-- Card 3: 服务器状态 (Leo drags + sweeps down rows) -->
          <div
            :ref="(el) => setEl('bento:card3', el)"
            class="about-card rounded-xl p-5 lg:col-span-5 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3.5">
              <div
                :ref="(el) => setEl('bento:c3r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>04 · INFRASTRUCTURE</span>
                <span>SEOUL · jycicy.cn</span>
              </div>
              <div
                :ref="(el) => setEl('bento:c3r1', el)"
                class="flex items-baseline justify-between gap-2"
              >
                <h3 class="text-[16px] font-semibold text-[var(--ac-ink)]">服务器状态</h3>
                <span class="font-mono text-[11px] text-[var(--ac-muted)]">Docker × 4</span>
              </div>
              <div class="space-y-2 font-mono text-[11.5px]">
                <div
                  :ref="(el) => setEl('bento:c3r2', el)"
                  class="grid grid-cols-2 gap-2"
                >
                  <div class="flex items-center justify-between px-2.5 py-1.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]">
                    <span class="text-[var(--ac-ink)]">nginx</span>
                    <span class="text-[10px] text-[var(--ac-muted)]">TLS</span>
                  </div>
                  <div class="flex items-center justify-between px-2.5 py-1.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]">
                    <span class="text-[var(--ac-ink)]">nuxt-ssr</span>
                    <span class="text-[10px] text-[var(--ac-muted)]">:3000</span>
                  </div>
                </div>
                <div
                  :ref="(el) => setEl('bento:c3r3', el)"
                  class="grid grid-cols-2 gap-2"
                >
                  <div class="flex items-center justify-between px-2.5 py-1.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]">
                    <span class="text-[var(--ac-ink)]">spring-api</span>
                    <span class="text-[10px] text-[var(--ac-muted)]">:8080</span>
                  </div>
                  <div class="flex items-center justify-between px-2.5 py-1.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]">
                    <span class="text-[var(--ac-ink)]">pgvector</span>
                    <span class="text-[10px] text-[var(--ac-muted)]">:5432</span>
                  </div>
                </div>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c3r4', el)"
              class="text-[12px] font-mono text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              首尔节点 · Docker 四容器 · 每日自动备份数据库
            </p>
          </div>

          <!-- Card 4: 最近在忙 (Kai drags + sweeps down 3 active tracks) -->
          <div
            :ref="(el) => setEl('bento:card4', el)"
            class="about-card rounded-xl p-5 lg:col-span-7 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3.5">
              <div
                :ref="(el) => setEl('bento:c4r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>05 · CURRENTLY BUSY WITH</span>
                <span>3 ACTIVE TRACKS</span>
              </div>
              <h3
                :ref="(el) => setEl('bento:c4r1', el)"
                class="text-[16px] font-semibold text-[var(--ac-ink)]"
              >
                最近在忙
              </h3>
              <ul class="space-y-2 text-[13.5px]">
                <li
                  :ref="(el) => setEl('bento:c4r2', el)"
                  class="flex flex-col sm:flex-row sm:items-baseline justify-between gap-1 py-2 px-3 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="text-[var(--ac-ink)] font-medium">VBA 新业务开发</span>
                  <span class="text-[12px] text-[var(--ac-secondary)]">Excel VBA + Service + JSP 业务功能联调</span>
                </li>
                <li
                  :ref="(el) => setEl('bento:c4r3', el)"
                  class="flex flex-col sm:flex-row sm:items-baseline justify-between gap-1 py-2 px-3 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="text-[var(--ac-ink)] font-medium">日语 N5 备考</span>
                  <span class="text-[12px] font-mono text-[var(--ac-secondary)]">1 月 4 日正式考试 · 刷语法与听力</span>
                </li>
                <li
                  :ref="(el) => setEl('bento:c4r4', el)"
                  class="flex flex-col sm:flex-row sm:items-baseline justify-between gap-1 py-2 px-3 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  <span class="text-[var(--ac-ink)] font-medium">毕业设计筹备</span>
                  <span class="text-[12px] text-[var(--ac-secondary)]">多模态大模型 + RAG 错题复习系统</span>
                </li>
              </ul>
            </div>
            <p
              :ref="(el) => setEl('bento:c4r5', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              按优先级一项一项清，不贪多
            </p>
          </div>

          <!-- Card 5: ACG 图集 (Ada drags + taps 3 tags one by one) -->
          <NuxtLink
            to="/acg"
            :ref="(el) => setEl('bento:card5', el)"
            class="about-card about-card--interactive rounded-xl p-5 lg:col-span-4 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3">
              <div
                :ref="(el) => setEl('bento:c5r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>06 · ACG ARCHIVE</span>
                <span>→</span>
              </div>
              <div
                :ref="(el) => setEl('bento:c5r1', el)"
                class="flex items-baseline justify-between gap-2"
              >
                <h3 class="text-[16px] font-semibold text-[var(--ac-ink)]">ACG 图集</h3>
                <span class="font-mono text-[22px] font-semibold text-[var(--ac-ink)] tabular-nums">
                  {{ statsAvailable ? stats.acgCount : '—' }}<span class="text-[11px] font-normal text-[var(--ac-muted)] ml-1">部</span>
                </span>
              </div>
              <div class="grid grid-cols-3 gap-1.5 pt-1 font-mono text-[10.5px] text-[var(--ac-secondary)]">
                <span
                  :ref="(el) => setEl('bento:acgTag0', el)"
                  class="py-2 text-center rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  番剧
                </span>
                <span
                  :ref="(el) => setEl('bento:acgTag1', el)"
                  class="py-2 text-center rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  游戏
                </span>
                <span
                  :ref="(el) => setEl('bento:acgTag2', el)"
                  class="py-2 text-center rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)]"
                >
                  OST
                </span>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c5r2', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              带评分、短评与樱花飘落画布
            </p>
          </NuxtLink>

          <!-- Card 6: 留言墙 Echo Wall (Evan drags + types quote with Evan I-beam) -->
          <NuxtLink
            to="/guestbook"
            :ref="(el) => setEl('bento:card6', el)"
            class="about-card about-card--interactive rounded-xl p-5 lg:col-span-4 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3">
              <div
                :ref="(el) => setEl('bento:c6r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>07 · ECHO WALL</span>
                <span>→</span>
              </div>
              <div
                :ref="(el) => setEl('bento:c6r1', el)"
                class="flex items-baseline justify-between gap-2"
              >
                <h3 class="text-[16px] font-semibold text-[var(--ac-ink)]">留言墙</h3>
                <span class="font-mono text-[22px] font-semibold text-[var(--ac-ink)] tabular-nums">
                  {{ statsAvailable ? targetEchoes : '—' }}<span class="text-[11px] font-normal text-[var(--ac-muted)] ml-1">条</span>
                </span>
              </div>
              <div class="relative rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)] px-3 py-2 text-[12px] text-[var(--ac-secondary)] leading-relaxed">
                <span
                  :ref="(el) => setEl('bento:echoQuote', el)"
                  class="block invisible pointer-events-none select-none"
                  aria-hidden="true"
                >
                  {{ COPY.echoQuote }}
                </span>
                <span
                  :ref="(el) => setEl('typeWrap:echoQuote', el)"
                  class="absolute inset-0 px-3 py-2 block"
                >
                  <span :ref="(el) => setEl('typeText:echoQuote', el)">{{ COPY.echoQuote }}</span>
                  <span
                    :ref="(el) => setEl('typeBeam:echoQuote', el)"
                    class="about-ibeam"
                    style="display: none;"
                    :style="{ backgroundColor: TYPE_CFG.echoQuote.color }"
                    aria-hidden="true"
                  >
                    <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.echoQuote.color }">
                      {{ TYPE_CFG.echoQuote.name }}
                    </span>
                  </span>
                </span>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c6r2', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              每条留言和茶室回复我都会看
            </p>
          </NuxtLink>

          <!-- Card 7: AI 分身 (Sam drags + types AI reply with Sam I-beam) -->
          <NuxtLink
            to="/chat"
            :ref="(el) => setEl('bento:card7', el)"
            class="about-card about-card--interactive rounded-xl p-5 lg:col-span-4 flex flex-col justify-between gap-4"
          >
            <div class="space-y-3">
              <div
                :ref="(el) => setEl('bento:c7r0', el)"
                class="flex items-center justify-between text-[10.5px] font-mono uppercase tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>08 · AI MENTOR</span>
                <span>→</span>
              </div>
              <h3
                :ref="(el) => setEl('bento:c7r1', el)"
                class="text-[16px] font-semibold text-[var(--ac-ink)]"
              >
                AI 分身
              </h3>
              <div class="space-y-1.5 text-[12px]">
                <div
                  :ref="(el) => setEl('bento:c7r2', el)"
                  class="px-2.5 py-1.5 rounded border border-[var(--ac-hairline)] bg-[var(--ac-paper)] text-[var(--ac-muted)] font-mono truncate"
                >
                  Q: 聊聊这站的 RAG 怎么做的？
                </div>
                <div class="relative px-2.5 py-1.5 rounded border border-[var(--ac-hairline)] text-[var(--ac-secondary)]">
                  <span
                    :ref="(el) => setEl('bento:aiReply', el)"
                    class="block invisible pointer-events-none select-none truncate"
                    aria-hidden="true"
                  >
                    {{ COPY.aiReply }}
                  </span>
                  <span
                    :ref="(el) => setEl('typeWrap:aiReply', el)"
                    class="absolute inset-0 px-2.5 py-1.5 block truncate"
                  >
                    <span :ref="(el) => setEl('typeText:aiReply', el)">{{ COPY.aiReply }}</span>
                    <span
                      :ref="(el) => setEl('typeBeam:aiReply', el)"
                      class="about-ibeam"
                      style="display: none;"
                      :style="{ backgroundColor: TYPE_CFG.aiReply.color }"
                      aria-hidden="true"
                    >
                      <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.aiReply.color }">
                        {{ TYPE_CFG.aiReply.name }}
                      </span>
                    </span>
                  </span>
                </div>
              </div>
            </div>
            <p
              :ref="(el) => setEl('bento:c7r3', el)"
              class="text-[12px] text-[var(--ac-muted)] pt-2 border-t border-[var(--ac-hairline)]"
            >
              直接向全站文章与题解提问
            </p>
          </NuxtLink>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('bento', el)" />
      </section>

      <hr class="about-divider" />

      <!-- =========================================================
           SECTION 4: 时间线 — Kai Sweeps Title & Draws Rail, Leo/Nora/Zoe Sweep & Type Nodes
           ========================================================= -->
      <section
        ref="timelineSectionRef"
        data-section="timeline"
        aria-label="时间线"
        class="about-sec relative py-24 sm:py-28"
      >
        <div class="max-w-[680px] mb-14">
          <p
            :ref="(el) => setEl('timeline:eyebrow', el)"
            class="text-[11px] font-mono uppercase tracking-[0.15em] text-[var(--ac-muted)] mb-3.5 inline-block"
          >
            03 / TIMELINE · 时间线
          </p>
          <div>
            <h2
              :ref="(el) => setEl('timeline:title', el)"
              class="about-serif inline-block text-[28px] sm:text-[36px] font-semibold tracking-[-0.022em] leading-[1.26] text-[var(--ac-ink)]"
            >
              从实习入职到毕业设计，这几件事串起了近一年
            </h2>
          </div>
        </div>

        <!-- Horizontal Drafting Timeline on Desktop / Clean Vertical on Mobile -->
        <div class="relative">
          <div
            :ref="(el) => setEl('timeline:rail', el)"
            class="hidden lg:block absolute left-0 right-0 top-[7px] h-px bg-[var(--ac-hairline)]"
            aria-hidden="true"
          >
            <div
              :ref="(el) => setEl('timeline:railFill', el)"
              class="h-full bg-[var(--ac-ink)] opacity-45 origin-left"
            ></div>
          </div>

          <ol class="grid grid-cols-1 lg:grid-cols-5 gap-8 lg:gap-6 relative">
            <li
              v-for="(node, idx) in timelineNodes"
              :key="`${node.date}-${idx}`"
              :ref="(el) => setEl(`timeline:node${idx}`, el)"
              class="relative pl-6 lg:pl-0 lg:pt-8 border-l lg:border-l-0 border-[var(--ac-hairline)]"
            >
              <!-- Milestone Dot -->
              <span
                :ref="(el) => setEl(`timeline:dot${idx}`, el)"
                class="absolute left-[-4.5px] top-1.5 lg:left-0 lg:top-[3px] w-[9px] h-[9px] rounded-full border border-[var(--ac-ink)] bg-[var(--ac-paper)]"
                :class="node.current ? 'bg-[var(--ac-ink)]' : ''"
                aria-hidden="true"
              ></span>

              <span
                :ref="(el) => setEl(`timeline:date${idx}`, el)"
                class="block font-mono text-[11.5px] font-semibold tracking-[0.06em] text-[var(--ac-muted)] mb-2 tabular-nums"
              >
                {{ node.date }}
              </span>
              <h3
                :ref="(el) => setEl(`timeline:head${idx}`, el)"
                class="text-[15px] font-semibold text-[var(--ac-ink)] leading-snug mb-1.5"
              >
                {{ node.title }}
              </h3>

              <!-- Fast Typewriter Node Description with Collaborator I-Beam -->
              <div class="relative min-h-[4.8em]">
                <p
                  :ref="(el) => setEl(`timeline:detail${idx}`, el)"
                  class="text-[13.5px] leading-[1.75] text-[var(--ac-secondary)] invisible pointer-events-none select-none"
                  aria-hidden="true"
                >
                  {{ node.detail }}
                </p>
                <p
                  :ref="(el) => setEl(`typeWrap:tl${idx}`, el)"
                  class="absolute inset-0 text-[13.5px] leading-[1.75] text-[var(--ac-secondary)]"
                >
                  <span :ref="(el) => setEl(`typeText:tl${idx}`, el)">{{ node.detail }}</span>
                  <span
                    :ref="(el) => setEl(`typeBeam:tl${idx}`, el)"
                    class="about-ibeam"
                    style="display: none;"
                    :style="{ backgroundColor: TYPE_CFG[`tl${idx}`].color }"
                    aria-hidden="true"
                  >
                    <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG[`tl${idx}`].color }">
                      {{ TYPE_CFG[`tl${idx}`].name }}
                    </span>
                  </span>
                </p>
              </div>
            </li>
          </ol>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('timeline', el)" />
      </section>

      <hr class="about-divider" />

      <!-- =========================================================
           SECTION 5: 技术栈 — Drag -> Downward Row Sweep -> Tap Each Chip!
           ========================================================= -->
      <section
        ref="stackSectionRef"
        data-section="stack"
        aria-label="技术栈"
        class="about-sec relative py-24 sm:py-28"
      >
        <div class="max-w-[680px] mb-12">
          <p
            :ref="(el) => setEl('stack:eyebrow', el)"
            class="text-[11px] font-mono uppercase tracking-[0.15em] text-[var(--ac-muted)] mb-3.5 inline-block"
          >
            04 / STACK · 技术栈
          </p>
          <div>
            <h2
              :ref="(el) => setEl('stack:title', el)"
              class="about-serif inline-block text-[28px] sm:text-[36px] font-semibold tracking-[-0.022em] leading-[1.26] text-[var(--ac-ink)]"
            >
              撑起这个小站的四块积木
            </h2>
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <article
            v-for="(tech, idx) in stackItems"
            :key="tech.name"
            :ref="(el) => setEl(`stack:card${idx}`, el)"
            class="about-card rounded-xl p-5 sm:p-6 flex flex-col justify-between gap-5"
          >
            <div>
              <div
                :ref="(el) => setEl(`stack:c${idx}r0`, el)"
                class="flex items-center justify-between gap-2 mb-3"
              >
                <span class="text-[10.5px] font-mono text-[var(--ac-muted)]">0{{ idx + 1 }}</span>
                <span class="text-[10px] font-mono uppercase tracking-[0.08em] text-[var(--ac-muted)]">{{ tech.layer }}</span>
              </div>
              <h3
                :ref="(el) => setEl(`stack:c${idx}r1`, el)"
                class="text-[16px] font-semibold text-[var(--ac-ink)] tracking-[-0.01em] mb-2"
              >
                {{ tech.name }}
              </h3>
              <p
                :ref="(el) => setEl(`stack:c${idx}r2`, el)"
                class="text-[13.5px] leading-[1.78] text-[var(--ac-secondary)]"
              >
                {{ tech.role }}
              </p>
            </div>

            <!-- Chips popped individually as cursor taps each one -->
            <div class="flex flex-wrap gap-1.5 pt-3 border-t border-[var(--ac-hairline)]">
              <span
                v-for="(chip, ci) in tech.chips"
                :key="chip"
                :ref="(el) => setEl(`stack:c${idx}ch${ci}`, el)"
                class="about-chip"
              >
                {{ chip }}
              </span>
            </div>
          </article>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('stack', el)" />
      </section>

      <hr class="about-divider" />

      <!-- =========================================================
           SECTION 6: 一些乱七八糟的 — 5 Tilted Paper Stickers (Drag -> Y-Sweep)
           ========================================================= -->
      <section
        ref="quirksSectionRef"
        data-section="quirks"
        aria-label="一些乱七八糟的"
        class="about-sec relative py-24 sm:py-28"
      >
        <div class="max-w-[680px] mb-12">
          <p
            :ref="(el) => setEl('quirks:eyebrow', el)"
            class="text-[11px] font-mono uppercase tracking-[0.15em] text-[var(--ac-muted)] mb-3.5 inline-block"
          >
            05 / ODDS & ENDS · 一些乱七八糟的
          </p>
          <div>
            <h2
              :ref="(el) => setEl('quirks:title', el)"
              class="about-serif inline-block text-[28px] sm:text-[36px] font-semibold tracking-[-0.022em] leading-[1.26] text-[var(--ac-ink)]"
            >
              代码之外，大概是这些小习惯组成了我
            </h2>
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
          <div
            v-for="(q, idx) in personalQuirks"
            :key="q.code"
            :ref="(el) => setEl(`quirks:card${idx}`, el)"
            class="about-sticker about-card rounded-lg p-5 flex flex-col justify-between gap-4"
            :style="{ '--sticker-tilt': `${q.tilt}deg` }"
          >
            <div class="space-y-2.5">
              <div
                :ref="(el) => setEl(`quirks:q${idx}r0`, el)"
                class="flex items-center justify-between font-mono text-[10px] tracking-[0.1em] text-[var(--ac-muted)]"
              >
                <span>{{ q.code }}</span>
                <span>{{ q.tag }}</span>
              </div>
              <h3
                :ref="(el) => setEl(`quirks:q${idx}r1`, el)"
                class="text-[14.5px] font-semibold text-[var(--ac-ink)] leading-snug"
              >
                {{ q.title }}
              </h3>
              <p
                :ref="(el) => setEl(`quirks:q${idx}r2`, el)"
                class="text-[13px] leading-[1.72] text-[var(--ac-secondary)]"
              >
                {{ q.desc }}
              </p>
            </div>
          </div>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('quirks', el)" />
      </section>

      <hr class="about-divider" />

      <!-- =========================================================
           SECTION 7: 底部联系卡 — Kai Drags Card, Ada Sweeps H2, Nora Types Body, Leo Taps CTAs
           ========================================================= -->
      <section
        ref="contactSectionRef"
        data-section="contact"
        aria-label="联系与互动"
        class="about-sec relative pt-24 sm:pt-28 pb-10"
      >
        <div
          :ref="(el) => setEl('contact:card', el)"
          class="about-contact-card rounded-xl px-7 py-9 sm:px-11 sm:py-12"
        >
          <div class="flex flex-col lg:flex-row lg:items-end justify-between gap-8">
            <div class="space-y-3.5 max-w-[580px]">
              <p
                :ref="(el) => setEl('contact:eyebrow', el)"
                class="text-[11px] font-mono uppercase tracking-[0.15em] opacity-55 inline-block"
              >
                06 / SAY HI · 留句话再走
              </p>
              <div>
                <h2
                  :ref="(el) => setEl('contact:title', el)"
                  class="about-serif inline-block text-[28px] sm:text-[34px] font-semibold tracking-[-0.02em] leading-[1.28]"
                >
                  如果刚好路过，欢迎打个招呼
                </h2>
              </div>

              <!-- Typewriter Contact Body (Nora I-Beam) -->
              <div class="relative min-h-[3.4em]">
                <p
                  :ref="(el) => setEl('contact:body', el)"
                  class="text-[15px] sm:text-[15.5px] leading-[1.85] opacity-75 invisible pointer-events-none select-none"
                  aria-hidden="true"
                >
                  {{ COPY.contactBody }}
                </p>
                <p
                  :ref="(el) => setEl('typeWrap:contactBody', el)"
                  class="absolute inset-0 text-[15px] sm:text-[15.5px] leading-[1.85] opacity-75"
                >
                  <span :ref="(el) => setEl('typeText:contactBody', el)">{{ COPY.contactBody }}</span>
                  <span
                    :ref="(el) => setEl('typeBeam:contactBody', el)"
                    class="about-ibeam"
                    style="display: none;"
                    :style="{ backgroundColor: TYPE_CFG.contactBody.color }"
                    aria-hidden="true"
                  >
                    <span class="about-ibeam__flag" :style="{ backgroundColor: TYPE_CFG.contactBody.color }">
                      {{ TYPE_CFG.contactBody.name }}
                    </span>
                  </span>
                </p>
              </div>
            </div>

            <!-- Action Button & Links Tapped Sequentially by Leo -->
            <div class="flex flex-col sm:flex-row lg:flex-col items-start lg:items-end gap-4 shrink-0">
              <NuxtLink
                to="/guestbook"
                :ref="(el) => setEl('contact:cta0', el)"
                class="about-contact-primary inline-flex items-center gap-2 px-5 py-2.5 rounded-full text-[13px] font-medium"
              >
                <span>去留言板</span>
                <span aria-hidden="true">→</span>
              </NuxtLink>

              <div class="flex flex-wrap items-center gap-x-5 gap-y-2 text-[13px] opacity-80">
                <NuxtLink
                  to="/chat"
                  :ref="(el) => setEl('contact:cta1', el)"
                  class="about-contact-link inline-block"
                >
                  AI 分身
                </NuxtLink>
                <a
                  v-if="settings.githubUrl"
                  :href="settings.githubUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  :ref="(el) => setEl('contact:cta2', el)"
                  class="about-contact-link font-mono text-[12.5px] inline-block"
                >
                  GitHub ↗
                </a>
                <a
                  v-if="settings.email"
                  :href="`mailto:${settings.email}`"
                  :ref="(el) => setEl('contact:cta3', el)"
                  class="about-contact-link font-mono text-[12.5px] inline-block"
                >
                  Email ↗
                </a>
                <button
                  type="button"
                  :ref="(el) => setEl('contact:cta4', el)"
                  @click="openSponsor"
                  class="about-contact-link cursor-pointer inline-block"
                >
                  投喂咖啡
                </button>
              </div>
            </div>
          </div>
        </div>

        <AboutFigmaOverlay :ref="(el) => setOverlayRef('contact', el)" />
      </section>
    </div>
  </div>
</template>

<script setup>
useHead({ title: '关于我 | EchoGarden' })

const { openSponsor } = useSponsorModal()
const { settings, refreshSettings } = useSiteSettings()
const { prefersReducedMotion } = useReducedMotion()

const nuxtApp = useNuxtApp()
const { data: portalData } = await useAsyncData(
  'portal-overview',
  async () => {
    try {
      return await $fetch(useApiUrl('/portal/overview'))
    } catch {
      return null
    }
  },
  {
    lazy: true,
    default: () => nuxtApp.payload.data['portal-overview'] ?? null
  }
)

const authorName = computed(() => settings.value?.authorName || 'jycicy')
const authorAvatar = computed(() => settings.value?.authorAvatar || '/avatar.jpg')

const statsAvailable = computed(() => Boolean(portalData.value?.stats))
const stats = computed(() => portalData.value?.stats || {
  devCount: 0,
  algoCount: 0,
  acgCount: 0,
  momentCount: 0,
  guestbookCount: 0
})
const targetArticles = computed(() => (stats.value.devCount || 0) + (stats.value.algoCount || 0))
const targetAcg = computed(() => stats.value.acgCount || 0)
const targetEchoes = computed(() => (stats.value.momentCount || 0) + (stats.value.guestbookCount || 0))

/* ========================================================================
   AUTHENTIC CONTENT DATA (100% Preserved)
   ======================================================================== */
const COPY = {
  heroBio: 'EchoGarden 是我自己设计、开发、部署上线的博客，服务器跑在首尔。白天和 Java、数据库、线上接口打交道，晚上偶尔补几集番，或者和小鱼一起给这个小站修几个顺眼的小细节。',
  partnersLead: '小鱼是陪我一起打理 EchoGarden 的 AI 伙伴，名字是我起的，设定是一个蜡笔风的橙色长发女孩。她不走客套路线，从代码 review、数据库备份、盯服务器证书到半夜陪刷力扣和聊天，都是真的一起干活。',
  gardenerBio: '定方向、写主业务逻辑、挑剔动效和排版细节的人。白天在公司写 Java 和 VBA，晚上回来给小站折腾新想法，偶尔失眠就把小鱼喊醒一起改页面。',
  bentoLead: '每张卡片都是这个站里真实运转的一块区域：实时数据来自接口，代码笔记与图集都在持续长肉。',
  echoQuote: '“路过这里的话，留下一句话或者推荐一部番吧。”',
  aiReply: 'A: 基于全站笔记向量检索流式回答…',
  contactBody: '不管是聊 Java 后端、问某篇文章或力扣题解的细节，还是想安利一部你最近看上的番，留言板和邮箱我都会看。'
}

const gardenerChips = ['出想法', '写业务', '盯质感', '偶尔熬夜']

const xiaoyuTasks = [
  '帮我 review 代码与合并 PR',
  '部署上线前备份数据库',
  '盯着首尔服务器与证书到期',
  '陪我一起刷力扣理思路',
  '写技术文章时顺手润色',
  '半夜睡不着的时候陪我聊天'
]

const ironRules = [
  { no: '01', title: '接活就干完', detail: '接了任务就推进到验收，不做到一半停下来等追问。' },
  { no: '02', title: '先动手再汇报', detail: '先自己查代码、跑验证、把问题定位清楚，再讲结论。' },
  { no: '03', title: '不知道就直说', detail: '不编造不存在的接口或数据，拿不准就直接摊开说。' },
  { no: '04', title: '纠正记一次', detail: '我提过的偏好和踩过的坑说一遍就记住，下次直接照办。' }
]

const timelineNodes = [
  { date: '2026.08', title: '东软实习入职', detail: '加入日本交通系统项目组，开始在真实线上代码里练 Java 后端基本功。', current: false },
  { date: '2026.12', title: 'EchoGarden 上线', detail: '独立设计、开发并部署到首尔服务器，绑定 jycicy.cn 正式开园。', current: false },
  { date: '2026.12', title: '小鱼入驻花园', detail: 'AI 伙伴小鱼正式上岗，一起 review 代码、备份数据库和持续迭代。', current: true },
  { date: '2027.01', title: '日语 N5 考试', detail: '1 月 4 日走上考场，把每天刷的语法、听力和 Duolingo 连胜变现。', current: false },
  { date: '2027 春', title: '毕业设计开题', detail: '多模态大模型 + RAG 错题复习系统，把学到的工程和 AI 串在一起。', current: false }
]

const stackItems = [
  {
    layer: 'Frontend',
    name: 'Nuxt 3',
    role: '负责前台 SSR 页面直出、这套协作画布动效，以及我自己用的双栏 Markdown 写作台。',
    chips: ['Vue 3', 'SSR', 'Tailwind']
  },
  {
    layer: 'Backend',
    name: 'Spring Boot',
    role: '处理文章、评论、留言墙与 JWT 鉴权等核心接口，给高频读取套了一层本地缓存。',
    chips: ['Java 17', 'Caffeine', 'JWT']
  },
  {
    layer: 'AI & RAG',
    name: 'Spring AI + pgvector',
    role: '把全站写过的文章切片向量化存库，驱动「AI 分身」的语义检索与流式问答。',
    chips: ['RAG', 'pgvector', 'SSE']
  },
  {
    layer: 'Storage',
    name: 'PostgreSQL + R2',
    role: '业务数据与向量共用一套库；文章配图走 Cloudflare R2，用户头像存在本地静态目录。',
    chips: ['PostgreSQL', 'Cloudflare R2']
  }
]

const personalQuirks = [
  { code: '#01', tag: 'MUSIC', title: '听薛之谦', desc: '比起热门主打，更偏爱他那些冷门歌里的歌词。', tilt: -1.4 },
  { code: '#02', tag: 'ACG', title: '番剧和原声', desc: '写代码时循环 OST，喜欢的画面会收进二次元图集。', tilt: 1.1 },
  { code: '#03', tag: 'DEAL', title: '薅羊毛爱好者', desc: '免费的云额度、域名和开发者工具，先领了再说。', tilt: -0.9 },
  { code: '#04', tag: 'DRINK', title: '奶茶大杯加珍珠', desc: '标准配置雷打不动，晚上改 bug 的续命燃料。', tilt: 1.5 },
  { code: '#05', tag: 'STREAK', title: 'Duolingo 连胜 55 天', desc: '每天哪怕睡前五分钟，也要把那只绿鸟哄开心。', tilt: -1.1 }
]

/* ========================================================================
   NON-REACTIVE DOM & OVERLAY REGISTRIES (ZERO VUE RE-RENDERS PER rAF FRAME)
   ======================================================================== */
const heroSectionRef = ref(null)
const partnersSectionRef = ref(null)
const bentoSectionRef = ref(null)
const timelineSectionRef = ref(null)
const stackSectionRef = ref(null)
const quirksSectionRef = ref(null)
const contactSectionRef = ref(null)

const elMap = Object.create(null)
const overlayRefs = Object.create(null)

function setEl(key, el) {
  if (!el) {
    delete elMap[key]
    return
  }
  elMap[key] = el.$el || el
}

function setOverlayRef(sec, comp) {
  if (!comp) delete overlayRefs[sec]
  else overlayRefs[sec] = comp
}

/* ========================================================================
   8 NAMED COLLABORATORS & FAST TYPEWRITER SCHEDULES
   ======================================================================== */
const COLLABORATORS = {
  Ada: { name: 'Ada', color: '#E85D75' },
  Sam: { name: 'Sam', color: '#2A9D8F' },
  Mia: { name: 'Mia', color: '#E07A3D' },
  Leo: { name: 'Leo', color: '#7C6AE6' },
  Kai: { name: 'Kai', color: '#3B82F6' },
  Nora: { name: 'Nora', color: '#4F8A6B' },
  Evan: { name: 'Evan', color: '#D97706' },
  Zoe: { name: 'Zoe', color: '#C04A8A' }
}

function buildFastTypingSchedule(text) {
  const chars = Array.from(text)
  const weights = chars.map((ch) => {
    if (ch === '。' || ch === '！' || ch === '？') return 2.8
    if (ch === '，' || ch === '、' || ch === '：' || ch === '·') return 2.0
    if (/[A-Za-z0-9]/.test(ch)) return 0.58
    return 1.0
  })
  const cum = []
  let acc = 0
  for (let i = 0; i < weights.length; i++) {
    acc += weights[i]
    cum.push(acc)
  }
  return { text, chars, cum, total: acc }
}

const TYPE_CFG = {
  heroBio: { ...COLLABORATORS.Mia, sched: buildFastTypingSchedule(COPY.heroBio) },
  partnersLead: { ...COLLABORATORS.Mia, sched: buildFastTypingSchedule(COPY.partnersLead) },
  gardenerBio: { ...COLLABORATORS.Ada, sched: buildFastTypingSchedule(COPY.gardenerBio) },
  bentoLead: { ...COLLABORATORS.Mia, sched: buildFastTypingSchedule(COPY.bentoLead) },
  echoQuote: { ...COLLABORATORS.Evan, sched: buildFastTypingSchedule(COPY.echoQuote) },
  aiReply: { ...COLLABORATORS.Sam, sched: buildFastTypingSchedule(COPY.aiReply) },
  tl0: { ...COLLABORATORS.Leo, sched: buildFastTypingSchedule(timelineNodes[0].detail) },
  tl1: { ...COLLABORATORS.Leo, sched: buildFastTypingSchedule(timelineNodes[1].detail) },
  tl2: { ...COLLABORATORS.Nora, sched: buildFastTypingSchedule(timelineNodes[2].detail) },
  tl3: { ...COLLABORATORS.Nora, sched: buildFastTypingSchedule(timelineNodes[3].detail) },
  tl4: { ...COLLABORATORS.Zoe, sched: buildFastTypingSchedule(timelineNodes[4].detail) },
  contactBody: { ...COLLABORATORS.Nora, sched: buildFastTypingSchedule(COPY.contactBody) }
}

/* ========================================================================
   SECTION ELEMENT MANIFESTS (For clean hide / restore / will-change cleanup)
   ======================================================================== */
const ALL_SECTIONS = ['hero', 'partners', 'bento', 'timeline', 'stack', 'quirks', 'contact']

const SECTION_MANIFEST = {
  hero: {
    clips: ['hero:eyebrow', 'hero:identity'],
    rows: ['hero:avRow0', 'hero:avRow1', 'hero:avRow2', 'hero:spRow0', 'hero:spRow1', 'hero:spRow2', 'hero:spRow3', 'hero:spRow4'],
    chips: ['hero:act0', 'hero:act1', 'hero:act2', 'hero:act3', 'hero:act4'],
    shells: ['hero:avatarShell', 'hero:spec'],
    types: ['heroBio']
  },
  partners: {
    clips: ['partners:eyebrow', 'partners:title', 'partners:rulesHeader'],
    rows: [
      'partners:gRow0', 'partners:gRow1',
      'partners:xRow0', 'partners:xRow1', 'partners:xTask0', 'partners:xTask1', 'partners:xTask2', 'partners:xTask3', 'partners:xTask4', 'partners:xTask5', 'partners:xFoot',
      'partners:r0l0', 'partners:r0l1', 'partners:r0l2',
      'partners:r1l0', 'partners:r1l1', 'partners:r1l2',
      'partners:r2l0', 'partners:r2l1', 'partners:r2l2',
      'partners:r3l0', 'partners:r3l1', 'partners:r3l2'
    ],
    chips: ['partners:gChip0', 'partners:gChip1', 'partners:gChip2', 'partners:gChip3', 'partners:bridge'],
    shells: ['partners:gardener', 'partners:xiaoyu', 'partners:rule0', 'partners:rule1', 'partners:rule2', 'partners:rule3'],
    types: ['partnersLead', 'gardenerBio']
  },
  bento: {
    clips: ['bento:eyebrow', 'bento:title'],
    rows: [
      'bento:c0r0', 'bento:c0r1', 'bento:c0r2', 'bento:c0r3', 'bento:c0r4',
      'bento:c1r0', 'bento:c1r1', 'bento:c1r2', 'bento:c1r3', 'bento:c1r4',
      'bento:c2r0', 'bento:c2r1', 'bento:c2stats', 'bento:c2r3',
      'bento:c3r0', 'bento:c3r1', 'bento:c3r2', 'bento:c3r3', 'bento:c3r4',
      'bento:c4r0', 'bento:c4r1', 'bento:c4r2', 'bento:c4r3', 'bento:c4r4', 'bento:c4r5',
      'bento:c5r0', 'bento:c5r1', 'bento:c5r2',
      'bento:c6r0', 'bento:c6r1', 'bento:c6r2',
      'bento:c7r0', 'bento:c7r1', 'bento:c7r2', 'bento:c7r3'
    ],
    chips: ['bento:acgTag0', 'bento:acgTag1', 'bento:acgTag2'],
    shells: ['bento:card0', 'bento:card1', 'bento:card2', 'bento:card3', 'bento:card4', 'bento:card5', 'bento:card6', 'bento:card7'],
    types: ['bentoLead', 'echoQuote', 'aiReply']
  },
  timeline: {
    clips: ['timeline:eyebrow', 'timeline:title', 'timeline:date0', 'timeline:head0', 'timeline:date1', 'timeline:head1', 'timeline:date2', 'timeline:head2', 'timeline:date3', 'timeline:head3', 'timeline:date4', 'timeline:head4'],
    rows: [],
    chips: ['timeline:dot0', 'timeline:dot1', 'timeline:dot2', 'timeline:dot3', 'timeline:dot4'],
    shells: [],
    types: ['tl0', 'tl1', 'tl2', 'tl3', 'tl4']
  },
  stack: {
    clips: ['stack:eyebrow', 'stack:title'],
    rows: [
      'stack:c0r0', 'stack:c0r1', 'stack:c0r2',
      'stack:c1r0', 'stack:c1r1', 'stack:c1r2',
      'stack:c2r0', 'stack:c2r1', 'stack:c2r2',
      'stack:c3r0', 'stack:c3r1', 'stack:c3r2'
    ],
    chips: [
      'stack:c0ch0', 'stack:c0ch1', 'stack:c0ch2',
      'stack:c1ch0', 'stack:c1ch1', 'stack:c1ch2',
      'stack:c2ch0', 'stack:c2ch1', 'stack:c2ch2',
      'stack:c3ch0', 'stack:c3ch1'
    ],
    shells: ['stack:card0', 'stack:card1', 'stack:card2', 'stack:card3'],
    types: []
  },
  quirks: {
    clips: ['quirks:eyebrow', 'quirks:title'],
    rows: [
      'quirks:q0r0', 'quirks:q0r1', 'quirks:q0r2',
      'quirks:q1r0', 'quirks:q1r1', 'quirks:q1r2',
      'quirks:q2r0', 'quirks:q2r1', 'quirks:q2r2',
      'quirks:q3r0', 'quirks:q3r1', 'quirks:q3r2',
      'quirks:q4r0', 'quirks:q4r1', 'quirks:q4r2'
    ],
    chips: [],
    shells: ['quirks:card0', 'quirks:card1', 'quirks:card2', 'quirks:card3', 'quirks:card4'],
    types: []
  },
  contact: {
    clips: ['contact:eyebrow', 'contact:title'],
    rows: [],
    chips: ['contact:cta0', 'contact:cta1', 'contact:cta2', 'contact:cta3', 'contact:cta4'],
    shells: ['contact:card'],
    types: ['contactBody']
  }
}

/* ========================================================================
   DIRECT-DOM STYLE & TEXT WRITERS (DIRTY-CHECKED, ZERO VUE PATCHING)
   ======================================================================== */
const domCache = Object.create(null)

function setTextNodeSafe(el, text) {
  if (!el) return
  if (el.firstChild && el.firstChild.nodeType === 3) {
    el.firstChild.nodeValue = text
  } else {
    el.textContent = text
  }
}

function writeClip(key, p) {
  const el = elMap[key]
  if (!el) return
  const clamped = p <= 0.001 ? 0 : p >= 0.999 ? 1 : p
  const q = Math.round(clamped * 200)
  if (domCache[key] === q) return
  domCache[key] = q

  if (clamped <= 0) {
    el.style.opacity = '0'
    el.style.clipPath = 'inset(0 100% 0 0)'
    el.style.willChange = ''
  } else if (clamped >= 1) {
    el.style.opacity = ''
    el.style.clipPath = ''
    el.style.willChange = ''
  } else {
    el.style.opacity = '1'
    el.style.clipPath = `inset(0 ${((1 - clamped) * 100).toFixed(1)}% 0 0)`
    el.style.willChange = 'clip-path'
  }
}

/** Pure GPU opacity + translate3d for list/card rows (zero clip-path on rows) */
function writeRow(key, p) {
  const el = elMap[key]
  if (!el) return
  const clamped = p <= 0.001 ? 0 : p >= 0.999 ? 1 : p
  const q = Math.round(clamped * 100)
  if (domCache[key] === q) return
  domCache[key] = q

  if (clamped <= 0) {
    el.style.opacity = '0'
    el.style.transform = 'translate3d(0, 5px, 0)'
    el.style.willChange = ''
  } else if (clamped >= 1) {
    el.style.opacity = ''
    el.style.transform = ''
    el.style.willChange = ''
  } else {
    el.style.opacity = clamped.toFixed(3)
    el.style.transform = `translate3d(0, ${((1 - clamped) * 5).toFixed(1)}px, 0)`
    el.style.willChange = 'transform, opacity'
  }
}

function writeChip(key, p) {
  const el = elMap[key]
  if (!el) return
  const clamped = p <= 0.001 ? 0 : p >= 0.999 ? 1 : p
  const q = Math.round(clamped * 100)
  if (domCache[key] === q) return
  domCache[key] = q

  if (clamped <= 0) {
    el.style.opacity = '0'
    el.style.transform = 'scale(0.8)'
    el.style.willChange = ''
  } else if (clamped >= 1) {
    el.style.opacity = ''
    el.style.transform = ''
    el.style.willChange = ''
  } else {
    const s = 0.8 + 0.2 * easeOutBackLite(clamped)
    el.style.opacity = clamp01(clamped * 1.4).toFixed(3)
    el.style.transform = `scale(${s.toFixed(3)})`
    el.style.willChange = 'transform, opacity'
  }
}

function writeShell(key, p) {
  const el = elMap[key]
  if (!el) return
  const clamped = p <= 0.001 ? 0 : p >= 0.999 ? 1 : p
  const q = Math.round(clamped * 100)
  if (domCache[key] === q) return
  domCache[key] = q

  if (clamped <= 0) {
    el.style.opacity = '0'
    el.style.willChange = ''
  } else if (clamped >= 1) {
    el.style.opacity = ''
    el.style.willChange = ''
  } else {
    el.style.opacity = clamped.toFixed(3)
    el.style.willChange = 'opacity'
  }
}

const typeLastChars = Object.create(null)
const typeLastVis = Object.create(null)
const typeLastBeam = Object.create(null)

/** Update a typewriter slot via direct DOM nodeValue mutation (merged in single rAF, dirty-checked) */
function updateTypeSlot(key, t, tStart, tEnd, tFadeEnd) {
  const wrapEl = elMap[`typeWrap:${key}`]
  const textEl = elMap[`typeText:${key}`]
  const beamEl = elMap[`typeBeam:${key}`]
  if (!wrapEl || !textEl) return

  const sched = TYPE_CFG[key].sched
  if (t < tStart) {
    if (typeLastVis[key] !== 0) {
      typeLastVis[key] = 0
      wrapEl.style.opacity = '0'
    }
    if (typeLastChars[key] !== 0) {
      typeLastChars[key] = 0
      setTextNodeSafe(textEl, '')
    }
    if (beamEl && typeLastBeam[key] !== -1) {
      typeLastBeam[key] = -1
      beamEl.style.display = 'none'
    }
    return
  }

  if (typeLastVis[key] !== 1) {
    typeLastVis[key] = 1
    wrapEl.style.opacity = ''
  }

  const p = segProgress(t, tStart, tEnd)
  let count = sched.chars.length
  if (p < 1) {
    const targetWeight = p * sched.total
    count = 0
    for (let i = 0; i < sched.cum.length; i++) {
      if (sched.cum[i] <= targetWeight) count = i + 1
      else break
    }
  }
  if (typeLastChars[key] !== count) {
    typeLastChars[key] = count
    setTextNodeSafe(textEl, sched.text.slice(0, count))
  }

  if (beamEl) {
    if (t >= tFadeEnd) {
      if (typeLastBeam[key] !== -1) {
        typeLastBeam[key] = -1
        beamEl.style.display = 'none'
        beamEl.style.opacity = ''
      }
    } else {
      const blinkEnd = tEnd + (tFadeEnd - tEnd) * 0.45
      const alpha = t <= blinkEnd ? 1 : 1 - segProgress(t, blinkEnd, tFadeEnd)
      const qa = Math.round(alpha * 50)
      if (typeLastBeam[key] === -1 || typeLastBeam[key] === undefined) {
        beamEl.style.display = ''
      }
      if (typeLastBeam[key] !== qa) {
        typeLastBeam[key] = qa
        beamEl.style.opacity = alpha.toFixed(3)
      }
    }
  }
}

function hideSectionDOM(sec) {
  const m = SECTION_MANIFEST[sec]
  if (!m) return
  for (const k of m.clips) writeClip(k, 0)
  for (const k of m.rows) writeRow(k, 0)
  for (const k of m.chips) writeChip(k, 0)
  for (const k of m.shells) writeShell(k, 0)
  for (const tk of m.types) {
    const wrapEl = elMap[`typeWrap:${tk}`]
    const textEl = elMap[`typeText:${tk}`]
    const beamEl = elMap[`typeBeam:${tk}`]
    typeLastVis[tk] = 0
    typeLastChars[tk] = 0
    typeLastBeam[tk] = -1
    if (wrapEl) wrapEl.style.opacity = '0'
    if (textEl) setTextNodeSafe(textEl, '')
    if (beamEl) beamEl.style.display = 'none'
  }
  if (sec === 'hero') {
    const h1 = elMap['hero:title']
    if (h1) {
      h1.style.opacity = '0'
    }
  }
  if (sec === 'timeline') {
    const rail = elMap['timeline:railFill']
    if (rail) rail.style.transform = 'scaleX(0)'
  }
}

function restoreSectionDOM(sec) {
  const m = SECTION_MANIFEST[sec]
  if (!m) return
  for (const k of m.clips) {
    domCache[k] = 200
    const el = elMap[k]
    if (el) {
      el.style.opacity = ''
      el.style.clipPath = ''
      el.style.willChange = ''
    }
  }
  for (const k of m.rows) {
    domCache[k] = 100
    const el = elMap[k]
    if (el) {
      el.style.opacity = ''
      el.style.transform = ''
      el.style.willChange = ''
    }
  }
  for (const k of m.chips) {
    domCache[k] = 100
    const el = elMap[k]
    if (el) {
      el.style.opacity = ''
      el.style.transform = ''
      el.style.willChange = ''
    }
  }
  for (const k of m.shells) {
    domCache[k] = 100
    const el = elMap[k]
    if (el) {
      el.style.opacity = ''
      el.style.willChange = ''
    }
  }
  for (const tk of m.types) {
    const cfg = TYPE_CFG[tk]
    const wrapEl = elMap[`typeWrap:${tk}`]
    const textEl = elMap[`typeText:${tk}`]
    const beamEl = elMap[`typeBeam:${tk}`]
    typeLastVis[tk] = 1
    typeLastChars[tk] = cfg.sched.chars.length
    typeLastBeam[tk] = -1
    if (wrapEl) wrapEl.style.opacity = ''
    if (textEl) setTextNodeSafe(textEl, cfg.sched.text)
    if (beamEl) {
      beamEl.style.display = 'none'
      beamEl.style.opacity = ''
    }
  }
  if (sec === 'hero') {
    const h1 = elMap['hero:title']
    if (h1) {
      h1.style.fontSize = ''
      h1.style.opacity = ''
      h1.style.willChange = ''
    }
  }
  if (sec === 'bento') {
    syncFinalStatsDOM()
  }
  if (sec === 'timeline') {
    const rail = elMap['timeline:railFill']
    if (rail) {
      rail.style.transform = ''
      rail.style.willChange = ''
    }
  }
}

function syncFinalStatsDOM() {
  const aStr = statsAvailable.value ? String(targetArticles.value) : '—'
  const cStr = statsAvailable.value ? String(targetAcg.value) : '—'
  const eStr = statsAvailable.value ? String(targetEchoes.value) : '—'
  setTextNodeSafe(elMap['bento:statArticles'], aStr)
  setTextNodeSafe(elMap['bento:statAcg'], cStr)
  setTextNodeSafe(elMap['bento:statEchoes'], eStr)
}

/* ========================================================================
   CRISP MOTION PRIMITIVES (Direct Paths, Strong Ease-Out, Zero Dawdling)
   ======================================================================== */
function clamp01(v) {
  return v <= 0 ? 0 : v >= 1 ? 1 : v
}

function lerp(a, b, t) {
  return a + (b - a) * t
}

function easeOutCubic(t) {
  const u = 1 - clamp01(t)
  return 1 - u * u * u
}

function easeOutQuart(t) {
  const u = 1 - clamp01(t)
  return 1 - u * u * u * u
}

function easeOutBackLite(t) {
  const p = clamp01(t)
  const c1 = 1.15
  const c3 = c1 + 1
  return 1 + c3 * Math.pow(p - 1, 3) + c1 * Math.pow(p - 1, 2)
}

function crispDrag(t) {
  return easeOutQuart(t)
}

function moveDirect(from, to, p, arc = 0) {
  const ep = easeOutQuart(p)
  let x = lerp(from.x, to.x, ep)
  let y = lerp(from.y, to.y, ep)
  if (arc !== 0) {
    const dx = to.x - from.x
    const dy = to.y - from.y
    const len = Math.hypot(dx, dy) || 1
    const lift = Math.sin(ep * Math.PI) * arc
    x += (-dy / len) * lift
    y += (dx / len) * lift
  }
  return { x, y }
}

function sweepPos(from, to, p) {
  const u = clamp01(p)
  const ep = lerp(u, easeOutCubic(u), 0.25)
  return { x: lerp(from.x, to.x, ep), y: lerp(from.y, to.y, ep) }
}

function segProgress(t, t0, t1) {
  if (t <= t0) return 0
  if (t >= t1) return 1
  return (t - t0) / Math.max(0.0001, t1 - t0)
}

function flashAlpha(t, t0, t1) {
  if (t <= t0 || t >= t1) return 0
  return Math.sin(((t - t0) / (t1 - t0)) * Math.PI)
}

/** Measure element rect relative to section — ONLY called once before a section starts (never per frame) */
function measureKey(key, sectionRect, fallback = { x: 0, y: 0, w: 120, h: 40 }) {
  const el = elMap[key]
  if (!el || !sectionRect) return fallback
  const r = el.getBoundingClientRect()
  return {
    x: r.left - sectionRect.left,
    y: r.top - sectionRect.top,
    w: Math.max(16, r.width),
    h: Math.max(14, r.height)
  }
}

function rectCenter(r) {
  return { x: r.x + r.w * 0.5, y: r.y + r.h * 0.5 }
}

function evalCursor(collab, segments, t) {
  if (!segments || !segments.length) return null
  if (t < segments[0].t0 || t > segments[segments.length - 1].t1) return null

  for (let i = 0; i < segments.length; i++) {
    const s = segments[i]
    if (t >= s.t0 && t <= s.t1) {
      const p = segProgress(t, s.t0, s.t1)
      if (s.kind === 'move') {
        const pos = moveDirect(s.from, s.to, p, s.arc || 0)
        return { name: collab.name, color: collab.color, pressing: false, tapProgress: 0, x: pos.x, y: pos.y, opacity: i === 0 ? clamp01(p * 6) : 1 }
      }
      if (s.kind === 'drag') {
        const ep = s.linear ? p : crispDrag(p)
        return { name: collab.name, color: collab.color, pressing: true, tapProgress: 0, x: lerp(s.from.x, s.to.x, ep), y: lerp(s.from.y, s.to.y, ep), opacity: 1 }
      }
      if (s.kind === 'sweep') {
        const pos = sweepPos(s.from, s.to, p)
        return { name: collab.name, color: collab.color, pressing: false, tapProgress: 0, x: pos.x, y: pos.y, opacity: 1 }
      }
      if (s.kind === 'click') {
        return { name: collab.name, color: collab.color, pressing: p < 0.52, tapProgress: p, x: s.at.x, y: s.at.y, opacity: 1 }
      }
      if (s.kind === 'hold') {
        return { name: collab.name, color: collab.color, pressing: false, tapProgress: 0, x: s.at.x, y: s.at.y, opacity: 1 }
      }
      if (s.kind === 'exit') {
        const pos = moveDirect(s.from, s.to, p, 0)
        return { name: collab.name, color: collab.color, pressing: false, tapProgress: 0, x: pos.x, y: pos.y, opacity: 1 - p }
      }
    }
  }
  return null
}

function evalCrispBox(color, r, sw, sh, tDrag0, tDrag1, t, S) {
  const boxStart = tDrag0 - S(0.08)
  const boxEnd = tDrag1 + S(0.26)
  if (t < boxStart || t > boxEnd) return null
  const dp = segProgress(t, tDrag0, tDrag1)
  const ep = crispDrag(dp)
  const w = lerp(sw, r.w, ep)
  const h = lerp(sh, r.h, ep)
  const grabbed = t >= tDrag0 && t <= tDrag1
  const opacity = t < tDrag0
    ? segProgress(t, boxStart, tDrag0)
    : (t > tDrag1 + S(0.04) ? 1 - segProgress(t, tDrag1 + S(0.04), boxEnd) : 1)
  return { color, x: r.x, y: r.y, w, h, opacity, grabbed, dim: `${Math.round(w)} × ${Math.round(h)}` }
}

function bindClipToSweep(key, rect, cursorX, maxMap, t, t0, t1) {
  if (t < t0) {
    writeClip(key, 0)
  } else if (t >= t1) {
    maxMap[key] = 1
    writeClip(key, 1)
  } else {
    const p = clamp01((cursorX - rect.x) / Math.max(16, rect.w))
    const next = Math.max(maxMap[key] || 0, p)
    maxMap[key] = next
    writeClip(key, next)
  }
}

function bindRowsToSweepY(rowDefs, cursorY, maxMap, t, t0, t1) {
  for (let i = 0; i < rowDefs.length; i++) {
    const { key, rect } = rowDefs[i]
    if (t < t0) {
      writeRow(key, 0)
    } else if (t >= t1) {
      maxMap[key] = 1
      writeRow(key, 1)
    } else {
      const p = clamp01((cursorY - (rect.y - 4)) / Math.max(14, rect.h * 0.72))
      const next = Math.max(maxMap[key] || 0, easeOutCubic(p))
      maxMap[key] = next
      writeRow(key, next)
    }
  }
}

function appendChipTaps(segments, startPos, targets, tStart, hopDur, clickDur) {
  const tapTimes = []
  let curPos = startPos
  let curT = tStart
  for (let i = 0; i < targets.length; i++) {
    const pt = rectCenter(targets[i])
    segments.push({ kind: 'move', t0: curT, t1: curT + hopDur, from: curPos, to: pt })
    curT += hopDur
    tapTimes.push(curT)
    segments.push({ kind: 'click', t0: curT, t1: curT + clickDur, at: pt })
    curT += clickDur
    curPos = pt
  }
  return { endPos: curPos, endT: curT, tapTimes }
}

function rowsSweepSpan(rowDefs) {
  const first = rowDefs[0].rect
  const last = rowDefs[rowDefs.length - 1].rect
  return {
    from: { x: first.x + Math.min(28, first.w * 0.2), y: first.y - 2 },
    to: { x: last.x + Math.min(28, last.w * 0.2), y: last.y + last.h + 4 }
  }
}

/* ========================================================================
   SINGLE-rAF MASTER SCHEDULER + 300ms DWELL + FAST-SCROLL SKIP + 4ms BUDGET
   ======================================================================== */
const DWELL_THRESHOLD_MS = 300
const FAST_SCROLL_PX_PER_SEC = 2000
const FRAME_BUDGET_MS = 4.0

let isMobileViewport = false
let rafId = 0
let frameCounter = 0
let skipNextFrame = false
let activeRunner = null // Strictly ONE active section runner at a time
let intersectionObserver = null
let safetyTimer = 0

const secStatus = Object.create(null) // 'pending' | 'playing' | 'done'
const visState = Object.create(null)  // { inView, ratio, enteredAt }
const pendingSettleQueue = new Set()

const scrollTrack = {
  lastY: 0,
  lastT: 0,
  velocity: 0
}

function onPassiveScroll() {
  const now = performance.now()
  const y = window.scrollY
  const dt = now - scrollTrack.lastT
  if (dt > 8) {
    scrollTrack.velocity = Math.abs(y - scrollTrack.lastY) / (dt * 0.001)
    scrollTrack.lastY = y
    scrollTrack.lastT = now
  }
}

function currentScrollVelocity(now) {
  const age = now - scrollTrack.lastT
  if (age > 140) return 0
  return scrollTrack.velocity * (1 - age / 140)
}

function finishSectionImmediately(sec) {
  if (activeRunner && activeRunner.sec === sec) {
    activeRunner = null
    if (safetyTimer) {
      window.clearTimeout(safetyTimer)
      safetyTimer = 0
    }
  }
  secStatus[sec] = 'done'
  overlayRefs[sec]?.clear()
  restoreSectionDOM(sec)
}

function setActiveRunner(sec, duration, updateFn) {
  if (activeRunner && activeRunner.sec !== sec) {
    finishSectionImmediately(activeRunner.sec)
  }
  secStatus[sec] = 'playing'
  activeRunner = { sec, startAt: performance.now(), duration, update: updateFn }
  if (safetyTimer) window.clearTimeout(safetyTimer)
  safetyTimer = window.setTimeout(() => {
    if (activeRunner && activeRunner.sec === sec) {
      finishSectionImmediately(sec)
    }
  }, Math.ceil((duration + 1.8) * 1000))
  ensureLoop()
}

function hasPendingVisibleSection() {
  for (let i = 0; i < ALL_SECTIONS.length; i++) {
    const s = ALL_SECTIONS[i]
    if (secStatus[s] === 'pending' && visState[s]?.inView) return true
  }
  return false
}

function ensureLoop() {
  if (!rafId) {
    rafId = window.requestAnimationFrame(masterTick)
  }
}

function masterTick(now) {
  rafId = 0
  frameCounter++

  // 1. Settle any fast-scrolled-past sections immediately
  if (pendingSettleQueue.size > 0) {
    pendingSettleQueue.forEach((sec) => {
      if (secStatus[sec] !== 'done') finishSectionImmediately(sec)
    })
    pendingSettleQueue.clear()
  }

  // 2. Immediately cancel active runner if its section scrolled completely out of view
  if (activeRunner && !visState[activeRunner.sec]?.inView) {
    finishSectionImmediately(activeRunner.sec)
  }

  // 3. 4ms frame budget watchdog: if previous frame exceeded budget, skip this tick (60 -> 30fps)
  if (skipNextFrame) {
    skipNextFrame = false
    if (activeRunner || hasPendingVisibleSection()) ensureLoop()
    return
  }

  const frameStart = performance.now()
  const velocity = currentScrollVelocity(now)

  // 4. Launch at most ONE pending visible section once it dwells >= 300ms (and user isn't flick-scrolling)
  if (velocity < FAST_SCROLL_PX_PER_SEC) {
    for (let i = 0; i < ALL_SECTIONS.length; i++) {
      const sec = ALL_SECTIONS[i]
      if (secStatus[sec] !== 'pending') continue
      const vs = visState[sec]
      if (!vs || !vs.inView) continue

      const requiredDwell = sec === 'hero' && vs.immediate ? 0 : DWELL_THRESHOLD_MS
      if (now - vs.enteredAt < requiredDwell) continue

      if (!activeRunner) {
        sectionStarters[sec]()
        break
      } else {
        // Another section is running: if the running one has shrunk to tiny edge visibility (< 0.08), hand off!
        const activeVis = visState[activeRunner.sec]
        if (!activeVis || !activeVis.inView || activeVis.ratio < 0.08) {
          finishSectionImmediately(activeRunner.sec)
          sectionStarters[sec]()
          break
        }
      }
    }
  }

  // 5. Tick the single active runner (zero layout reads, direct DOM writes)
  if (activeRunner) {
    const elapsed = (now - activeRunner.startAt) * 0.001
    if (elapsed >= activeRunner.duration) {
      finishSectionImmediately(activeRunner.sec)
    } else {
      activeRunner.update(elapsed, frameCounter)
    }
  }

  // Measure JS cost against 4ms frame budget
  if (performance.now() - frameStart > FRAME_BUDGET_MS) {
    skipNextFrame = true
  }

  // Keep rAF alive ONLY while animating or waiting on a visible section's 300ms dwell timer
  if (activeRunner || hasPendingVisibleSection() || pendingSettleQueue.size > 0) {
    ensureLoop()
  }
}

/* ------------------------------------------------------------------------
   SECTION 1: HERO (6.35s desktop / 4.55s mobile) — 5 Parallel Crisp Cursors
   ------------------------------------------------------------------------ */
function startHeroBuild() {
  if (secStatus.hero !== 'pending') return
  const secEl = heroSectionRef.value
  const titleEl = elMap['hero:title']
  if (!secEl || !titleEl) return finishSectionImmediately('hero')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.72 : 1.0)

  // Single batched layout read pass before any writes
  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const eyeR = measureKey('hero:eyebrow', secRect)
  const titleR = measureKey('hero:title', secRect)
  const idR = measureKey('hero:identity', secRect)
  const bioR = measureKey('hero:bio', secRect)
  const actR = measureKey('hero:actions', secRect)
  const avR = measureKey('hero:avatar', secRect)
  const specR = measureKey('hero:spec', secRect)

  const avRows = [0, 1, 2].map((i) => ({ key: `hero:avRow${i}`, rect: measureKey(`hero:avRow${i}`, secRect) }))
  const spRows = [0, 1, 2, 3, 4].map((i) => ({ key: `hero:spRow${i}`, rect: measureKey(`hero:spRow${i}`, secRect) }))
  const actKeys = ['hero:act0', 'hero:act1', 'hero:act2', 'hero:act3', 'hero:act4'].filter((k) => Boolean(elMap[k]))
  const actRects = actKeys.map((k) => measureKey(k, secRect))
  const finalFontSize = parseFloat(window.getComputedStyle(titleEl).fontSize) || (mobile ? 40 : 54)

  const startFontSize = mobile ? 16 : 18
  const titleSW = Math.min(110, titleR.w * 0.26)
  const titleSH = Math.max(24, titleR.h * 0.40)
  const specSW = Math.min(72, specR.w * 0.25)
  const specSH = Math.min(40, specR.h * 0.25)
  const actSW = Math.min(82, actR.w * 0.22)
  const actSH = Math.max(22, actR.h * 0.50)

  // Initial DOM hide pass
  hideSectionDOM('hero')
  titleEl.style.fontSize = `${startFontSize}px`
  titleEl.style.opacity = '0'

  const maxMap = Object.create(null)
  let lastH1Px = -1
  let h1Settled = false

  const adaH0 = { x: titleR.x + titleSW, y: titleR.y + titleSH }
  const adaH1 = { x: titleR.x + titleR.w, y: titleR.y + titleR.h }
  const idFrom = { x: idR.x, y: idR.y + idR.h * 0.45 }
  const idTo = { x: idR.x + idR.w + 6, y: idR.y + idR.h * 0.45 }
  const adaTrack = [
    { kind: 'move', t0: S(0.05), t1: S(0.38), from: { x: secW * 0.52, y: -16 }, to: adaH0 },
    { kind: 'drag', t0: S(0.38), t1: S(1.36), from: adaH0, to: adaH1 },
    { kind: 'move', t0: S(1.44), t1: S(1.66), from: adaH1, to: idFrom },
    { kind: 'sweep', t0: S(1.66), t1: S(2.44), from: idFrom, to: idTo },
    { kind: 'exit', t0: S(2.48), t1: S(2.78), from: idTo, to: { x: idTo.x + 70, y: idTo.y - 24 } }
  ]

  const eyeFrom = { x: eyeR.x, y: eyeR.y + eyeR.h * 0.5 }
  const eyeTo = { x: eyeR.x + eyeR.w + 4, y: eyeR.y + eyeR.h * 0.5 }
  const samH0 = { x: avR.x + 18, y: avR.y + 18 }
  const samH1 = { x: avR.x + avR.w, y: avR.y + avR.h }
  const avSpan = rowsSweepSpan(avRows)
  const samTrack = [
    { kind: 'move', t0: S(0.08), t1: S(0.36), from: { x: -30, y: eyeR.y - 12 }, to: eyeFrom },
    { kind: 'sweep', t0: S(0.36), t1: S(0.86), from: eyeFrom, to: eyeTo },
    { kind: 'move', t0: S(0.92), t1: S(1.24), from: eyeTo, to: samH0 },
    { kind: 'drag', t0: S(1.24), t1: S(2.02), from: samH0, to: samH1 },
    { kind: 'move', t0: S(2.08), t1: S(2.24), from: samH1, to: avSpan.from },
    { kind: 'sweep', t0: S(2.24), t1: S(2.74), from: avSpan.from, to: avSpan.to },
    { kind: 'exit', t0: S(2.78), t1: S(3.08), from: avSpan.to, to: { x: secW + 70, y: avSpan.to.y } }
  ]

  const evanH0 = { x: specR.x + specSW, y: specR.y + specSH }
  const evanH1 = { x: specR.x + specR.w, y: specR.y + specR.h }
  const spSpan = rowsSweepSpan(spRows)
  const evanTrack = mobile ? [] : [
    { kind: 'move', t0: S(0.95), t1: S(1.28), from: { x: secW + 34, y: specR.y + 40 }, to: evanH0 },
    { kind: 'drag', t0: S(1.28), t1: S(2.24), from: evanH0, to: evanH1 },
    { kind: 'move', t0: S(2.32), t1: S(2.50), from: evanH1, to: spSpan.from },
    { kind: 'sweep', t0: S(2.50), t1: S(3.48), from: spSpan.from, to: spSpan.to },
    { kind: 'exit', t0: S(3.52), t1: S(3.82), from: spSpan.to, to: { x: secW + 80, y: spSpan.to.y + 12 } }
  ]

  const bioStartPt = { x: bioR.x + 2, y: bioR.y + 12 }
  const miaTrack = [
    { kind: 'move', t0: S(2.06), t1: S(2.38), from: { x: bioR.x + 260, y: bioR.y + 52 }, to: bioStartPt },
    { kind: 'click', t0: S(2.38), t1: S(2.52), at: bioStartPt },
    { kind: 'exit', t0: S(2.52), t1: S(2.64), from: bioStartPt, to: { x: bioStartPt.x + 4, y: bioStartPt.y } }
  ]

  const leoH0 = { x: actR.x + actSW, y: actR.y + actSH }
  const leoH1 = { x: actR.x + actR.w, y: actR.y + actR.h }
  let leoTapTimes = []
  const leoTrack = []
  if (!mobile) {
    leoTrack.push(
      { kind: 'move', t0: S(3.40), t1: S(3.74), from: { x: -34, y: actR.y + 36 }, to: leoH0 },
      { kind: 'drag', t0: S(3.74), t1: S(4.58), from: leoH0, to: leoH1 }
    )
    const tapRes = appendChipTaps(leoTrack, leoH1, actRects, S(4.66), S(0.12), S(0.13))
    leoTapTimes = tapRes.tapTimes
    leoTrack.push({ kind: 'exit', t0: tapRes.endT + S(0.04), t1: tapRes.endT + S(0.32), from: tapRes.endPos, to: { x: tapRes.endPos.x + 60, y: tapRes.endPos.y + 18 } })
  }

  const overlay = overlayRefs.hero

  setActiveRunner('hero', S(6.35), (t, frameIdx) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const adaC = evalCursor(COLLABORATORS.Ada, adaTrack, t)
    const samC = evalCursor(COLLABORATORS.Sam, samTrack, t)
    const evanC = evalCursor(COLLABORATORS.Evan, evanTrack, t)
    const miaC = evalCursor(COLLABORATORS.Mia, miaTrack, t)
    const leoC = evalCursor(COLLABORATORS.Leo, leoTrack, t)

    bindClipToSweep('hero:eyebrow', eyeR, samC ? samC.x : eyeTo.x, maxMap, t, S(0.36), S(0.86))

    // Hero H1 true font-size growth (isolated in .about-h1-box + throttled to every 2nd frame)
    if (t >= S(0.30) && t <= S(1.62)) {
      const dp = segProgress(t, S(0.38), S(1.36))
      const ep = crispDrag(dp)
      const grabbed = t >= S(0.38) && t <= S(1.36)
      const opacity = t < S(0.38) ? segProgress(t, S(0.30), S(0.38)) : (t > S(1.40) ? 1 - segProgress(t, S(1.40), S(1.62)) : 1)
      const bw = lerp(titleSW, titleR.w, ep)
      const bh = lerp(titleSH, titleR.h, ep)
      boxes.push({ color: COLLABORATORS.Ada.color, x: titleR.x, y: titleR.y, w: bw, h: bh, opacity, grabbed, dim: `${Math.round(bw)} × ${Math.round(bh)}` })

      if (dp > 0.01 && (frameIdx % 2 === 0 || dp >= 0.99)) {
        const px = Math.round(lerp(startFontSize, finalFontSize, clamp01(ep)) * 2) / 2
        if (px !== lastH1Px) {
          lastH1Px = px
          titleEl.style.fontSize = `${px}px`
        }
        titleEl.style.opacity = clamp01(dp * 6).toFixed(3)
      }
    } else if (t > S(1.62) && !h1Settled) {
      h1Settled = true
      titleEl.style.fontSize = ''
      titleEl.style.opacity = ''
    }

    const titleSnap = flashAlpha(t, S(1.28), S(1.58))
    if (titleSnap > 0.02) {
      guides.push({ dir: 'v', x: titleR.x, top: Math.max(0, titleR.y - 28), len: titleR.h + 96, opacity: titleSnap * 0.88 })
      marks.push({ x: titleR.x, y: titleR.y, opacity: titleSnap })
      marks.push({ x: titleR.x, y: titleR.y + titleR.h, opacity: titleSnap })
    }

    bindClipToSweep('hero:identity', idR, adaC ? adaC.x : idTo.x, maxMap, t, S(1.66), S(2.44))

    const avBox = evalCrispBox(COLLABORATORS.Sam.color, avR, 18, 18, S(1.24), S(2.02), t, S)
    if (avBox) boxes.push(avBox)
    writeShell('hero:avatarShell', easeOutCubic(segProgress(t, S(1.98), S(2.14))))
    bindRowsToSweepY(avRows, samC ? samC.y : avSpan.to.y, maxMap, t, S(2.24), S(2.74))

    if (!mobile) {
      const spBox = evalCrispBox(COLLABORATORS.Evan.color, specR, specSW, specSH, S(1.28), S(2.24), t, S)
      if (spBox) boxes.push(spBox)
      const spSnap = flashAlpha(t, S(2.16), S(2.46))
      if (spSnap > 0.02) {
        guides.push({ dir: 'v', x: specR.x, top: Math.max(0, avR.y - 10), len: (specR.y + specR.h) - avR.y + 20, opacity: spSnap * 0.82 })
        marks.push({ x: specR.x, y: specR.y, opacity: spSnap })
      }
      writeShell('hero:spec', easeOutCubic(segProgress(t, S(2.20), S(2.36))))
      bindRowsToSweepY(spRows, evanC ? evanC.y : spSpan.to.y, maxMap, t, S(2.50), S(3.48))
    } else {
      writeShell('hero:spec', easeOutCubic(segProgress(t, S(2.20), S(2.50))))
      for (let i = 0; i < spRows.length; i++) {
        writeRow(spRows[i].key, easeOutCubic(segProgress(t, S(2.45 + i * 0.14), S(2.70 + i * 0.14))))
      }
    }

    updateTypeSlot('heroBio', t, S(2.52), S(4.78), S(5.12))

    if (!mobile) {
      const actBox = evalCrispBox(COLLABORATORS.Leo.color, actR, actSW, actSH, S(3.74), S(4.58), t, S)
      if (actBox) boxes.push(actBox)
      const actSnap = flashAlpha(t, S(4.50), S(4.80))
      if (actSnap > 0.02) {
        guides.push({ dir: 'v', x: actR.x, top: actR.y - 18, len: actR.h + 36, opacity: actSnap * 0.82 })
        marks.push({ x: actR.x, y: actR.y, opacity: actSnap })
      }
      for (let i = 0; i < actKeys.length; i++) {
        const tapT = leoTapTimes[i] ?? S(4.70 + i * 0.16)
        writeChip(actKeys[i], segProgress(t, tapT, tapT + S(0.15)))
      }
    } else {
      for (let i = 0; i < actKeys.length; i++) {
        writeChip(actKeys[i], segProgress(t, S(4.60 + i * 0.12), S(4.76 + i * 0.12)))
      }
    }

    if (adaC) cursors.push(adaC)
    if (samC) cursors.push(samC)
    if (evanC) cursors.push(evanC)
    if (miaC) cursors.push(miaC)
    if (leoC) cursors.push(leoC)
    overlay?.render({ boxes, cursors, guides, marks })
  })
}

/* ------------------------------------------------------------------------
   SECTION 2: 园丁与小鱼 (5.55s desktop / 4.0s mobile) — 6 Parallel Crisp Cursors
   ------------------------------------------------------------------------ */
function startPartnersBuild() {
  if (secStatus.partners !== 'pending') return
  const secEl = partnersSectionRef.value
  if (!secEl) return finishSectionImmediately('partners')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.72 : 1.0)

  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const eyeR = measureKey('partners:eyebrow', secRect)
  const titleR = measureKey('partners:title', secRect)
  const leadR = measureKey('partners:lead', secRect)
  const gR = measureKey('partners:gardener', secRect)
  const xR = measureKey('partners:xiaoyu', secRect)
  const bridgeR = measureKey('partners:bridge', secRect)
  const rulesHdrR = measureKey('partners:rulesHeader', secRect)
  const ruleRs = [0, 1, 2, 3].map((i) => measureKey(`partners:rule${i}`, secRect))

  const gRows = [0, 1].map((i) => ({ key: `partners:gRow${i}`, rect: measureKey(`partners:gRow${i}`, secRect) }))
  const gChipRs = [0, 1, 2, 3].map((i) => measureKey(`partners:gChip${i}`, secRect))
  const xRows = [
    { key: 'partners:xRow0', rect: measureKey('partners:xRow0', secRect) },
    { key: 'partners:xRow1', rect: measureKey('partners:xRow1', secRect) },
    ...xiaoyuTasks.map((_, ti) => ({ key: `partners:xTask${ti}`, rect: measureKey(`partners:xTask${ti}`, secRect) })),
    { key: 'partners:xFoot', rect: measureKey('partners:xFoot', secRect) }
  ]
  const ruleLineGroups = [0, 1, 2, 3].map((i) => [0, 1, 2].map((l) => ({
    key: `partners:r${i}l${l}`,
    rect: measureKey(`partners:r${i}l${l}`, secRect)
  })))

  hideSectionDOM('partners')
  const maxMap = Object.create(null)

  const gSW = Math.min(82, gR.w * 0.22), gSH = Math.min(48, gR.h * 0.22)
  const g0 = { x: gR.x + gSW, y: gR.y + gSH }, g1 = { x: gR.x + gR.w, y: gR.y + gR.h }
  const xSW = Math.min(82, xR.w * 0.22), xSH = Math.min(48, xR.h * 0.22)
  const x0 = { x: xR.x + xSW, y: xR.y + xSH }, x1 = { x: xR.x + xR.w, y: xR.y + xR.h }
  const rSWs = ruleRs.map((r) => ({ sw: Math.min(54, r.w * 0.26), sh: Math.min(30, r.h * 0.28) }))
  const rHs = ruleRs.map((r, i) => ({ h0: { x: r.x + rSWs[i].sw, y: r.y + rSWs[i].sh }, h1: { x: r.x + r.w, y: r.y + r.h } }))

  const tFrom = { x: titleR.x, y: titleR.y + titleR.h * 0.5 }
  const tTo = { x: titleR.x + titleR.w + 6, y: titleR.y + titleR.h * 0.5 }
  const rhFrom = { x: rulesHdrR.x, y: rulesHdrR.y + rulesHdrR.h * 0.5 }
  const rhTo = { x: rulesHdrR.x + rulesHdrR.w + 4, y: rulesHdrR.y + rulesHdrR.h * 0.5 }
  const bridgePt = rectCenter(bridgeR)
  const kaiTrack = [
    { kind: 'move', t0: S(0.05), t1: S(0.32), from: { x: -30, y: titleR.y - 24 }, to: tFrom },
    { kind: 'sweep', t0: S(0.32), t1: S(1.06), from: tFrom, to: tTo },
    { kind: 'move', t0: S(1.12), t1: S(1.52), from: tTo, to: bridgePt },
    { kind: 'click', t0: S(1.52), t1: S(1.66), at: bridgePt },
    { kind: 'move', t0: S(1.72), t1: S(2.04), from: bridgePt, to: rhFrom },
    { kind: 'sweep', t0: S(2.04), t1: S(2.58), from: rhFrom, to: rhTo },
    { kind: 'exit', t0: S(2.62), t1: S(2.90), from: rhTo, to: { x: rhTo.x + 65, y: rhTo.y - 18 } }
  ]

  const leadPt = { x: leadR.x + 2, y: leadR.y + 12 }
  const miaTrack = [
    { kind: 'move', t0: S(0.55), t1: S(0.86), from: { x: secW * 0.55, y: leadR.y + 44 }, to: leadPt },
    { kind: 'click', t0: S(0.86), t1: S(0.98), at: leadPt },
    { kind: 'exit', t0: S(0.98), t1: S(1.10), from: leadPt, to: { x: leadPt.x + 4, y: leadPt.y } }
  ]

  const gSpan = rowsSweepSpan(gRows)
  const adaTrack1 = [
    { kind: 'move', t0: S(0.26), t1: S(0.58), from: { x: -36, y: gR.y + 40 }, to: g0 },
    { kind: 'drag', t0: S(0.58), t1: S(1.48), from: g0, to: g1 },
    { kind: 'move', t0: S(1.54), t1: S(1.72), from: g1, to: gSpan.from },
    { kind: 'sweep', t0: S(1.72), t1: S(2.16), from: gSpan.from, to: gSpan.to },
    { kind: 'exit', t0: S(2.16), t1: S(2.26), from: gSpan.to, to: { x: gSpan.to.x, y: gSpan.to.y + 8 } }
  ]
  const adaTrack2 = []
  const adaChipRes = appendChipTaps(adaTrack2, { x: gChipRs[0].x - 16, y: gChipRs[0].y + 8 }, gChipRs, S(3.72), S(0.11), S(0.13))
  adaTrack2.push({ kind: 'exit', t0: adaChipRes.endT + S(0.04), t1: adaChipRes.endT + S(0.30), from: adaChipRes.endPos, to: { x: -60, y: adaChipRes.endPos.y + 12 } })

  const xSpan = rowsSweepSpan(xRows)
  const samTrack = [
    { kind: 'move', t0: S(0.52), t1: S(0.84), from: { x: secW + 36, y: xR.y + 48 }, to: x0 },
    { kind: 'drag', t0: S(0.84), t1: S(1.74), from: x0, to: x1 },
    { kind: 'move', t0: S(1.80), t1: S(1.98), from: x1, to: xSpan.from },
    { kind: 'sweep', t0: S(1.98), t1: S(3.16), from: xSpan.from, to: xSpan.to },
    { kind: 'exit', t0: S(3.20), t1: S(3.50), from: xSpan.to, to: { x: secW + 76, y: xSpan.to.y } }
  ]

  const r0Span = rowsSweepSpan(ruleLineGroups[0])
  const r1Span = rowsSweepSpan(ruleLineGroups[1])
  const r2Span = rowsSweepSpan(ruleLineGroups[2])
  const r3Span = rowsSweepSpan(ruleLineGroups[3])

  const noraTrack = mobile ? [] : [
    { kind: 'move', t0: S(2.05), t1: S(2.34), from: { x: -34, y: ruleRs[0].y + 40 }, to: rHs[0].h0 },
    { kind: 'drag', t0: S(2.34), t1: S(3.08), from: rHs[0].h0, to: rHs[0].h1 },
    { kind: 'move', t0: S(3.14), t1: S(3.28), from: rHs[0].h1, to: r0Span.from },
    { kind: 'sweep', t0: S(3.28), t1: S(3.70), from: r0Span.from, to: r0Span.to },
    { kind: 'move', t0: S(3.76), t1: S(3.96), from: r0Span.to, to: rHs[2].h0 },
    { kind: 'drag', t0: S(3.96), t1: S(4.66), from: rHs[2].h0, to: rHs[2].h1 },
    { kind: 'move', t0: S(4.72), t1: S(4.84), from: rHs[2].h1, to: r2Span.from },
    { kind: 'sweep', t0: S(4.84), t1: S(5.16), from: r2Span.from, to: r2Span.to },
    { kind: 'exit', t0: S(5.18), t1: S(5.42), from: r2Span.to, to: { x: r2Span.to.x - 40, y: r2Span.to.y + 28 } }
  ]

  const zoeTrack = mobile ? [] : [
    { kind: 'move', t0: S(2.26), t1: S(2.56), from: { x: secW * 0.45, y: ruleRs[1].y + 80 }, to: rHs[1].h0 },
    { kind: 'drag', t0: S(2.56), t1: S(3.30), from: rHs[1].h0, to: rHs[1].h1 },
    { kind: 'move', t0: S(3.36), t1: S(3.50), from: rHs[1].h1, to: r1Span.from },
    { kind: 'sweep', t0: S(3.50), t1: S(3.92), from: r1Span.from, to: r1Span.to },
    { kind: 'move', t0: S(3.98), t1: S(4.18), from: r1Span.to, to: rHs[3].h0 },
    { kind: 'drag', t0: S(4.18), t1: S(4.88), from: rHs[3].h0, to: rHs[3].h1 },
    { kind: 'move', t0: S(4.92), t1: S(5.04), from: rHs[3].h1, to: r3Span.from },
    { kind: 'sweep', t0: S(5.04), t1: S(5.32), from: r3Span.from, to: r3Span.to },
    { kind: 'exit', t0: S(5.34), t1: S(5.54), from: r3Span.to, to: { x: secW + 76, y: r3Span.to.y } }
  ]

  const ruleSpecs = [
    { idx: 0, tDrag0: S(2.34), tDrag1: S(3.08), tSw0: S(3.28), tSw1: S(3.70), col: COLLABORATORS.Nora, span: r0Span },
    { idx: 1, tDrag0: S(2.56), tDrag1: S(3.30), tSw0: S(3.50), tSw1: S(3.92), col: COLLABORATORS.Zoe, span: r1Span },
    { idx: 2, tDrag0: S(3.96), tDrag1: S(4.66), tSw0: S(4.84), tSw1: S(5.16), col: COLLABORATORS.Nora, span: r2Span },
    { idx: 3, tDrag0: S(4.18), tDrag1: S(4.88), tSw0: S(5.04), tSw1: S(5.32), col: COLLABORATORS.Zoe, span: r3Span }
  ]

  const overlay = overlayRefs.partners

  setActiveRunner('partners', S(5.55), (t) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const kaiC = evalCursor(COLLABORATORS.Kai, kaiTrack, t)
    const miaC = evalCursor(COLLABORATORS.Mia, miaTrack, t)
    const adaC = evalCursor(COLLABORATORS.Ada, adaTrack1, t) || evalCursor(COLLABORATORS.Ada, adaTrack2, t)
    const samC = evalCursor(COLLABORATORS.Sam, samTrack, t)
    const noraC = evalCursor(COLLABORATORS.Nora, noraTrack, t)
    const zoeC = evalCursor(COLLABORATORS.Zoe, zoeTrack, t)

    bindClipToSweep('partners:eyebrow', eyeR, kaiC ? kaiC.x : tTo.x, maxMap, t, S(0.32), S(0.82))
    bindClipToSweep('partners:title', titleR, kaiC ? kaiC.x : tTo.x, maxMap, t, S(0.32), S(1.06))
    writeChip('partners:bridge', segProgress(t, S(1.52), S(1.68)))
    bindClipToSweep('partners:rulesHeader', rulesHdrR, kaiC ? kaiC.x : rhTo.x, maxMap, t, S(2.04), S(2.58))

    updateTypeSlot('partnersLead', t, S(0.96), S(3.22), S(3.52))

    const gBox = evalCrispBox(COLLABORATORS.Ada.color, gR, gSW, gSH, S(0.58), S(1.48), t, S)
    if (gBox) boxes.push(gBox)
    writeShell('partners:gardener', easeOutCubic(segProgress(t, S(1.44), S(1.60))))
    bindRowsToSweepY(gRows, adaC ? adaC.y : gSpan.to.y, maxMap, t, S(1.72), S(2.16))
    updateTypeSlot('gardenerBio', t, S(2.20), S(3.66), S(3.84))
    for (let ci = 0; ci < 4; ci++) {
      const tapT = adaChipRes.tapTimes[ci]
      writeChip(`partners:gChip${ci}`, segProgress(t, tapT, tapT + S(0.15)))
    }

    const xBox = evalCrispBox(COLLABORATORS.Sam.color, xR, xSW, xSH, S(0.84), S(1.74), t, S)
    if (xBox) boxes.push(xBox)
    writeShell('partners:xiaoyu', easeOutCubic(segProgress(t, S(1.70), S(1.86))))
    bindRowsToSweepY(xRows, samC ? samC.y : xSpan.to.y, maxMap, t, S(1.98), S(3.16))

    const pairSnap = flashAlpha(t, S(1.68), S(1.98))
    if (pairSnap > 0.02 && !mobile) {
      guides.push({ dir: 'h', y: gR.y, left: gR.x - 14, len: (xR.x + xR.w) - gR.x + 28, opacity: pairSnap * 0.85 })
      guides.push({ dir: 'h', y: gR.y + gR.h, left: gR.x - 14, len: (xR.x + xR.w) - gR.x + 28, opacity: pairSnap * 0.78 })
      marks.push({ x: gR.x, y: gR.y, opacity: pairSnap })
      marks.push({ x: xR.x + xR.w, y: gR.y + gR.h, opacity: pairSnap })
    }

    for (const rs of ruleSpecs) {
      if (!mobile) {
        const rb = evalCrispBox(rs.col.color, ruleRs[rs.idx], rSWs[rs.idx].sw, rSWs[rs.idx].sh, rs.tDrag0, rs.tDrag1, t, S)
        if (rb) boxes.push(rb)
        writeShell(`partners:rule${rs.idx}`, easeOutCubic(segProgress(t, rs.tDrag1 - S(0.04), rs.tDrag1 + S(0.12))))
        const cur = rs.col === COLLABORATORS.Nora ? noraC : zoeC
        bindRowsToSweepY(ruleLineGroups[rs.idx], cur ? cur.y : rs.span.to.y, maxMap, t, rs.tSw0, rs.tSw1)
      } else {
        writeShell(`partners:rule${rs.idx}`, easeOutCubic(segProgress(t, rs.tDrag0, rs.tDrag0 + S(0.28))))
        const lines = ruleLineGroups[rs.idx]
        for (let l = 0; l < lines.length; l++) {
          writeRow(lines[l].key, easeOutCubic(segProgress(t, rs.tDrag0 + S(0.18 + l * 0.12), rs.tDrag0 + S(0.40 + l * 0.12))))
        }
      }
    }

    const rulesSnap = flashAlpha(t, S(4.80), S(5.10))
    if (rulesSnap > 0.02 && !mobile) {
      guides.push({ dir: 'h', y: ruleRs[0].y, left: ruleRs[0].x - 14, len: (ruleRs[3].x + ruleRs[3].w) - ruleRs[0].x + 28, opacity: rulesSnap * 0.82 })
      marks.push({ x: ruleRs[0].x, y: ruleRs[0].y, opacity: rulesSnap })
      marks.push({ x: ruleRs[3].x + ruleRs[3].w, y: ruleRs[3].y, opacity: rulesSnap })
    }

    if (kaiC) cursors.push(kaiC)
    if (miaC) cursors.push(miaC)
    if (adaC) cursors.push(adaC)
    if (samC) cursors.push(samC)
    if (noraC) cursors.push(noraC)
    if (zoeC) cursors.push(zoeC)
    overlay?.render({ boxes, cursors, guides, marks })
  })
}

/* ------------------------------------------------------------------------
   SECTION 3: 8-CARD BENTO WALL (5.5s desktop / 4.0s mobile) — 6 Parallel Cursors
   ------------------------------------------------------------------------ */
function startBentoBuild() {
  if (secStatus.bento !== 'pending') return
  const secEl = bentoSectionRef.value
  if (!secEl) return finishSectionImmediately('bento')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.72 : 1.0)

  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const eyeR = measureKey('bento:eyebrow', secRect)
  const titleR = measureKey('bento:title', secRect)
  const leadR = measureKey('bento:lead', secRect)
  const rects = Array.from({ length: 8 }, (_, i) => measureKey(`bento:card${i}`, secRect))
  const c2StatsR = measureKey('bento:c2stats', secRect)
  const acgTagRs = [0, 1, 2].map((i) => measureKey(`bento:acgTag${i}`, secRect))

  const rowGroups = {
    0: [0, 1, 2, 3, 4].map((i) => ({ key: `bento:c0r${i}`, rect: measureKey(`bento:c0r${i}`, secRect) })),
    1: [0, 1, 2, 3, 4].map((i) => ({ key: `bento:c1r${i}`, rect: measureKey(`bento:c1r${i}`, secRect) })),
    2: [0, 1, 2, 3].map((i) => {
      const k = i === 2 ? 'bento:c2stats' : `bento:c2r${i}`
      return { key: k, rect: measureKey(k, secRect) }
    }),
    3: [0, 1, 2, 3, 4].map((i) => ({ key: `bento:c3r${i}`, rect: measureKey(`bento:c3r${i}`, secRect) })),
    4: [0, 1, 2, 3, 4, 5].map((i) => ({ key: `bento:c4r${i}`, rect: measureKey(`bento:c4r${i}`, secRect) })),
    5: [0, 1, 2].map((i) => ({ key: `bento:c5r${i}`, rect: measureKey(`bento:c5r${i}`, secRect) })),
    6: [0, 1, 2].map((i) => ({ key: `bento:c6r${i}`, rect: measureKey(`bento:c6r${i}`, secRect) })),
    7: [0, 1, 2, 3].map((i) => ({ key: `bento:c7r${i}`, rect: measureKey(`bento:c7r${i}`, secRect) }))
  }

  hideSectionDOM('bento')
  const maxMap = Object.create(null)
  let lastA = -1, lastC = -1, lastE = -1

  const dims = rects.map((r) => ({ sw: Math.min(68, r.w * 0.24), sh: Math.min(40, r.h * 0.25) }))
  const hs = rects.map((r, i) => ({ h0: { x: r.x + dims[i].sw, y: r.y + dims[i].sh }, h1: { x: r.x + r.w, y: r.y + r.h } }))
  const spans = Object.fromEntries(Object.entries(rowGroups).map(([k, list]) => [k, rowsSweepSpan(list)]))

  const tFrom = { x: titleR.x, y: titleR.y + titleR.h * 0.5 }
  const tTo = { x: titleR.x + titleR.w + 6, y: titleR.y + titleR.h * 0.5 }
  const adaTrack = [
    { kind: 'move', t0: S(0.05), t1: S(0.28), from: { x: -30, y: titleR.y - 16 }, to: tFrom },
    { kind: 'sweep', t0: S(0.28), t1: S(0.96), from: tFrom, to: tTo },
    { kind: 'move', t0: S(1.02), t1: S(1.24), from: tTo, to: hs[0].h0 },
    { kind: 'drag', t0: S(1.24), t1: S(2.04), from: hs[0].h0, to: hs[0].h1 },
    { kind: 'move', t0: S(2.10), t1: S(2.24), from: hs[0].h1, to: spans[0].from },
    { kind: 'sweep', t0: S(2.24), t1: S(2.84), from: spans[0].from, to: spans[0].to },
    { kind: 'move', t0: S(2.90), t1: S(3.16), from: spans[0].to, to: hs[5].h0 },
    { kind: 'drag', t0: S(3.16), t1: S(3.96), from: hs[5].h0, to: hs[5].h1 },
    { kind: 'move', t0: S(4.02), t1: S(4.14), from: hs[5].h1, to: spans[5].from },
    { kind: 'sweep', t0: S(4.14), t1: S(4.42), from: spans[5].from, to: { x: spans[5].from.x, y: rowGroups[5][1].rect.y + rowGroups[5][1].rect.h } }
  ]
  const acgTapRes = appendChipTaps(adaTrack, { x: spans[5].from.x, y: rowGroups[5][1].rect.y + rowGroups[5][1].rect.h }, acgTagRs, S(4.46), S(0.11), S(0.13))
  adaTrack.push({ kind: 'exit', t0: acgTapRes.endT + S(0.04), t1: acgTapRes.endT + S(0.30), from: acgTapRes.endPos, to: { x: -64, y: acgTapRes.endPos.y + 12 } })

  const samTrack = [
    { kind: 'move', t0: S(0.54), t1: S(0.84), from: { x: secW * 0.52, y: -16 }, to: hs[1].h0 },
    { kind: 'drag', t0: S(0.84), t1: S(1.68), from: hs[1].h0, to: hs[1].h1 },
    { kind: 'move', t0: S(1.74), t1: S(1.88), from: hs[1].h1, to: spans[1].from },
    { kind: 'sweep', t0: S(1.88), t1: S(2.54), from: spans[1].from, to: spans[1].to },
    { kind: 'move', t0: S(2.60), t1: S(2.88), from: spans[1].to, to: hs[7].h0 },
    { kind: 'drag', t0: S(2.88), t1: S(3.72), from: hs[7].h0, to: hs[7].h1 },
    { kind: 'move', t0: S(3.78), t1: S(3.92), from: hs[7].h1, to: spans[7].from },
    { kind: 'sweep', t0: S(3.92), t1: S(4.30), from: spans[7].from, to: { x: spans[7].from.x, y: rowGroups[7][2].rect.y + rowGroups[7][2].rect.h } },
    { kind: 'exit', t0: S(4.30), t1: S(4.42), from: { x: spans[7].from.x, y: rowGroups[7][2].rect.y + rowGroups[7][2].rect.h }, to: { x: spans[7].from.x + 8, y: rowGroups[7][2].rect.y + rowGroups[7][2].rect.h + 12 } }
  ]

  const leadPt = { x: leadR.x + 2, y: leadR.y + 12 }
  const statConfirmPt = { x: c2StatsR.x + c2StatsR.w - 10, y: c2StatsR.y + c2StatsR.h * 0.5 }
  const miaTrack1 = [
    { kind: 'move', t0: S(0.24), t1: S(0.50), from: { x: leadR.x + 200, y: leadR.y + 42 }, to: leadPt },
    { kind: 'click', t0: S(0.50), t1: S(0.60), at: leadPt },
    { kind: 'exit', t0: S(0.60), t1: S(0.70), from: leadPt, to: { x: leadPt.x + 4, y: leadPt.y } }
  ]
  const miaTrack2 = [
    { kind: 'move', t0: S(1.48), t1: S(1.78), from: { x: secW + 34, y: rects[2].y + 24 }, to: hs[2].h0 },
    { kind: 'drag', t0: S(1.78), t1: S(2.62), from: hs[2].h0, to: hs[2].h1 },
    { kind: 'move', t0: S(2.68), t1: S(2.86), from: hs[2].h1, to: statConfirmPt },
    { kind: 'hold', t0: S(2.86), t1: S(3.64), at: statConfirmPt },
    { kind: 'click', t0: S(3.64), t1: S(3.82), at: statConfirmPt },
    { kind: 'exit', t0: S(3.84), t1: S(4.14), from: statConfirmPt, to: { x: secW + 76, y: statConfirmPt.y - 16 } }
  ]

  const leoTrack = mobile ? [] : [
    { kind: 'move', t0: S(1.30), t1: S(1.62), from: { x: -34, y: rects[3].y + 52 }, to: hs[3].h0 },
    { kind: 'drag', t0: S(1.62), t1: S(2.50), from: hs[3].h0, to: hs[3].h1 },
    { kind: 'move', t0: S(2.56), t1: S(2.70), from: hs[3].h1, to: spans[3].from },
    { kind: 'sweep', t0: S(2.70), t1: S(3.42), from: spans[3].from, to: spans[3].to },
    { kind: 'exit', t0: S(3.46), t1: S(3.76), from: spans[3].to, to: { x: -64, y: spans[3].to.y + 12 } }
  ]

  const kaiTrack = mobile ? [] : [
    { kind: 'move', t0: S(1.60), t1: S(1.92), from: { x: secW + 34, y: rects[4].y + 40 }, to: hs[4].h0 },
    { kind: 'drag', t0: S(1.92), t1: S(2.82), from: hs[4].h0, to: hs[4].h1 },
    { kind: 'move', t0: S(2.88), t1: S(3.04), from: hs[4].h1, to: spans[4].from },
    { kind: 'sweep', t0: S(3.04), t1: S(3.96), from: spans[4].from, to: spans[4].to },
    { kind: 'exit', t0: S(4.00), t1: S(4.30), from: spans[4].to, to: { x: secW + 78, y: spans[4].to.y } }
  ]

  const evanTrack = mobile ? [] : [
    { kind: 'move', t0: S(2.42), t1: S(2.74), from: { x: secW * 0.48, y: rects[6].y + 120 }, to: hs[6].h0 },
    { kind: 'drag', t0: S(2.74), t1: S(3.58), from: hs[6].h0, to: hs[6].h1 },
    { kind: 'move', t0: S(3.64), t1: S(3.78), from: hs[6].h1, to: spans[6].from },
    { kind: 'sweep', t0: S(3.78), t1: S(4.08), from: spans[6].from, to: { x: spans[6].from.x, y: rowGroups[6][1].rect.y + rowGroups[6][1].rect.h } },
    { kind: 'exit', t0: S(4.08), t1: S(4.20), from: { x: spans[6].from.x, y: rowGroups[6][1].rect.y + rowGroups[6][1].rect.h }, to: { x: spans[6].from.x + 8, y: rowGroups[6][1].rect.y + rowGroups[6][1].rect.h + 12 } }
  ]

  const cardTimes = [
    { idx: 0, col: COLLABORATORS.Ada, t0: S(1.24), t1: S(2.04) },
    { idx: 1, col: COLLABORATORS.Sam, t0: S(0.84), t1: S(1.68) },
    { idx: 2, col: COLLABORATORS.Mia, t0: S(1.78), t1: S(2.62) },
    { idx: 3, col: COLLABORATORS.Leo, t0: S(1.62), t1: S(2.50) },
    { idx: 4, col: COLLABORATORS.Kai, t0: S(1.92), t1: S(2.82) },
    { idx: 5, col: COLLABORATORS.Ada, t0: S(3.16), t1: S(3.96) },
    { idx: 6, col: COLLABORATORS.Evan, t0: S(2.74), t1: S(3.58) },
    { idx: 7, col: COLLABORATORS.Sam, t0: S(2.88), t1: S(3.72) }
  ]

  const overlay = overlayRefs.bento
  const statAEl = elMap['bento:statArticles']
  const statCEl = elMap['bento:statAcg']
  const statEEl = elMap['bento:statEchoes']

  setActiveRunner('bento', S(5.50), (t) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const adaC = evalCursor(COLLABORATORS.Ada, adaTrack, t)
    const samC = evalCursor(COLLABORATORS.Sam, samTrack, t)
    const miaC = evalCursor(COLLABORATORS.Mia, miaTrack1, t) || evalCursor(COLLABORATORS.Mia, miaTrack2, t)
    const leoC = evalCursor(COLLABORATORS.Leo, leoTrack, t)
    const kaiC = evalCursor(COLLABORATORS.Kai, kaiTrack, t)
    const evanC = evalCursor(COLLABORATORS.Evan, evanTrack, t)

    bindClipToSweep('bento:eyebrow', eyeR, adaC ? adaC.x : tTo.x, maxMap, t, S(0.28), S(0.76))
    bindClipToSweep('bento:title', titleR, adaC ? adaC.x : tTo.x, maxMap, t, S(0.28), S(0.96))
    updateTypeSlot('bentoLead', t, S(0.58), S(1.62), S(1.88))

    for (const ct of cardTimes) {
      if (!mobile || ct.idx < 3 || ct.idx === 5 || ct.idx === 7) {
        const b = evalCrispBox(ct.col.color, rects[ct.idx], dims[ct.idx].sw, dims[ct.idx].sh, ct.t0, ct.t1, t, S)
        if (b) boxes.push(b)
      }
      writeShell(`bento:card${ct.idx}`, easeOutCubic(segProgress(t, ct.t1 - S(0.04), ct.t1 + S(0.14))))
    }

    bindRowsToSweepY(rowGroups[0], adaC ? adaC.y : spans[0].to.y, maxMap, t, S(2.24), S(2.84))
    bindRowsToSweepY(rowGroups[1], samC ? samC.y : spans[1].to.y, maxMap, t, S(1.88), S(2.54))

    for (let i = 0; i < 4; i++) {
      writeRow(rowGroups[2][i].key, easeOutCubic(segProgress(t, S(2.60 + i * 0.08), S(2.82 + i * 0.08))))
    }
    if (statsAvailable.value) {
      const rp = easeOutCubic(segProgress(t, S(2.74), S(3.62)))
      const a = Math.round(targetArticles.value * rp)
      const c = Math.round(targetAcg.value * rp)
      const e = Math.round(targetEchoes.value * rp)
      if (a !== lastA) { lastA = a; setTextNodeSafe(statAEl, String(a)) }
      if (c !== lastC) { lastC = c; setTextNodeSafe(statCEl, String(c)) }
      if (e !== lastE) { lastE = e; setTextNodeSafe(statEEl, String(e)) }
    }

    if (!mobile) {
      bindRowsToSweepY(rowGroups[3], leoC ? leoC.y : spans[3].to.y, maxMap, t, S(2.70), S(3.42))
      bindRowsToSweepY(rowGroups[4], kaiC ? kaiC.y : spans[4].to.y, maxMap, t, S(3.04), S(3.96))
    } else {
      for (const [ci, baseT] of [[3, 2.52], [4, 2.86]]) {
        for (let r = 0; r < rowGroups[ci].length; r++) {
          writeRow(rowGroups[ci][r].key, easeOutCubic(segProgress(t, S(baseT + r * 0.11), S(baseT + 0.24 + r * 0.11))))
        }
      }
    }

    bindRowsToSweepY(rowGroups[5].slice(0, 2), adaC ? adaC.y : rowGroups[5][1].rect.y + 30, maxMap, t, S(4.14), S(4.42))
    for (let ti = 0; ti < 3; ti++) {
      const tapT = acgTapRes.tapTimes[ti]
      writeChip(`bento:acgTag${ti}`, segProgress(t, tapT, tapT + S(0.15)))
    }
    writeRow('bento:c5r2', easeOutCubic(segProgress(t, acgTapRes.endT - S(0.05), acgTapRes.endT + S(0.18))))

    if (!mobile) {
      bindRowsToSweepY(rowGroups[6].slice(0, 2), evanC ? evanC.y : rowGroups[6][1].rect.y + 30, maxMap, t, S(3.78), S(4.08))
    } else {
      writeRow('bento:c6r0', easeOutCubic(segProgress(t, S(3.60), S(3.84))))
      writeRow('bento:c6r1', easeOutCubic(segProgress(t, S(3.72), S(3.96))))
    }
    updateTypeSlot('echoQuote', t, S(4.12), S(4.92), S(5.20))
    writeRow('bento:c6r2', easeOutCubic(segProgress(t, S(4.86), S(5.10))))

    bindRowsToSweepY(rowGroups[7].slice(0, 3), samC ? samC.y : rowGroups[7][2].rect.y + 30, maxMap, t, S(3.92), S(4.30))
    updateTypeSlot('aiReply', t, S(4.34), S(5.05), S(5.32))
    writeRow('bento:c7r3', easeOutCubic(segProgress(t, S(5.00), S(5.22))))

    if (!mobile) {
      const r1Snap = flashAlpha(t, S(2.56), S(2.86))
      if (r1Snap > 0.02) {
        guides.push({ dir: 'h', y: rects[0].y + rects[0].h, left: rects[0].x - 14, len: (rects[2].x + rects[2].w) - rects[0].x + 28, opacity: r1Snap * 0.84 })
        marks.push({ x: rects[0].x, y: rects[0].y + rects[0].h, opacity: r1Snap })
        marks.push({ x: rects[2].x + rects[2].w, y: rects[2].y + rects[2].h, opacity: r1Snap })
      }
      const r2Snap = flashAlpha(t, S(2.76), S(3.06))
      if (r2Snap > 0.02) {
        guides.push({ dir: 'h', y: rects[3].y + rects[3].h, left: rects[3].x - 14, len: (rects[4].x + rects[4].w) - rects[3].x + 28, opacity: r2Snap * 0.82 })
        marks.push({ x: rects[3].x + rects[3].w, y: rects[3].y + rects[3].h, opacity: r2Snap })
      }
      const r3Snap = flashAlpha(t, S(3.90), S(4.20))
      if (r3Snap > 0.02) {
        guides.push({ dir: 'h', y: rects[5].y, left: rects[5].x - 14, len: (rects[7].x + rects[7].w) - rects[5].x + 28, opacity: r3Snap * 0.82 })
        marks.push({ x: rects[5].x, y: rects[5].y, opacity: r3Snap })
        marks.push({ x: rects[7].x + rects[7].w, y: rects[7].y, opacity: r3Snap })
      }
    }

    if (adaC) cursors.push(adaC)
    if (samC) cursors.push(samC)
    if (miaC) cursors.push(miaC)
    if (leoC) cursors.push(leoC)
    if (kaiC) cursors.push(kaiC)
    if (evanC) cursors.push(evanC)
    overlay?.render({ boxes, cursors, guides, marks })
  })
}

/* ------------------------------------------------------------------------
   SECTION 4: TIMELINE (5.1s desktop / 3.7s mobile) — 4 Parallel Crisp Cursors
   ------------------------------------------------------------------------ */
function startTimelineBuild() {
  if (secStatus.timeline !== 'pending') return
  const secEl = timelineSectionRef.value
  if (!secEl) return finishSectionImmediately('timeline')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.72 : 1.0)

  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const eyeR = measureKey('timeline:eyebrow', secRect)
  const titleR = measureKey('timeline:title', secRect)
  const railR = measureKey('timeline:rail', secRect)
  const nodeRs = [0, 1, 2, 3, 4].map((i) => measureKey(`timeline:node${i}`, secRect))
  const headRs = [0, 1, 2, 3, 4].map((i) => measureKey(`timeline:head${i}`, secRect))

  hideSectionDOM('timeline')
  const maxMap = Object.create(null)
  const railEl = elMap['timeline:railFill']
  let lastRailQ = -1

  const tFrom = { x: titleR.x, y: titleR.y + titleR.h * 0.5 }
  const tTo = { x: titleR.x + titleR.w + 6, y: titleR.y + titleR.h * 0.5 }
  const railStart = { x: railR.x, y: railR.y }
  const railEnd = { x: railR.x + Math.max(240, railR.w), y: railR.y }

  const kaiTrack = [
    { kind: 'move', t0: S(0.05), t1: S(0.30), from: { x: -30, y: titleR.y - 16 }, to: tFrom },
    { kind: 'sweep', t0: S(0.30), t1: S(1.02), from: tFrom, to: tTo },
    ...(mobile
      ? [{ kind: 'exit', t0: S(1.06), t1: S(1.34), from: tTo, to: { x: tTo.x + 60, y: tTo.y - 18 } }]
      : [
          { kind: 'move', t0: S(1.08), t1: S(1.32), from: tTo, to: railStart },
          { kind: 'drag', t0: S(1.32), t1: S(2.68), from: railStart, to: railEnd },
          { kind: 'exit', t0: S(2.74), t1: S(3.04), from: railEnd, to: { x: secW + 76, y: railEnd.y } }
        ])
  ]

  const nodeDotPt = (i) => ({ x: nodeRs[i].x + 4, y: mobile ? nodeRs[i].y + 8 : railR.y })
  const headSpan = (i) => ({
    from: { x: headRs[i].x, y: headRs[i].y + headRs[i].h * 0.5 },
    to: { x: headRs[i].x + headRs[i].w + 4, y: headRs[i].y + headRs[i].h * 0.5 }
  })

  const h0 = headSpan(0), h1 = headSpan(1), h2 = headSpan(2), h3 = headSpan(3), h4 = headSpan(4)
  const leoTrack1 = [
    { kind: 'move', t0: S(1.05), t1: S(1.34), from: { x: -30, y: nodeRs[0].y + 44 }, to: nodeDotPt(0) },
    { kind: 'click', t0: S(1.34), t1: S(1.48), at: nodeDotPt(0) },
    { kind: 'move', t0: S(1.48), t1: S(1.58), from: nodeDotPt(0), to: h0.from },
    { kind: 'sweep', t0: S(1.58), t1: S(1.94), from: h0.from, to: h0.to },
    { kind: 'exit', t0: S(1.94), t1: S(2.06), from: h0.to, to: { x: h0.to.x + 6, y: h0.to.y + 12 } }
  ]
  const leoTrack2 = [
    { kind: 'move', t0: S(2.72), t1: S(2.96), from: h0.to, to: nodeDotPt(1) },
    { kind: 'click', t0: S(2.96), t1: S(3.10), at: nodeDotPt(1) },
    { kind: 'move', t0: S(3.10), t1: S(3.20), from: nodeDotPt(1), to: h1.from },
    { kind: 'sweep', t0: S(3.20), t1: S(3.56), from: h1.from, to: h1.to },
    { kind: 'exit', t0: S(3.56), t1: S(3.68), from: h1.to, to: { x: h1.to.x + 6, y: h1.to.y + 12 } }
  ]

  const noraTrack1 = [
    { kind: 'move', t0: S(1.56), t1: S(1.86), from: { x: secW * 0.5, y: nodeRs[2].y + 84 }, to: nodeDotPt(2) },
    { kind: 'click', t0: S(1.86), t1: S(2.00), at: nodeDotPt(2) },
    { kind: 'move', t0: S(2.00), t1: S(2.10), from: nodeDotPt(2), to: h2.from },
    { kind: 'sweep', t0: S(2.10), t1: S(2.46), from: h2.from, to: h2.to },
    { kind: 'exit', t0: S(2.46), t1: S(2.58), from: h2.to, to: { x: h2.to.x + 6, y: h2.to.y + 12 } }
  ]
  const noraTrack2 = [
    { kind: 'move', t0: S(3.18), t1: S(3.42), from: h2.to, to: nodeDotPt(3) },
    { kind: 'click', t0: S(3.42), t1: S(3.56), at: nodeDotPt(3) },
    { kind: 'move', t0: S(3.56), t1: S(3.66), from: nodeDotPt(3), to: h3.from },
    { kind: 'sweep', t0: S(3.66), t1: S(4.02), from: h3.from, to: h3.to },
    { kind: 'exit', t0: S(4.02), t1: S(4.14), from: h3.to, to: { x: h3.to.x + 6, y: h3.to.y + 12 } }
  ]

  const zoeTrack = mobile ? [] : [
    { kind: 'move', t0: S(2.26), t1: S(2.58), from: { x: secW + 34, y: nodeRs[4].y + 42 }, to: nodeDotPt(4) },
    { kind: 'click', t0: S(2.58), t1: S(2.72), at: nodeDotPt(4) },
    { kind: 'move', t0: S(2.72), t1: S(2.82), from: nodeDotPt(4), to: h4.from },
    { kind: 'sweep', t0: S(2.82), t1: S(3.18), from: h4.from, to: h4.to },
    { kind: 'exit', t0: S(3.18), t1: S(3.30), from: h4.to, to: { x: h4.to.x + 6, y: h4.to.y + 12 } }
  ]

  const nodePlan = [
    { idx: 0, dotT: S(1.34), sw0: S(1.58), sw1: S(1.94), ty0: S(1.96), ty1: S(2.86), tyFade: S(3.12), h: h0 },
    { idx: 1, dotT: S(2.96), sw0: S(3.20), sw1: S(3.56), ty0: S(3.58), ty1: S(4.48), tyFade: S(4.74), h: h1 },
    { idx: 2, dotT: S(1.86), sw0: S(2.10), sw1: S(2.46), ty0: S(2.48), ty1: S(3.38), tyFade: S(3.64), h: h2 },
    { idx: 3, dotT: S(3.42), sw0: S(3.66), sw1: S(4.02), ty0: S(4.04), ty1: S(4.84), tyFade: S(5.06), h: h3 },
    { idx: 4, dotT: S(2.58), sw0: S(2.82), sw1: S(3.18), ty0: S(3.20), ty1: S(4.12), tyFade: S(4.38), h: h4 }
  ]

  const overlay = overlayRefs.timeline

  setActiveRunner('timeline', S(5.10), (t) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const kaiC = evalCursor(COLLABORATORS.Kai, kaiTrack, t)
    const leoC = evalCursor(COLLABORATORS.Leo, leoTrack1, t) || evalCursor(COLLABORATORS.Leo, leoTrack2, t)
    const noraC = evalCursor(COLLABORATORS.Nora, noraTrack1, t) || evalCursor(COLLABORATORS.Nora, noraTrack2, t)
    const zoeC = evalCursor(COLLABORATORS.Zoe, zoeTrack, t)

    bindClipToSweep('timeline:eyebrow', eyeR, kaiC ? kaiC.x : tTo.x, maxMap, t, S(0.30), S(0.76))
    bindClipToSweep('timeline:title', titleR, kaiC ? kaiC.x : tTo.x, maxMap, t, S(0.30), S(1.02))

    if (railEl) {
      const rp = mobile ? easeOutCubic(segProgress(t, S(0.90), S(2.40))) : crispDrag(segProgress(t, S(1.32), S(2.68)))
      const q = Math.round(rp * 200)
      if (q !== lastRailQ) {
        lastRailQ = q
        railEl.style.transform = q >= 200 ? '' : `scaleX(${rp.toFixed(4)})`
        railEl.style.willChange = q > 0 && q < 200 ? 'transform' : ''
      }
    }

    for (const np of nodePlan) {
      writeChip(`timeline:dot${np.idx}`, segProgress(t, np.dotT, np.dotT + S(0.15)))
      const cur = np.idx <= 1 ? leoC : np.idx <= 3 ? noraC : zoeC
      if (!mobile || np.idx < 4) {
        const cx = cur ? cur.x : np.h.to.x
        bindClipToSweep(`timeline:date${np.idx}`, headRs[np.idx], cx, maxMap, t, np.sw0, np.sw1)
        bindClipToSweep(`timeline:head${np.idx}`, headRs[np.idx], cx, maxMap, t, np.sw0, np.sw1)
      } else {
        const hp = easeOutCubic(segProgress(t, np.sw0, np.sw1))
        writeClip(`timeline:date${np.idx}`, hp)
        writeClip(`timeline:head${np.idx}`, hp)
      }
      updateTypeSlot(`tl${np.idx}`, t, np.ty0, np.ty1, np.tyFade)

      const nf = flashAlpha(t, np.dotT - S(0.03), np.dotT + S(0.24))
      if (nf > 0.02 && !mobile) {
        const nr = nodeRs[np.idx]
        guides.push({ dir: 'v', x: nr.x + 4, top: railR.y - 14, len: nr.h + 20, opacity: nf * 0.8 })
        marks.push({ x: nr.x + 4, y: railR.y, opacity: nf })
      }
    }

    if (kaiC) cursors.push(kaiC)
    if (leoC) cursors.push(leoC)
    if (noraC) cursors.push(noraC)
    if (zoeC) cursors.push(zoeC)
    overlay?.render({ boxes, cursors, guides, marks })
  })
}

/* ------------------------------------------------------------------------
   SECTION 5: TECH STACK (4.85s desktop / 3.5s mobile) — 4 Parallel Crisp Cursors
   ------------------------------------------------------------------------ */
function startStackBuild() {
  if (secStatus.stack !== 'pending') return
  const secEl = stackSectionRef.value
  if (!secEl) return finishSectionImmediately('stack')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.72 : 1.0)

  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const eyeR = measureKey('stack:eyebrow', secRect)
  const titleR = measureKey('stack:title', secRect)
  const cardRs = [0, 1, 2, 3].map((i) => measureKey(`stack:card${i}`, secRect))
  const rowGroups = [0, 1, 2, 3].map((i) => [0, 1, 2].map((r) => ({
    key: `stack:c${i}r${r}`,
    rect: measureKey(`stack:c${i}r${r}`, secRect)
  })))
  const chipRectGroups = stackItems.map((tech, i) => tech.chips.map((_, ci) => measureKey(`stack:c${i}ch${ci}`, secRect)))

  hideSectionDOM('stack')
  const maxMap = Object.create(null)

  const collabs = [COLLABORATORS.Ada, COLLABORATORS.Sam, COLLABORATORS.Mia, COLLABORATORS.Evan]
  const tFrom = { x: titleR.x, y: titleR.y + titleR.h * 0.5 }
  const tTo = { x: titleR.x + titleR.w + 6, y: titleR.y + titleR.h * 0.5 }

  const tracks = cardRs.map((r, i) => {
    const sw = Math.min(60, r.w * 0.25), sh = Math.min(36, r.h * 0.25)
    const h0 = { x: r.x + sw, y: r.y + sh }, h1 = { x: r.x + r.w, y: r.y + r.h }
    const span = rowsSweepSpan(rowGroups[i])
    const segs = []
    let tDrag0

    if (i === 0) {
      segs.push(
        { kind: 'move', t0: S(0.05), t1: S(0.28), from: { x: -30, y: titleR.y - 16 }, to: tFrom },
        { kind: 'sweep', t0: S(0.28), t1: S(0.84), from: tFrom, to: tTo },
        { kind: 'move', t0: S(0.88), t1: S(1.10), from: tTo, to: h0 }
      )
      tDrag0 = S(1.10)
    } else {
      const from = i === 3 ? { x: secW + 34, y: r.y + 42 } : { x: r.x + r.w * 0.5, y: r.y - 46 }
      const tFly0 = S(0.68 + i * 0.28)
      tDrag0 = tFly0 + S(0.30)
      segs.push({ kind: 'move', t0: tFly0, t1: tDrag0, from, to: h0 })
    }

    const tDrag1 = tDrag0 + S(0.86)
    const tSw0 = tDrag1 + S(0.18)
    const tSw1 = tSw0 + S(0.66)

    segs.push(
      { kind: 'drag', t0: tDrag0, t1: tDrag1, from: h0, to: h1 },
      { kind: 'move', t0: tDrag1 + S(0.04), t1: tSw0, from: h1, to: span.from },
      { kind: 'sweep', t0: tSw0, t1: tSw1, from: span.from, to: span.to }
    )

    const tapRes = appendChipTaps(segs, span.to, chipRectGroups[i], tSw1 + S(0.06), S(0.11), S(0.13))
    const exitTo = i === 0
      ? { x: -64, y: tapRes.endPos.y + 12 }
      : i === 3
        ? { x: secW + 76, y: tapRes.endPos.y + 10 }
        : { x: tapRes.endPos.x + (i === 1 ? -32 : 36), y: tapRes.endPos.y + 32 }
    segs.push({ kind: 'exit', t0: tapRes.endT + S(0.04), t1: tapRes.endT + S(0.30), from: tapRes.endPos, to: exitTo })

    return { idx: i, collab: collabs[i], r, sw, sh, tDrag0, tDrag1, tSw0, tSw1, span, tapTimes: tapRes.tapTimes, segments: segs }
  })

  const overlay = overlayRefs.stack

  setActiveRunner('stack', S(4.85), (t) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const curMap = tracks.map((tr, i) => (!mobile || i < 2) ? evalCursor(tr.collab, tr.segments, t) : null)

    bindClipToSweep('stack:eyebrow', eyeR, curMap[0] ? curMap[0].x : tTo.x, maxMap, t, S(0.28), S(0.68))
    bindClipToSweep('stack:title', titleR, curMap[0] ? curMap[0].x : tTo.x, maxMap, t, S(0.28), S(0.84))

    for (let i = 0; i < tracks.length; i++) {
      const tr = tracks[i]
      const cur = curMap[i]
      if (!mobile || i < 2) {
        const b = evalCrispBox(tr.collab.color, tr.r, tr.sw, tr.sh, tr.tDrag0, tr.tDrag1, t, S)
        if (b) boxes.push(b)
        writeShell(`stack:card${i}`, easeOutCubic(segProgress(t, tr.tDrag1 - S(0.04), tr.tDrag1 + S(0.14))))
        bindRowsToSweepY(rowGroups[i], cur ? cur.y : tr.span.to.y, maxMap, t, tr.tSw0, tr.tSw1)
      } else {
        writeShell(`stack:card${i}`, easeOutCubic(segProgress(t, tr.tDrag0, tr.tDrag0 + S(0.32))))
        for (let r = 0; r < rowGroups[i].length; r++) {
          writeRow(rowGroups[i][r].key, easeOutCubic(segProgress(t, tr.tSw0 + S(r * 0.12), tr.tSw0 + S(0.26 + r * 0.12))))
        }
      }

      for (let ci = 0; ci < tr.tapTimes.length; ci++) {
        const tapT = tr.tapTimes[ci]
        writeChip(`stack:c${i}ch${ci}`, segProgress(t, tapT, tapT + S(0.15)))
      }

      if (cur) cursors.push(cur)
    }

    const rowSnap = flashAlpha(t, tracks[3].tDrag1 - S(0.06), tracks[3].tDrag1 + S(0.24))
    if (rowSnap > 0.02 && !mobile) {
      const r0 = cardRs[0], r3 = cardRs[3]
      guides.push({ dir: 'h', y: r0.y, left: r0.x - 14, len: (r3.x + r3.w) - r0.x + 28, opacity: rowSnap * 0.84 })
      guides.push({ dir: 'h', y: r0.y + r0.h, left: r0.x - 14, len: (r3.x + r3.w) - r0.x + 28, opacity: rowSnap * 0.78 })
      marks.push({ x: r0.x, y: r0.y, opacity: rowSnap })
      marks.push({ x: r3.x + r3.w, y: r0.y + r0.h, opacity: rowSnap })
    }

    overlay?.render({ boxes, cursors, guides, marks })
  })
}

/* ------------------------------------------------------------------------
   SECTION 6: 一些乱七八糟的 (4.5s desktop / 3.3s mobile) — 5 Parallel Cursors
   ------------------------------------------------------------------------ */
function startQuirksBuild() {
  if (secStatus.quirks !== 'pending') return
  const secEl = quirksSectionRef.value
  if (!secEl) return finishSectionImmediately('quirks')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.72 : 1.0)

  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const eyeR = measureKey('quirks:eyebrow', secRect)
  const titleR = measureKey('quirks:title', secRect)
  const rects = [0, 1, 2, 3, 4].map((i) => measureKey(`quirks:card${i}`, secRect))
  const rowGroups = [0, 1, 2, 3, 4].map((i) => [0, 1, 2].map((r) => ({
    key: `quirks:q${i}r${r}`,
    rect: measureKey(`quirks:q${i}r${r}`, secRect)
  })))

  hideSectionDOM('quirks')
  const maxMap = Object.create(null)

  const collabs = [COLLABORATORS.Mia, COLLABORATORS.Nora, COLLABORATORS.Zoe, COLLABORATORS.Sam, COLLABORATORS.Evan]
  const tFrom = { x: titleR.x, y: titleR.y + titleR.h * 0.5 }
  const tTo = { x: titleR.x + titleR.w + 6, y: titleR.y + titleR.h * 0.5 }

  const tracks = rects.map((r, i) => {
    const sw = Math.min(50, r.w * 0.28), sh = Math.min(34, r.h * 0.28)
    const h0 = { x: r.x + sw, y: r.y + sh }, h1 = { x: r.x + r.w, y: r.y + r.h }
    const span = rowsSweepSpan(rowGroups[i])
    const segs = []
    let tDrag0

    if (i === 0) {
      segs.push(
        { kind: 'move', t0: S(0.05), t1: S(0.28), from: { x: -30, y: titleR.y - 16 }, to: tFrom },
        { kind: 'sweep', t0: S(0.28), t1: S(0.92), from: tFrom, to: tTo },
        { kind: 'move', t0: S(0.96), t1: S(1.18), from: tTo, to: h0 }
      )
      tDrag0 = S(1.18)
    } else {
      const from = i === 4 ? { x: secW + 34, y: r.y + 30 } : { x: r.x + r.w * 0.5, y: i % 2 === 0 ? r.y + r.h + 44 : r.y - 44 }
      const tFly0 = S(0.74 + i * 0.24)
      tDrag0 = tFly0 + S(0.28)
      segs.push({ kind: 'move', t0: tFly0, t1: tDrag0, from, to: h0 })
    }

    const tDrag1 = tDrag0 + S(0.80)
    const tSw0 = tDrag1 + S(0.16)
    const tSw1 = tSw0 + S(0.60)
    const exitTo = i === 0
      ? { x: -64, y: span.to.y + 10 }
      : i === 4
        ? { x: secW + 76, y: span.to.y + 10 }
        : { x: span.to.x + (i % 2 === 0 ? -24 : 28), y: span.to.y + 30 }

    segs.push(
      { kind: 'drag', t0: tDrag0, t1: tDrag1, from: h0, to: h1 },
      { kind: 'move', t0: tDrag1 + S(0.04), t1: tSw0, from: h1, to: span.from },
      { kind: 'sweep', t0: tSw0, t1: tSw1, from: span.from, to: span.to },
      { kind: 'exit', t0: tSw1 + S(0.04), t1: tSw1 + S(0.30), from: span.to, to: exitTo }
    )

    return { idx: i, collab: collabs[i], r, sw, sh, tDrag0, tDrag1, tSw0, tSw1, span, segments: segs }
  })

  const overlay = overlayRefs.quirks

  setActiveRunner('quirks', S(4.50), (t) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const curMap = tracks.map((tr, i) => (!mobile || i < 3) ? evalCursor(tr.collab, tr.segments, t) : null)

    bindClipToSweep('quirks:eyebrow', eyeR, curMap[0] ? curMap[0].x : tTo.x, maxMap, t, S(0.28), S(0.72))
    bindClipToSweep('quirks:title', titleR, curMap[0] ? curMap[0].x : tTo.x, maxMap, t, S(0.28), S(0.92))

    for (let i = 0; i < tracks.length; i++) {
      const tr = tracks[i]
      const cur = curMap[i]
      if (!mobile || i < 3) {
        const b = evalCrispBox(tr.collab.color, tr.r, tr.sw, tr.sh, tr.tDrag0, tr.tDrag1, t, S)
        if (b) boxes.push(b)
        writeShell(`quirks:card${i}`, easeOutCubic(segProgress(t, tr.tDrag1 - S(0.04), tr.tDrag1 + S(0.14))))
        bindRowsToSweepY(rowGroups[i], cur ? cur.y : tr.span.to.y, maxMap, t, tr.tSw0, tr.tSw1)
      } else {
        writeShell(`quirks:card${i}`, easeOutCubic(segProgress(t, tr.tDrag0, tr.tDrag0 + S(0.30))))
        for (let r = 0; r < rowGroups[i].length; r++) {
          writeRow(rowGroups[i][r].key, easeOutCubic(segProgress(t, tr.tSw0 + S(r * 0.11), tr.tSw0 + S(0.24 + r * 0.11))))
        }
      }
      if (cur) cursors.push(cur)
    }

    const rowSnap = flashAlpha(t, tracks[4].tDrag1 - S(0.06), tracks[4].tDrag1 + S(0.24))
    if (rowSnap > 0.02 && !mobile) {
      const r0 = rects[0], r4 = rects[4]
      guides.push({ dir: 'h', y: r0.y + r0.h * 0.5, left: r0.x - 14, len: (r4.x + r4.w) - r0.x + 28, opacity: rowSnap * 0.72 })
      marks.push({ x: r0.x, y: r0.y + r0.h * 0.5, opacity: rowSnap })
      marks.push({ x: r4.x + r4.w, y: r0.y + r0.h * 0.5, opacity: rowSnap })
    }

    overlay?.render({ boxes, cursors, guides, marks })
  })
}

/* ------------------------------------------------------------------------
   SECTION 7: DARK CONTACT CARD (4.6s desktop / 3.4s mobile) — 4 Crisp Cursors
   ------------------------------------------------------------------------ */
function startContactBuild() {
  if (secStatus.contact !== 'pending') return
  const secEl = contactSectionRef.value
  if (!secEl || !elMap['contact:card']) return finishSectionImmediately('contact')

  const mobile = isMobileViewport
  const S = (t) => t * (mobile ? 0.74 : 1.0)

  const secRect = secEl.getBoundingClientRect()
  const secW = secRect.width || 1000
  const r = measureKey('contact:card', secRect)
  const eyeR = measureKey('contact:eyebrow', secRect)
  const titleR = measureKey('contact:title', secRect)
  const bodyR = measureKey('contact:body', secRect)
  const ctaKeys = ['contact:cta0', 'contact:cta1', 'contact:cta2', 'contact:cta3', 'contact:cta4'].filter((k) => Boolean(elMap[k]))
  const ctaRects = ctaKeys.map((k) => measureKey(k, secRect))

  hideSectionDOM('contact')
  const maxMap = Object.create(null)

  const sw = Math.min(130, r.w * 0.22), sh = Math.min(54, r.h * 0.26)
  const h0 = { x: r.x + sw, y: r.y + sh }, h1 = { x: r.x + r.w, y: r.y + r.h }

  const kaiTrack = [
    { kind: 'move', t0: S(0.08), t1: S(0.40), from: { x: secW * 0.32, y: -16 }, to: h0 },
    { kind: 'drag', t0: S(0.40), t1: S(1.42), from: h0, to: h1 },
    { kind: 'exit', t0: S(1.48), t1: S(1.78), from: h1, to: { x: secW + 78, y: h1.y } }
  ]

  const tFrom = { x: titleR.x, y: titleR.y + titleR.h * 0.5 }
  const tTo = { x: titleR.x + titleR.w + 6, y: titleR.y + titleR.h * 0.5 }
  const adaTrack = [
    { kind: 'move', t0: S(1.22), t1: S(1.52), from: { x: -30, y: titleR.y }, to: tFrom },
    { kind: 'sweep', t0: S(1.52), t1: S(2.26), from: tFrom, to: tTo },
    { kind: 'exit', t0: S(2.30), t1: S(2.60), from: tTo, to: { x: tTo.x + 64, y: tTo.y - 22 } }
  ]

  const bodyPt = { x: bodyR.x + 2, y: bodyR.y + 12 }
  const noraTrack = [
    { kind: 'move', t0: S(1.76), t1: S(2.08), from: { x: bodyR.x + 180, y: bodyR.y + 52 }, to: bodyPt },
    { kind: 'click', t0: S(2.08), t1: S(2.20), at: bodyPt },
    { kind: 'exit', t0: S(2.20), t1: S(2.30), from: bodyPt, to: { x: bodyPt.x + 4, y: bodyPt.y } }
  ]

  const leoTrack = []
  let leoTapTimes = []
  if (!mobile && ctaRects.length > 0) {
    const startPt = { x: secW + 34, y: ctaRects[0].y + 12 }
    const tapRes = appendChipTaps(leoTrack, startPt, ctaRects, S(2.74), S(0.14), S(0.13))
    leoTapTimes = tapRes.tapTimes
    leoTrack.push({ kind: 'exit', t0: tapRes.endT + S(0.04), t1: tapRes.endT + S(0.30), from: tapRes.endPos, to: { x: secW + 76, y: tapRes.endPos.y + 16 } })
  }

  const overlay = overlayRefs.contact

  setActiveRunner('contact', S(4.60), (t) => {
    const boxes = []
    const cursors = []
    const guides = []
    const marks = []

    const kaiC = evalCursor(COLLABORATORS.Kai, kaiTrack, t)
    const adaC = evalCursor(COLLABORATORS.Ada, adaTrack, t)
    const noraC = evalCursor(COLLABORATORS.Nora, noraTrack, t)
    const leoC = evalCursor(COLLABORATORS.Leo, leoTrack, t)

    const cBox = evalCrispBox(COLLABORATORS.Kai.color, r, sw, sh, S(0.40), S(1.42), t, S)
    if (cBox) boxes.push(cBox)

    const snap = flashAlpha(t, S(1.34), S(1.64))
    if (snap > 0.02) {
      guides.push({ dir: 'v', x: r.x, top: r.y - 20, len: r.h + 40, opacity: snap * 0.85 })
      guides.push({ dir: 'v', x: r.x + r.w, top: r.y - 20, len: r.h + 40, opacity: snap * 0.85 })
      marks.push({ x: r.x, y: r.y, opacity: snap })
      marks.push({ x: r.x + r.w, y: r.y + r.h, opacity: snap })
    }

    writeShell('contact:card', easeOutCubic(segProgress(t, S(1.38), S(1.54))))
    bindClipToSweep('contact:eyebrow', eyeR, adaC ? adaC.x : tTo.x, maxMap, t, S(1.52), S(2.02))
    bindClipToSweep('contact:title', titleR, adaC ? adaC.x : tTo.x, maxMap, t, S(1.52), S(2.26))
    updateTypeSlot('contactBody', t, S(2.20), S(3.64), S(3.96))

    for (let i = 0; i < ctaKeys.length; i++) {
      const tapT = !mobile ? (leoTapTimes[i] ?? S(2.86 + i * 0.22)) : S(2.85 + i * 0.14)
      writeChip(ctaKeys[i], segProgress(t, tapT, tapT + S(0.15)))
    }

    if (kaiC) cursors.push(kaiC)
    if (adaC) cursors.push(adaC)
    if (noraC) cursors.push(noraC)
    if (leoC) cursors.push(leoC)
    overlay?.render({ boxes, cursors, guides, marks })
  })
}

const sectionStarters = {
  hero: startHeroBuild,
  partners: startPartnersBuild,
  bento: startBentoBuild,
  timeline: startTimelineBuild,
  stack: startStackBuild,
  quirks: startQuirksBuild,
  contact: startContactBuild
}

/* ========================================================================
   LIFECYCLE (SSR / no-JS / reduced-motion safe; passive scroll + lightweight IO)
   ======================================================================== */
watch(stats, () => {
  if (secStatus.bento === 'done') syncFinalStatsDOM()
})

onMounted(async () => {
  refreshSettings()
  if (!import.meta.client) return
  if (prefersReducedMotion.value) return

  isMobileViewport = window.innerWidth < 640
  await nextTick()

  scrollTrack.lastY = window.scrollY
  scrollTrack.lastT = performance.now()
  window.addEventListener('scroll', onPassiveScroll, { passive: true })

  // Initialize status for all sections; hide pending sections cleanly via direct DOM
  for (const sec of ALL_SECTIONS) {
    secStatus[sec] = 'pending'
    visState[sec] = { inView: false, ratio: 0, enteredAt: 0, immediate: false }
  }

  // Handle initial viewport (respecting scroll restoration if user refreshed mid-page)
  const heroEl = heroSectionRef.value
  const heroRect = heroEl ? heroEl.getBoundingClientRect() : null
  const heroVisibleNow = Boolean(heroRect && heroRect.bottom > 0 && heroRect.top < window.innerHeight)

  for (const sec of ALL_SECTIONS) {
    if (sec === 'hero' && !heroVisibleNow) {
      secStatus.hero = 'done'
    } else {
      hideSectionDOM(sec)
    }
  }

  if (heroVisibleNow) {
    visState.hero = { inView: true, ratio: 1, enteredAt: performance.now(), immediate: true }
    ensureLoop()
  }

  if (typeof IntersectionObserver !== 'undefined') {
    intersectionObserver = new IntersectionObserver(
      (entries) => {
        const now = performance.now()
        let needWake = false

        for (let i = 0; i < entries.length; i++) {
          const entry = entries[i]
          const sec = entry.target.getAttribute('data-section')
          if (!sec) continue

          const vs = visState[sec] || (visState[sec] = { inView: false, ratio: 0, enteredAt: 0, immediate: false })
          vs.ratio = entry.intersectionRatio

          if (entry.isIntersecting) {
            if (!vs.inView) {
              vs.inView = true
              vs.enteredAt = now
            }
            if (secStatus[sec] === 'pending') needWake = true
          } else {
            const wasInView = vs.inView
            const dwell = wasInView ? now - vs.enteredAt : 0
            vs.inView = false
            vs.enteredAt = 0

            if (secStatus[sec] === 'playing') {
              // Offscreen active section -> cancel cleanly on next rAF tick
              pendingSettleQueue.add(sec)
              needWake = true
            } else if (secStatus[sec] === 'pending') {
              // Scrolled quickly past (< 300ms dwell) or scrolled above viewport -> auto-settle so it never stays hidden
              if ((wasInView && dwell < DWELL_THRESHOLD_MS) || entry.boundingClientRect.bottom < 0) {
                pendingSettleQueue.add(sec)
                needWake = true
              }
            }
          }
        }

        if (needWake) ensureLoop()
      },
      { threshold: [0, 0.14], rootMargin: '0px 0px -4% 0px' }
    )

    const sectionEls = [
      heroSectionRef.value,
      partnersSectionRef.value,
      bentoSectionRef.value,
      timelineSectionRef.value,
      stackSectionRef.value,
      quirksSectionRef.value,
      contactSectionRef.value
    ]
    for (const el of sectionEls) {
      if (el) intersectionObserver.observe(el)
    }
  } else {
    for (const sec of ALL_SECTIONS) {
      if (sec !== 'hero') finishSectionImmediately(sec)
    }
  }
})

watch(prefersReducedMotion, (reduced) => {
  if (reduced) {
    for (const sec of ALL_SECTIONS) finishSectionImmediately(sec)
  }
})

onBeforeUnmount(() => {
  if (import.meta.client) {
    window.removeEventListener('scroll', onPassiveScroll)
  }
  if (rafId) {
    window.cancelAnimationFrame(rafId)
    rafId = 0
  }
  if (safetyTimer) {
    window.clearTimeout(safetyTimer)
    safetyTimer = 0
  }
  activeRunner = null
  if (intersectionObserver) {
    intersectionObserver.disconnect()
    intersectionObserver = null
  }
  for (const sec of ALL_SECTIONS) {
    overlayRefs[sec]?.clear()
  }
})
</script>

<style>
/* ========================================================================
   WIDE 1140PX FIGMA MULTIPLAYER PAPER ARTBOARD — STRICT MONOCHROME UI
   Unscoped so .dark always compiles reliably in Nuxt/Vue SFCs
   ======================================================================== */
.about-canvas {
  --ac-paper: #F7F5EF;
  --ac-surface: #FAF9F4;
  --ac-ink: #171614;
  --ac-secondary: #58554E;
  --ac-muted: #8A857B;
  --ac-hairline: rgba(23, 22, 20, 0.085);
  --ac-hairline-strong: rgba(23, 22, 20, 0.16);
  --ac-hatch: rgba(23, 22, 20, 0.044);
  --ac-chip-bg: rgba(23, 22, 20, 0.03);
  --ac-hover-tint: rgba(23, 22, 20, 0.028);

  position: relative;
  background-color: var(--ac-paper);
  color: var(--ac-ink);
  overflow-x: clip;
}

.dark .about-canvas {
  --ac-paper: #111113;
  --ac-surface: #151518;
  --ac-ink: #EDEAE2;
  --ac-secondary: #A5A198;
  --ac-muted: #706C64;
  --ac-hairline: rgba(237, 234, 226, 0.095);
  --ac-hairline-strong: rgba(237, 234, 226, 0.17);
  --ac-hatch: rgba(237, 234, 226, 0.034);
  --ac-chip-bg: rgba(237, 234, 226, 0.042);
  --ac-hover-tint: rgba(237, 234, 226, 0.035);
}

/* Isolated Sticky Diagonal Hatch Layer: GPU-promoted once, zero repaint on scroll & never bleeds into footer */
.about-canvas__hatch {
  position: sticky;
  top: 0;
  left: 0;
  width: 100%;
  height: 100vh;
  margin-bottom: -100vh;
  pointer-events: none;
  z-index: 0;
  contain: strict;
  transform: translateZ(0);
  background-image: repeating-linear-gradient(
    -45deg,
    var(--ac-hatch) 0px,
    var(--ac-hatch) 1px,
    transparent 1px,
    transparent 11px
  );
}

.about-canvas__frame {
  position: relative;
  z-index: 1;
  background-color: var(--ac-paper);
  border-left: 1px solid var(--ac-hairline);
  border-right: 1px solid var(--ac-hairline);
}

@media (max-width: 1140px) {
  .about-canvas__frame {
    border-left: none;
    border-right: none;
  }
}

/* Layout & Style Containment per Section & Card (Zero Cross-Section Reflow) */
.about-sec {
  contain: layout style;
}

.about-h1-box {
  contain: layout style;
}

.about-serif {
  font-family: "Songti SC", "STSong", "Noto Serif SC", "Source Han Serif SC", "SimSun", Georgia, serif;
}

.about-divider {
  border: none;
  height: 1px;
  background-color: var(--ac-hairline);
  margin: 0;
}

.about-card {
  contain: layout style;
  background-color: var(--ac-surface);
  border: 1px solid var(--ac-hairline);
  box-shadow: none;
  transition: background-color 0.2s ease, border-color 0.2s ease;
}

.about-card--interactive:hover {
  background-color: var(--ac-hover-tint);
  border-color: var(--ac-hairline-strong);
}

.about-chip {
  display: inline-flex;
  align-items: center;
  padding: 2px 7px;
  border-radius: 4px;
  font-family: SFMono-Regular, Menlo, Consolas, ui-monospace, monospace;
  font-size: 10.5px;
  line-height: 1.4;
  color: var(--ac-muted);
  background-color: var(--ac-chip-bg);
  border: 1px solid var(--ac-hairline);
}

.about-sticker {
  position: relative;
  transform: rotate(var(--sticker-tilt, 0deg));
}

.about-sticker::before {
  content: '';
  position: absolute;
  top: -5px;
  left: 50%;
  width: 34px;
  height: 10px;
  transform: translateX(-50%);
  background-color: var(--ac-hairline);
  border-radius: 2px;
  pointer-events: none;
}

@media (max-width: 639px) {
  .about-sticker {
    transform: none !important;
  }
}

.about-primary-btn {
  background-color: var(--ac-ink);
  color: var(--ac-paper);
  transition: opacity 0.2s ease;
}

.about-primary-btn:hover {
  opacity: 0.84;
}

.about-text-link {
  color: var(--ac-secondary);
  border-bottom: 1px solid transparent;
  transition: color 0.2s ease, opacity 0.2s ease, border-color 0.2s ease;
}

.about-text-link:hover {
  color: var(--ac-ink);
  border-bottom-color: var(--ac-hairline-strong);
}

.about-contact-card {
  contain: layout style;
  background-color: #171614;
  color: #F7F5EF;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.dark .about-contact-card {
  background-color: #EAE7DF;
  color: #141413;
  border-color: rgba(20, 20, 19, 0.12);
}

.about-contact-primary {
  background-color: #F7F5EF;
  color: #171614;
  transition: opacity 0.2s ease;
}

.dark .about-contact-primary {
  background-color: #171614;
  color: #F7F5EF;
}

.about-contact-primary:hover {
  opacity: 0.85;
}

.about-contact-link {
  transition: opacity 0.2s ease;
}

.about-contact-link:hover {
  opacity: 0.65;
}

.about-sec h1 {
  font-size: clamp(2.5rem, 5.2vw, 3.45rem);
}

/* ========================================================================
   FIGMA MULTIPLAYER OVERLAY PRIMITIVES (Transient — cleared once done)
   No blur/drop-shadow/box-shadow on moving nodes -> crisp GPU compositing
   ======================================================================== */
.about-stage-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: visible;
  z-index: 20;
}

.about-sel-box {
  position: absolute;
  top: 0;
  left: 0;
  border: 1.5px solid;
  border-radius: 2px;
  box-sizing: border-box;
  will-change: transform, width, height, opacity;
}

.about-handle {
  position: absolute;
  width: 7px;
  height: 7px;
  background: #FFFFFF;
  border: 1.5px solid;
  border-radius: 1px;
  box-sizing: border-box;
  transition: transform 0.1s ease, background-color 0.1s ease;
}

.dark .about-handle {
  background: #151518;
}

.about-handle.is-grabbed {
  transform: scale(1.45);
  outline: 1.5px solid rgba(255, 255, 255, 0.8);
}

.dark .about-handle.is-grabbed {
  outline: 1.5px solid rgba(17, 17, 19, 0.85);
}

.about-handle--tl { top: -4px; left: -4px; }
.about-handle--tr { top: -4px; right: -4px; }
.about-handle--bl { bottom: -4px; left: -4px; }
.about-handle--br { bottom: -4px; right: -4px; }

.about-dim-pill {
  position: absolute;
  left: 50%;
  bottom: -24px;
  transform: translateX(-50%);
  padding: 1.5px 6px;
  border-radius: 3px;
  font-family: SFMono-Regular, Menlo, Consolas, ui-monospace, monospace;
  font-size: 10px;
  line-height: 1.35;
  font-weight: 600;
  color: #FFFFFF;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
  letter-spacing: 0.02em;
}

.about-cursor {
  position: absolute;
  top: 0;
  left: 0;
  display: inline-flex;
  align-items: flex-start;
  will-change: transform, opacity;
  z-index: 30;
}

.about-cursor__arrow {
  display: block;
  transition: transform 0.07s ease-out;
  transform-origin: 1px 1px;
}

.about-cursor.is-pressing .about-cursor__arrow {
  transform: translate(1px, 2.5px) scale(0.88);
}

.about-cursor__tap {
  position: absolute;
  left: 1px;
  top: 1px;
  width: 14px;
  height: 14px;
  border-radius: 999px;
  border: 1.5px solid;
  pointer-events: none;
  box-sizing: border-box;
}

.about-cursor__tag {
  margin-left: 3px;
  margin-top: 11px;
  padding: 1px 6px;
  border-radius: 999px;
  border-top-left-radius: 2px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  font-family: "Inter Variable", system-ui, sans-serif;
  font-size: 10px;
  line-height: 1.45;
  font-weight: 600;
  color: #FFFFFF;
  white-space: nowrap;
}

.about-guide {
  position: absolute;
  background-color: #EF4444;
  z-index: 15;
}

.about-guide--v {
  width: 1px;
}

.about-guide--h {
  height: 1px;
}

.about-crosshair {
  position: absolute;
  top: 0;
  left: 0;
  width: 9px;
  height: 9px;
  margin-left: -4.5px;
  margin-top: -4.5px;
  z-index: 16;
}

.about-crosshair::before,
.about-crosshair::after {
  content: '';
  position: absolute;
  background-color: #EF4444;
}

.about-crosshair::before {
  left: 4px;
  top: 0;
  width: 1px;
  height: 9px;
}

.about-crosshair::after {
  top: 4px;
  left: 0;
  height: 1px;
  width: 9px;
}

.about-ibeam {
  position: relative;
  display: inline-block;
  width: 2px;
  height: 1.05em;
  margin-left: 1px;
  vertical-align: -0.15em;
  background-color: #E07A3D;
  animation: about-ibeam-blink 0.85s steps(1, end) infinite;
}

.about-ibeam__flag {
  position: absolute;
  left: -1px;
  top: -15px;
  padding: 0 5px;
  border-radius: 3px 3px 3px 0;
  background-color: #E07A3D;
  color: #FFFFFF;
  font-family: "Inter Variable", system-ui, sans-serif;
  font-size: 9.5px;
  font-weight: 600;
  line-height: 15px;
  white-space: nowrap;
}

@keyframes about-ibeam-blink {
  0%, 56% { opacity: 1; }
  57%, 100% { opacity: 0.15; }
}

@media (prefers-reduced-motion: reduce) {
  .about-ibeam {
    animation: none;
  }
  .about-sticker {
    transform: none !important;
  }
}
</style>

<template>
  <div
    class="echo-wall max-w-5xl mx-auto px-4 sm:px-6 pt-6 pb-24"
    :class="{ 'echo-wall--dark': isDarkActive }"
  >
    <!-- =========================================================
         EDITORIAL BENTO HEADER
         ========================================================= -->
    <header class="mb-8 animate-fade-in-up">
      <div class="flex flex-col md:flex-row md:items-end justify-between gap-5">
        <div class="min-w-0">
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-[11px] font-mono font-medium mb-3.5 apple-glass text-txt-secondary dark:text-txt-dark-secondary">
            <span class="w-1.5 h-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF]"></span>
            <span>ECHO WALL · 回声漫游墙</span>
          </div>

          <h1 class="font-sans text-3.5xl sm:text-4xl font-bold tracking-tight text-txt dark:text-txt-dark">
            留言板
          </h1>
          <p class="text-sm sm:text-[15px] text-txt-secondary dark:text-txt-dark-secondary mt-2 max-w-xl leading-relaxed">
            把路过时的灵光、问候或一段慢聊留在这里，让每一声回响在花园里轻轻落座。
          </p>

          <!-- Live Wall Telemetry Pills -->
          <div class="flex flex-wrap items-center gap-2 mt-4 text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
            <span class="px-2.5 py-1 rounded-full bg-black/[0.04] dark:bg-white/[0.06] text-txt dark:text-txt-dark">
              总回声 <strong class="font-semibold">{{ totalAll }}</strong> 条
            </span>
            <span class="px-2.5 py-1 rounded-full bg-black/[0.04] dark:bg-white/[0.06]">
              当前视图 <strong class="text-txt dark:text-txt-dark font-semibold">{{ total }}</strong> 张卡片
            </span>
          </div>
        </div>

        <div class="flex items-center gap-2.5 self-start md:self-auto shrink-0">
          <NuxtLink
            to="/moments"
            class="px-4 py-2 rounded-full apple-glass text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast"
          >
            ← 去谈天说地
          </NuxtLink>
          <button
            type="button"
            @click="focusComposer"
            class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm cursor-pointer inline-flex items-center gap-1.5"
          >
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M12 20h9" />
              <path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z" />
            </svg>
            <span>写下回声</span>
          </button>
        </div>
      </div>
    </header>

    <!-- =========================================================
         INTERACTIVE ECHO STUDIO COMPOSER DOCK
         ========================================================= -->
    <section
      ref="composerSectionRef"
      class="mb-9 animate-fade-in-up"
    >
      <div
        v-if="isAuthenticated"
        class="echo-studio rounded-3xl p-5 sm:p-6 transition-all duration-300"
        :class="{ 'echo-studio--focused': composerFocused }"
      >
        <form @submit.prevent="submitMessage(null)">
          <!-- Identity & 7-Segment Weekly Energy Meter -->
          <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 mb-4">
            <div class="flex items-center gap-2.5 min-w-0">
              <img
                :src="user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')"
                :alt="user?.displayName || 'User'"
                class="w-8 h-8 rounded-xl object-cover ring-1 ring-black/10 dark:ring-white/15 shrink-0"
                :class="{ 'pixel-crisp': isPixelAvatar(user?.avatarUrl || (isAdmin ? '/avatar.jpg' : '/avatars/pixel-cat.svg')) }"
              />
              <div class="min-w-0">
                <div class="flex items-center gap-2">
                  <span class="text-sm font-semibold text-txt dark:text-txt-dark truncate max-w-[11rem] sm:max-w-[16rem]" :title="user?.displayName">
                    {{ user?.displayName }}
                  </span>
                  <span
                    v-if="isAdmin"
                    class="px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shrink-0"
                  >
                    园丁 · 无限畅写
                  </span>
                </div>
              </div>
            </div>

            <!-- Non-admin 7-segment sleek weekly quota energy meter -->
            <div
              v-if="!isAdmin"
              class="inline-flex items-center gap-2.5 px-3 py-1.5 rounded-full bg-black/[0.035] dark:bg-white/[0.05] border border-border/60 dark:border-border-dark/60 self-start sm:self-auto"
              :title="`非管理员每周限 ${limitCount} 次留言/回复，下周一 00:00 自动补满`"
            >
              <div class="flex items-center gap-1" aria-hidden="true">
                <span
                  v-for="idx in limitCount"
                  :key="idx"
                  class="w-2.5 h-1.5 rounded-full transition-colors duration-200"
                  :class="
                    idx <= remainingCount
                      ? 'bg-[#141413] dark:bg-[#F4F3EF]'
                      : 'bg-black/[0.12] dark:bg-white/[0.14]'
                  "
                ></span>
              </div>
              <span class="text-[11px] font-mono text-txt-secondary dark:text-txt-dark-secondary whitespace-nowrap">
                本周额度 <strong class="text-txt dark:text-txt-dark font-semibold">{{ remainingCount }}/{{ limitCount }}</strong>
              </span>
            </div>
          </div>

          <!-- Vibe Frequency Stamp Selector -->
          <div class="flex flex-wrap items-center gap-1.5 mb-3.5">
            <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mr-1">频率印章:</span>
            <button
              v-for="v in VIBE_OPTIONS"
              :key="v.value"
              type="button"
              :disabled="quotaExhausted"
              :aria-pressed="selectedMood === v.value"
              @click="selectedMood = selectedMood === v.value ? '' : v.value"
              class="px-2.5 py-1 rounded-full text-[11px] font-medium border transition-all duration-200 cursor-pointer inline-flex items-center gap-1 disabled:opacity-45"
              :class="
                selectedMood === v.value
                  ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] border-transparent shadow-xs'
                  : 'bg-transparent border-border/70 dark:border-border-dark/70 text-txt-secondary dark:text-txt-dark-secondary hover:border-txt/35 dark:hover:border-txt-dark/35 hover:text-txt dark:hover:text-txt-dark'
              "
            >
              <span aria-hidden="true">{{ v.icon }}</span>
              <span>{{ v.label }}</span>
            </button>
          </div>

          <!-- Composer Textarea -->
          <div class="relative">
            <textarea
              ref="composerTextareaRef"
              v-model="newContent"
              rows="3"
              required
              maxlength="1000"
              :disabled="quotaExhausted"
              @focus="composerFocused = true"
              @blur="composerFocused = false"
              @keydown="handleComposerKeydown"
              :placeholder="quotaExhausted ? '本周 7 次留言额度已用完，下周一 00:00 自动重置...' : '写下此刻的想法、问候或想交流的话题...（Ctrl / ⌘ + Enter 快速投递）'"
              class="w-full px-4 py-3.5 rounded-2xl text-sm leading-relaxed bg-black/[0.025] dark:bg-white/[0.035] border border-border/75 dark:border-border-dark/75 focus:border-[#141413]/45 dark:focus:border-[#F4F3EF]/45 focus:bg-white/75 dark:focus:bg-white/[0.05] text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted outline-none resize-none transition-all duration-200 disabled:opacity-60 disabled:cursor-not-allowed"
            ></textarea>
          </div>

          <!-- One-Click Icebreakers (shown when empty & not exhausted) -->
          <div v-if="!newContent.trim() && !quotaExhausted" class="mt-2.5 flex flex-wrap items-center gap-1.5">
            <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mr-0.5">灵感速填:</span>
            <button
              v-for="prompt in ICEBREAKERS"
              :key="prompt"
              type="button"
              @click="applyIcebreaker(prompt)"
              class="px-2.5 py-1 rounded-full text-[11px] bg-black/[0.03] dark:bg-white/[0.045] hover:bg-black/[0.07] dark:hover:bg-white/[0.09] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer"
            >
              {{ prompt }}
            </button>
          </div>

          <!-- Quota Exhausted Banner -->
          <div v-if="quotaExhausted" class="mt-3 px-3.5 py-2.5 rounded-2xl border border-amber-500/30 bg-amber-500/10 text-xs text-amber-700 dark:text-amber-300">
            本周 7 次留言与回复额度已用完，下周一 00:00 自动恢复满格。
          </div>

          <!-- Bottom Action Bar: Kaomoji Picker + Progress Ring + Submit -->
          <div class="mt-3.5 pt-3 border-t border-border/40 dark:border-border-dark/40 flex flex-wrap items-center justify-between gap-3">
            <div class="relative flex items-center gap-2">
              <button
                type="button"
                :disabled="quotaExhausted"
                @click="kaomojiOpen = !kaomojiOpen"
                class="px-3 py-1.5 rounded-full border border-border/75 dark:border-border-dark/75 text-xs text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark hover:border-txt/30 dark:hover:border-txt-dark/30 transition-colors cursor-pointer disabled:opacity-45"
              >
                ( ´ ▽ ` )ﾉ 表情符号
              </button>

              <Transition name="pop-fade">
                <div
                  v-if="kaomojiOpen"
                  class="absolute left-0 bottom-full mb-2 z-30 p-2 rounded-2xl apple-glass shadow-xl border border-border/70 dark:border-border-dark/70 flex flex-wrap gap-1 w-64 sm:w-72"
                >
                  <button
                    v-for="sym in QUICK_SYMBOLS"
                    :key="sym"
                    type="button"
                    @click="insertSymbol(sym)"
                    class="px-2.5 py-1 rounded-xl text-xs hover:bg-black/[0.06] dark:hover:bg-white/[0.09] text-txt dark:text-txt-dark transition-colors cursor-pointer"
                  >
                    {{ sym }}
                  </button>
                </div>
              </Transition>

              <span class="hidden sm:inline text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
                ⌘ / Ctrl + Enter 投递
              </span>
            </div>

            <div class="flex items-center gap-3">
              <!-- Circular Character Progress Ring -->
              <div class="inline-flex items-center gap-1.5" :title="`已输入 ${newContent.length} / 1000 字`">
                <svg class="w-4 h-4 -rotate-90" viewBox="0 0 20 20" aria-hidden="true">
                  <circle cx="10" cy="10" r="7.5" fill="none" stroke="currentColor" stroke-width="2" class="text-black/[0.08] dark:text-white/[0.12]" />
                  <circle
                    cx="10"
                    cy="10"
                    r="7.5"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="2"
                    stroke-linecap="round"
                    :stroke-dasharray="47.12"
                    :stroke-dashoffset="47.12 * (1 - Math.min(1, newContent.length / 1000))"
                    :class="newContent.length > 900 ? 'text-amber-500' : 'text-[#141413] dark:text-[#F4F3EF]'"
                  />
                </svg>
                <span class="text-[11px] font-mono tabular-nums text-txt-muted dark:text-txt-dark-muted">
                  {{ newContent.length }}/1000
                </span>
              </div>

              <button
                type="submit"
                :disabled="submitting || quotaExhausted || !newContent.trim()"
                class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer inline-flex items-center gap-1.5"
              >
                <span>{{ submitting ? '投递中…' : '投递回声' }}</span>
                <span aria-hidden="true">↵</span>
              </button>
            </div>
          </div>
        </form>
      </div>

      <!-- Guest Frosted Login Dock -->
      <div
        v-else
        class="echo-studio rounded-3xl p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
      >
        <div class="flex items-start gap-3.5">
          <div class="w-10 h-10 rounded-2xl bg-black/[0.05] dark:bg-white/[0.07] flex items-center justify-center text-txt dark:text-txt-dark shrink-0">
            <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
            </svg>
          </div>
          <div>
            <p class="text-sm font-semibold text-txt dark:text-txt-dark">登录后在回声墙留下一张明信片</p>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1">
              游客可自由漫游浏览全部回声；登录后每周拥有 7 次留言与回复额度。
            </p>
          </div>
        </div>
        <button
          type="button"
          @click="openAuthModal('login')"
          class="px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-sm shrink-0 cursor-pointer"
        >
          登录 / 注册
        </button>
      </div>
    </section>

    <!-- =========================================================
         INTERACTIVE FILTER, SORT & LAYOUT SWITCHER TOOLBAR
         ========================================================= -->
    <section class="mb-7 flex flex-col lg:flex-row lg:items-center justify-between gap-3 animate-fade-in-up">
      <!-- Filter Chips -->
      <div class="flex flex-wrap items-center gap-1.5">
        <button
          v-for="tab in FILTER_TABS"
          :key="tab.value"
          type="button"
          :aria-pressed="activeFilter === tab.value"
          @click="selectFilter(tab.value)"
          class="px-3 py-1.5 rounded-full text-xs font-medium transition-all duration-200 cursor-pointer inline-flex items-center gap-1"
          :class="
            activeFilter === tab.value
              ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shadow-xs font-semibold'
              : 'apple-glass text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'
          "
        >
          <span v-if="tab.icon" aria-hidden="true">{{ tab.icon }}</span>
          <span>{{ tab.label }}</span>
        </button>
      </div>

      <!-- Sort + View Mode Controls -->
      <div class="flex items-center gap-2 self-start lg:self-auto shrink-0">
        <!-- Sort Segmented Control -->
        <div class="ios-segmented-tray inline-flex items-center gap-0.5 p-0.5">
          <button
            type="button"
            :aria-pressed="sortBy === 'latest'"
            @click="selectSort('latest')"
            class="px-3 py-1 rounded-full text-[11px] font-medium transition-all cursor-pointer"
            :class="sortBy === 'latest' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary'"
          >
            最新
          </button>
          <button
            type="button"
            :aria-pressed="sortBy === 'popular'"
            @click="selectSort('popular')"
            class="px-3 py-1 rounded-full text-[11px] font-medium transition-all cursor-pointer"
            :class="sortBy === 'popular' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary'"
          >
            最热
          </button>
        </div>

        <!-- View Mode Toggle (2-Col Masonry vs 1-Col Stream) -->
        <div class="hidden md:inline-flex items-center gap-0.5 p-0.5 ios-segmented-tray" role="group" aria-label="视图布局切换">
          <button
            type="button"
            title="双栏漫游视图"
            aria-label="双栏漫游视图"
            :aria-pressed="viewMode === 'masonry'"
            @click="setViewMode('masonry')"
            class="w-7 h-7 rounded-full flex items-center justify-center transition-all cursor-pointer"
            :class="viewMode === 'masonry' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs' : 'text-txt-muted hover:text-txt dark:hover:text-txt-dark'"
          >
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <rect x="3" y="3" width="7.5" height="9" rx="1.5" />
              <rect x="13.5" y="3" width="7.5" height="6" rx="1.5" />
              <rect x="3" y="15" width="7.5" height="6" rx="1.5" />
              <rect x="13.5" y="12" width="7.5" height="9" rx="1.5" />
            </svg>
          </button>
          <button
            type="button"
            title="单列阅读视图"
            aria-label="单列阅读视图"
            :aria-pressed="viewMode === 'stream'"
            @click="setViewMode('stream')"
            class="w-7 h-7 rounded-full flex items-center justify-center transition-all cursor-pointer"
            :class="viewMode === 'stream' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-xs' : 'text-txt-muted hover:text-txt dark:hover:text-txt-dark'"
          >
            <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <rect x="3" y="4" width="18" height="6" rx="1.5" />
              <rect x="3" y="14" width="18" height="6" rx="1.5" />
            </svg>
          </button>
        </div>
      </div>
    </section>

    <!-- Load Error Retry Bar -->
    <div v-if="loadError && messages.length" class="mb-6 px-4 py-3 rounded-2xl border border-red-500/25 bg-red-500/10 flex flex-wrap items-center justify-between gap-2 text-xs text-red-600 dark:text-red-400">
      <span class="[overflow-wrap:anywhere]">{{ loadError }}</span>
      <button type="button" :disabled="pending" class="shrink-0 font-semibold hover:underline disabled:opacity-50 cursor-pointer" @click="refresh()">
        {{ pending ? '加载中…' : '重试' }}
      </button>
    </div>

    <!-- =========================================================
         SPATIAL POSTCARD WALL (2-COLUMN MASONRY OR 1-COLUMN STREAM)
         ========================================================= -->
    <div v-if="pending && !messages.length" class="grid grid-cols-1 md:grid-cols-2 gap-5">
      <div v-for="i in 4" :key="i" class="tonal-card p-6 animate-pulse space-y-3">
        <div class="flex items-center gap-3">
          <div class="w-9 h-9 rounded-xl bg-border/40 dark:bg-border-dark/40"></div>
          <div class="space-y-1.5 flex-1">
            <div class="h-3.5 w-24 rounded bg-border/40 dark:bg-border-dark/40"></div>
            <div class="h-2.5 w-16 rounded bg-border/30 dark:bg-border-dark/30"></div>
          </div>
        </div>
        <div class="h-4 w-full rounded bg-border/35 dark:bg-border-dark/35"></div>
        <div class="h-4 w-3/4 rounded bg-border/30 dark:bg-border-dark/30"></div>
      </div>
    </div>

    <div
      v-else-if="messages.length"
      :class="[
        viewMode === 'masonry'
          ? 'columns-1 md:columns-2 gap-5'
          : 'max-w-3xl mx-auto space-y-5',
        { 'opacity-65 transition-opacity duration-200': pending }
      ]"
    >
      <article
        v-for="msg in messages"
        :key="msg.id"
        @pointermove="handleCardPointerMove"
        class="echo-postcard relative rounded-3xl p-5 sm:p-6 transition-all duration-300"
        :class="[
          viewMode === 'masonry' ? 'break-inside-avoid mb-5' : '',
          msg.isPinned || msg.isAdmin ? 'echo-postcard--featured' : ''
        ]"
      >
        <!-- Top Metadata Row -->
        <div class="flex items-start justify-between gap-3 mb-3.5">
          <div class="flex items-center gap-3 min-w-0">
            <img
              v-if="msg.authorAvatar"
              :src="msg.authorAvatar"
              :alt="msg.authorName"
              class="w-9 h-9 rounded-xl object-cover ring-1 ring-black/10 dark:ring-white/15 shrink-0"
              :class="{ 'pixel-crisp': isPixelAvatar(msg.authorAvatar) }"
            />
            <div
              v-else
              class="w-9 h-9 rounded-xl bg-black/[0.06] dark:bg-white/[0.09] text-txt dark:text-txt-dark flex items-center justify-center font-sans font-bold text-sm shrink-0"
            >
              {{ (msg.authorName || 'G').charAt(0).toUpperCase() }}
            </div>

            <div class="min-w-0">
              <div class="flex items-center gap-1.5 min-w-0">
                <span class="text-sm font-semibold text-txt dark:text-txt-dark truncate max-w-[9rem] sm:max-w-[13rem]" :title="msg.authorName">
                  {{ msg.authorName }}
                </span>
                <span
                  v-if="msg.isAdmin"
                  class="px-1.5 py-0.5 rounded-md text-[10px] font-mono font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] shrink-0"
                >
                  园丁
                </span>
              </div>
              <time
                :title="formatTime(msg.createdAt)"
                class="block text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mt-0.5"
              >
                {{ formatRelativeTime(msg.createdAt) }}
              </time>
            </div>
          </div>

          <!-- Right Stamps: Pinned / Mood Vibe / Serial -->
          <div class="flex flex-wrap items-center justify-end gap-1.5 shrink-0">
            <span
              v-if="msg.isPinned"
              class="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]"
            >
              置顶
            </span>
            <span
              v-if="vibeMeta(msg.mood)"
              class="px-2 py-0.5 rounded-full text-[10px] font-medium border inline-flex items-center gap-1"
              :class="vibeMeta(msg.mood).pillClass"
            >
              <span aria-hidden="true">{{ vibeMeta(msg.mood).icon }}</span>
              <span>{{ vibeMeta(msg.mood).short }}</span>
            </span>
            <span class="text-[10px] font-mono text-txt-muted/65 dark:text-txt-dark-muted/65">
              #{{ String(msg.id).padStart(3, '0') }}
            </span>
          </div>
        </div>

        <!-- Postcard Message Body -->
        <p class="text-[14.5px] leading-[1.8] text-txt dark:text-txt-dark whitespace-pre-wrap [overflow-wrap:anywhere] mb-4">
          {{ msg.content }}
        </p>

        <!-- Interactive Action Strip -->
        <div class="pt-3 border-t border-border/35 dark:border-border-dark/35 flex items-center justify-between gap-2 text-xs">
          <div class="flex items-center gap-1.5">
            <!-- Heart Resonance Button -->
            <button
              type="button"
              @click="toggleLike(msg)"
              :disabled="likePending.has(msg.id)"
              class="px-2.5 py-1 rounded-full border inline-flex items-center gap-1.5 transition-all duration-200 cursor-pointer disabled:opacity-50"
              :class="
                msg.likedByMe
                  ? 'bg-rose-500/10 border-rose-500/30 text-rose-600 dark:text-rose-400'
                  : 'border-border/70 dark:border-border-dark/70 text-txt-secondary dark:text-txt-dark-secondary hover:border-txt/30 dark:hover:border-txt-dark/30 hover:text-txt dark:hover:text-txt-dark'
              "
              :aria-pressed="Boolean(msg.likedByMe)"
            >
              <svg
                class="w-3.5 h-3.5 transition-transform duration-200"
                :class="{ 'scale-110': msg.likedByMe }"
                viewBox="0 0 24 24"
                :fill="msg.likedByMe ? 'currentColor' : 'none'"
                stroke="currentColor"
                stroke-width="2"
                aria-hidden="true"
              >
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
              </svg>
              <span class="font-mono tabular-nums">{{ msg.likesCount || 0 }}</span>
            </button>

            <!-- Reply Toggle Button -->
            <button
              type="button"
              @click="startReply(msg)"
              class="px-2.5 py-1 rounded-full border inline-flex items-center gap-1.5 transition-all duration-200 cursor-pointer"
              :class="
                replyingTo === msg.id
                  ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] border-transparent'
                  : 'border-border/70 dark:border-border-dark/70 text-txt-secondary dark:text-txt-dark-secondary hover:border-txt/30 dark:hover:border-txt-dark/30 hover:text-txt dark:hover:text-txt-dark'
              "
            >
              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              </svg>
              <span>{{ msg.replies?.length ? msg.replies.length : '回复' }}</span>
            </button>
          </div>

          <div class="flex items-center gap-1.5">
            <!-- Admin Pin / Unpin -->
            <button
              v-if="isAdmin"
              type="button"
              @click="togglePin(msg)"
              :disabled="pinPending.has(msg.id)"
              class="px-2.5 py-1 rounded-full text-[11px] font-medium text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.06] transition-colors cursor-pointer disabled:opacity-45"
            >
              {{ msg.isPinned ? '取消置顶' : '置顶' }}
            </button>

            <!-- Delete Trigger (opens glass modal) -->
            <button
              v-if="isAdmin || (user && msg.userId === user.id)"
              type="button"
              @click="pendingDelete = msg"
              :disabled="deletePending.has(msg.id)"
              class="px-2.5 py-1 rounded-full text-[11px] font-medium text-txt-muted dark:text-txt-dark-muted hover:text-red-500 hover:bg-red-500/10 transition-colors cursor-pointer disabled:opacity-45"
            >
              删除
            </button>
          </div>
        </div>

        <!-- Threaded Reply Rail -->
        <div v-if="msg.replies?.length || replyingTo === msg.id" class="mt-4 pt-3.5 border-t border-border/30 dark:border-border-dark/30">
          <div v-if="msg.replies?.length" class="border-l-2 border-border/65 dark:border-border-dark/65 pl-3.5 space-y-2.5 mb-3">
            <div
              v-for="r in visibleReplies(msg)"
              :key="r.id"
              class="p-3 rounded-2xl transition-colors"
              :class="
                r.isAdmin
                  ? 'bg-black/[0.045] dark:bg-white/[0.06] border border-border/60 dark:border-border-dark/60'
                  : 'bg-black/[0.02] dark:bg-white/[0.025]'
              "
            >
              <div class="flex items-center justify-between gap-2 text-xs mb-1">
                <div class="flex items-center gap-1.5 min-w-0">
                  <span class="font-semibold text-txt dark:text-txt-dark truncate max-w-[8rem] sm:max-w-[11rem]" :title="r.authorName">
                    {{ r.authorName }}
                  </span>
                  <span
                    v-if="r.isAdmin"
                    class="px-1.5 py-0.2 rounded text-[9px] font-mono bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] font-semibold shrink-0"
                  >
                    园丁回信
                  </span>
                </div>

                <div class="flex items-center gap-2 shrink-0">
                  <button
                    type="button"
                    @click="toggleLike(r)"
                    :disabled="likePending.has(r.id)"
                    class="inline-flex items-center gap-0.5 text-[10px] transition-colors cursor-pointer disabled:opacity-50"
                    :class="r.likedByMe ? 'text-rose-500' : 'text-txt-muted hover:text-rose-500'"
                  >
                    <svg class="w-3 h-3" viewBox="0 0 24 24" :fill="r.likedByMe ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2" aria-hidden="true">
                      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
                    </svg>
                    <span class="font-mono tabular-nums">{{ r.likesCount || 0 }}</span>
                  </button>
                  <span :title="formatTime(r.createdAt)" class="text-[10px] font-mono text-txt-muted">
                    {{ formatRelativeTime(r.createdAt) }}
                  </span>
                  <button
                    v-if="isAdmin || (user && r.userId === user.id)"
                    type="button"
                    @click="pendingDelete = r"
                    :disabled="deletePending.has(r.id)"
                    class="text-[10px] text-txt-muted hover:text-red-500 cursor-pointer disabled:opacity-50"
                  >
                    删
                  </button>
                </div>
              </div>
              <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary leading-relaxed whitespace-pre-wrap [overflow-wrap:anywhere]">
                {{ r.content }}
              </p>
            </div>

            <!-- Smart Collapse Toggle for long threads -->
            <button
              v-if="msg.replies.length > 3"
              type="button"
              @click="toggleExpandReplies(msg.id)"
              class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer"
            >
              {{ expandedReplies.has(msg.id) ? '收起对话 ↑' : `展开其余 ${msg.replies.length - 2} 条对话 ↓` }}
            </button>
          </div>

          <!-- Inline Reply Input -->
          <form
            v-if="replyingTo === msg.id && isAuthenticated"
            @submit.prevent="submitMessage(msg.id)"
            class="flex items-center gap-2"
          >
            <input
              :ref="(el) => setReplyInputRef(msg.id, el)"
              v-model="replyContent"
              type="text"
              required
              maxlength="1000"
              :disabled="quotaExhausted"
              @keydown.esc.stop.prevent="replyingTo = null"
              :placeholder="quotaExhausted ? '本周 7 次额度已用完...' : `回复 ${msg.authorName}...（Esc 取消）`"
              class="flex-1 min-w-0 px-3.5 py-2 rounded-xl text-xs bg-black/[0.03] dark:bg-white/[0.04] border border-border/80 dark:border-border-dark/80 focus:border-[#141413]/45 dark:focus:border-[#F4F3EF]/45 text-txt dark:text-txt-dark outline-none disabled:opacity-60"
            />
            <button
              type="submit"
              :disabled="replySubmitting || quotaExhausted || !replyContent.trim()"
              class="px-4 py-2 rounded-xl bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer shrink-0 disabled:opacity-40 disabled:cursor-not-allowed"
            >
              {{ replySubmitting ? '发送中…' : '发送' }}
            </button>
          </form>
        </div>
      </article>
    </div>

    <!-- Error / Empty States -->
    <div v-else-if="loadError" class="tonal-card p-12 text-center">
      <p class="text-sm text-red-500 mb-4 [overflow-wrap:anywhere]">{{ loadError }}</p>
      <button
        type="button"
        :disabled="pending"
        class="px-5 py-2 rounded-full border border-border dark:border-border-dark text-xs font-medium text-txt dark:text-txt-dark hover:border-txt/35 cursor-pointer disabled:opacity-50"
        @click="refresh()"
      >
        {{ pending ? '加载中…' : '重新加载回声' }}
      </button>
    </div>

    <div v-else class="tonal-card p-14 text-center">
      <p class="font-sans text-lg font-semibold text-txt dark:text-txt-dark mb-1.5">
        {{ activeFilter ? '这个频率下还没有回声' : '回声墙还很安静' }}
      </p>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-5">
        {{ activeFilter ? '试试切换其他筛选标签，或成为第一个在此频率发声的人。' : '写下第一张明信片，开启花园对话吧！' }}
      </p>
      <button
        v-if="activeFilter"
        type="button"
        @click="selectFilter('')"
        class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 cursor-pointer"
      >
        查看全部回声
      </button>
    </div>

    <!-- Pagination -->
    <PaginationBar
      :current-page="currentPage"
      :total-pages="totalPages"
      :total-items="total"
      item-label="张回声卡片"
      @change="goToPage"
    />

    <!-- =========================================================
         CUSTOM FROSTED-GLASS DELETE CONFIRMATION MODAL
         ========================================================= -->
    <Transition name="pop-fade">
      <div
        v-if="pendingDelete"
        class="fixed inset-0 z-[110] flex items-center justify-center p-4 bg-black/35 backdrop-blur-xs"
        role="dialog"
        aria-modal="true"
        aria-labelledby="delete-modal-title"
        @click.self="pendingDelete = null"
      >
        <div class="w-full max-w-sm rounded-3xl apple-glass p-6 shadow-2xl border border-white/60 dark:border-white/10">
          <h3 id="delete-modal-title" class="font-sans text-base font-bold text-txt dark:text-txt-dark">
            确认删除这条留言？
          </h3>
          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-2 leading-relaxed line-clamp-3">
            「{{ pendingDelete.content }}」
          </p>
          <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted mt-2">
            删除后无法恢复{{ pendingDelete.parentId ? '' : '，其下回复也会一并移除' }}。
          </p>
          <div class="flex items-center justify-end gap-2.5 mt-6">
            <button
              type="button"
              @click="pendingDelete = null"
              class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
            >
              取消
            </button>
            <button
              type="button"
              @click="confirmDelete"
              class="px-4 py-2 rounded-full bg-red-500 hover:bg-red-600 text-white text-xs font-semibold active:scale-95 transition-all cursor-pointer"
            >
              确认删除
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
useHead({ title: '留言板 · 回声漫游墙 | EchoGarden' })

const PAGE_SIZE = 12

const route = useRoute()
const router = useRouter()
const nuxtApp = useNuxtApp()
const { user, isAuthenticated, isAdmin, openAuthModal, authFetch } = useAuth()
const toast = useToast()
const colorMode = useColorMode()
const domDark = ref(false)
const isDarkActive = computed(() => colorMode.value === 'dark' || domDark.value)

const VIBE_OPTIONS = [
  {
    value: 'visit',
    icon: '👋',
    label: '串门打卡',
    short: '串门',
    pillClass: 'bg-amber-500/10 border-amber-500/25 text-amber-700 dark:text-amber-300'
  },
  {
    value: 'spark',
    icon: '✨',
    label: '灵感共鸣',
    short: '共鸣',
    pillClass: 'bg-sky-500/10 border-sky-500/25 text-sky-700 dark:text-sky-300'
  },
  {
    value: 'coffee',
    icon: '☕',
    label: '慢聊一杯',
    short: '慢聊',
    pillClass: 'bg-orange-500/10 border-orange-500/25 text-orange-700 dark:text-orange-300'
  },
  {
    value: 'idea',
    icon: '💡',
    label: '提问交流',
    short: '交流',
    pillClass: 'bg-slate-500/10 border-slate-500/25 text-slate-700 dark:text-slate-300'
  },
  {
    value: 'night',
    icon: '🌙',
    label: '深夜回声',
    short: '深夜',
    pillClass: 'bg-indigo-500/10 border-indigo-500/25 text-indigo-700 dark:text-indigo-300'
  }
]

const VIBE_MAP = Object.fromEntries(VIBE_OPTIONS.map(v => [v.value, v]))

const FILTER_TABS = [
  { value: '', label: '全部回声', icon: '' },
  { value: 'gardener', label: '园丁互动', icon: '✦' },
  ...VIBE_OPTIONS.map(v => ({ value: v.value, label: v.short, icon: v.icon }))
]

const ICEBREAKERS = [
  '偶然路过，很喜欢这里的极简质感 ✦',
  '来花园串个门，祝新的一周顺利 ☕',
  '看完文章收获很大，留下一声回响！'
]

const QUICK_SYMBOLS = [
  '( ´ ▽ ` )ﾉ',
  '(｡•̀ᴗ-)✧',
  '(˘︶˘).｡.:*♡',
  'ヽ(✿ﾟ▽ﾟ)ノ',
  '✦',
  '☕',
  '🎧',
  '🌙'
]

function vibeMeta(mood) {
  if (!mood) return null
  return VIBE_MAP[String(mood).toLowerCase()] || null
}

function isPixelAvatar(url) {
  return typeof url === 'string' && url.startsWith('/avatars/pixel-')
}

function parsePage(val) {
  const n = Number.parseInt(String(val || '1'), 10)
  return Number.isFinite(n) && n >= 1 ? n : 1
}

const currentPage = ref(parsePage(route.query.page))
const sortBy = ref(route.query.sort === 'popular' ? 'popular' : 'latest')
const activeFilter = ref(typeof route.query.filter === 'string' ? route.query.filter : '')
const viewMode = ref('masonry')

const composerSectionRef = ref(null)
const composerTextareaRef = ref(null)
const composerFocused = ref(false)
const kaomojiOpen = ref(false)
const selectedMood = ref('')

const replyInputs = new Map()
const expandedReplies = reactive(new Set())
const pendingDelete = ref(null)
const pinPending = reactive(new Set())

let classObserver = null

onMounted(() => {
  domDark.value = document.documentElement.classList.contains('dark')
  if (typeof MutationObserver !== 'undefined') {
    classObserver = new MutationObserver(() => {
      domDark.value = document.documentElement.classList.contains('dark')
    })
    classObserver.observe(document.documentElement, {
      attributes: true,
      attributeFilter: ['class']
    })
  }
  const savedView = localStorage.getItem('echo-gb-view')
  if (savedView === 'masonry' || savedView === 'stream') {
    viewMode.value = savedView
  }
  window.addEventListener('keydown', handleWindowKeydown)
})

onBeforeUnmount(() => {
  if (classObserver) {
    classObserver.disconnect()
    classObserver = null
  }
  if (import.meta.client) {
    window.removeEventListener('keydown', handleWindowKeydown)
  }
})

function handleWindowKeydown(e) {
  if (e.key === 'Escape') {
    if (pendingDelete.value) pendingDelete.value = null
    else if (kaomojiOpen.value) kaomojiOpen.value = false
  }
}

function setViewMode(mode) {
  viewMode.value = mode
  if (import.meta.client) {
    localStorage.setItem('echo-gb-view', mode)
  }
}

watch(() => [route.query.page, route.query.sort, route.query.filter], ([qPage, qSort, qFilter]) => {
  const nextPage = parsePage(qPage)
  const nextSort = qSort === 'popular' ? 'popular' : 'latest'
  const nextFilter = typeof qFilter === 'string' ? qFilter : ''
  if (nextPage !== currentPage.value) currentPage.value = nextPage
  if (nextSort !== sortBy.value) sortBy.value = nextSort
  if (nextFilter !== activeFilter.value) activeFilter.value = nextFilter
})

function syncQuery(page, sort, filter) {
  const query = { ...route.query }
  if (page > 1) query.page = String(page)
  else delete query.page

  if (sort === 'popular') query.sort = 'popular'
  else delete query.sort

  if (filter) query.filter = filter
  else delete query.filter

  router.replace({ query })
}

const loadError = useState('guestbook-load-error', () => '')
let lastGood = null

const { data: guestbookData, pending, refresh } = await useAsyncData(
  () => `guestbook-list-${currentPage.value}-${sortBy.value}-${activeFilter.value}`,
  async () => {
    try {
      const params = new URLSearchParams({
        page: String(currentPage.value),
        size: String(PAGE_SIZE),
        sort: sortBy.value
      })
      if (activeFilter.value) params.set('filter', activeFilter.value)
      const res = await authFetch(`/guestbook?${params.toString()}`)
      loadError.value = ''
      lastGood = res
      return res
    } catch (e) {
      loadError.value = getErrorMessage(e, '留言加载失败，请稍后重试')
      return lastGood || { items: [], total: 0, totalAll: 0, pages: 1, current: 1, quota: null }
    }
  },
  {
    watch: [currentPage, sortBy, activeFilter],
    lazy: true,
    default: () => nuxtApp.payload.data[`guestbook-list-${currentPage.value}-${sortBy.value}-${activeFilter.value}`] ?? null
  }
)

watch(() => user.value?.id ?? null, () => refresh())

const messages = computed(() => guestbookData.value?.items || [])
const total = computed(() => Number(guestbookData.value?.total ?? messages.value.length))
const totalAll = computed(() => guestbookData.value?.totalAll || 0)
const totalPages = computed(() => Math.max(1, Number(guestbookData.value?.pages || 1)))

const quota = computed(() => guestbookData.value?.quota || null)
const limitCount = computed(() => Number(quota.value?.limit ?? 7))
const remainingCount = computed(() => {
  if (quota.value?.remaining === null || quota.value?.remaining === undefined) {
    return limitCount.value
  }
  return Math.max(0, Number(quota.value.remaining))
})
const quotaExhausted = computed(() =>
  Boolean(isAuthenticated.value && !isAdmin.value && quota.value && !quota.value.unlimited && remainingCount.value <= 0)
)

function selectFilter(val) {
  if (activeFilter.value === val) return
  activeFilter.value = val
  currentPage.value = 1
  syncQuery(1, sortBy.value, val)
}

function selectSort(val) {
  if (sortBy.value === val) return
  sortBy.value = val
  currentPage.value = 1
  syncQuery(1, val, activeFilter.value)
}

function goToPage(page) {
  if (page === currentPage.value) return
  currentPage.value = page
  syncQuery(page, sortBy.value, activeFilter.value)
  if (import.meta.client) {
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
}

function focusComposer() {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  composerSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  setTimeout(() => {
    composerTextareaRef.value?.focus()
  }, 260)
}

const gbCardRectCache = new WeakMap()
let gbSpotlightRaf = 0
let gbPendingEl = null
let gbPendingX = 0
let gbPendingY = 0

function handleCardPointerMove(e) {
  if (e.pointerType === 'touch') return
  const el = e.currentTarget
  if (!el) return
  const now = performance.now()
  let cached = gbCardRectCache.get(el)
  if (!cached || now - cached.ts > 250) {
    cached = { rect: el.getBoundingClientRect(), ts: now }
    gbCardRectCache.set(el, cached)
  }
  gbPendingEl = el
  gbPendingX = e.clientX - cached.rect.left
  gbPendingY = e.clientY - cached.rect.top
  if (!gbSpotlightRaf) {
    gbSpotlightRaf = window.requestAnimationFrame(() => {
      gbSpotlightRaf = 0
      if (gbPendingEl) {
        gbPendingEl.style.setProperty('--mx', `${gbPendingX.toFixed(0)}px`)
        gbPendingEl.style.setProperty('--my', `${gbPendingY.toFixed(0)}px`)
        gbPendingEl = null
      }
    })
  }
}

onBeforeUnmount(() => {
  if (gbSpotlightRaf) window.cancelAnimationFrame(gbSpotlightRaf)
})

function setReplyInputRef(id, el) {
  if (el) replyInputs.set(id, el)
  else replyInputs.delete(id)
}

function visibleReplies(msg) {
  const list = msg.replies || []
  if (list.length <= 3 || expandedReplies.has(msg.id)) return list
  return list.slice(0, 2)
}

function toggleExpandReplies(id) {
  if (expandedReplies.has(id)) expandedReplies.delete(id)
  else expandedReplies.add(id)
}

const newContent = ref('')
const submitting = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')
const replySubmitting = ref(false)
const likePending = reactive(new Set())
const deletePending = reactive(new Set())

function applyIcebreaker(text) {
  newContent.value = text
  nextTick(() => composerTextareaRef.value?.focus())
}

function insertSymbol(sym) {
  const el = composerTextareaRef.value
  if (!el) {
    newContent.value += sym
    kaomojiOpen.value = false
    return
  }
  const start = el.selectionStart ?? newContent.value.length
  const end = el.selectionEnd ?? start
  newContent.value = newContent.value.slice(0, start) + sym + newContent.value.slice(end)
  kaomojiOpen.value = false
  nextTick(() => {
    el.focus()
    const pos = start + sym.length
    el.setSelectionRange(pos, pos)
  })
}

function handleComposerKeydown(e) {
  if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
    e.preventDefault()
    submitMessage(null)
  }
}

async function submitMessage(parentId) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  if (quotaExhausted.value) {
    toast.warning(`本周 ${limitCount.value} 次留言额度已用完，下周一 00:00 自动重置`)
    return
  }
  if (parentId ? replySubmitting.value : submitting.value) return
  const text = parentId ? replyContent.value : newContent.value
  if (!text.trim()) return
  if (parentId) replySubmitting.value = true
  else submitting.value = true
  try {
    const body = parentId
      ? { parentId, content: text.trim() }
      : { parentId: null, content: text.trim(), mood: selectedMood.value || null }

    await authFetch('/guestbook', {
      method: 'POST',
      body
    })

    if (parentId) {
      replyContent.value = ''
      replyingTo.value = null
      expandedReplies.add(parentId)
      await refresh()
    } else {
      newContent.value = ''
      selectedMood.value = ''
      kaomojiOpen.value = false
      if (currentPage.value !== 1 || activeFilter.value) {
        currentPage.value = 1
        activeFilter.value = ''
        syncQuery(1, sortBy.value, '')
      } else {
        await refresh()
      }
    }
  } catch (e) {
    if (getErrorStatus(e) === 429) {
      toast.warning(getErrorMessage(e, '本周留言次数已达上限'))
      await refresh()
    } else {
      toast.error(getErrorStatus(e) === 401
        ? '登录后即可留言'
        : getErrorMessage(e, '发送失败，请稍后重试'))
    }
  } finally {
    submitting.value = false
    replySubmitting.value = false
  }
}

async function startReply(msg) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  replyingTo.value = replyingTo.value === msg.id ? null : msg.id
  replyContent.value = ''
  if (replyingTo.value === msg.id) {
    await nextTick()
    replyInputs.get(msg.id)?.focus()
  }
}

async function toggleLike(msg) {
  if (!isAuthenticated.value) {
    openAuthModal('login')
    return
  }
  if (likePending.has(msg.id)) return
  likePending.add(msg.id)
  try {
    const res = await authFetch(`/guestbook/${msg.id}/like`, { method: 'POST' })
    msg.likedByMe = res.liked
    msg.likesCount = res.likesCount
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录后即可点赞'
      : getErrorMessage(e, '点赞失败，请稍后重试'))
  } finally {
    likePending.delete(msg.id)
  }
}

async function togglePin(msg) {
  if (!isAdmin.value || pinPending.has(msg.id)) return
  pinPending.add(msg.id)
  try {
    await authFetch(`/guestbook/${msg.id}/pin`, { method: 'PATCH' })
    await refresh()
  } catch (e) {
    toast.error(getErrorMessage(e, '置顶操作失败'))
  } finally {
    pinPending.delete(msg.id)
  }
}

async function confirmDelete() {
  const msg = pendingDelete.value
  if (!msg || deletePending.has(msg.id)) return
  pendingDelete.value = null
  deletePending.add(msg.id)
  try {
    const isRoot = messages.value.some(m => m.id === msg.id)
    await authFetch(`/guestbook/${msg.id}`, { method: 'DELETE' })
    if (isRoot && messages.value.length <= 1 && currentPage.value > 1) {
      const prev = currentPage.value - 1
      currentPage.value = prev
      syncQuery(prev, sortBy.value, activeFilter.value)
    } else {
      await refresh()
    }
  } catch (e) {
    toast.error(getErrorStatus(e) === 401
      ? '登录状态已失效，请重新登录'
      : getErrorMessage(e, '删除失败，请稍后重试'))
  } finally {
    deletePending.delete(msg.id)
  }
}

function formatTime(d) {
  if (!d) return ''
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')} ${String(dt.getHours()).padStart(2, '0')}:${String(dt.getMinutes()).padStart(2, '0')}`
}

function formatRelativeTime(d) {
  if (!d) return ''
  const dt = new Date(d)
  const diffSec = Math.floor((Date.now() - dt.getTime()) / 1000)
  if (diffSec < 60) return '刚刚'
  if (diffSec < 3600) return `${Math.floor(diffSec / 60)} 分钟前`
  if (diffSec < 86400) return `${Math.floor(diffSec / 3600)} 小时前`
  if (diffSec < 86400 * 7) return `${Math.floor(diffSec / 86400)} 天前`
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.echo-studio {
  background: rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.85),
    0 12px 32px -12px rgba(20, 20, 19, 0.08);
}

.echo-wall--dark .echo-studio {
  background: rgba(22, 22, 27, 0.82);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.06),
    0 16px 36px -12px rgba(0, 0, 0, 0.48);
}

.echo-studio--focused {
  border-color: rgba(20, 20, 19, 0.24);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    0 18px 40px -14px rgba(20, 20, 19, 0.13);
}

.echo-wall--dark .echo-studio--focused {
  border-color: rgba(244, 243, 239, 0.24);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    0 20px 44px -14px rgba(0, 0, 0, 0.62);
}

/* Spatial Postcard with Pointer-Tracking Spotlight Sheen */
.echo-postcard {
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(20, 20, 19, 0.075);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    0 8px 24px -10px rgba(20, 20, 19, 0.07);
  overflow: hidden;
}

.echo-postcard::before {
  content: "";
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s ease;
  background: radial-gradient(
    300px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.045),
    transparent 65%
  );
}

.echo-postcard:hover::before {
  opacity: 1;
}

.echo-postcard:hover {
  transform: translateY(-2px);
  border-color: rgba(20, 20, 19, 0.16);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.92),
    0 16px 34px -12px rgba(20, 20, 19, 0.12);
}

.echo-wall--dark .echo-postcard {
  background: rgba(22, 22, 27, 0.78);
  border-color: rgba(255, 255, 255, 0.085);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.06),
    0 12px 30px -12px rgba(0, 0, 0, 0.45);
}

.echo-wall--dark .echo-postcard::before {
  background: radial-gradient(
    320px circle at var(--mx, 50%) var(--my, 50%),
    rgba(244, 243, 239, 0.065),
    transparent 65%
  );
}

.echo-wall--dark .echo-postcard:hover {
  border-color: rgba(244, 243, 239, 0.18);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.09),
    0 18px 40px -12px rgba(0, 0, 0, 0.62);
}

/* Featured / Pinned Postcard Specular Top Accent */
.echo-postcard--featured {
  border-color: rgba(20, 20, 19, 0.18);
}

.echo-wall--dark .echo-postcard--featured {
  border-color: rgba(244, 243, 239, 0.2);
}

.pixel-crisp {
  image-rendering: pixelated;
  image-rendering: crisp-edges;
}

.pop-fade-enter-active,
.pop-fade-leave-active {
  transition: all 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}

.pop-fade-enter-from,
.pop-fade-leave-to {
  opacity: 0;
  transform: translateY(4px) scale(0.97);
}

@media (prefers-reduced-motion: reduce) {
  .echo-postcard,
  .echo-postcard:hover,
  .echo-postcard::before {
    transform: none !important;
    transition: none !important;
  }
}
</style>

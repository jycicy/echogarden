<template>
  <div
    class="profile-space relative -mt-24 min-h-[100dvh]"
    @pointermove="handleStagePointerMove"
    @pointerleave="handleStagePointerLeave"
  >
    <!-- =========================================================
         STICKY LEFT-ALIGNED 3D ORBITAL STAR-TRAILS STAGE
         Desktop: viewport-pinned 100dvh (zero jitter as drawers open)
         Mobile: clean 360px-400px hero stage above profile details
         ========================================================= -->
    <div
      class="relative lg:sticky lg:top-0 h-[360px] sm:h-[400px] lg:h-[100dvh] w-full overflow-hidden z-[1]"
      @click="handleStageClick"
    >
      <AboutOrbitalStage ref="orbitalRef" align="left" ripple-only>
        <template #nucleus>
          <!-- Authenticated User Orbital Avatar Nucleus -->
          <div
            v-if="user"
            class="pointer-events-auto flex flex-col items-center animate-fade-in-up"
          >
            <div class="relative group/orbital-avatar">
              <!-- Outer delicate orbital halo ring -->
              <span
                class="pointer-events-none absolute -inset-2.5 rounded-full border border-dashed border-black/[0.12] dark:border-white/[0.16] profile-orbit-spin"
                aria-hidden="true"
              ></span>

              <div class="relative w-28 h-28 sm:w-32 sm:h-32 rounded-full p-1 bg-white/85 dark:bg-[#141418]/85 shadow-[0_22px_54px_-18px_rgba(0,0,0,0.42)] ring-1 ring-black/[0.08] dark:ring-white/[0.14]">
                <img
                  :src="displayAvatar"
                  :alt="previewDisplayName"
                  class="w-full h-full rounded-full object-cover bg-bg dark:bg-bg-dark transition-transform duration-300 group-hover/orbital-avatar:scale-[1.03]"
                  :class="{ 'pixel-crisp': isPixelAvatar(displayAvatar) }"
                />

                <!-- Active Presence Dot -->
                <span
                  class="absolute bottom-1.5 right-1.5 w-4 h-4 rounded-full bg-emerald-500 ring-[3px] ring-white dark:ring-[#141418] flex items-center justify-center"
                  title="账号在线"
                  aria-label="在线状态"
                >
                  <span class="w-1.5 h-1.5 rounded-full bg-white"></span>
                </span>
              </div>
            </div>

            <!-- Copyable @handle Pill beneath Orbital Avatar -->
            <button
              type="button"
              @click.stop="copyHandle"
              class="mt-4 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/80 dark:bg-[#141418]/80 border border-black/[0.07] dark:border-white/[0.12] text-[11px] font-mono tracking-[0.12em] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark shadow-xs transition-colors cursor-pointer group/copy"
              title="点击复制账号名"
            >
              <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
              <span>@{{ user.username }}</span>
              <span v-if="copiedHandle" class="text-[10px] text-emerald-600 dark:text-emerald-400 font-semibold ml-0.5">
                已复制 ✓
              </span>
              <svg
                v-else
                class="w-3 h-3 opacity-0 group-hover/copy:opacity-75 transition-opacity"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <rect x="9" y="9" width="13" height="13" rx="2" ry="2" />
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" />
              </svg>
            </button>
          </div>

          <!-- Guest / Loading Orbital Nucleus -->
          <div v-else class="pointer-events-auto flex flex-col items-center animate-fade-in-up" @click.stop>
            <div class="relative w-28 h-28 sm:w-32 sm:h-32 rounded-full bg-white/85 dark:bg-[#141418]/85 border border-black/[0.08] dark:border-white/[0.12] shadow-[0_22px_54px_-18px_rgba(0,0,0,0.3)] flex items-center justify-center">
              <span
                class="pointer-events-none absolute -inset-2.5 rounded-full border border-dashed border-black/[0.12] dark:border-white/[0.16] profile-orbit-spin"
                aria-hidden="true"
              ></span>
              <BrandMark :size="48" interactive />
            </div>
            <div class="mt-4 inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/80 dark:bg-[#141418]/80 border border-black/[0.07] dark:border-white/[0.12] text-[11px] font-mono tracking-[0.12em] text-txt-secondary dark:text-txt-dark-secondary shadow-xs">
              <span class="w-1.5 h-1.5 rounded-full bg-indigo-500"></span>
              <span>@echo-visitor</span>
            </div>
          </div>
        </template>
      </AboutOrbitalStage>

      <!-- Subtle Desktop Architectural Corner Telemetry (Left Side) -->
      <div class="pointer-events-none hidden lg:block absolute left-8 xl:left-12 bottom-7 z-[5]" aria-hidden="true">
        <span class="text-[9.5px] font-mono tracking-[0.18em] text-txt-muted/60 dark:text-txt-dark-muted/60">
          ORBITAL IDENTITY · ECHO GARDEN
        </span>
      </div>
    </div>

    <!-- =========================================================
         FOREGROUND RIGHT-SIDE PERSONAL HOMEPAGE WORKSPACE
         ========================================================= -->
    <div class="relative z-10 lg:-mt-[100dvh] pointer-events-none max-w-[1380px] mx-auto px-5 sm:px-8 xl:px-12 pt-4 pb-24 lg:pt-28 lg:min-h-[100dvh] flex items-center">
      <div class="w-full grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        <!-- Right Column (6 cols on desktop, aligned neatly beside the left orbital stage) -->
        <div class="lg:col-span-6 lg:col-start-7 pointer-events-auto space-y-4">
          <!-- Loading Skeleton -->
          <div v-if="loadingProfile" class="space-y-4">
            <div class="profile-glass rounded-[28px] p-6 sm:p-7 space-y-4 animate-pulse">
              <div class="h-5 w-36 rounded-full bg-black/[0.06] dark:bg-white/[0.08]"></div>
              <div class="h-8 w-48 rounded-xl bg-black/[0.08] dark:bg-white/[0.1]"></div>
              <div class="h-12 rounded-2xl bg-black/[0.045] dark:bg-white/[0.05]"></div>
              <div class="grid grid-cols-2 gap-2.5">
                <div class="h-14 rounded-2xl bg-black/[0.035] dark:bg-white/[0.04]"></div>
                <div class="h-14 rounded-2xl bg-black/[0.035] dark:bg-white/[0.04]"></div>
              </div>
            </div>
            <div class="profile-glass rounded-[26px] p-5 h-20 animate-pulse"></div>
            <div class="profile-glass rounded-[26px] p-5 h-20 animate-pulse"></div>
            <div class="profile-glass rounded-[26px] p-5 h-20 animate-pulse"></div>
          </div>

          <!-- ===================================================
               GUEST INVITATION CARD (When not signed in)
               =================================================== -->
          <div
            v-else-if="!user"
            @pointermove="handleCardSpotlight"
            class="profile-glass profile-spotlight-card rounded-[28px] p-7 sm:p-9 space-y-6 animate-fade-in-up"
          >
            <div class="relative z-10 space-y-3">
              <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-[10.5px] font-mono font-medium bg-black/[0.04] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.1]">
                <span class="w-1.5 h-1.5 rounded-full bg-indigo-500"></span>
                <span>PERSONAL ORBIT · 专属个人主页</span>
              </div>

              <h1 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">
                开启属于你的星轨个人主页
              </h1>
              <p class="text-xs sm:text-sm leading-relaxed text-txt-secondary dark:text-txt-dark-secondary">
                登录后即可点亮左侧专属星轨头像，支持每位用户直接上传本地图片作为个人头像，或切换 8 款极简像素角色，并管理你的公开名片、签名与账号安全。
              </p>
            </div>

            <div class="relative z-10 grid sm:grid-cols-3 gap-2.5 text-xs">
              <div class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.05] dark:border-white/[0.06]">
                <span class="block font-mono text-[10px] text-txt-muted dark:text-txt-dark-muted mb-1">01 · ORBIT</span>
                <span class="font-semibold text-txt dark:text-txt-dark">星轨头像核</span>
                <p class="text-[11px] text-txt-secondary dark:text-txt-dark-secondary mt-0.5">你的头像位于 3D 星轨中心</p>
              </div>
              <div class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.05] dark:border-white/[0.06]">
                <span class="block font-mono text-[10px] text-txt-muted dark:text-txt-dark-muted mb-1">02 · AVATAR</span>
                <span class="font-semibold text-txt dark:text-txt-dark">全员自由换图</span>
                <p class="text-[11px] text-txt-secondary dark:text-txt-dark-secondary mt-0.5">支持上传本地图片与像素库</p>
              </div>
              <div class="rounded-2xl p-3.5 bg-black/[0.025] dark:bg-white/[0.04] border border-black/[0.05] dark:border-white/[0.06]">
                <span class="block font-mono text-[10px] text-txt-muted dark:text-txt-dark-muted mb-1">03 · IDENTITY</span>
                <span class="font-semibold text-txt dark:text-txt-dark">名片与安全</span>
                <p class="text-[11px] text-txt-secondary dark:text-txt-dark-secondary mt-0.5">Apple 抽屉式轻量管理</p>
              </div>
            </div>

            <div class="relative z-10 flex flex-wrap items-center gap-2.5 pt-2">
              <NuxtLink
                :to="{ path: '/login', query: { redirect: '/profile' } }"
                class="px-5 py-2.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast shadow-xs inline-flex items-center gap-1"
              >
                <span>登录账号</span>
                <span aria-hidden="true">→</span>
              </NuxtLink>
              <NuxtLink
                :to="{ path: '/register', query: { redirect: '/profile' } }"
                class="px-5 py-2.5 rounded-full border border-black/[0.12] dark:border-white/[0.16] text-xs font-semibold text-txt dark:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.07] active:scale-95 apple-spring-fast inline-flex items-center"
              >
                注册新账号
              </NuxtLink>
            </div>
          </div>

          <!-- ===================================================
               AUTHENTICATED PERSONAL HOMEPAGE (Right Column)
               =================================================== -->
          <template v-else>
            <!-- TOP IDENTITY HERO CARD -->
            <section
              @pointermove="handleCardSpotlight"
              class="profile-glass profile-spotlight-card rounded-[28px] p-6 sm:p-7 space-y-5 animate-fade-in-up"
            >
              <!-- Meta Badges + Admin Shortcut -->
              <div class="relative z-10 flex flex-wrap items-center justify-between gap-2">
                <div class="flex flex-wrap items-center gap-2">
                  <span class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10px] font-mono font-medium bg-black/[0.04] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.05] dark:border-white/[0.09] tabular-nums">
                    <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
                    <span>UID #{{ String(user.id || 1).padStart(4, '0') }}</span>
                  </span>
                  <span
                    class="px-2.5 py-1 rounded-full text-[10px] font-mono font-semibold tracking-wider"
                    :class="isAdmin
                      ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]'
                      : 'bg-black/[0.04] dark:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.05] dark:border-white/[0.09]'"
                  >
                    {{ isAdmin ? 'ADMIN · 园丁' : 'MEMBER · 旅人' }}
                  </span>
                </div>

                <NuxtLink
                  v-if="isAdmin"
                  to="/admin"
                  class="px-3.5 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-[11px] font-semibold hover:opacity-90 active:scale-95 apple-spring-fast inline-flex items-center gap-1 shadow-xs"
                >
                  <span>EchoStudio 后台</span>
                  <span aria-hidden="true">→</span>
                </NuxtLink>
              </div>

              <!-- Display Name + Live Bio -->
              <div class="relative z-10 space-y-2.5">
                <div class="flex items-baseline justify-between gap-3">
                  <h1 class="font-sans text-2xl sm:text-3xl font-bold tracking-tight text-txt dark:text-txt-dark truncate">
                    {{ previewDisplayName }}
                  </h1>
                  <span class="shrink-0 text-xs font-mono font-semibold tabular-nums text-txt-muted dark:text-txt-dark-muted">
                    完整度 {{ completeness.percent }}%
                  </span>
                </div>

                <p
                  class="text-xs sm:text-[13px] leading-relaxed [overflow-wrap:anywhere] pl-3 border-l-2 border-black/[0.1] dark:border-white/[0.14]"
                  :class="form.bio.trim() ? 'text-txt-secondary dark:text-txt-dark-secondary' : 'text-txt-muted dark:text-txt-dark-muted italic'"
                >
                  {{ form.bio.trim() || '还没有填写个人签名，展开下方「基本信息」写一句介绍自己吧。' }}
                </p>

                <!-- 4-Segment Completeness Bar + Clickable Smart Tip -->
                <div class="pt-1 space-y-1.5">
                  <div class="grid grid-cols-4 gap-1">
                    <span
                      v-for="(item, idx) in completeness.steps"
                      :key="item.label"
                      :title="`${item.label}：${item.done ? '已完成' : '待完善'}`"
                      class="h-1 rounded-full transition-colors duration-300"
                      :class="item.done
                        ? (idx === 0 ? 'bg-[#D97757] dark:bg-[#F09A80]' : idx === 1 ? 'bg-[#6366F1] dark:bg-[#8B93F8]' : idx === 2 ? 'bg-[#38BDF8] dark:bg-[#56CCF2]' : 'bg-emerald-500')
                        : 'bg-black/[0.07] dark:bg-white/[0.09]'"
                    ></span>
                  </div>
                  <button
                    v-if="completeness.nextTip"
                    type="button"
                    @click="jumpToCompletenessTip"
                    class="group/tip inline-flex items-center gap-1 text-[11px] text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer text-left"
                  >
                    <span>建议：{{ completeness.nextTip }}</span>
                    <span class="opacity-60 group-hover/tip:translate-x-0.5 transition-transform" aria-hidden="true">→</span>
                  </button>
                </div>
              </div>

              <!-- Compact 2-Column Account Details + Live Preview Toggle -->
              <div class="relative z-10 pt-4 border-t border-black/[0.06] dark:border-white/[0.08] grid sm:grid-cols-2 gap-2.5">
                <!-- Masked/Plain Email Tile -->
                <div class="rounded-2xl px-3.5 py-2.5 bg-black/[0.025] dark:bg-white/[0.035] border border-black/[0.04] dark:border-white/[0.06] flex items-center justify-between gap-2">
                  <div class="min-w-0">
                    <span class="block text-[9.5px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">
                      绑定邮箱（仅自己可见）
                    </span>
                    <span class="mt-0.5 block text-xs font-mono text-txt-secondary dark:text-txt-dark-secondary truncate">
                      {{ form.email.trim() ? (revealEmail ? form.email.trim() : maskedEmail) : '未绑定' }}
                    </span>
                  </div>
                  <button
                    v-if="form.email.trim()"
                    type="button"
                    @click="revealEmail = !revealEmail"
                    class="shrink-0 px-2 py-1 rounded-lg text-[10px] font-mono text-txt-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.08] transition-colors cursor-pointer"
                  >
                    {{ revealEmail ? '隐藏' : '明文' }}
                  </button>
                </div>

                <!-- Avatar Mode Tile -->
                <div class="rounded-2xl px-3.5 py-2.5 bg-black/[0.025] dark:bg-white/[0.035] border border-black/[0.04] dark:border-white/[0.06] flex items-center justify-between gap-2">
                  <div class="min-w-0">
                    <span class="block text-[9.5px] font-mono uppercase tracking-wider text-txt-muted dark:text-txt-dark-muted">
                      当前头像
                    </span>
                    <span class="mt-0.5 block text-xs font-semibold text-txt dark:text-txt-dark truncate">
                      {{ avatarSourceLabel }}
                    </span>
                  </div>
                  <button
                    type="button"
                    @click="openOnlyDrawer('avatar', true)"
                    class="shrink-0 px-2 py-1 rounded-lg text-[10px] font-mono text-txt-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.04] dark:hover:bg-white/[0.08] transition-colors cursor-pointer"
                  >
                    更换
                  </button>
                </div>
              </div>
            </section>

            <!-- ===================================================
                 APPLE EXCLUSIVE SPRING DRAWER STACK (Only 1 Open)
                 =================================================== -->
            <div class="space-y-3">
              <!-- DRAWER 01: AVATAR STUDIO (Local Static Upload + Pixel Gallery for EVERY User) -->
              <section
                id="section-avatar"
                @pointermove="handleCardSpotlight"
                class="apple-drawer profile-spotlight-card rounded-[26px] scroll-mt-24"
                :class="{ 'apple-drawer--open': openDrawers.avatar }"
              >
                <button
                  type="button"
                  @click="toggleDrawer('avatar')"
                  :aria-expanded="openDrawers.avatar"
                  aria-controls="drawer-panel-avatar"
                  class="apple-drawer__trigger relative z-10 w-full px-5 sm:px-6 py-4 flex items-center justify-between gap-3.5 text-left cursor-pointer"
                >
                  <div class="flex items-center gap-3.5 min-w-0">
                    <span
                      class="apple-squircle shrink-0 w-10 h-10 rounded-[13px] flex items-center justify-center transition-all duration-300"
                      :class="openDrawers.avatar ? 'apple-squircle--active' : 'apple-squircle--avatar'"
                      aria-hidden="true"
                    >
                      <svg class="w-[18px] h-[18px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z" />
                        <path d="M19 3v4" />
                        <path d="M21 5h-4" />
                      </svg>
                    </span>

                    <div class="min-w-0">
                      <div class="flex items-center gap-2">
                        <h2 class="font-sans text-[15px] font-bold tracking-tight text-txt dark:text-txt-dark">
                          头像工作室
                        </h2>
                        <span class="text-[9.5px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                          01
                        </span>
                      </div>
                      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary truncate mt-0.5">
                        {{ currentPresetMeta ? `当前：${currentPresetMeta.label} · 支持上传自定义图片` : '当前：自定义上传头像 · 本地静态直存' }}
                      </p>
                    </div>
                  </div>

                  <div class="flex items-center gap-2.5 shrink-0">
                    <span class="hidden sm:inline-flex items-center gap-1.5 pl-1 pr-2.5 py-1 rounded-full bg-black/[0.035] dark:bg-white/[0.06] border border-black/[0.05] dark:border-white/[0.08]">
                      <img
                        :src="displayAvatar"
                        alt=""
                        class="w-5 h-5 rounded-full object-cover ring-1 ring-black/10 dark:ring-white/15"
                        :class="{ 'pixel-crisp': isPixelAvatar(displayAvatar) }"
                      />
                      <span class="text-[10.5px] font-medium text-txt-secondary dark:text-txt-dark-secondary">
                        {{ currentPresetMeta ? currentPresetMeta.label : '自定义' }}
                      </span>
                    </span>

                    <span class="apple-drawer__chevron w-8 h-8 rounded-full flex items-center justify-center shrink-0" aria-hidden="true">
                      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="6 9 12 15 18 9" />
                      </svg>
                    </span>
                  </div>
                </button>

                <div id="drawer-panel-avatar" class="apple-drawer__body relative z-10">
                  <div class="apple-drawer__clip">
                    <div class="apple-drawer__content px-5 sm:px-6 pb-6">
                      <div class="pt-5 border-t border-black/[0.06] dark:border-white/[0.08] space-y-4">
                        <!-- Custom Local Avatar Uploader (Available for EVERY user, stored in static dir) -->
                        <div
                          @dragover.prevent="isDraggingAvatar = true"
                          @dragleave.prevent="isDraggingAvatar = false"
                          @drop.prevent="onAvatarDrop"
                          class="rounded-2xl border border-dashed p-4 transition-all duration-200 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                          :class="isDraggingAvatar
                            ? 'border-[#6366F1] bg-indigo-500/[0.06] dark:bg-indigo-400/[0.08]'
                            : 'border-black/[0.12] dark:border-white/[0.14] bg-black/[0.02] dark:bg-white/[0.025]'"
                        >
                          <div class="flex items-center gap-3 min-w-0">
                            <div class="w-10 h-10 rounded-xl bg-black/[0.05] dark:bg-white/[0.08] flex items-center justify-center shrink-0 text-txt-secondary dark:text-txt-dark-secondary">
                              <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                                <polyline points="17 8 12 3 7 8" />
                                <line x1="12" y1="3" x2="12" y2="15" />
                              </svg>
                            </div>
                            <div class="min-w-0">
                              <p class="text-xs font-semibold text-txt dark:text-txt-dark">
                                {{ isDraggingAvatar ? '松开鼠标即可上传图片' : '拖拽图片到此处，或点击上传个人头像' }}
                              </p>
                              <p class="text-[11px] text-txt-muted dark:text-txt-dark-muted mt-0.5">
                                支持 PNG / JPG / WebP / GIF，≤ 5MB · 本地静态目录存储
                              </p>
                            </div>
                          </div>

                          <label class="shrink-0 self-start sm:self-auto px-3.5 py-1.5 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-[11px] font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer">
                            <span>{{ uploading ? '上传中...' : '上传图片' }}</span>
                            <input
                              type="file"
                              accept="image/png,image/jpeg,image/webp,image/gif"
                              class="hidden"
                              :disabled="uploading"
                              @change="onAvatarFileChange"
                            />
                          </label>
                        </div>

                        <div class="flex flex-wrap items-center justify-between gap-2 pt-0.5">
                          <span class="text-[11px] font-medium text-txt-secondary dark:text-txt-dark-secondary">
                            或一键切换内置极简像素角色
                          </span>
                          <button
                            type="button"
                            :disabled="savingAvatar"
                            @click="pickRandomPreset"
                            class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full border border-black/[0.08] dark:border-white/[0.12] bg-black/[0.025] dark:bg-white/[0.05] hover:bg-black/[0.05] dark:hover:bg-white/[0.09] text-[11px] font-medium text-txt dark:text-txt-dark active:scale-95 transition-all cursor-pointer disabled:opacity-50"
                            title="随机挑选一个像素头像"
                          >
                            <svg class="w-3 h-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                              <polyline points="16 3 21 3 21 8" />
                              <line x1="4" y1="20" x2="21" y2="3" />
                              <polyline points="21 16 21 21 16 21" />
                              <line x1="15" y1="15" x2="21" y2="21" />
                              <line x1="4" y1="4" x2="9" y2="9" />
                            </svg>
                            <span>随机换一个</span>
                          </button>
                        </div>

                        <!-- 8-Character Pixel Avatar Grid -->
                        <div class="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
                          <button
                            v-for="preset in PRESET_AVATARS"
                            :key="preset.url"
                            type="button"
                            :disabled="savingAvatar"
                            :title="`${preset.label} · ${preset.mood}`"
                            :aria-label="`选择「${preset.label}」像素头像`"
                            :aria-pressed="form.avatarUrl === preset.url"
                            @click="selectPresetAvatar(preset)"
                            class="group relative py-3 px-2 rounded-2xl border transition-all duration-200 cursor-pointer flex flex-col items-center gap-1 text-center"
                            :class="
                              form.avatarUrl === preset.url
                                ? 'border-[#141413] dark:border-[#F4F3EF] ring-2 ring-[#141413]/10 dark:ring-[#F4F3EF]/[0.16] bg-black/[0.04] dark:bg-white/[0.08]'
                                : 'border-black/[0.07] dark:border-white/[0.08] hover:border-black/[0.22] dark:hover:border-white/[0.22] hover:-translate-y-0.5 bg-black/[0.015] dark:bg-white/[0.025]'
                            "
                          >
                            <div class="relative">
                              <img
                                :src="preset.url"
                                :alt="preset.label"
                                class="w-11 h-11 rounded-xl pixel-crisp object-cover transition-transform duration-200 group-hover:scale-105"
                              />
                              <span
                                v-if="pendingAvatarUrl === preset.url"
                                class="absolute inset-0 rounded-xl bg-black/35 flex items-center justify-center"
                                aria-hidden="true"
                              >
                                <span class="w-4 h-4 rounded-full border-2 border-white/80 border-t-transparent animate-spin"></span>
                              </span>
                            </div>

                            <span class="text-[11.5px] font-semibold text-txt dark:text-txt-dark leading-tight mt-0.5">
                              {{ preset.label }}
                            </span>
                            <span class="text-[9.5px] text-txt-muted dark:text-txt-dark-muted leading-none">
                              {{ preset.mood }}
                            </span>

                            <span
                              v-if="form.avatarUrl === preset.url && pendingAvatarUrl !== preset.url"
                              class="absolute top-2 right-2 w-4 h-4 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] flex items-center justify-center shadow-xs"
                              aria-hidden="true"
                            >
                              <svg class="w-2.5 h-2.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
                                <polyline points="20 6 9 17 4 12" />
                              </svg>
                            </span>
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </section>

              <!-- DRAWER 02: IDENTITY DETAILS -->
              <section
                id="section-info"
                @pointermove="handleCardSpotlight"
                class="apple-drawer profile-spotlight-card rounded-[26px] scroll-mt-24"
                :class="{ 'apple-drawer--open': openDrawers.info }"
              >
                <button
                  type="button"
                  @click="toggleDrawer('info')"
                  :aria-expanded="openDrawers.info"
                  aria-controls="drawer-panel-info"
                  class="apple-drawer__trigger relative z-10 w-full px-5 sm:px-6 py-4 flex items-center justify-between gap-3.5 text-left cursor-pointer"
                >
                  <div class="flex items-center gap-3.5 min-w-0">
                    <span
                      class="apple-squircle shrink-0 w-10 h-10 rounded-[13px] flex items-center justify-center transition-all duration-300"
                      :class="openDrawers.info ? 'apple-squircle--active' : 'apple-squircle--info'"
                      aria-hidden="true"
                    >
                      <svg class="w-[18px] h-[18px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" />
                        <circle cx="12" cy="7" r="4" />
                      </svg>
                    </span>

                    <div class="min-w-0">
                      <div class="flex items-center gap-2">
                        <h2 class="font-sans text-[15px] font-bold tracking-tight text-txt dark:text-txt-dark">
                          基本信息
                        </h2>
                        <span class="text-[9.5px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                          02
                        </span>
                        <span
                          v-if="hasProfileChanges"
                          class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-amber-500/15 text-amber-600 dark:text-amber-400 border border-amber-500/25"
                        >
                          <span class="w-1.5 h-1.5 rounded-full bg-amber-500 animate-pulse"></span>
                          待保存
                        </span>
                      </div>
                      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary truncate mt-0.5">
                        {{ hasProfileChanges ? `已修改：${changedFieldLabels.join('、')}` : `${previewDisplayName} · ${form.email.trim() ? maskedEmail : '未绑定邮箱'}` }}
                      </p>
                    </div>
                  </div>

                  <div class="flex items-center gap-2.5 shrink-0">
                    <span
                      class="hidden sm:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10.5px] font-mono font-medium border"
                      :class="completeness.percent === 100
                        ? 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400 border-emerald-500/20'
                        : 'bg-black/[0.035] dark:bg-white/[0.06] text-txt-secondary dark:text-txt-dark-secondary border-black/[0.05] dark:border-white/[0.08]'"
                    >
                      <span>完整度 {{ completeness.percent }}%</span>
                    </span>

                    <span class="apple-drawer__chevron w-8 h-8 rounded-full flex items-center justify-center shrink-0" aria-hidden="true">
                      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="6 9 12 15 18 9" />
                      </svg>
                    </span>
                  </div>
                </button>

                <div id="drawer-panel-info" class="apple-drawer__body relative z-10">
                  <div class="apple-drawer__clip">
                    <form @submit.prevent="saveProfile" class="apple-drawer__content px-5 sm:px-6 pb-6">
                      <div class="pt-5 border-t border-black/[0.06] dark:border-white/[0.08] space-y-4">
                        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">
                          修改后上方名片实时同步，按 <kbd class="kbd-cap !h-4 !text-[9px]">{{ saveShortcutLabel }}</kbd> 可快捷保存
                        </p>

                        <div class="grid sm:grid-cols-2 gap-4">
                          <!-- Read-only Username -->
                          <div>
                            <label class="flex items-center justify-between text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                              <span>登录账号</span>
                              <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">不可修改</span>
                            </label>
                            <div class="relative">
                              <span class="absolute left-3.5 top-1/2 -translate-y-1/2 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">@</span>
                              <input
                                :value="user.username"
                                type="text"
                                disabled
                                class="w-full pl-8 pr-9 py-2.5 rounded-xl text-sm font-mono bg-black/[0.03] dark:bg-white/[0.04] border border-black/[0.06] dark:border-white/[0.07] text-txt-muted dark:text-txt-dark-muted cursor-not-allowed"
                              />
                              <svg class="w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 text-txt-muted/60" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                              </svg>
                            </div>
                          </div>

                          <!-- Display Name -->
                          <div>
                            <label for="profile-display-name" class="flex items-center justify-between text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                              <span>显示昵称</span>
                              <span
                                class="text-[10px] font-mono tabular-nums"
                                :class="displayNameInvalid ? 'text-red-500' : 'text-txt-muted dark:text-txt-dark-muted'"
                              >
                                {{ form.displayName.length }}/100
                              </span>
                            </label>
                            <input
                              id="profile-display-name"
                              v-model="form.displayName"
                              type="text"
                              maxlength="100"
                              placeholder="输入你想展示的昵称"
                              class="w-full px-3.5 py-2.5 rounded-xl text-sm bg-black/[0.02] dark:bg-white/[0.04] border text-txt dark:text-txt-dark outline-none transition-colors"
                              :class="displayNameInvalid
                                ? 'border-red-500/70 focus:border-red-500'
                                : 'border-black/[0.09] dark:border-white/[0.11] focus:border-txt/45 dark:focus:border-txt-dark/45'"
                            />
                            <p v-if="displayNameInvalid" class="text-[11px] text-red-500 mt-1">
                              昵称不能为空
                            </p>
                          </div>
                        </div>

                        <!-- Email -->
                        <div>
                          <label for="profile-email" class="flex items-center justify-between text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                            <span>绑定邮箱</span>
                            <span
                              v-if="form.email.trim()"
                              class="text-[10.5px] font-mono"
                              :class="emailInvalid ? 'text-red-500' : 'text-emerald-600 dark:text-emerald-400'"
                            >
                              {{ emailInvalid ? '邮箱格式不正确' : '格式有效 ✓' }}
                            </span>
                            <span v-else class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted">
                              绝不对外公开
                            </span>
                          </label>
                          <div class="relative">
                            <input
                              id="profile-email"
                              v-model="form.email"
                              type="email"
                              maxlength="120"
                              placeholder="name@example.com（仅用于登录与账号找回）"
                              class="w-full pl-3.5 pr-9 py-2.5 rounded-xl text-sm bg-black/[0.02] dark:bg-white/[0.04] border text-txt dark:text-txt-dark outline-none transition-colors"
                              :class="emailInvalid
                                ? 'border-red-500/70 focus:border-red-500'
                                : 'border-black/[0.09] dark:border-white/[0.11] focus:border-txt/45 dark:focus:border-txt-dark/45'"
                            />
                            <button
                              v-if="form.email"
                              type="button"
                              @click="form.email = ''"
                              class="absolute right-2.5 top-1/2 -translate-y-1/2 w-6 h-6 rounded-full flex items-center justify-center text-txt-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.05] dark:hover:bg-white/[0.08] transition-colors cursor-pointer"
                              aria-label="清空邮箱"
                              title="清空邮箱"
                            >
                              <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" /></svg>
                            </button>
                          </div>
                        </div>

                        <!-- Bio + Inspiration Chips -->
                        <div class="space-y-2">
                          <label for="profile-bio" class="flex items-center justify-between text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary">
                            <span>个人签名</span>
                            <span
                              class="text-[10px] font-mono tabular-nums"
                              :class="form.bio.length > 450 ? 'text-amber-600 dark:text-amber-400' : 'text-txt-muted dark:text-txt-dark-muted'"
                            >
                              {{ form.bio.length }}/500
                            </span>
                          </label>
                          <textarea
                            id="profile-bio"
                            v-model="form.bio"
                            rows="3"
                            maxlength="500"
                            placeholder="写一句关于你的介绍、正在做的事或喜欢的台词..."
                            class="w-full px-3.5 py-2.5 rounded-xl text-sm leading-relaxed bg-black/[0.02] dark:bg-white/[0.04] border border-black/[0.09] dark:border-white/[0.11] text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors resize-none"
                          ></textarea>

                          <div class="flex flex-wrap items-center gap-1.5">
                            <span class="text-[10px] font-mono text-txt-muted dark:text-txt-dark-muted mr-0.5">灵感：</span>
                            <button
                              v-for="presetBio in BIO_INSPIRATIONS"
                              :key="presetBio"
                              type="button"
                              @click="form.bio = presetBio"
                              class="px-2.5 py-1 rounded-full text-[11px] bg-black/[0.03] dark:bg-white/[0.05] hover:bg-black/[0.06] dark:hover:bg-white/[0.1] border border-black/[0.05] dark:border-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark transition-colors cursor-pointer"
                            >
                              {{ presetBio }}
                            </button>
                          </div>
                        </div>

                        <!-- Save Footer -->
                        <div class="pt-4 border-t border-black/[0.06] dark:border-white/[0.08] flex flex-wrap items-center justify-between gap-3">
                          <div class="inline-flex items-center gap-2 text-xs font-mono">
                            <span
                              class="w-1.5 h-1.5 rounded-full"
                              :class="hasProfileChanges ? 'bg-amber-500 animate-pulse' : 'bg-emerald-500'"
                            ></span>
                            <span :class="hasProfileChanges ? 'text-amber-600 dark:text-amber-400' : 'text-txt-muted dark:text-txt-dark-muted'">
                              {{ hasProfileChanges ? `待保存：${changedFieldLabels.join('、')}` : '所有资料已是最新状态' }}
                            </span>
                          </div>

                          <div class="flex items-center gap-2">
                            <button
                              v-if="hasProfileChanges"
                              type="button"
                              @click="resetProfileForm"
                              class="px-4 py-2 rounded-full border border-black/[0.1] dark:border-white/[0.14] text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer transition-colors"
                            >
                              撤销修改
                            </button>
                            <button
                              type="submit"
                              :disabled="!canSaveProfile || savingProfile"
                              class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer disabled:opacity-35 disabled:cursor-not-allowed disabled:active:scale-100"
                            >
                              {{ savingProfile ? '保存中...' : '保存资料' }}
                            </button>
                          </div>
                        </div>
                      </div>
                    </form>
                  </div>
                </div>
              </section>

              <!-- DRAWER 03: SECURITY & CREDENTIALS -->
              <section
                id="section-security"
                @pointermove="handleCardSpotlight"
                class="apple-drawer profile-spotlight-card rounded-[26px] scroll-mt-24"
                :class="{ 'apple-drawer--open': openDrawers.security }"
              >
                <button
                  type="button"
                  @click="toggleDrawer('security')"
                  :aria-expanded="openDrawers.security"
                  aria-controls="drawer-panel-security"
                  class="apple-drawer__trigger relative z-10 w-full px-5 sm:px-6 py-4 flex items-center justify-between gap-3.5 text-left cursor-pointer"
                >
                  <div class="flex items-center gap-3.5 min-w-0">
                    <span
                      class="apple-squircle shrink-0 w-10 h-10 rounded-[13px] flex items-center justify-center transition-all duration-300"
                      :class="openDrawers.security ? 'apple-squircle--active' : 'apple-squircle--security'"
                      aria-hidden="true"
                    >
                      <svg class="w-[18px] h-[18px]" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                        <path d="m9 12 2 2 4-4" />
                      </svg>
                    </span>

                    <div class="min-w-0">
                      <div class="flex items-center gap-2">
                        <h2 class="font-sans text-[15px] font-bold tracking-tight text-txt dark:text-txt-dark">
                          账号安全
                        </h2>
                        <span class="text-[9.5px] font-mono uppercase tracking-[0.14em] text-txt-muted dark:text-txt-dark-muted">
                          03
                        </span>
                        <span
                          v-if="hasPendingPasswordInput"
                          class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold bg-amber-500/15 text-amber-600 dark:text-amber-400 border border-amber-500/25"
                        >
                          编辑中
                        </span>
                      </div>
                      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary truncate mt-0.5">
                        修改登录密码 · 建议使用 8 位以上字母与数字组合
                      </p>
                    </div>
                  </div>

                  <div class="flex items-center gap-2.5 shrink-0">
                    <span class="hidden sm:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[10.5px] font-mono font-medium bg-emerald-500/10 text-emerald-600 dark:text-emerald-400 border border-emerald-500/20">
                      <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
                      <span>密码保护中</span>
                    </span>

                    <span class="apple-drawer__chevron w-8 h-8 rounded-full flex items-center justify-center shrink-0" aria-hidden="true">
                      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="6 9 12 15 18 9" />
                      </svg>
                    </span>
                  </div>
                </button>

                <div id="drawer-panel-security" class="apple-drawer__body relative z-10">
                  <div class="apple-drawer__clip">
                    <form @submit.prevent="updatePassword" class="apple-drawer__content px-5 sm:px-6 pb-6">
                      <div class="pt-5 border-t border-black/[0.06] dark:border-white/[0.08] space-y-4">
                        <div class="flex flex-wrap items-center justify-between gap-2">
                          <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary">
                            更换密码后请妥善保管新凭证，定期更新有助于提升账号安全等级
                          </p>
                          <span
                            v-if="capsLockOn"
                            class="px-2.5 py-1 rounded-full text-[10.5px] font-mono font-semibold bg-amber-500/15 text-amber-600 dark:text-amber-400 border border-amber-500/25"
                          >
                            Caps Lock 已开启
                          </span>
                        </div>

                        <!-- Current Password -->
                        <div>
                          <label for="pwd-old" class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                            当前密码
                          </label>
                          <div class="relative">
                            <input
                              id="pwd-old"
                              v-model="pwd.oldPassword"
                              :type="showOldPwd ? 'text' : 'password'"
                              required
                              autocomplete="current-password"
                              placeholder="输入当前登录密码"
                              @keyup="detectCapsLock"
                              class="w-full pl-3.5 pr-10 py-2.5 rounded-xl text-sm bg-black/[0.02] dark:bg-white/[0.04] border border-black/[0.09] dark:border-white/[0.11] text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors"
                            />
                            <button
                              type="button"
                              @click="showOldPwd = !showOldPwd"
                              class="absolute right-2.5 top-1/2 -translate-y-1/2 w-7 h-7 rounded-lg flex items-center justify-center text-txt-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer"
                              :aria-label="showOldPwd ? '隐藏当前密码' : '显示当前密码'"
                            >
                              <svg v-if="showOldPwd" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
                              <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                            </button>
                          </div>
                        </div>

                        <div class="grid sm:grid-cols-2 gap-4">
                          <!-- New Password -->
                          <div>
                            <label for="pwd-new" class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                              新密码（8–64 位）
                            </label>
                            <div class="relative">
                              <input
                                id="pwd-new"
                                v-model="pwd.newPassword"
                                :type="showNewPwd ? 'text' : 'password'"
                                required
                                minlength="8"
                                maxlength="64"
                                autocomplete="new-password"
                                placeholder="至少 8 位字符"
                                @keyup="detectCapsLock"
                                class="w-full pl-3.5 pr-10 py-2.5 rounded-xl text-sm bg-black/[0.02] dark:bg-white/[0.04] border text-txt dark:text-txt-dark outline-none transition-colors"
                                :class="passwordSameAsOld
                                  ? 'border-amber-500/70 focus:border-amber-500'
                                  : 'border-black/[0.09] dark:border-white/[0.11] focus:border-txt/45 dark:focus:border-txt-dark/45'"
                              />
                              <button
                                type="button"
                                @click="showNewPwd = !showNewPwd"
                                class="absolute right-2.5 top-1/2 -translate-y-1/2 w-7 h-7 rounded-lg flex items-center justify-center text-txt-muted hover:text-txt dark:hover:text-txt-dark cursor-pointer"
                                :aria-label="showNewPwd ? '隐藏新密码' : '显示新密码'"
                              >
                                <svg v-if="showNewPwd" class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
                                <svg v-else class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                              </button>
                            </div>
                          </div>

                          <!-- Confirm Password -->
                          <div>
                            <label for="pwd-confirm" class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                              确认新密码
                            </label>
                            <input
                              id="pwd-confirm"
                              v-model="pwd.confirmPassword"
                              :type="showNewPwd ? 'text' : 'password'"
                              required
                              minlength="8"
                              maxlength="64"
                              autocomplete="new-password"
                              placeholder="再次输入新密码"
                              @keyup="detectCapsLock"
                              class="w-full px-3.5 py-2.5 rounded-xl text-sm bg-black/[0.02] dark:bg-white/[0.04] border text-txt dark:text-txt-dark outline-none transition-colors"
                              :class="passwordMismatch
                                ? 'border-red-500/70 focus:border-red-500'
                                : 'border-black/[0.09] dark:border-white/[0.11] focus:border-txt/45 dark:focus:border-txt-dark/45'"
                            />
                          </div>
                        </div>

                        <!-- Strength Meter + Checklist -->
                        <div v-if="pwd.newPassword || pwd.confirmPassword" class="space-y-2.5 rounded-2xl p-3.5 bg-black/[0.02] dark:bg-white/[0.03] border border-black/[0.05] dark:border-white/[0.06]">
                          <div v-if="pwd.newPassword" class="flex items-center gap-2.5">
                            <div class="flex-1 grid grid-cols-4 gap-1.5">
                              <span
                                v-for="bar in 4"
                                :key="bar"
                                class="h-1.5 rounded-full transition-colors duration-200"
                                :class="bar <= passwordStrength.score ? passwordStrength.barClass : 'bg-black/[0.08] dark:bg-white/[0.1]'"
                              ></span>
                            </div>
                            <span class="text-[11px] font-mono font-semibold shrink-0" :class="passwordStrength.textClass">
                              强度：{{ passwordStrength.label }}
                            </span>
                          </div>

                          <div class="flex flex-wrap gap-x-4 gap-y-1.5 text-[11px]">
                            <span :class="pwd.newPassword.length >= 8 ? 'text-emerald-600 dark:text-emerald-400' : 'text-txt-muted dark:text-txt-dark-muted'">
                              {{ pwd.newPassword.length >= 8 ? '✓' : '○' }} 至少 8 位字符
                            </span>
                            <span :class="(/[A-Za-z]/.test(pwd.newPassword) && /\d/.test(pwd.newPassword)) ? 'text-emerald-600 dark:text-emerald-400' : 'text-txt-muted dark:text-txt-dark-muted'">
                              {{ (/[A-Za-z]/.test(pwd.newPassword) && /\d/.test(pwd.newPassword)) ? '✓' : '○' }} 包含字母与数字
                            </span>
                            <span :class="(pwd.confirmPassword && !passwordMismatch) ? 'text-emerald-600 dark:text-emerald-400' : (passwordMismatch ? 'text-red-500' : 'text-txt-muted dark:text-txt-dark-muted')">
                              {{ (pwd.confirmPassword && !passwordMismatch) ? '✓' : (passwordMismatch ? '✕' : '○') }} 两次输入一致
                            </span>
                            <span v-if="passwordSameAsOld" class="text-amber-600 dark:text-amber-400">
                              ! 新密码不能与当前密码相同
                            </span>
                          </div>
                        </div>

                        <div class="pt-3 border-t border-black/[0.06] dark:border-white/[0.08] flex items-center justify-end gap-2">
                          <button
                            v-if="hasPendingPasswordInput"
                            type="button"
                            @click="clearPasswordForm"
                            class="px-4 py-2 rounded-full border border-black/[0.1] dark:border-white/[0.14] text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer transition-colors"
                          >
                            清空输入
                          </button>
                          <button
                            type="submit"
                            :disabled="!canSubmitPassword || updatingPassword"
                            class="px-5 py-2 rounded-full border border-black/[0.14] dark:border-white/[0.18] hover:bg-[#141413] hover:text-[#FAF9F7] dark:hover:bg-[#F4F3EF] dark:hover:text-[#111113] text-xs font-semibold text-txt dark:text-txt-dark cursor-pointer transition-all disabled:opacity-35 disabled:cursor-not-allowed disabled:hover:bg-transparent disabled:hover:text-txt dark:disabled:hover:text-txt-dark"
                          >
                            {{ updatingPassword ? '更新中...' : '更新登录密码' }}
                          </button>
                        </div>
                      </div>
                    </form>
                  </div>
                </div>
              </section>
            </div>

            <!-- SECTION 04: COMPACT SESSION & SAFE TWO-STEP LOGOUT -->
            <section
              id="section-session"
              class="profile-glass rounded-[24px] px-5 sm:px-6 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3.5"
            >
              <div class="flex items-center gap-3 min-w-0">
                <span
                  class="shrink-0 w-9 h-9 rounded-[12px] bg-black/[0.035] dark:bg-white/[0.06] border border-black/[0.05] dark:border-white/[0.08] flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary"
                  aria-hidden="true"
                >
                  <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
                    <polyline points="16 17 21 12 16 7" />
                    <line x1="21" y1="12" x2="9" y2="12" />
                  </svg>
                </span>
                <div class="min-w-0">
                  <p class="text-xs font-bold text-txt dark:text-txt-dark">当前登录会话</p>
                  <p class="text-[11px] text-txt-secondary dark:text-txt-dark-secondary truncate">
                    JWT 加密凭证保持登录（7 天有效）
                  </p>
                </div>
              </div>

              <button
                type="button"
                @click="handleSafeLogout"
                class="shrink-0 self-start sm:self-auto px-4 py-1.5 rounded-full text-xs font-semibold transition-all cursor-pointer active:scale-95"
                :class="confirmingLogout
                  ? 'bg-red-500 text-white shadow-sm hover:bg-red-600'
                  : 'border border-red-500/30 text-red-600 dark:text-red-400 hover:bg-red-500/[0.08]'"
              >
                {{ confirmingLogout ? '再次点击确认退出' : '退出当前账号' }}
              </button>
            </section>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
useHead({ title: '我 | EchoGarden' })

const router = useRouter()
const { token, user, isAdmin, authFetch, fetchMe, logout } = useAuth()
const { scrollBehavior } = useReducedMotion()
const toast = useToast()

const orbitalRef = ref(null)

const PRESET_AVATARS = [
  { url: '/avatars/pixel-cat.svg', label: '像素黑猫', mood: '夜间巡逻' },
  { url: '/avatars/pixel-ghost.svg', label: '回声幽灵', mood: '温柔回响' },
  { url: '/avatars/pixel-sprout.svg', label: '花园嫩芽', mood: '破土生长' },
  { url: '/avatars/pixel-bot.svg', label: '极简小机', mood: '冷静高效' },
  { url: '/avatars/pixel-fox.svg', label: '赤陶狐狸', mood: '灵动好奇' },
  { url: '/avatars/pixel-moon.svg', label: '星夜新月', mood: '静谧漫游' },
  { url: '/avatars/pixel-coffee.svg', label: '热气咖啡', mood: '熬夜搭档' },
  { url: '/avatars/pixel-planet.svg', label: '轨道星球', mood: '浪漫引力' }
]

const BIO_INSPIRATIONS = [
  '把想法种进土里，等它长出回声。',
  '代码、咖啡与深夜番剧。',
  '路过数字花园的一位旅人。'
]

const DRAWER_SECTION_IDS = {
  avatar: 'section-avatar',
  info: 'section-info',
  security: 'section-security'
}

// Exclusive Apple Spring Drawer State (strictly at most 1 open at a time)
const activeDrawer = ref(null)

const openDrawers = computed(() => ({
  avatar: activeDrawer.value === 'avatar',
  info: activeDrawer.value === 'info',
  security: activeDrawer.value === 'security'
}))

function toggleDrawer(key) {
  activeDrawer.value = activeDrawer.value === key ? null : key
}

function openOnlyDrawer(key, smoothScroll = false) {
  activeDrawer.value = key
  if (smoothScroll && import.meta.client) {
    const sectionId = DRAWER_SECTION_IDS[key]
    if (sectionId) {
      nextTick(() => {
        const el = document.getElementById(sectionId)
        if (el) el.scrollIntoView({ behavior: scrollBehavior.value, block: 'nearest' })
      })
    }
  }
}

const revealEmail = ref(false)
const copiedHandle = ref(false)
const isDraggingAvatar = ref(false)
const saveShortcutLabel = ref('Ctrl S')

const loadingProfile = ref(true)
const form = reactive({ displayName: '', email: '', avatarUrl: '', bio: '' })
const savedSnapshot = reactive({ displayName: '', email: '', bio: '' })
const uploading = ref(false)
const savingAvatar = ref(false)
const pendingAvatarUrl = ref('')
const savingProfile = ref(false)

const pwd = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const showOldPwd = ref(false)
const showNewPwd = ref(false)
const capsLockOn = ref(false)
const updatingPassword = ref(false)

const confirmingLogout = ref(false)
let logoutResetTimer = null
let copyResetTimer = null

const displayAvatar = computed(() =>
  form.avatarUrl || (isAdmin.value ? '/avatar.jpg' : '/avatars/pixel-cat.svg')
)

const previewDisplayName = computed(() =>
  form.displayName?.trim() || user.value?.username || '旅人'
)

const currentPresetMeta = computed(() =>
  PRESET_AVATARS.find((p) => p.url === form.avatarUrl) || null
)

const avatarSourceLabel = computed(() => {
  if (currentPresetMeta.value) return currentPresetMeta.value.label
  if (isPixelAvatar(displayAvatar.value)) return '系统像素'
  if (displayAvatar.value.startsWith('/api/avatars/')) return '本地自定义头像'
  return '自定义头像'
})

const maskedEmail = computed(() => {
  const raw = form.email.trim()
  const at = raw.indexOf('@')
  if (at <= 1) return raw
  const local = raw.slice(0, at)
  const domain = raw.slice(at)
  const visible = local.length <= 3 ? local.slice(0, 1) : local.slice(0, 2)
  return `${visible}***${domain}`
})

const displayNameInvalid = computed(() => !form.displayName.trim())

const emailInvalid = computed(() => {
  const val = form.email.trim()
  if (!val) return false
  return !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(val)
})

const changedFieldLabels = computed(() => {
  const list = []
  if (form.displayName.trim() !== savedSnapshot.displayName.trim()) list.push('昵称')
  if (form.email.trim() !== savedSnapshot.email.trim()) list.push('邮箱')
  if (form.bio.trim() !== savedSnapshot.bio.trim()) list.push('签名')
  return list
})

const hasProfileChanges = computed(() => changedFieldLabels.value.length > 0)

const canSaveProfile = computed(() =>
  hasProfileChanges.value && !displayNameInvalid.value && !emailInvalid.value
)

const completeness = computed(() => {
  const steps = [
    { label: '显示昵称', done: Boolean(form.displayName.trim()) },
    { label: '专属头像', done: Boolean(form.avatarUrl) },
    { label: '个人签名', done: Boolean(form.bio.trim()) },
    { label: '绑定邮箱', done: Boolean(form.email.trim() && !emailInvalid.value) }
  ]
  const doneCount = steps.filter((s) => s.done).length
  const percent = Math.round((doneCount / steps.length) * 100)
  let nextTip = ''
  let nextTarget = null
  if (!steps[2].done) {
    nextTip = '补一句个人签名，让名片更有温度'
    nextTarget = { drawer: 'info', focusId: 'profile-bio' }
  } else if (!steps[3].done) {
    nextTip = '绑定常用邮箱，方便日后找回账号'
    nextTarget = { drawer: 'info', focusId: 'profile-email' }
  } else if (!steps[1].done) {
    nextTip = '上传图片或挑选一个像素头像'
    nextTarget = { drawer: 'avatar', focusId: null }
  } else if (!steps[0].done) {
    nextTip = '给自己起一个好记的昵称'
    nextTarget = { drawer: 'info', focusId: 'profile-display-name' }
  }
  return { steps, percent, nextTip, nextTarget }
})

function jumpToCompletenessTip() {
  const target = completeness.value.nextTarget
  if (!target) return
  openOnlyDrawer(target.drawer, true)
  if (target.focusId && import.meta.client) {
    setTimeout(() => {
      document.getElementById(target.focusId)?.focus()
    }, 240)
  }
}

const hasPendingPasswordInput = computed(() =>
  Boolean(pwd.oldPassword || pwd.newPassword || pwd.confirmPassword)
)

const passwordMismatch = computed(() =>
  Boolean(pwd.confirmPassword) && pwd.newPassword !== pwd.confirmPassword
)

const passwordSameAsOld = computed(() =>
  Boolean(pwd.oldPassword && pwd.newPassword) && pwd.oldPassword === pwd.newPassword
)

const passwordStrength = computed(() => {
  const s = pwd.newPassword || ''
  let score = 0
  if (s.length >= 8) score++
  if (s.length >= 12) score++
  if (/[a-z]/.test(s) && /[A-Z]/.test(s)) score++
  if (/\d/.test(s) && /[^A-Za-z0-9]/.test(s)) score++
  else if (/\d/.test(s) && /[A-Za-z]/.test(s) && score < 3) score++

  score = Math.min(4, Math.max(s.length ? 1 : 0, score))
  const levels = [
    { label: '弱', barClass: 'bg-red-500/80', textClass: 'text-red-500' },
    { label: '较弱', barClass: 'bg-amber-500/80', textClass: 'text-amber-600 dark:text-amber-400' },
    { label: '良好', barClass: 'bg-sky-500/80', textClass: 'text-sky-600 dark:text-sky-400' },
    { label: '强', barClass: 'bg-emerald-500/85', textClass: 'text-emerald-600 dark:text-emerald-400' }
  ]
  return { score, ...(levels[Math.max(0, score - 1)]) }
})

const canSubmitPassword = computed(() =>
  Boolean(pwd.oldPassword)
  && pwd.newPassword.length >= 8
  && pwd.newPassword === pwd.confirmPassword
  && !passwordSameAsOld.value
)

function isPixelAvatar(url) {
  return typeof url === 'string' && url.startsWith('/avatars/pixel-')
}

function syncFromProfile(profile) {
  form.displayName = profile.displayName || ''
  form.email = profile.email || ''
  form.avatarUrl = profile.avatarUrl || ''
  form.bio = profile.bio || ''
  savedSnapshot.displayName = form.displayName
  savedSnapshot.email = form.email
  savedSnapshot.bio = form.bio
}

function resetProfileForm() {
  form.displayName = savedSnapshot.displayName
  form.email = savedSnapshot.email
  form.bio = savedSnapshot.bio
}

function clearPasswordForm() {
  pwd.oldPassword = ''
  pwd.newPassword = ''
  pwd.confirmPassword = ''
}

function handleStagePointerMove(e) {
  if (e.pointerType === 'touch') return
  orbitalRef.value?.updatePointer?.(e.clientX, e.clientY)
}

function handleStagePointerLeave() {
  orbitalRef.value?.clearPointer?.()
}

function handleStageClick(e) {
  orbitalRef.value?.triggerPulse?.(e.clientX, e.clientY)
}

async function copyHandle() {
  if (!user.value?.username || !import.meta.client) return
  try {
    await navigator.clipboard.writeText(`@${user.value.username}`)
    copiedHandle.value = true
    if (copyResetTimer) clearTimeout(copyResetTimer)
    copyResetTimer = setTimeout(() => { copiedHandle.value = false }, 1800)
  } catch {
    toast.error('复制失败，请手动复制')
  }
}

function detectCapsLock(e) {
  if (typeof e.getModifierState === 'function') {
    capsLockOn.value = e.getModifierState('CapsLock')
  }
}

function handleSafeLogout() {
  if (!confirmingLogout.value) {
    confirmingLogout.value = true
    if (logoutResetTimer) clearTimeout(logoutResetTimer)
    logoutResetTimer = setTimeout(() => { confirmingLogout.value = false }, 4000)
    return
  }
  if (logoutResetTimer) clearTimeout(logoutResetTimer)
  logout()
  router.replace('/')
}

function handleProfileKeydown(e) {
  if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 's') {
    if (canSaveProfile.value && !savingProfile.value) {
      e.preventDefault()
      saveProfile()
    }
  }
}

// rAF-throttled Linear card spotlight with WeakMap rect cache
const cardRectCache = new WeakMap()
let spotlightRaf = 0
let pendingSpotEl = null
let pendingSpotX = 0
let pendingSpotY = 0

function handleCardSpotlight(e) {
  if (e.pointerType === 'touch') return
  const el = e.currentTarget
  if (!el) return
  const now = performance.now()
  let cached = cardRectCache.get(el)
  if (!cached || now - cached.ts > 250) {
    cached = { rect: el.getBoundingClientRect(), ts: now }
    cardRectCache.set(el, cached)
  }
  pendingSpotEl = el
  pendingSpotX = e.clientX - cached.rect.left
  pendingSpotY = e.clientY - cached.rect.top
  if (!spotlightRaf) {
    spotlightRaf = window.requestAnimationFrame(() => {
      spotlightRaf = 0
      if (pendingSpotEl) {
        pendingSpotEl.style.setProperty('--mx', `${pendingSpotX.toFixed(0)}px`)
        pendingSpotEl.style.setProperty('--my', `${pendingSpotY.toFixed(0)}px`)
        pendingSpotEl = null
      }
    })
  }
}

onBeforeRouteLeave(() => {
  if (hasProfileChanges.value && import.meta.client) {
    return window.confirm('你有尚未保存的个人资料修改，确定离开当前页面吗？')
  }
  return true
})

async function loadProfileData() {
  loadingProfile.value = true
  try {
    const profile = await fetchMe()
    if (profile) {
      syncFromProfile(profile)
    }
  } finally {
    loadingProfile.value = false
  }
}

// Automatically hydrate when user signs in via AuthModal right on this page
watch(() => token.value, (nextToken, prevToken) => {
  if (nextToken && !prevToken) {
    loadProfileData()
  }
})

onMounted(async () => {
  if (import.meta.client) {
    const isApple = /Mac|iPhone|iPad|iPod/i.test(navigator.platform || navigator.userAgent || '')
    saveShortcutLabel.value = isApple ? '⌘S' : 'Ctrl S'
    window.addEventListener('keydown', handleProfileKeydown)
  }
  await loadProfileData()
})

onBeforeUnmount(() => {
  if (logoutResetTimer) clearTimeout(logoutResetTimer)
  if (copyResetTimer) clearTimeout(copyResetTimer)
  if (spotlightRaf) window.cancelAnimationFrame(spotlightRaf)
  if (import.meta.client) {
    window.removeEventListener('keydown', handleProfileKeydown)
  }
})

async function selectPresetAvatar(preset) {
  if (savingAvatar.value || form.avatarUrl === preset.url) return
  savingAvatar.value = true
  pendingAvatarUrl.value = preset.url
  try {
    const updated = await authFetch('/auth/profile', {
      method: 'PUT',
      body: { avatarUrl: preset.url }
    })
    user.value = updated
    form.avatarUrl = updated.avatarUrl || preset.url
  } catch (err) {
    toast.error(err?.data?.error || '更换头像失败')
  } finally {
    savingAvatar.value = false
    pendingAvatarUrl.value = ''
  }
}

function pickRandomPreset() {
  const candidates = PRESET_AVATARS.filter((p) => p.url !== form.avatarUrl)
  const chosen = candidates[Math.floor(Math.random() * candidates.length)] || PRESET_AVATARS[0]
  selectPresetAvatar(chosen)
}

async function processAvatarFile(file) {
  if (!user.value || !file || uploading.value) return
  if (!/^image\/(png|jpeg|webp|gif)$/.test(file.type)) {
    toast.error('仅支持 PNG、JPG、WebP 或 GIF 图片格式')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    toast.error('头像图片大小不能超过 5MB')
    return
  }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const updated = await authFetch('/auth/avatar', { method: 'POST', body: fd })
    user.value = updated
    form.avatarUrl = updated.avatarUrl
  } catch (err) {
    toast.error(err?.data?.error || '头像上传失败')
  } finally {
    uploading.value = false
  }
}

function onAvatarFileChange(e) {
  const file = e.target?.files?.[0]
  if (file) processAvatarFile(file)
  if (e.target) e.target.value = ''
}

function onAvatarDrop(e) {
  isDraggingAvatar.value = false
  const file = e.dataTransfer?.files?.[0]
  if (file) processAvatarFile(file)
}

async function saveProfile() {
  if (!canSaveProfile.value || savingProfile.value) return
  savingProfile.value = true
  try {
    const payload = {
      displayName: form.displayName.trim(),
      email: form.email.trim(),
      bio: form.bio.trim()
    }
    const updated = await authFetch('/auth/profile', { method: 'PUT', body: payload })
    user.value = updated
    syncFromProfile(updated)
    toast.success('资料已保存')
  } catch (err) {
    toast.error(err?.data?.error || '保存资料失败')
  } finally {
    savingProfile.value = false
  }
}

async function updatePassword() {
  if (!canSubmitPassword.value || updatingPassword.value) return
  updatingPassword.value = true
  try {
    await authFetch('/auth/password', {
      method: 'PUT',
      body: { oldPassword: pwd.oldPassword, newPassword: pwd.newPassword }
    })
    toast.success('密码已更新')
    clearPasswordForm()
  } catch (e) {
    toast.error(e?.data?.error || '更新失败')
  } finally {
    updatingPassword.value = false
  }
}
</script>

<style>
/* Slow subtle halo rotation around the orbital avatar nucleus */
@keyframes profile-orbit-rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.profile-orbit-spin {
  animation: profile-orbit-rotate 34s linear infinite;
}

@media (prefers-reduced-motion: reduce) {
  .profile-orbit-spin {
    animation: none;
  }
}

/* =========================================================
   PROFILE STUDIO SURFACES (Unscoped so .dark always compiles)
   ========================================================= */
.profile-glass {
  position: relative;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(20, 20, 19, 0.08);
  box-shadow:
    0 16px 40px -26px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.96);
}

.dark .profile-glass {
  background: rgba(20, 20, 24, 0.92);
  border-color: rgba(255, 255, 255, 0.09);
  box-shadow:
    0 22px 50px -26px rgba(0, 0, 0, 0.65),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

/* =========================================================
   APPLE SPRING DRAWERS (iOS / macOS Settings Choreography)
   ========================================================= */
.apple-drawer {
  position: relative;
  background: rgba(255, 255, 255, 0.80);
  border: 1px solid rgba(20, 20, 19, 0.075);
  box-shadow:
    0 6px 20px -16px rgba(0, 0, 0, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.86);
  transition:
    background-color 0.35s cubic-bezier(0.32, 0.72, 0, 1),
    border-color 0.35s cubic-bezier(0.32, 0.72, 0, 1),
    box-shadow 0.4s cubic-bezier(0.32, 0.72, 0, 1),
    transform 0.35s cubic-bezier(0.32, 0.72, 0, 1);
}

.apple-drawer:hover:not(.apple-drawer--open) {
  background: rgba(255, 255, 255, 0.95);
  border-color: rgba(20, 20, 19, 0.12);
  box-shadow:
    0 12px 28px -20px rgba(0, 0, 0, 0.14),
    inset 0 1px 0 rgba(255, 255, 255, 0.96);
}

.apple-drawer--open {
  background: rgba(255, 255, 255, 0.97);
  border-color: rgba(20, 20, 19, 0.12);
  box-shadow:
    0 22px 52px -28px rgba(0, 0, 0, 0.18),
    0 2px 8px -4px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 1);
}

.dark .apple-drawer {
  background: rgba(20, 20, 24, 0.78);
  border-color: rgba(255, 255, 255, 0.08);
  box-shadow:
    0 10px 26px -18px rgba(0, 0, 0, 0.52),
    inset 0 1px 0 rgba(255, 255, 255, 0.045);
}

.dark .apple-drawer:hover:not(.apple-drawer--open) {
  background: rgba(26, 26, 31, 0.92);
  border-color: rgba(255, 255, 255, 0.13);
  box-shadow:
    0 16px 34px -20px rgba(0, 0, 0, 0.62),
    inset 0 1px 0 rgba(255, 255, 255, 0.07);
}

.dark .apple-drawer--open {
  background: rgba(22, 22, 27, 0.96);
  border-color: rgba(255, 255, 255, 0.14);
  box-shadow:
    0 26px 60px -28px rgba(0, 0, 0, 0.75),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

/* Apple Squircle Icon Badges */
.apple-squircle--avatar {
  background: linear-gradient(145deg, rgba(217, 119, 87, 0.15), rgba(217, 119, 87, 0.06));
  color: #C26142;
  border: 1px solid rgba(217, 119, 87, 0.22);
}

.dark .apple-squircle--avatar {
  background: linear-gradient(145deg, rgba(240, 154, 128, 0.18), rgba(240, 154, 128, 0.06));
  color: #F09A80;
  border-color: rgba(240, 154, 128, 0.24);
}

.apple-squircle--info {
  background: linear-gradient(145deg, rgba(99, 102, 241, 0.14), rgba(99, 102, 241, 0.05));
  color: #4F46E5;
  border: 1px solid rgba(99, 102, 241, 0.2);
}

.dark .apple-squircle--info {
  background: linear-gradient(145deg, rgba(139, 147, 248, 0.18), rgba(139, 147, 248, 0.06));
  color: #9BA2FA;
  border-color: rgba(139, 147, 248, 0.24);
}

.apple-squircle--security {
  background: linear-gradient(145deg, rgba(16, 185, 129, 0.14), rgba(16, 185, 129, 0.05));
  color: #059669;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.dark .apple-squircle--security {
  background: linear-gradient(145deg, rgba(52, 211, 153, 0.17), rgba(52, 211, 153, 0.06));
  color: #34D399;
  border-color: rgba(52, 211, 153, 0.24);
}

.apple-squircle--active {
  background: #141413;
  color: #FAF9F7;
  border: 1px solid rgba(20, 20, 19, 0.2);
  box-shadow: 0 8px 18px -8px rgba(0, 0, 0, 0.45);
}

.dark .apple-squircle--active {
  background: #F4F3EF;
  color: #111113;
  border-color: rgba(255, 255, 255, 0.25);
  box-shadow: 0 8px 20px -8px rgba(0, 0, 0, 0.7);
}

/* Tactile Circular Spring Chevron */
.apple-drawer__chevron {
  background: rgba(20, 20, 19, 0.045);
  color: rgba(20, 20, 19, 0.62);
  transition:
    background-color 0.28s cubic-bezier(0.32, 0.72, 0, 1),
    color 0.28s cubic-bezier(0.32, 0.72, 0, 1),
    transform 0.42s cubic-bezier(0.32, 0.72, 0, 1);
}

.apple-drawer__trigger:hover .apple-drawer__chevron {
  background: rgba(20, 20, 19, 0.085);
  color: rgba(20, 20, 19, 0.9);
}

.apple-drawer--open .apple-drawer__chevron {
  transform: rotate(180deg);
  background: rgba(20, 20, 19, 0.085);
  color: rgba(20, 20, 19, 0.92);
}

.dark .apple-drawer__chevron {
  background: rgba(255, 255, 255, 0.065);
  color: rgba(244, 243, 239, 0.65);
}

.dark .apple-drawer__trigger:hover .apple-drawer__chevron {
  background: rgba(255, 255, 255, 0.12);
  color: rgba(244, 243, 239, 0.95);
}

.dark .apple-drawer--open .apple-drawer__chevron {
  background: rgba(255, 255, 255, 0.13);
  color: rgba(244, 243, 239, 0.95);
}

/* Grid-Row Height Spring Animation */
.apple-drawer__body {
  display: grid;
  grid-template-rows: 0fr;
  transition: grid-template-rows 0.44s cubic-bezier(0.32, 0.72, 0, 1);
}

.apple-drawer--open .apple-drawer__body {
  grid-template-rows: 1fr;
}

.apple-drawer__clip {
  overflow: hidden;
  min-height: 0;
}

.apple-drawer__content {
  opacity: 0;
  transform: translateY(-8px) scale(0.992);
  transform-origin: top center;
  transition:
    opacity 0.22s cubic-bezier(0.32, 0.72, 0, 1),
    transform 0.38s cubic-bezier(0.32, 0.72, 0, 1);
}

.apple-drawer--open .apple-drawer__content {
  opacity: 1;
  transform: translateY(0) scale(1);
  transition:
    opacity 0.34s cubic-bezier(0.32, 0.72, 0, 1) 0.06s,
    transform 0.44s cubic-bezier(0.32, 0.72, 0, 1);
}

@media (prefers-reduced-motion: reduce) {
  .apple-drawer,
  .apple-drawer__chevron,
  .apple-drawer__body,
  .apple-drawer__content {
    transition-duration: 0.01ms !important;
    transition-delay: 0ms !important;
  }
}

/* Linear dual-layer cursor spotlight on Profile studio cards */
.profile-spotlight-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: radial-gradient(
    340px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.038),
    transparent 65%
  );
  z-index: 1;
}

.profile-spotlight-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  padding: 1px;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  background: radial-gradient(
    220px circle at var(--mx, 50%) var(--my, 50%),
    rgba(20, 20, 19, 0.24),
    transparent 68%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  z-index: 2;
}

.dark .profile-spotlight-card::before {
  background: radial-gradient(
    340px circle at var(--mx, 50%) var(--my, 50%),
    rgba(255, 255, 255, 0.055),
    transparent 65%
  );
}

.dark .profile-spotlight-card::after {
  background: radial-gradient(
    220px circle at var(--mx, 50%) var(--my, 50%),
    rgba(255, 255, 255, 0.30),
    transparent 68%
  );
}

.profile-spotlight-card:hover::before,
.profile-spotlight-card:hover::after {
  opacity: 1;
}
</style>

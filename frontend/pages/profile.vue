<template>
  <div class="max-w-5xl mx-auto px-5 sm:px-6 pt-6 pb-24 animate-fade-in-up">
    <!-- Page Header -->
    <header class="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-8">
      <div>
        <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full text-[11px] font-mono font-medium mb-3 bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.09]">
          <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
          <span>ACCOUNT · 个人中心</span>
        </div>
        <h1 class="font-sans text-3xl sm:text-4xl font-bold tracking-tight text-txt dark:text-txt-dark">
          个人资料与安全
        </h1>
        <p class="text-xs sm:text-sm text-txt-secondary dark:text-txt-dark-secondary mt-1.5">
          管理你在 EchoGarden 的公开名片、像素头像与账号安全设置
        </p>
      </div>

      <div v-if="user" class="flex items-center gap-2 self-start sm:self-auto">
        <NuxtLink
          v-if="isAdmin"
          to="/admin"
          class="px-4 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast inline-flex items-center gap-1.5"
        >
          <span>EchoStudio 后台</span>
          <span aria-hidden="true">→</span>
        </NuxtLink>
        <button
          type="button"
          @click="handleLogout"
          class="px-3.5 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-red-500 dark:hover:text-red-400 hover:border-red-500/35 hover:bg-red-500/[0.05] apple-spring-fast cursor-pointer"
        >
          退出登录
        </button>
      </div>
    </header>

    <!-- Loading Skeleton -->
    <div v-if="loadingProfile" class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
      <div class="lg:col-span-4 tonal-card p-6 animate-pulse space-y-5">
        <div class="h-24 rounded-2xl bg-border/35 dark:bg-border-dark/35"></div>
        <div class="flex items-center gap-3.5">
          <div class="w-16 h-16 rounded-2xl bg-border/45 dark:bg-border-dark/45"></div>
          <div class="space-y-2 flex-1">
            <div class="h-4 w-28 rounded bg-border/45 dark:bg-border-dark/45"></div>
            <div class="h-3 w-20 rounded bg-border/30 dark:bg-border-dark/30"></div>
          </div>
        </div>
        <div class="h-14 rounded-xl bg-border/30 dark:bg-border-dark/30"></div>
      </div>
      <div class="lg:col-span-8 space-y-6">
        <div class="tonal-card p-6 sm:p-8 h-56 animate-pulse"></div>
        <div class="tonal-card p-6 sm:p-8 h-64 animate-pulse"></div>
      </div>
    </div>

    <!-- Main 12-Column Account Workspace -->
    <div v-else-if="user" class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
      <!-- LEFT COLUMN (4 cols): Live Public Identity Card -->
      <aside class="lg:col-span-4 lg:sticky lg:top-24 space-y-4">
        <div class="tonal-card overflow-hidden">
          <!-- Subtle Monochrome Dot-Grid Cover Banner -->
          <div class="profile-banner h-24 relative border-b border-border/40 dark:border-border-dark/40">
            <div class="absolute top-3 right-3">
              <span
                class="px-2.5 py-0.5 rounded-full text-[10px] font-mono font-semibold tracking-wider backdrop-blur-md"
                :class="isAdmin
                  ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]'
                  : 'bg-white/80 dark:bg-white/[0.1] text-txt-secondary dark:text-txt-dark-secondary border border-black/[0.06] dark:border-white/[0.1]'"
              >
                {{ isAdmin ? 'ADMIN · 园丁' : 'MEMBER' }}
              </span>
            </div>
          </div>

          <!-- Avatar & Live Preview Info -->
          <div class="px-6 pb-6">
            <div class="-mt-10 mb-4 flex items-end justify-between gap-3">
              <div class="relative inline-block">
                <img
                  :src="displayAvatar"
                  :alt="form.displayName || user.username"
                  class="w-20 h-20 rounded-[22px] object-cover ring-4 ring-bg-elevated dark:ring-bg-dark-elevated bg-bg dark:bg-bg-dark shadow-md"
                  :class="{ 'pixel-crisp': isPixelAvatar(displayAvatar) }"
                />
                <span
                  class="absolute -bottom-0.5 -right-0.5 w-4 h-4 rounded-full bg-emerald-500 ring-[3px] ring-bg-elevated dark:ring-bg-dark-elevated"
                  title="在线"
                  aria-label="在线状态"
                ></span>
              </div>

              <!-- Admin-only Custom Image Upload -->
              <label
                v-if="isAdmin"
                class="px-3 py-1.5 rounded-full border border-border/80 dark:border-border-dark/80 bg-bg/70 dark:bg-bg-dark/60 hover:border-txt/35 dark:hover:border-txt-dark/35 text-[11px] font-medium text-txt dark:text-txt-dark cursor-pointer apple-spring-fast inline-flex items-center gap-1.5 shrink-0"
              >
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                  <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                  <polyline points="17 8 12 3 7 8" />
                  <line x1="12" y1="3" x2="12" y2="15" />
                </svg>
                <span>{{ uploading ? '上传中...' : '上传头像' }}</span>
                <input type="file" accept="image/png,image/jpeg,image/webp,image/gif" class="hidden" :disabled="uploading" @change="uploadAvatar" />
              </label>
            </div>

            <div class="space-y-1">
              <h2 class="font-sans text-xl font-bold tracking-tight text-txt dark:text-txt-dark truncate">
                {{ form.displayName?.trim() || user.username }}
              </h2>
              <p class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted truncate">
                @{{ user.username }}
              </p>
            </div>

            <p class="mt-3.5 text-xs leading-relaxed text-txt-secondary dark:text-txt-dark-secondary min-h-[2.5rem] [overflow-wrap:anywhere]">
              {{ form.bio?.trim() || '还没有填写个人签名，在右侧写一句介绍自己吧。' }}
            </p>

            <!-- Account Metadata Rows -->
            <div class="mt-5 pt-4 border-t border-border/40 dark:border-border-dark/40 space-y-2.5 text-xs">
              <div class="flex items-center justify-between gap-2">
                <span class="text-txt-muted dark:text-txt-dark-muted">绑定邮箱</span>
                <span class="font-mono text-txt-secondary dark:text-txt-dark-secondary truncate max-w-[180px]">
                  {{ form.email?.trim() || '未设置' }}
                </span>
              </div>
              <div class="flex items-center justify-between gap-2">
                <span class="text-txt-muted dark:text-txt-dark-muted">账号状态</span>
                <span class="inline-flex items-center gap-1.5 font-mono text-emerald-600 dark:text-emerald-400">
                  <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
                  正常活跃
                </span>
              </div>
              <div class="flex items-center justify-between gap-2">
                <span class="text-txt-muted dark:text-txt-dark-muted">头像模式</span>
                <span class="font-mono text-txt-secondary dark:text-txt-dark-secondary">
                  {{ isPixelAvatar(displayAvatar) ? '系统像素头像' : '自定义图片' }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <p class="px-2 text-[11px] leading-relaxed text-txt-muted dark:text-txt-dark-muted">
          {{ isAdmin ? '管理员支持上传自定义图片（PNG/JPG/WebP/GIF）或随时切换内置像素头像。' : '左侧名片会实时预览你在评论区、留言板与导航栏中的展示效果。' }}
        </p>
      </aside>

      <!-- RIGHT COLUMN (8 cols): Structured Settings Cards -->
      <div class="lg:col-span-8 space-y-6">
        <!-- Card 1: Pixel Avatar Studio -->
        <section class="tonal-card p-6 sm:p-7 space-y-4">
          <div class="flex items-center justify-between gap-3">
            <div>
              <h3 class="font-sans text-base font-bold text-txt dark:text-txt-dark">极简像素头像库</h3>
              <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-0.5">
                点选任意像素角色，即时生效无需手动保存
              </p>
            </div>
            <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted shrink-0">
              {{ savingAvatar ? '切换中...' : `${PRESET_AVATARS.length} 款可选` }}
            </span>
          </div>

          <div class="grid grid-cols-4 gap-2.5 sm:gap-3">
            <button
              v-for="preset in PRESET_AVATARS"
              :key="preset.url"
              type="button"
              :disabled="savingAvatar"
              :title="preset.label"
              :aria-label="`选择「${preset.label}」像素头像`"
              :aria-pressed="form.avatarUrl === preset.url"
              @click="selectPresetAvatar(preset)"
              class="group relative py-3 px-2 rounded-2xl border transition-all duration-200 cursor-pointer flex flex-col items-center gap-2 disabled:opacity-60"
              :class="
                form.avatarUrl === preset.url
                  ? 'border-[#141413] dark:border-[#F4F3EF] ring-2 ring-[#141413]/12 dark:ring-[#F4F3EF]/18 bg-black/[0.04] dark:bg-white/[0.08]'
                  : 'border-border/70 dark:border-border-dark/70 hover:border-txt/30 dark:hover:border-txt-dark/30 hover:-translate-y-0.5 bg-bg/50 dark:bg-bg-dark/40'
              "
            >
              <img
                :src="preset.url"
                :alt="preset.label"
                class="w-11 h-11 sm:w-12 sm:h-12 rounded-xl pixel-crisp object-cover transition-transform duration-200 group-hover:scale-105"
              />
              <span class="text-[11px] font-medium text-txt-secondary dark:text-txt-dark-secondary truncate max-w-full">
                {{ preset.label }}
              </span>
              <span
                v-if="form.avatarUrl === preset.url"
                class="absolute top-2 right-2 w-4 h-4 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] flex items-center justify-center shadow-xs"
                aria-hidden="true"
              >
                <svg class="w-2.5 h-2.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="20 6 9 17 4 12" />
                </svg>
              </span>
            </button>
          </div>
        </section>

        <!-- Card 2: Profile Information Form -->
        <form @submit.prevent="saveProfile" class="tonal-card p-6 sm:p-7 space-y-5">
          <div>
            <h3 class="font-sans text-base font-bold text-txt dark:text-txt-dark">基本信息</h3>
            <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-0.5">
              修改后左侧名片实时预览，点击保存即可同步至全站
            </p>
          </div>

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
                  class="w-full pl-8 pr-9 py-2.5 rounded-xl text-sm font-mono bg-black/[0.03] dark:bg-white/[0.04] border border-border/60 dark:border-border-dark/60 text-txt-muted dark:text-txt-dark-muted cursor-not-allowed"
                />
                <svg class="w-3.5 h-3.5 absolute right-3 top-1/2 -translate-y-1/2 text-txt-muted/70" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                  <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                </svg>
              </div>
            </div>

            <!-- Display Name -->
            <div>
              <label for="profile-display-name" class="flex items-center justify-between text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
                <span>显示昵称</span>
                <span class="text-[10px] font-mono tabular-nums text-txt-muted dark:text-txt-dark-muted">{{ form.displayName.length }}/100</span>
              </label>
              <input
                id="profile-display-name"
                v-model="form.displayName"
                type="text"
                maxlength="100"
                placeholder="输入你想展示的昵称"
                class="w-full px-3.5 py-2.5 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors"
              />
            </div>
          </div>

          <!-- Email -->
          <div>
            <label for="profile-email" class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
              绑定邮箱
            </label>
            <input
              id="profile-email"
              v-model="form.email"
              type="email"
              maxlength="120"
              placeholder="name@example.com（仅用于账号找回与通知，绝不对外公开）"
              class="w-full px-3.5 py-2.5 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors"
            />
          </div>

          <!-- Bio -->
          <div>
            <label for="profile-bio" class="flex items-center justify-between text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">
              <span>个人签名</span>
              <span class="text-[10px] font-mono tabular-nums text-txt-muted dark:text-txt-dark-muted">{{ form.bio.length }}/500</span>
            </label>
            <textarea
              id="profile-bio"
              v-model="form.bio"
              rows="3"
              maxlength="500"
              placeholder="写一句关于你的介绍、正在做的事或喜欢的台词..."
              class="w-full px-3.5 py-2.5 rounded-xl text-sm leading-relaxed bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors resize-none"
            ></textarea>
          </div>

          <!-- Dirty-Aware Save Footer -->
          <div class="pt-3 border-t border-border/40 dark:border-border-dark/40 flex flex-wrap items-center justify-between gap-3">
            <span class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
              {{ hasProfileChanges ? '检测到未保存的修改' : '资料已是最新状态' }}
            </span>
            <div class="flex items-center gap-2">
              <button
                v-if="hasProfileChanges"
                type="button"
                @click="resetProfileForm"
                class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer transition-colors"
              >
                撤销修改
              </button>
              <button
                type="submit"
                :disabled="!hasProfileChanges || savingProfile"
                class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer disabled:opacity-35 disabled:cursor-not-allowed disabled:active:scale-100"
              >
                {{ savingProfile ? '保存中...' : '保存资料' }}
              </button>
            </div>
          </div>
        </form>

        <!-- Card 3: Security & Password -->
        <form @submit.prevent="updatePassword" class="tonal-card p-6 sm:p-7 space-y-5">
          <div>
            <h3 class="font-sans text-base font-bold text-txt dark:text-txt-dark">账号安全 · 修改密码</h3>
            <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-0.5">
              建议使用 8 位以上字母与数字组合，定期更换保障账号安全
            </p>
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
                class="w-full pl-3.5 pr-10 py-2.5 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors"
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
                  class="w-full pl-3.5 pr-10 py-2.5 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-txt/45 dark:focus:border-txt-dark/45 transition-colors"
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

            <!-- Confirm New Password -->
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
                class="w-full px-3.5 py-2.5 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border text-txt dark:text-txt-dark outline-none transition-colors"
                :class="passwordMismatch
                  ? 'border-red-500/70 focus:border-red-500'
                  : 'border-border/80 dark:border-border-dark/80 focus:border-txt/45 dark:focus:border-txt-dark/45'"
              />
            </div>
          </div>

          <!-- Password Strength Meter & Validation Hint -->
          <div v-if="pwd.newPassword || passwordMismatch" class="space-y-2">
            <div v-if="pwd.newPassword" class="flex items-center gap-2.5">
              <div class="flex-1 grid grid-cols-4 gap-1.5">
                <span
                  v-for="bar in 4"
                  :key="bar"
                  class="h-1 rounded-full transition-colors duration-200"
                  :class="bar <= passwordStrength.score ? passwordStrength.barClass : 'bg-black/[0.08] dark:bg-white/[0.1]'"
                ></span>
              </div>
              <span class="text-[11px] font-mono shrink-0" :class="passwordStrength.textClass">
                强度：{{ passwordStrength.label }}
              </span>
            </div>
            <p v-if="passwordMismatch" class="text-xs text-red-500">
              两次输入的新密码不一致
            </p>
          </div>

          <div class="pt-3 border-t border-border/40 dark:border-border-dark/40 flex items-center justify-end">
            <button
              type="submit"
              :disabled="!canSubmitPassword || updatingPassword"
              class="px-5 py-2 rounded-full border border-border dark:border-border-dark hover:border-txt/40 dark:hover:border-txt-dark/40 hover:bg-black/[0.03] dark:hover:bg-white/[0.05] text-xs font-semibold text-txt dark:text-txt-dark cursor-pointer transition-colors disabled:opacity-35 disabled:cursor-not-allowed"
            >
              {{ updatingPassword ? '更新中...' : '更新密码' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
useHead({ title: '个人资料 | EchoGarden' })

const router = useRouter()
const { token, user, isAdmin, authFetch, fetchMe, openAuthModal, logout } = useAuth()
const toast = useToast()

const PRESET_AVATARS = [
  { url: '/avatars/pixel-cat.svg', label: '像素黑猫' },
  { url: '/avatars/pixel-ghost.svg', label: '回声幽灵' },
  { url: '/avatars/pixel-sprout.svg', label: '花园嫩芽' },
  { url: '/avatars/pixel-bot.svg', label: '极简小机' },
  { url: '/avatars/pixel-fox.svg', label: '赤陶狐狸' },
  { url: '/avatars/pixel-moon.svg', label: '星夜新月' },
  { url: '/avatars/pixel-coffee.svg', label: '热气咖啡' },
  { url: '/avatars/pixel-planet.svg', label: '轨道星球' }
]

const loadingProfile = ref(true)
const form = reactive({ displayName: '', email: '', avatarUrl: '', bio: '' })
const savedSnapshot = reactive({ displayName: '', email: '', bio: '' })
const uploading = ref(false)
const savingAvatar = ref(false)
const savingProfile = ref(false)

const pwd = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const showOldPwd = ref(false)
const showNewPwd = ref(false)
const updatingPassword = ref(false)

const displayAvatar = computed(() =>
  form.avatarUrl || (isAdmin.value ? '/avatar.jpg' : '/avatars/pixel-cat.svg')
)

const hasProfileChanges = computed(() =>
  form.displayName.trim() !== savedSnapshot.displayName.trim()
  || form.email.trim() !== savedSnapshot.email.trim()
  || form.bio.trim() !== savedSnapshot.bio.trim()
)

const passwordMismatch = computed(() =>
  Boolean(pwd.confirmPassword) && pwd.newPassword !== pwd.confirmPassword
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

function handleLogout() {
  logout()
  router.replace('/')
}

onMounted(async () => {
  loadingProfile.value = true
  try {
    const profile = await fetchMe()
    if (!profile && !token.value) {
      openAuthModal('login')
      router.replace('/')
      return
    }
    if (profile) {
      syncFromProfile(profile)
    }
  } finally {
    loadingProfile.value = false
  }
})

async function selectPresetAvatar(preset) {
  if (savingAvatar.value || form.avatarUrl === preset.url) return
  savingAvatar.value = true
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
  }
}

async function uploadAvatar(e) {
  if (!isAdmin.value) return
  const file = e.target?.files?.[0]
  if (!file) return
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
    e.target.value = ''
  }
}

async function saveProfile() {
  if (!hasProfileChanges.value || savingProfile.value) return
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
    pwd.oldPassword = ''
    pwd.newPassword = ''
    pwd.confirmPassword = ''
  } catch (e) {
    toast.error(e?.data?.error || '更新失败')
  } finally {
    updatingPassword.value = false
  }
}
</script>

<style scoped>
.profile-banner {
  background-color: rgba(20, 20, 19, 0.025);
  background-image: radial-gradient(rgba(20, 20, 19, 0.14) 1px, transparent 1px);
  background-size: 14px 14px;
}

.dark .profile-banner {
  background-color: rgba(255, 255, 255, 0.025);
  background-image: radial-gradient(rgba(255, 255, 255, 0.13) 1px, transparent 1px);
}

.pixel-crisp {
  image-rendering: pixelated;
  image-rendering: crisp-edges;
}
</style>

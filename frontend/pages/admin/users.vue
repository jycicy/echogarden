<template>
  <div class="max-w-6xl mx-auto animate-fade-in-up">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
      <div>
        <div class="inline-flex items-center gap-2 px-2.5 py-0.5 rounded-full text-[10px] font-mono uppercase tracking-wider bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary mb-2">
          <span>COMMUNITY DIRECTORY</span>
        </div>
        <h1 class="font-sans text-3xl font-bold tracking-tight text-txt dark:text-txt-dark">用户管理</h1>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary font-mono mt-1">
          管理注册访客与管理员账号状态、权限角色与社区互动活跃度
        </p>
      </div>
    </div>

    <!-- 4-Card KPI Strip -->
    <div class="grid grid-cols-2 sm:grid-cols-4 gap-3 sm:gap-4 mb-6">
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">总用户</p>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ summary.totalUsers }}</p>
      </div>
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <div class="flex items-center gap-1.5">
          <span class="w-1.5 h-1.5 rounded-full bg-emerald-500" aria-hidden="true"></span>
          <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">正常活跃</p>
        </div>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ summary.activeUsers }}</p>
      </div>
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <div class="flex items-center gap-1.5">
          <span class="w-1.5 h-1.5 rounded-full bg-red-500" aria-hidden="true"></span>
          <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">已停用</p>
        </div>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ summary.disabledUsers }}</p>
      </div>
      <div class="tonal-card px-4 py-3.5 sm:px-5 sm:py-4">
        <p class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">管理员</p>
        <p class="font-sans text-xl sm:text-2xl font-bold text-txt dark:text-txt-dark mt-1 tabular-nums">{{ summary.adminCount }}</p>
      </div>
    </div>

    <!-- Filter & Search -->
    <div class="flex flex-col md:flex-row md:items-center justify-between gap-3 mb-6">
      <div class="flex flex-wrap items-center gap-2.5">
        <AdminSelect
          v-model="roleFilter"
          :options="roleOptions"
          variant="pill"
          aria-label="按角色筛选"
          @change="loadUsers({ silent: true })"
        />

        <AdminSelect
          v-model="statusFilter"
          :options="userStatusOptions"
          variant="pill"
          aria-label="按状态筛选"
          @change="loadUsers({ silent: true })"
        />
      </div>

      <div class="google-search-pill px-4 py-1.5 flex items-center gap-2 md:w-72">
        <svg class="w-3.5 h-3.5 text-txt-muted dark:text-txt-dark-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input
          v-model="queryText"
          type="text"
          placeholder="搜索用户名、昵称或邮箱..."
          class="flex-1 bg-transparent text-xs outline-none text-txt dark:text-txt-dark placeholder:text-txt-muted dark:placeholder:text-txt-dark-muted"
        />
        <button v-if="queryText" type="button" @click="queryText = ''" class="text-xs text-txt-muted hover:text-txt cursor-pointer">✕</button>
      </div>
    </div>

    <!-- User List -->
    <div v-if="loading" class="space-y-3">
      <div v-for="i in 4" :key="i" class="tonal-card p-5 h-24 animate-pulse"></div>
    </div>

    <div v-else-if="users.length" class="space-y-3">
      <div
        v-for="u in users"
        :key="u.id"
        class="tonal-card p-5 flex flex-col lg:flex-row lg:items-center justify-between gap-4 hover:border-txt/20 dark:hover:border-txt-dark/20"
      >
        <div class="flex items-start sm:items-center gap-3.5 min-w-0 flex-1">
          <img
            v-if="u.avatarUrl"
            :src="u.avatarUrl"
            alt=""
            class="w-11 h-11 rounded-full object-cover border border-border/80 dark:border-border-dark/80 shrink-0"
          />
          <div
            v-else
            class="w-11 h-11 rounded-full bg-black/[0.06] dark:bg-white/[0.09] flex items-center justify-center text-sm font-bold text-txt dark:text-txt-dark shrink-0"
          >
            {{ (u.displayName || u.username || 'U').charAt(0).toUpperCase() }}
          </div>

          <div class="min-w-0 flex-1">
            <div class="flex flex-wrap items-center gap-2 mb-1">
              <span class="font-sans text-base font-bold text-txt dark:text-txt-dark truncate">
                {{ u.displayName || u.username }}
              </span>
              <span class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted">@{{ u.username }}</span>
              <span
                v-if="isSelf(u)"
                class="px-2 py-0.5 rounded-full text-[10px] font-mono bg-black/[0.06] dark:bg-white/[0.09] text-txt dark:text-txt-dark font-semibold"
              >
                当前账号
              </span>
              <span
                class="px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold"
                :class="u.role === 'ADMIN'
                  ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]'
                  : 'bg-black/[0.045] dark:bg-white/[0.07] text-txt-secondary dark:text-txt-dark-secondary'"
              >
                {{ u.role === 'ADMIN' ? '管理员' : '用户' }}
              </span>
              <span
                class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-mono"
                :class="u.status === 'DISABLED' ? 'bg-red-500/10 text-red-500' : 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400'"
              >
                <span class="w-1.5 h-1.5 rounded-full" :class="u.status === 'DISABLED' ? 'bg-red-500' : 'bg-emerald-500'"></span>
                {{ u.status === 'DISABLED' ? '已停用' : '正常' }}
              </span>
            </div>

            <div class="flex flex-wrap items-center gap-x-3.5 gap-y-1 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
              <span>{{ u.email || '未绑定邮箱' }}</span>
              <span>·</span>
              <span>评论 {{ u.commentCount || 0 }}</span>
              <span>·</span>
              <span>留言 {{ u.guestbookCount || 0 }}</span>
              <span>·</span>
              <span>点赞 {{ u.likesCount || 0 }}</span>
              <span>·</span>
              <span>注册 {{ formatDate(u.createdAt) }}</span>
              <template v-if="u.lastLoginAt">
                <span>·</span>
                <span>最近登录 {{ formatDate(u.lastLoginAt) }}</span>
              </template>
            </div>
          </div>
        </div>

        <!-- Safe Actions -->
        <div class="flex flex-wrap items-center gap-2 shrink-0">
          <button
            type="button"
            :disabled="isSelf(u) || isRowPending(u.id)"
            @click="toggleStatus(u)"
            class="px-3 py-1.5 rounded-xl border border-border/80 dark:border-border-dark/80 text-xs font-medium hover:border-txt/30 dark:hover:border-txt-dark/30 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer disabled:opacity-40 disabled:cursor-not-allowed"
          >
            {{ u.status === 'DISABLED' ? '恢复启用' : '停用账号' }}
          </button>

          <button
            type="button"
            :disabled="isSelf(u) || isRowPending(u.id)"
            @click="toggleRole(u)"
            class="px-3 py-1.5 rounded-xl border border-border/80 dark:border-border-dark/80 text-xs font-medium hover:border-txt/30 dark:hover:border-txt-dark/30 text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer disabled:opacity-40 disabled:cursor-not-allowed"
          >
            {{ u.role === 'ADMIN' ? '降为普通用户' : '设为管理员' }}
          </button>

          <button
            type="button"
            :disabled="isSelf(u) || u.role === 'ADMIN' || isRowPending(u.id)"
            @click="pendingDelete = u"
            class="px-3 py-1.5 rounded-xl text-xs font-medium text-red-500 hover:bg-red-500/10 cursor-pointer disabled:opacity-35 disabled:cursor-not-allowed"
            :title="u.role === 'ADMIN' ? '请先降级为普通用户后再删除' : '删除用户'"
          >
            删除
          </button>
        </div>
      </div>
    </div>

    <div v-else class="tonal-card p-12 text-center">
      <p class="font-sans text-lg text-txt-secondary dark:text-txt-dark-secondary">没有匹配的用户</p>
    </div>

    <!-- Delete Confirmation Modal -->
    <Teleport to="body">
      <Transition name="modal-fade">
        <div v-if="pendingDelete" class="fixed inset-0 bg-black/50 backdrop-blur-sm z-[80] flex items-center justify-center p-4" @click.self="pendingDelete = null">
          <div class="w-full max-w-sm p-6 rounded-3xl bg-bg-elevated dark:bg-bg-dark-elevated border border-border/80 dark:border-border-dark/80 shadow-2xl text-center">
            <h3 class="font-sans text-lg font-bold text-txt dark:text-txt-dark mb-2">确认删除用户？</h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mb-6 leading-relaxed">
              将永久删除账号「{{ pendingDelete.displayName || pendingDelete.username }} (@{{ pendingDelete.username }})」及其文章评论记录，无法恢复。
            </p>
            <div class="flex gap-3">
              <button type="button" @click="pendingDelete = null" class="flex-1 py-2 rounded-xl border border-border dark:border-border-dark text-xs font-semibold cursor-pointer">
                取消
              </button>
              <button type="button" @click="confirmDelete" class="flex-1 py-2 rounded-xl bg-red-500 hover:bg-red-600 text-white text-xs font-semibold cursor-pointer">
                确认删除
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth, adminUser } = useAdminAuth()
const toast = useToast()
const users = ref([])
const loading = ref(true)
const roleFilter = ref('ALL')
const statusFilter = ref('ALL')
const queryText = ref('')
const pendingDelete = ref(null)
const pendingIds = ref(new Set())
const summary = reactive({ totalUsers: 0, activeUsers: 0, disabledUsers: 0, adminCount: 0 })
let searchTimer = null
let loadSeq = 0

function isRowPending(id) {
  return pendingIds.value.has(id)
}

function setRowPending(id, active) {
  const next = new Set(pendingIds.value)
  if (active) next.add(id)
  else next.delete(id)
  pendingIds.value = next
}

const roleOptions = [
  { label: '全部角色', value: 'ALL' },
  { label: '管理员', value: 'ADMIN' },
  { label: '普通用户', value: 'USER' }
]

const userStatusOptions = [
  { label: '全部状态', value: 'ALL' },
  { label: '正常', value: 'ACTIVE' },
  { label: '已停用', value: 'DISABLED' }
]

watch(queryText, () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    loadUsers({ silent: true })
  }, 300)
})

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
})

onMounted(async () => {
  if (await ensureAuth()) {
    await loadUsers()
  }
})

function isSelf(u) {
  return adminUser.value && Number(adminUser.value.id) === Number(u.id)
}

async function loadUsers({ silent = false } = {}) {
  const seq = ++loadSeq
  if (!silent) loading.value = true
  try {
    const params = new URLSearchParams({ page: '1', size: '50' })
    if (roleFilter.value !== 'ALL') params.set('role', roleFilter.value)
    if (statusFilter.value !== 'ALL') params.set('status', statusFilter.value)
    if (queryText.value.trim()) params.set('q', queryText.value.trim())
    const res = await adminFetch(`/admin/users?${params.toString()}`)
    if (seq !== loadSeq) return
    users.value = res.users || []
    if (res.summary) {
      Object.assign(summary, res.summary)
    }
  } catch (e) {
    if (seq !== loadSeq) return
    toast.error(e?.data?.error || '加载用户列表失败')
  } finally {
    if (seq === loadSeq) loading.value = false
  }
}

async function toggleStatus(u) {
  if (isRowPending(u.id)) return
  const prevStatus = u.status
  const prevActive = summary.activeUsers
  const prevDisabled = summary.disabledUsers
  const nextStatus = prevStatus === 'DISABLED' ? 'ACTIVE' : 'DISABLED'
  u.status = nextStatus
  if (nextStatus === 'DISABLED') {
    summary.activeUsers = Math.max(0, summary.activeUsers - 1)
    summary.disabledUsers += 1
  } else {
    summary.disabledUsers = Math.max(0, summary.disabledUsers - 1)
    summary.activeUsers += 1
  }
  setRowPending(u.id, true)
  try {
    await adminFetch(`/admin/users/${u.id}/status`, {
      method: 'PATCH',
      body: { status: nextStatus }
    })
    toast.success(nextStatus === 'DISABLED' ? '账号已停用' : '账号已恢复启用')
    await loadUsers({ silent: true })
  } catch (e) {
    u.status = prevStatus
    summary.activeUsers = prevActive
    summary.disabledUsers = prevDisabled
    toast.error(e?.data?.error || '更新状态失败')
  } finally {
    setRowPending(u.id, false)
  }
}

async function toggleRole(u) {
  if (isRowPending(u.id)) return
  const prevRole = u.role
  const prevAdminCount = summary.adminCount
  const nextRole = prevRole === 'ADMIN' ? 'USER' : 'ADMIN'
  u.role = nextRole
  summary.adminCount = Math.max(0, summary.adminCount + (nextRole === 'ADMIN' ? 1 : -1))
  setRowPending(u.id, true)
  try {
    await adminFetch(`/admin/users/${u.id}/role`, {
      method: 'PATCH',
      body: { role: nextRole }
    })
    toast.success(nextRole === 'ADMIN' ? '已设为管理员' : '已降为普通用户')
    await loadUsers({ silent: true })
  } catch (e) {
    u.role = prevRole
    summary.adminCount = prevAdminCount
    toast.error(e?.data?.error || '更新角色失败')
  } finally {
    setRowPending(u.id, false)
  }
}

async function confirmDelete() {
  if (!pendingDelete.value) return
  const target = pendingDelete.value
  pendingDelete.value = null
  const prevUsers = [...users.value]
  const prevSummary = { ...summary }
  users.value = users.value.filter(item => item.id !== target.id)
  summary.totalUsers = Math.max(0, summary.totalUsers - 1)
  if (target.status === 'DISABLED') {
    summary.disabledUsers = Math.max(0, summary.disabledUsers - 1)
  } else {
    summary.activeUsers = Math.max(0, summary.activeUsers - 1)
  }
  if (target.role === 'ADMIN') {
    summary.adminCount = Math.max(0, summary.adminCount - 1)
  }
  try {
    await adminFetch(`/admin/users/${target.id}`, { method: 'DELETE' })
    toast.success('用户已删除')
    await loadUsers({ silent: true })
  } catch (e) {
    users.value = prevUsers
    Object.assign(summary, prevSummary)
    toast.error(e?.data?.error || '删除用户失败')
  }
}

function formatDate(d) {
  if (!d) return '—'
  const dt = new Date(d)
  return `${dt.getFullYear()}.${String(dt.getMonth() + 1).padStart(2, '0')}.${String(dt.getDate()).padStart(2, '0')}`
}
</script>

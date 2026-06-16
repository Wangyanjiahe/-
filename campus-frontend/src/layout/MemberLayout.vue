<template>
  <el-container class="layout">
    <el-aside width="232px" class="aside">
      <div class="brand">
        <UnicomLogo :size="28" />
        <span class="brand-name">联通青创社</span>
      </div>

      <div class="user-card">
        <div class="avatar">{{ avatarText }}</div>
        <div class="user-meta">
          <div class="user-name">{{ user?.realName }}</div>
          <span class="role-badge">{{ user?.roleDesc }}</span>
        </div>
      </div>

      <el-menu :default-active="activeMenu" router class="menu">
        <el-menu-item index="/member/profile">
          <el-icon><User /></el-icon><span>个人中心</span>
        </el-menu-item>
        <el-menu-item v-if="canDevelop" index="/member/develop">
          <el-icon><CirclePlus /></el-icon><span>发展成员</span>
        </el-menu-item>
        <el-menu-item index="/member/business">
          <el-icon><Edit /></el-icon><span>业务发展登记</span>
        </el-menu-item>
        <el-menu-item index="/member/performance">
          <el-icon><TrendCharts /></el-icon><span>我的业绩</span>
        </el-menu-item>
        <el-menu-item index="/member/commission">
          <el-icon><Money /></el-icon><span>佣金查询</span>
        </el-menu-item>
      </el-menu>

      <div class="aside-footer">
        <el-button text class="logout-btn" @click="logout">
          <el-icon><SwitchButton /></el-icon> 退出登录
        </el-button>
      </div>
    </el-aside>

    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>青创社成员端</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <div class="header-right">
          <span class="clock"><el-icon><Clock /></el-icon> {{ now }}</span>

          <el-tooltip :content="isDark ? '切换亮色模式' : '切换暗色模式'" placement="bottom">
            <el-icon class="theme-toggle" :size="20" @click="toggle">
              <component :is="isDark ? 'Sunny' : 'Moon'" />
            </el-icon>
          </el-tooltip>

          <el-popover placement="bottom" :width="320" trigger="click">
            <template #reference>
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="bell">
                <el-icon :size="20"><Bell /></el-icon>
              </el-badge>
            </template>
            <div class="notice-pop">
              <div class="notice-head">消息通知（{{ unreadCount }}）</div>
              <el-scrollbar max-height="300px">
                <div v-if="notices.length === 0" class="notice-empty">暂无新消息</div>
                <div v-for="(n, i) in notices" :key="i" class="notice-item" @click="goNotice(n)">
                  <el-tag size="small" :type="noticeTag(n.type)">{{ n.title }}</el-tag>
                  <div class="notice-content">{{ n.content }}</div>
                  <div class="notice-time">{{ n.time }}</div>
                </div>
              </el-scrollbar>
            </div>
          </el-popover>

          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <span class="avatar sm">{{ avatarText }}</span>
              {{ user?.realName }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api'
import { useNotice } from '@/composables/useNotice'
import { useClock } from '@/composables/useClock'
import { useTheme } from '@/composables/useTheme'
import UnicomLogo from '@/components/UnicomLogo.vue'

const { isDark, toggle } = useTheme()
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)
const activeMenu = computed(() => route.path)
const canDevelop = computed(() => ['PRESIDENT', 'CAPTAIN'].includes(userStore.role))
const avatarText = computed(() => (user.value?.realName || user.value?.username || '?').charAt(0))

const { now } = useClock()
const { notices, unreadCount } = useNotice()

function noticeTag(type) {
  return { APPROVE: 'success', REJECT: 'danger', PENDING: 'warning' }[type] || 'info'
}
function goNotice(n) {
  router.push('/member/business')
}

function handleCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/member/profile')
  } else if (cmd === 'logout') {
    logout()
  }
}

function logout() {
  ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' }).then(async () => {
    try { await authApi.logout() } catch (e) { /* ignore */ }
    userStore.clear()
    router.replace('/login')
  })
}
</script>

<style scoped>
.layout { height: 100%; }

.aside {
  background: linear-gradient(180deg, #16213e 0%, #1a1a2e 40%, #1a1a2e 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.2);
  position: relative;
  z-index: 10;
}
.brand {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #16213e 0%, #1a1a3e 100%);
  border-bottom: 1px solid rgba(229, 32, 46, 0.25);
  letter-spacing: 1px;
  position: relative;
}
.brand::after {
  content: '';
  position: absolute;
  bottom: 0; left: 20px; right: 20px;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(229, 32, 46, 0.6), transparent);
}
.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  background: rgba(0, 0, 0, 0.1);
}
.avatar {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, #e5202e, #ff6b6b);
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(229, 32, 46, 0.35);
}
.avatar.sm {
  width: 30px;
  height: 30px;
  font-size: 13px;
  border-radius: 8px;
}
.user-meta .user-name { color: #fff; font-size: 14px; font-weight: 600; }
.role-badge {
  display: inline-block;
  margin-top: 4px;
  font-size: 11px;
  color: #ffd8db;
  background: rgba(229, 32, 46, 0.22);
  border: 1px solid rgba(229, 32, 46, 0.3);
  padding: 1px 8px;
  border-radius: 10px;
}
.menu {
  flex: 1;
  border-right: none !important;
  background-color: transparent !important;
  padding: 10px 0;
}
.menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.6);
  margin: 3px 10px;
  border-radius: 10px;
  height: 46px;
  font-size: 14px;
  transition: all 0.2s ease;
}
.menu :deep(.el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 10px;
  transition: color 0.2s;
}
.menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}
.menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(229, 32, 46, 0.2), rgba(229, 32, 46, 0.08));
  color: #fff;
  border-left: 3px solid #e5202e;
  box-shadow: 0 2px 10px rgba(229, 32, 46, 0.15);
}
.menu :deep(.el-menu-item.is-active .el-icon) { color: #ff6a6a; }
.aside-footer {
  padding: 12px 18px 18px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}
.logout-btn {
  color: rgba(255, 255, 255, 0.5) !important;
  width: 100%;
  justify-content: flex-start;
  border-radius: 8px !important;
  font-size: 13px;
  transition: all 0.2s ease !important;
  padding: 8px 12px !important;
}
.logout-btn:hover {
  color: #ff6a6a !important;
  background: rgba(229, 32, 46, 0.1) !important;
}
.header {
  background: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(12px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 0 rgba(0, 0, 0, 0.06), 0 2px 8px rgba(0, 0, 0, 0.04);
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
  padding: 0 20px;
}
.header-right { display: flex; align-items: center; gap: 20px; }
.clock { display: flex; align-items: center; gap: 5px; color: #909399; font-size: 13px; white-space: nowrap; }
.bell { cursor: pointer; display: flex; align-items: center; color: #606266; transition: color 0.2s; }
.bell:hover { color: #e5202e; }
.theme-toggle { cursor: pointer; color: #606266; transition: color 0.2s, transform 0.3s; }
.theme-toggle:hover { color: #e5202e; transform: rotate(20deg); }
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  padding: 6px 10px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-info:hover { background: #f5f7fa; }
.main { background: #f0f2f5; padding: 20px; }
.notice-head { font-weight: 600; font-size: 14px; padding-bottom: 10px; border-bottom: 1px solid #ebeef5; margin-bottom: 8px; color: #1a1a2e; }
.notice-empty { text-align: center; color: #909399; padding: 24px 0; font-size: 13px; }
.notice-item { padding: 10px 6px; border-bottom: 1px solid #f5f7fa; cursor: pointer; border-radius: 6px; transition: background 0.15s; }
.notice-item:hover { background: #fef0f1; }
.notice-content { font-size: 13px; color: #303133; margin: 5px 0 3px; }
.notice-time { font-size: 11px; color: #c0c4cc; }
.fade-enter-active { transition: opacity 0.18s ease, transform 0.18s ease; }
.fade-leave-active { transition: opacity 0.12s ease; }
.fade-enter-from { opacity: 0; transform: translateY(6px); }
.fade-leave-to { opacity: 0; }
</style>

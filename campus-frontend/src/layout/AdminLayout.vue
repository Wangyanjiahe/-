<template>
  <el-container class="layout">
    <el-aside width="232px" class="aside">
      <div class="brand">
        <UnicomLogo :size="28" />
        <span class="brand-name">联通青创社</span>
      </div>

      <!-- 用户卡片 -->
      <div class="user-card">
        <div class="avatar">{{ avatarText }}</div>
        <div class="user-meta">
          <div class="user-name">{{ user?.realName }}</div>
          <span class="role-badge">{{ user?.roleDesc }}</span>
        </div>
      </div>

      <el-menu :default-active="activeMenu" router class="menu" :collapse="false">
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon><span>首页仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/admin/accounts">
          <el-icon><Setting /></el-icon><span>账号管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/members">
          <el-icon><User /></el-icon><span>青创人员管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/audit">
          <el-icon><DocumentChecked /></el-icon><span>业务审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/commission-config">
          <el-icon><Money /></el-icon><span>佣金配置</span>
        </el-menu-item>
        <el-menu-item index="/admin/stats">
          <el-icon><PieChart /></el-icon><span>统计报表</span>
        </el-menu-item>
        <el-menu-item index="/admin/logs">
          <el-icon><Tickets /></el-icon><span>操作日志</span>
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
          <el-breadcrumb-item>青创社管理</el-breadcrumb-item>
          <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <div class="header-right">
          <span class="clock"><el-icon><Clock /></el-icon> {{ now }}</span>

          <!-- 暗黑模式切换 -->
          <el-tooltip :content="isDark ? '切换亮色模式' : '切换暗色模式'" placement="bottom">
            <el-icon class="theme-toggle" :size="20" @click="toggle">
              <component :is="isDark ? 'Sunny' : 'Moon'" />
            </el-icon>
          </el-tooltip>

          <!-- 消息通知 -->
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
                <div
                  v-for="(n, i) in notices"
                  :key="i"
                  class="notice-item"
                  @click="goNotice(n)"
                >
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
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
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

    <!-- 修改密码 -->
    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="90px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="pwdForm.confirm" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPwd">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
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
const avatarText = computed(() => (user.value?.realName || user.value?.username || '?').charAt(0))

const { now } = useClock()
const { notices, unreadCount } = useNotice()

function noticeTag(type) {
  return { APPROVE: 'success', REJECT: 'danger', PENDING: 'warning' }[type] || 'info'
}
function goNotice(n) {
  router.push('/admin/audit')
}

const pwdVisible = ref(false)
const pwdRef = ref()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, max: 32, message: '新密码6-32位', trigger: 'blur' }],
  confirm: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) =>
        value === pwdForm.newPassword ? cb() : cb(new Error('两次密码不一致')),
      trigger: 'blur'
    }
  ]
}

function handleCommand(cmd) {
  if (cmd === 'password') {
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirm = ''
    pwdVisible.value = true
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

function submitPwd() {
  pwdRef.value.validate(async (valid) => {
    if (!valid) return
    await authApi.changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    pwdVisible.value = false
    userStore.clear()
    router.replace('/login')
  })
}
</script>

<style scoped>
.layout { height: 100%; }

/* ===== 侧边栏 ===== */
.aside {
  background: linear-gradient(180deg, #16213e 0%, #1a1a2e 40%, #1a1a2e 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.2);
  position: relative;
  z-index: 10;
}

/* 品牌区 */
.brand {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  font-size: 17px;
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
.brand-badge {
  background: #e5202e;
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
}

/* 用户卡 */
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
.user-meta .user-name {
  color: #fff;
  font-size: 14px;
  font-weight: 600;
}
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

/* 菜单 */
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
.menu :deep(.el-menu-item.is-active .el-icon) {
  color: #ff6a6a;
}

/* 底部退出 */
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

/* ===== 顶栏 ===== */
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
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.clock {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #909399;
  font-size: 13px;
  white-space: nowrap;
}
.bell {
  cursor: pointer;
  display: flex;
  align-items: center;
  color: #606266;
  transition: color 0.2s;
}
.bell:hover { color: #e5202e; }
.theme-toggle {
  cursor: pointer;
  color: #606266;
  transition: color 0.2s, transform 0.3s;
}
.theme-toggle:hover {
  color: #e5202e;
  transform: rotate(20deg);
}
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

/* ===== 主内容区 ===== */
.main {
  background: #f0f2f5;
  padding: 20px;
}

/* ===== 通知弹出 ===== */
.notice-head {
  font-weight: 600;
  font-size: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 8px;
  color: #1a1a2e;
}
.notice-empty {
  text-align: center;
  color: #909399;
  padding: 24px 0;
  font-size: 13px;
}
.notice-item {
  padding: 10px 6px;
  border-bottom: 1px solid #f5f7fa;
  cursor: pointer;
  border-radius: 6px;
  transition: background 0.15s;
}
.notice-item:hover { background: #fef0f1; }
.notice-content { font-size: 13px; color: #303133; margin: 5px 0 3px; }
.notice-time { font-size: 11px; color: #c0c4cc; }

/* ===== 页面切换淡入 ===== */
.fade-enter-active { transition: opacity 0.18s ease, transform 0.18s ease; }
.fade-leave-active { transition: opacity 0.12s ease; }
.fade-enter-from { opacity: 0; transform: translateY(6px); }
.fade-leave-to { opacity: 0; }
</style>

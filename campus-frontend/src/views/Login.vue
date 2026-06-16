<template>
  <div class="login-page">
    <!-- 动态渐变背景 -->
    <div class="bg-gradient"></div>

    <!-- 浮动装饰球 -->
    <div class="bg-orbs">
      <span class="orb orb-1"></span>
      <span class="orb orb-2"></span>
      <span class="orb orb-3"></span>
      <span class="orb orb-4"></span>
    </div>

    <!-- 网格纹理 -->
    <div class="bg-grid"></div>

    <div class="login-card">
      <!-- 卡片顶部装饰条 -->
      <div class="card-top-bar"></div>

      <div class="logo">
        <div class="logo-icon-wrap">
          <UnicomLogo :size="48" class="logo-mark" />
        </div>
        <h1 class="logo-title">联通青创社</h1>
        <p class="logo-sub">校园青创社渠道管理系统</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            class="login-input"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            class="login-input"
          />
        </el-form-item>
        <el-form-item style="margin-bottom: 0">
          <el-button type="primary" class="login-btn" :loading="loading" @click="submit">
            <span v-if="!loading">登&nbsp;&nbsp;&nbsp;录</span>
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="copyright">© 2026 江西联通 · 校园青创社渠道管理系统</div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/api'
import UnicomLogo from '@/components/UnicomLogo.vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function submit() {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await authApi.login(form)
      userStore.setLogin(res.data.token, res.data.user)
      ElMessage.success('登录成功')
      router.replace(userStore.homePath)
    } catch (e) {
      // 错误已由拦截器提示
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  position: relative;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* 动态渐变背景 */
.bg-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #0f0f2e 0%, #1a1a3e 30%, #2d1442 60%, #1a0a2e 100%);
  animation: gradientShift 12s ease infinite alternate;
}
@keyframes gradientShift {
  0%   { background: linear-gradient(135deg, #0f0f2e 0%, #1a1a3e 40%, #2d1442 100%); }
  50%  { background: linear-gradient(135deg, #1a0a2e 0%, #1a1a3e 40%, #0f1a3e 100%); }
  100% { background: linear-gradient(135deg, #0f0f2e 0%, #2d1442 40%, #1a1a3e 100%); }
}

/* 网格纹理 */
.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 40px 40px;
}

/* 浮动装饰球 */
.bg-orbs { position: absolute; inset: 0; pointer-events: none; }
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.25;
  animation: float 8s ease-in-out infinite;
}
.orb-1 {
  width: 500px; height: 500px;
  background: radial-gradient(circle, #e5202e, transparent);
  top: -200px; right: -100px;
  animation-duration: 10s;
}
.orb-2 {
  width: 350px; height: 350px;
  background: radial-gradient(circle, #1890ff, transparent);
  bottom: -150px; left: -80px;
  animation-duration: 13s;
  animation-delay: -4s;
}
.orb-3 {
  width: 220px; height: 220px;
  background: radial-gradient(circle, #e5202e, transparent);
  bottom: 100px; right: 15%;
  opacity: 0.12;
  animation-duration: 7s;
  animation-delay: -2s;
}
.orb-4 {
  width: 160px; height: 160px;
  background: radial-gradient(circle, #52c41a, transparent);
  top: 20%; left: 10%;
  opacity: 0.1;
  animation-duration: 9s;
  animation-delay: -6s;
}
@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50%       { transform: translateY(-30px) scale(1.05); }
}

/* 玻璃拟态登录卡 */
.login-card {
  position: relative;
  z-index: 2;
  width: 420px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 20px;
  box-shadow:
    0 24px 80px rgba(0, 0, 0, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.06) inset;
  overflow: hidden;
  animation: cardIn 0.6s cubic-bezier(0.22, 1, 0.36, 1) both;
  padding: 0 36px 36px;
}
@keyframes cardIn {
  from { opacity: 0; transform: translateY(32px) scale(0.97); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

/* 顶部红色装饰条 */
.card-top-bar {
  height: 4px;
  background: linear-gradient(90deg, #E5202E, #ff6a6a, #E5202E);
  background-size: 200% 100%;
  animation: shimmerBar 2.5s linear infinite;
  margin: 0 -36px 32px;
}
@keyframes shimmerBar {
  0%   { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* Logo 区域 */
.logo {
  text-align: center;
  margin-bottom: 28px;
}
.logo-icon-wrap {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  background: linear-gradient(135deg, rgba(229, 32, 46, 0.2), rgba(229, 32, 46, 0.05));
  border: 1px solid rgba(229, 32, 46, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
  box-shadow: 0 8px 24px rgba(229, 32, 46, 0.2);
}
.logo-mark {
  filter: drop-shadow(0 4px 8px rgba(229, 32, 46, 0.4));
}
.logo-title {
  font-size: 26px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 4px;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
}
.logo-sub {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 1px;
}

/* 输入框玻璃风格 */
.login-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(255, 255, 255, 0.15) !important;
  box-shadow: none !important;
  border-radius: 10px !important;
  color: #fff;
  transition: all 0.2s ease !important;
}
.login-input :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.12) !important;
  border-color: rgba(229, 32, 46, 0.5) !important;
  box-shadow: 0 0 0 3px rgba(229, 32, 46, 0.1) !important;
}
.login-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.12) !important;
  border-color: #e5202e !important;
  box-shadow: 0 0 0 3px rgba(229, 32, 46, 0.2) !important;
}
.login-input :deep(.el-input__inner) {
  color: #ffffff !important;
}
.login-input :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.4) !important;
}
.login-input :deep(.el-input__prefix) {
  color: rgba(255, 255, 255, 0.5);
}
.login-input :deep(.el-input__suffix) {
  color: rgba(255, 255, 255, 0.4);
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 6px;
  border-radius: 10px !important;
  background: linear-gradient(135deg, #E5202E 0%, #c0121f 100%) !important;
  border: none !important;
  box-shadow: 0 4px 20px rgba(229, 32, 46, 0.4) !important;
  transition: all 0.2s ease !important;
}
.login-btn:not(:disabled):hover {
  background: linear-gradient(135deg, #ED626C 0%, #E5202E 100%) !important;
  box-shadow: 0 8px 28px rgba(229, 32, 46, 0.5) !important;
  transform: translateY(-2px) !important;
}
.login-btn:not(:disabled):active {
  transform: translateY(0) !important;
}

/* 版权 */
.copyright {
  position: absolute;
  bottom: 20px;
  width: 100%;
  text-align: center;
  color: rgba(255, 255, 255, 0.3);
  font-size: 12px;
  z-index: 2;
  letter-spacing: 0.5px;
}
</style>

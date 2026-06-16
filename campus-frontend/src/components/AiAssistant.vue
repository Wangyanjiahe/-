<template>
  <!-- 悬浮按钮 -->
  <div class="ai-fab" :class="{ hidden: drawerVisible }" @click="openDrawer">
    <el-icon class="ai-fab-icon"><ChatDotRound /></el-icon>
    <span>AI助手</span>
  </div>

  <!-- 聊天抽屉 -->
  <el-drawer
    v-model="drawerVisible"
    direction="rtl"
    :size="420"
    :with-header="false"
    :modal="false"
    class="ai-drawer"
  >
    <div class="ai-chat">
      <!-- 头部 -->
      <div class="ai-header">
        <div class="ai-header-title">
          <span class="ai-avatar">🤖</span>
          <div>
            <div class="ai-name">小联 · AI智能助手</div>
            <div class="ai-role">{{ roleDesc }}</div>
          </div>
        </div>
        <el-icon class="ai-close" @click="drawerVisible = false"><Close /></el-icon>
      </div>

      <!-- 消息区域 -->
      <div ref="bodyRef" class="ai-body">
        <!-- 欢迎语 + 快捷问题 -->
        <div v-if="messages.length === 0" class="ai-welcome">
          <div class="ai-msg ai">
            <span class="ai-msg-avatar">🤖</span>
            <div class="ai-bubble">
              你好！我是你的专属AI助手<b>小联</b> 👋<br />
              有任何关于系统操作或业务的问题都可以问我～
            </div>
          </div>
          <div class="ai-quick">
            <div class="ai-quick-tip">你可以试着问我：</div>
            <div class="ai-quick-wrap">
              <button
                v-for="q in quickQuestions"
                :key="q"
                class="ai-quick-btn"
                @click="send(q)"
              >{{ q }}</button>
            </div>
          </div>
        </div>

        <!-- 对话消息 -->
        <div
          v-for="(msg, i) in messages"
          :key="i"
          class="ai-msg"
          :class="msg.role === 'user' ? 'user' : 'ai'"
        >
          <span v-if="msg.role !== 'user'" class="ai-msg-avatar">🤖</span>
          <div class="ai-bubble">
            <div
              v-if="msg.role === 'assistant'"
              class="markdown-body"
              v-html="render(msg.content)"
            ></div>
            <template v-else>{{ msg.content }}</template>
            <!-- 打字动画 -->
            <span v-if="msg.role === 'assistant' && msg.content === '' && loading" class="ai-typing">
              <i></i><i></i><i></i>
            </span>
          </div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="ai-input">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="2"
          resize="none"
          :maxlength="500"
          placeholder="输入你的问题…"
          @keydown.enter="onEnter"
        />
        <div class="ai-input-bar">
          <span class="ai-input-tip">Enter 发送 · Shift+Enter 换行</span>
          <el-button
            type="danger"
            size="small"
            class="ai-send-btn"
            :loading="loading"
            :disabled="!inputText.trim()"
            @click="send()"
          >发送</el-button>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { ChatDotRound, Close } from '@element-plus/icons-vue'
import { marked } from 'marked'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const drawerVisible = ref(false)
const inputText = ref('')
const loading = ref(false)
const bodyRef = ref()

// 历史记录：sessionStorage 临时存储，刷新清空
const STORAGE_KEY = 'ai_chat_history'
const messages = ref(JSON.parse(sessionStorage.getItem(STORAGE_KEY) || '[]'))

function persist() {
  sessionStorage.setItem(STORAGE_KEY, JSON.stringify(messages.value))
}

const roleDesc = computed(() => userStore.user?.roleDesc || '智能客服')

// 各角色快捷问题
const QUICK_MAP = {
  MEMBER: ['如何提交业务发展？', '我能赚多少佣金？', '审核被拒怎么办？'],
  CAPTAIN: ['如何添加队员？', '怎么查看团队业绩？', '宽带业务怎么推广？'],
  PRESIDENT: ['如何查看全队佣金？', '怎么添加队长？', '本月发展量在哪看？'],
  CAMPUS_MANAGER: ['如何审核发展申请？', '怎么导出佣金报表？', '如何调整成员角色？'],
  CITY_ADMIN: ['如何审核发展申请？', '怎么导出佣金报表？', '如何管理人员层级？'],
  PROVINCE_ADMIN: ['如何配置佣金规则？', '操作日志在哪查？', '怎么禁用账号？']
}
const quickQuestions = computed(() => QUICK_MAP[userStore.role] || QUICK_MAP.MEMBER)

marked.setOptions({ breaks: true })
function render(text) {
  return marked.parse(text || '')
}

function openDrawer() {
  drawerVisible.value = true
  scrollToBottom()
}

function scrollToBottom() {
  nextTick(() => {
    if (bodyRef.value) bodyRef.value.scrollTop = bodyRef.value.scrollHeight
  })
}

function onEnter(e) {
  if (e.shiftKey) return
  e.preventDefault()
  send()
}

async function send(preset) {
  const text = (preset || inputText.value).trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true

  const aiMsg = { role: 'assistant', content: '' }
  messages.value.push(aiMsg)
  scrollToBottom()

  try {
    const response = await fetch('http://localhost:8080/api/ai/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: 'Bearer ' + userStore.token
      },
      body: JSON.stringify({ messages: messages.value.slice(-11, -1).slice(-10) })
    })

    if (!response.ok || !response.body) {
      aiMsg.content = '抱歉，AI服务连接失败，请稍后再试。'
      return
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })

      // 按行处理，保留可能不完整的最后一行
      const lines = buffer.split('\n')
      buffer = lines.pop()
      for (const line of lines) {
        const trimmed = line.trim()
        if (!trimmed.startsWith('data:')) continue
        const payload = trimmed.slice(5).trim()
        if (!payload || payload === '[DONE]') continue
        aiMsg.content += decodeChunk(payload)
        scrollToBottom()
      }
    }
  } catch (e) {
    if (!aiMsg.content) aiMsg.content = '抱歉，对话出现异常，请重试。'
  } finally {
    loading.value = false
    persist()
    scrollToBottom()
  }
}

// 后端将每段文字 Base64 编码（避免换行破坏 SSE 帧），此处解码为 UTF-8
function decodeChunk(b64) {
  try {
    const bytes = Uint8Array.from(atob(b64), (c) => c.charCodeAt(0))
    return new TextDecoder('utf-8').decode(bytes)
  } catch {
    return b64
  }
}
</script>

<style scoped>
/* ===== 悬浮按钮 ===== */
.ai-fab {
  position: fixed;
  right: 24px;
  bottom: 80px;
  z-index: 2000;
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 11px 20px;
  background: linear-gradient(135deg, #e5202e 0%, #c0121f 100%);
  color: #fff;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 6px 20px rgba(229, 32, 46, 0.45), 0 2px 6px rgba(229, 32, 46, 0.2);
  transition: transform 0.2s cubic-bezier(0.34,1.56,0.64,1), box-shadow 0.2s, opacity 0.2s;
  user-select: none;
}
.ai-fab:hover {
  transform: translateY(-3px) scale(1.03);
  box-shadow: 0 12px 28px rgba(229, 32, 46, 0.5);
}
.ai-fab.hidden { opacity: 0; pointer-events: none; transform: scale(0.8); }
.ai-fab-icon { font-size: 18px; }

/* ===== 聊天容器 ===== */
.ai-chat {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f4f5f7;
}

/* ===== 头部 ===== */
.ai-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #1a1a2e 0%, #2d1442 50%, #1a1a2e 100%);
  color: #fff;
  flex-shrink: 0;
  position: relative;
  overflow: hidden;
}
/* 头部装饰光斑 */
.ai-header::before {
  content: '';
  position: absolute;
  top: -40px; right: -20px;
  width: 120px; height: 120px;
  background: radial-gradient(circle, rgba(229,32,46,0.35), transparent 70%);
  border-radius: 50%;
}
.ai-header::after {
  content: '';
  position: absolute;
  bottom: -30px; left: 30px;
  width: 80px; height: 80px;
  background: radial-gradient(circle, rgba(100,80,255,0.2), transparent 70%);
  border-radius: 50%;
}
.ai-header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  position: relative;
  z-index: 1;
}
/* AI 头像：用渐变圆形替代 emoji */
.ai-avatar {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #e5202e, #ff6a6a);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 4px 12px rgba(229, 32, 46, 0.4);
  flex-shrink: 0;
}
.ai-name {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.3px;
}
.ai-role {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 2px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.ai-role::before {
  content: '';
  display: inline-block;
  width: 6px; height: 6px;
  border-radius: 50%;
  background: #52c41a;
  box-shadow: 0 0 6px rgba(82, 196, 26, 0.7);
}
.ai-close {
  font-size: 18px;
  cursor: pointer;
  color: rgba(255,255,255,0.6);
  transition: color 0.2s, transform 0.2s;
  position: relative;
  z-index: 1;
  padding: 4px;
  border-radius: 6px;
}
.ai-close:hover {
  color: #fff;
  background: rgba(255,255,255,0.1);
  transform: rotate(90deg);
}

/* ===== 消息区域 ===== */
.ai-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.ai-msg {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  animation: msgIn 0.25s ease both;
}
@keyframes msgIn {
  from { opacity: 0; transform: translateY(8px); }
  to   { opacity: 1; transform: translateY(0); }
}
.ai-msg.user { flex-direction: row-reverse; }

/* AI 消息头像 */
.ai-msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, #1a1a2e, #2d1442);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

/* 气泡 */
.ai-bubble {
  max-width: 76%;
  padding: 11px 15px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.65;
  word-break: break-word;
}
.ai-msg.ai .ai-bubble {
  background: #fff;
  color: #2c2c3e;
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.07);
}
.ai-msg.user .ai-bubble {
  background: linear-gradient(135deg, #e5202e, #c0121f);
  color: #fff;
  border-bottom-right-radius: 4px;
  box-shadow: 0 4px 14px rgba(229, 32, 46, 0.35);
}

/* ===== 快捷问题 ===== */
.ai-quick { padding-left: 42px; }
.ai-quick-tip {
  font-size: 12px;
  color: #aaa;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.ai-quick-tip::before {
  content: '';
  display: inline-block;
  width: 20px;
  height: 1px;
  background: #ddd;
}
.ai-quick-wrap {
  display: flex;
  flex-direction: column;
  gap: 7px;
}
.ai-quick-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 9px 14px;
  background: #fff;
  border: 1px solid rgba(229, 32, 46, 0.18);
  border-radius: 20px;
  color: #e5202e;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.18s ease;
  text-align: left;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}
.ai-quick-btn::before {
  content: '›';
  font-size: 15px;
  font-weight: bold;
  opacity: 0.6;
}
.ai-quick-btn:hover {
  background: linear-gradient(135deg, #fff5f5, #fff);
  border-color: rgba(229, 32, 46, 0.4);
  transform: translateX(3px);
  box-shadow: 0 3px 10px rgba(229, 32, 46, 0.12);
}

/* ===== 打字动画 ===== */
.ai-typing {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  padding: 4px 0;
}
.ai-typing i {
  width: 7px; height: 7px;
  border-radius: 50%;
  background: #d0d0d8;
  animation: ai-bounce 1.3s infinite ease-in-out;
}
.ai-typing i:nth-child(2) { animation-delay: 0.18s; }
.ai-typing i:nth-child(3) { animation-delay: 0.36s; }
@keyframes ai-bounce {
  0%, 80%, 100% { transform: translateY(0) scale(0.7); opacity: 0.4; }
  40% { transform: translateY(-5px) scale(1); opacity: 1; }
}

/* ===== 输入区 ===== */
.ai-input {
  padding: 12px 16px 14px;
  background: #fff;
  border-top: 1px solid rgba(0,0,0,0.06);
  flex-shrink: 0;
}
.ai-input :deep(.el-textarea__inner) {
  border: 1.5px solid #f0f0f0;
  border-radius: 12px !important;
  background: #f8f9fb;
  font-size: 14px;
  padding: 10px 14px;
  resize: none;
  transition: border-color 0.2s, background 0.2s;
  box-shadow: none !important;
}
.ai-input :deep(.el-textarea__inner:focus) {
  border-color: rgba(229, 32, 46, 0.4) !important;
  background: #fff;
}
.ai-input-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 9px;
}
.ai-input-tip {
  font-size: 11px;
  color: #c8cacc;
}
.ai-send-btn {
  padding: 6px 18px !important;
  border-radius: 20px !important;
  font-weight: 600 !important;
  font-size: 13px !important;
  background: linear-gradient(135deg, #e5202e, #c0121f) !important;
  border: none !important;
  box-shadow: 0 3px 10px rgba(229, 32, 46, 0.35) !important;
  transition: all 0.18s ease !important;
}
.ai-send-btn:not(:disabled):hover {
  transform: translateY(-1px) !important;
  box-shadow: 0 5px 14px rgba(229, 32, 46, 0.45) !important;
}
.ai-send-btn:disabled {
  background: #f0f0f0 !important;
  box-shadow: none !important;
  color: #c0c4cc !important;
}

/* ===== Markdown 样式 ===== */
.markdown-body :deep(p) { margin: 0 0 8px; }
.markdown-body :deep(p:last-child) { margin-bottom: 0; }
.markdown-body :deep(ul),
.markdown-body :deep(ol) { padding-left: 18px; margin: 5px 0; }
.markdown-body :deep(li) { margin: 3px 0; }
.markdown-body :deep(code) {
  background: #f2f3f5;
  padding: 2px 6px;
  border-radius: 5px;
  font-size: 12.5px;
  color: #e5202e;
}
.markdown-body :deep(pre) {
  background: #1e1e2e;
  padding: 12px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 8px 0;
}
.markdown-body :deep(pre code) {
  background: none;
  padding: 0;
  color: #e8e8f0;
  font-size: 13px;
}
.markdown-body :deep(strong) { color: #e5202e; font-weight: 600; }
.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) { font-size: 14px; font-weight: 700; margin: 10px 0 5px; color: #1a1a2e; }
.markdown-body :deep(blockquote) {
  border-left: 3px solid #e5202e;
  padding: 4px 12px;
  margin: 6px 0;
  background: #fff8f8;
  border-radius: 0 6px 6px 0;
  color: #606266;
}
</style>

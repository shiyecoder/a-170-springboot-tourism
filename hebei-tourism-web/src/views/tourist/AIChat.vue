<template>
  <div class="page-card chat-page">
    <div class="ai-card-header chat">
      <el-icon :size="24"><ChatDotRound /></el-icon>
      <h3>智能客服</h3>
    </div>
    <div class="chat-area">
      <div class="chat-messages" ref="chatRef">
        <div v-for="(msg, idx) in messages" :key="idx" :class="['chat-msg', msg.role]">
          <div class="msg-bubble" v-html="formatResult(msg.content)" />
        </div>
        <div v-if="loading" class="chat-msg ai">
          <div class="msg-bubble loading-dots">思考中...</div>
        </div>
      </div>
      <div class="chat-input">
        <el-input v-model="input" placeholder="请输入问题..." @keyup.enter="sendChat" />
        <el-button type="primary" :disabled="loading" @click="sendChat">发送</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { aiChatStream } from '@/api/ai'

const loading = ref(false)
const input = ref('')
const chatRef = ref()
const messages = ref([{ role: 'ai', content: '您好！我是河北文旅AI助手，有什么可以帮您？' }])

function formatResult(text) {
  return text?.replace(/\n/g, '<br/>')?.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>') || ''
}

function scrollChat() {
  if (chatRef.value) chatRef.value.scrollTop = chatRef.value.scrollHeight
}

async function sendChat() {
  const q = input.value.trim()
  if (!q) return
  messages.value.push({ role: 'user', content: q })
  input.value = ''
  loading.value = true
  const aiMsg = { role: 'ai', content: '' }
  messages.value.push(aiMsg)
  await nextTick()
  scrollChat()
  try {
    await aiChatStream(
      { question: q },
      {
        onChunk: async (chunk) => {
          aiMsg.content += chunk
          await nextTick()
          scrollChat()
        },
        onError: (msg) => {
          aiMsg.content = msg || '抱歉，回答出现异常，请稍后再试。'
        }
      }
    )
    if (!aiMsg.content) aiMsg.content = '抱歉，暂时没有生成内容，请稍后再试。'
  } catch {
    aiMsg.content = '抱歉，回答出现异常，请稍后再试。'
  } finally {
    loading.value = false
    await nextTick()
    scrollChat()
  }
}
</script>

<style scoped>
.chat-page { overflow: hidden; }
.ai-card-header { padding: 16px 20px; color: #fff; display: flex; align-items: center; gap: 10px; }
.chat { background: linear-gradient(135deg, #0ea5e9, #38bdf8); }
.chat-area { display: flex; flex-direction: column; height: 520px; }
.chat-messages { flex: 1; overflow-y: auto; padding: 12px; display: flex; flex-direction: column; gap: 8px; }
.chat-msg { display: flex; }
.chat-msg.user { justify-content: flex-end; }
.msg-bubble { max-width: 80%; padding: 8px 14px; border-radius: 12px; font-size: 14px; line-height: 1.6; }
.chat-msg.ai .msg-bubble { background: #f0f2f5; }
.chat-msg.user .msg-bubble { background: #1a5276; color: #fff; }
.loading-dots { color: #909399; animation: pulse 1s infinite; }
@keyframes pulse { 50% { opacity: 0.5; } }
.chat-input { display: flex; gap: 8px; padding: 12px; border-top: 1px solid #f0f0f0; }
.chat-input .el-input { flex: 1; }
</style>

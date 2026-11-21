<template>
  <div class="ai-chat-container">
    <div class="chat-header">
      <span class="title">AI 智能助手</span>
    </div>

    <div class="chat-messages" ref="messagesRef">
      <div v-if="messages.length === 0" class="empty-tip">
        你好，我是 AI 助手，有什么可以帮你的？
      </div>
      <div
        v-for="(msg, idx) in messages"
        :key="idx"
        :class="['message-row', msg.role]"
      >
        <div class="bubble">
          <div class="bubble-content">{{ msg.content }}</div>
        </div>
      </div>
      <div v-if="loading" class="message-row ai">
        <div class="bubble"><div class="bubble-content">正在思考…</div></div>
      </div>
    </div>

    <div class="chat-input">
      <el-input
        v-model="inputText"
        placeholder="输入你的问题，回车发送"
        @keyup.enter.native="send"
        type="textarea"
        :rows="2"
        resize="none"
      />
      <el-button
        type="primary"
        :loading="loading"
        @click="send"
        class="send-btn"
      >
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup name="AiChat">
import { ref, nextTick } from 'vue'
import { sendChatMessage } from '@/api/nursing/ai'

const inputText = ref('')
const loading = ref(false)
const messages = ref([])
const messagesRef = ref(null)
const chatId = ref('local-' + Date.now())

async function send() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const resp = await sendChatMessage({ prompt: text, chatId: chatId.value })
    if (!resp.ok) {
      throw new Error('HTTP ' + resp.status)
    }
    const data = await resp.text()
    messages.value.push({ role: 'ai', content: data })
  } catch (e) {
    messages.value.push({
      role: 'ai',
      content: '请求失败：' + e.message + '（请确认后端已启动且 DeepSeek 接口可用）'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}
</script>

<style scoped lang="scss">
.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px);
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
}
.chat-header {
  padding: 14px 20px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  .title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}
.empty-tip {
  text-align: center;
  color: #909399;
  margin-top: 40px;
}
.message-row {
  display: flex;
  margin-bottom: 14px;
  &.user { justify-content: flex-end; }
  &.ai   { justify-content: flex-start; }
}
.bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 8px;
  line-height: 1.6;
  font-size: 14px;
}
.user .bubble {
  background: #409eff;
  color: #fff;
}
.ai .bubble {
  background: #fff;
  color: #303133;
  border: 1px solid #ebeef5;
}
.chat-input {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  .send-btn { align-self: flex-end; }
}
</style>

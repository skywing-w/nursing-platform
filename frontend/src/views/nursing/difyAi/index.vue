<template>
  <div class="dify-ai-page">
    <!-- 左侧：会话列表 -->
    <aside class="session-panel">
      <div class="session-header">
        <span class="session-title">会话列表</span>
        <el-button type="primary" link :icon="Plus" @click="handleNewChat">新建对话</el-button>
      </div>

      <div v-loading="conversationLoading" class="session-list">
        <div v-if="conversations.length === 0" class="session-empty">暂无历史会话</div>
        <div
          v-for="item in conversations"
          :key="item.id"
          :class="['session-item', { active: item.id === conversationId }]"
          @click="handleSelectConversation(item)"
        >
          <div class="session-item-main">
            <el-icon class="session-icon"><ChatDotRound /></el-icon>
            <div class="session-text">
              <div class="session-name">{{ item.name || '未命名会话' }}</div>
              <div class="session-time">{{ formatTime(item.created_at) }}</div>
            </div>
          </div>
          <el-button
            class="session-delete"
            link
            type="danger"
            :icon="Delete"
            @click.stop="handleDeleteConversation(item)"
          />
        </div>
      </div>
    </aside>

    <!-- 右侧：对话区 -->
    <section class="chat-panel">
      <div class="chat-header">
        <div class="chat-header-title">
          <span class="dot"></span>
          <span>Dify-AI 智能助手</span>
        </div>
        <div class="chat-header-tip">
          <span class="conversation-id">
            会话：{{ conversationId || '新会话（发送后由 Dify 分配 session_id）' }}
          </span>
        </div>
      </div>

      <div ref="messagesRef" v-loading="historyLoading" class="chat-messages">
        <div v-if="messages.length === 0" class="chat-empty">
          <div class="chat-empty-title">你好，我是 Dify 智能体</div>
          <div class="chat-empty-desc">基于 Dify Agent 的流式对话，输入问题后我会逐字回复你。</div>
        </div>

        <div v-for="(msg, idx) in messages" :key="idx" :class="['message-row', msg.role]">
          <div class="avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</div>
          <div class="bubble">
            <div class="bubble-content" v-html="renderContent(msg)"></div>
            <span v-if="msg.streaming" class="typing-cursor">▍</span>
          </div>
        </div>
      </div>

      <div class="chat-input-bar">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="3"
          resize="none"
          placeholder="请输入你的问题，Enter 发送，Shift + Enter 换行"
          @keydown.enter="handleEnter"
        />
        <div class="chat-input-actions">
          <span class="chat-input-tip">{{ sending ? 'AI 正在回复中…' : '对话由 Dify Agent 提供' }}</span>
          <div>
            <el-button v-if="sending" type="danger" plain @click="handleStop">停止生成</el-button>
            <el-button type="primary" :icon="Promotion" :disabled="sending" @click="handleSend">发送</el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup name="DifyAi">
import { ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Promotion, ChatDotRound } from '@element-plus/icons-vue'
import { sendDifyChat, listDifyConversations, listDifyMessages, deleteDifyConversation } from '@/api/nursing/dify'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()

// Dify 要求每次请求都带 user，这里用登录账号作为用户标识，保证会话列表归属稳定
const userId = computed(() => userStore.name || 'anonymous-user')

const conversations = ref([])
const conversationLoading = ref(false)
const historyLoading = ref(false)
const conversationId = ref('')
const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const messagesRef = ref(null)

let abortController = null

onMounted(() => {
  loadConversations()
})

/** 加载会话列表 */
async function loadConversations() {
  conversationLoading.value = true
  try {
    const data = await listDifyConversations({ userId: userId.value, limit: 50 })
    conversations.value = Array.isArray(data) ? data : (data.data || [])
  } catch (e) {
    conversations.value = []
    ElMessage.warning('获取会话列表失败：' + e.message)
  } finally {
    conversationLoading.value = false
  }
}

/** 点击会话 -> 加载历史消息 */
async function handleSelectConversation(item) {
  if (sending.value) {
    ElMessage.warning('请先等待当前回答结束')
    return
  }
  conversationId.value = item.id
  messages.value = []
  historyLoading.value = true
  try {
    const data = await listDifyMessages({ conversationId: item.id, userId: userId.value, limit: 50 })
    const list = Array.isArray(data) ? data : (data.data || [])
    list
      .slice()
      .sort((a, b) => (a.created_at || 0) - (b.created_at || 0))
      .forEach(m => {
        if (m.query) {
          messages.value.push({ role: 'user', content: m.query })
        }
        // Dify 若流式输出被中断，answer 会是空，此时回退取 agent_thoughts 的最后一条思考内容
        let answer = m.answer
        if ((!answer || !answer.trim()) && Array.isArray(m.agent_thoughts) && m.agent_thoughts.length > 0) {
          const last = m.agent_thoughts[m.agent_thoughts.length - 1]
          answer = last && last.thought ? last.thought : ''
        }
        if (answer && answer.trim()) {
          messages.value.push({ role: 'assistant', content: answer })
        }
      })
    scrollToBottom()
  } catch (e) {
    ElMessage.error('获取历史消息失败：' + e.message)
  } finally {
    historyLoading.value = false
  }
}

/** 新建对话：清空当前会话上下文，conversationId 置空由 Dify 重新分配 */
function handleNewChat() {
  if (sending.value) {
    handleStop()
  }
  conversationId.value = ''
  messages.value = []
  inputText.value = ''
}

/** 删除会话 */
function handleDeleteConversation(item) {
  ElMessageBox.confirm('确认删除会话「' + (item.name || '未命名会话') + '」吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteDifyConversation({ conversationId: item.id, userId: userId.value })
        ElMessage.success('删除成功')
        if (conversationId.value === item.id) {
          conversationId.value = ''
          messages.value = []
        }
        loadConversations()
      } catch (e) {
        ElMessage.error('删除失败：' + e.message)
      }
    })
    .catch(() => {})
}

/** 发送消息（SSE 流式） */
async function handleSend() {
  const text = inputText.value.trim()
  if (!text || sending.value) {
    return
  }

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''

  const aiMsg = { role: 'assistant', content: '', streaming: true }
  messages.value.push(aiMsg)
  sending.value = true
  scrollToBottom()

  abortController = new AbortController()

  try {
    await sendDifyChat({
      query: text,
      conversationId: conversationId.value,
      userId: userId.value,
      signal: abortController.signal,
      onEvent: (name, payload) => {
        // 事件里带 conversation_id 时记录下来，保证后续追问落在同一个会话
        if (payload && payload.conversation_id && !conversationId.value) {
          conversationId.value = payload.conversation_id
        }
        switch (name) {
          case 'agent_message':
          case 'message':
            // 持续输出的内容都在 answer 字段里
            if (payload && typeof payload.answer === 'string') {
              aiMsg.content += payload.answer
              scrollToBottom()
            }
            break
          case 'error':
            aiMsg.content += '\n[错误] ' + (payload.message || payload.raw || 'Dify 返回错误')
            break
          case 'message_end':
          case 'done':
          case 'agent_thought':
          default:
            break
        }
      }
    })
  } catch (e) {
    if (e.name === 'AbortError') {
      aiMsg.content += '\n[已停止生成]'
    } else {
      aiMsg.content += (aiMsg.content ? '\n' : '') + '[请求失败] ' + e.message
      ElMessage.error('对话请求失败：' + e.message)
    }
  } finally {
    aiMsg.streaming = false
    sending.value = false
    abortController = null
    scrollToBottom()
    // 首次对话后会话列表会新增一条，刷新一下
    loadConversations()
  }
}

/** 停止生成 */
function handleStop() {
  if (abortController) {
    abortController.abort()
    abortController = null
  }
}

/** Enter 发送，Shift + Enter 换行 */
function handleEnter(e) {
  if (e.shiftKey) {
    return
  }
  e.preventDefault()
  handleSend()
}

/** 转义 HTML 后换行显示，避免 v-html 注入 */
function renderContent(msg) {
  const raw = msg.content || ''
  const safe = raw
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
  return safe.replace(/\n/g, '<br/>')
}

/** 秒级时间戳格式化 */
function formatTime(ts) {
  if (!ts) {
    return ''
  }
  const date = new Date(ts * 1000)
  const pad = n => (n < 10 ? '0' + n : '' + n)
  return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate()) +
    ' ' + pad(date.getHours()) + ':' + pad(date.getMinutes())
}

function scrollToBottom() {
  nextTick(() => {
    const el = messagesRef.value
    if (el) {
      el.scrollTop = el.scrollHeight
    }
  })
}
</script>

<style scoped lang="scss">
.dify-ai-page {
  display: flex;
  height: calc(100vh - 100px);
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

/* 左侧会话列表 */
.session-panel {
  width: 260px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border-right: 1px solid #ebeef5;
}

.session-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid #ebeef5;

  .session-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
  }
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
  min-height: 120px;
}

.session-empty {
  text-align: center;
  color: #a8abb2;
  font-size: 13px;
  padding: 24px 0;
}

.session-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  margin-bottom: 6px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;

  &:hover {
    background: #f5f7fa;
    .session-delete {
      visibility: visible;
    }
  }

  &.active {
    background: #ecf5ff;
    .session-name {
      color: #409eff;
      font-weight: 600;
    }
  }

  .session-item-main {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
  }

  .session-icon {
    color: #909399;
    flex-shrink: 0;
  }

  .session-text {
    min-width: 0;
  }

  .session-name {
    font-size: 13px;
    color: #303133;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    max-width: 150px;
  }

  .session-time {
    font-size: 12px;
    color: #a8abb2;
    margin-top: 2px;
  }

  .session-delete {
    visibility: hidden;
    flex-shrink: 0;
  }
}

/* 右侧对话区 */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: #ffffff;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  border-bottom: 1px solid #ebeef5;

  .chat-header-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
    color: #303133;

    .dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #67c23a;
    }
  }

  .conversation-id {
    font-size: 12px;
    color: #909399;
    max-width: 420px;
    display: inline-block;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #fafafa;
  min-height: 200px;
}

.chat-empty {
  text-align: center;
  margin-top: 60px;

  .chat-empty-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .chat-empty-desc {
    margin-top: 8px;
    font-size: 13px;
    color: #909399;
  }
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 18px;

  &.user {
    flex-direction: row-reverse;

    .bubble {
      background: #409eff;
      color: #ffffff;
    }
  }

  &.assistant {
    .bubble {
      background: #ffffff;
      color: #303133;
      border: 1px solid #ebeef5;
    }
  }

  .avatar {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: #e9eef5;
    color: #606266;
    font-size: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .bubble {
    max-width: 72%;
    padding: 10px 14px;
    border-radius: 8px;
    font-size: 14px;
    line-height: 1.7;
    word-break: break-word;
    white-space: normal;

    .bubble-content {
      display: inline;
    }

    .typing-cursor {
      color: #409eff;
      animation: blink 1s steps(2, start) infinite;
    }
  }
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

.chat-input-bar {
  border-top: 1px solid #ebeef5;
  padding: 12px 20px 16px;
  background: #ffffff;

  .chat-input-actions {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 8px;

    .chat-input-tip {
      font-size: 12px;
      color: #a8abb2;
    }
  }
}
</style>

import { getToken } from '@/utils/auth'

const BASE_API = import.meta.env.VITE_APP_BASE_API || ''

/**
 * 统一的请求头
 */
function authHeaders() {
  const token = getToken()
  return token ? { Authorization: 'Bearer ' + token } : {}
}

/**
 * 1. 发送对话消息（SSE 流式输出）
 *
 * 后端 /ai/dify/chat 会把 Dify 的 SSE 事件原样转发，事件形如：
 *   event: agent_message
 *   data: {"event":"agent_message","conversation_id":"...","answer":"..."}
 *
 * @param {Object}   params
 * @param {String}   params.query           用户提问
 * @param {String}   params.conversationId  会话ID（首次对话传空，由 Dify 下发）
 * @param {String}   params.userId          Dify 用户标识
 * @param {Object}   params.inputs          自定义变量（可空）
 * @param {Function} params.onEvent         (eventName, payload) => void
 * @param {AbortSignal} params.signal       用于中断流式输出
 */
export function sendDifyChat({ query, conversationId, userId, inputs, onEvent, signal }) {
  return fetch(BASE_API + '/ai/dify/chat', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json;charset=utf-8',
      Accept: 'text/event-stream',
      ...authHeaders()
    },
    body: JSON.stringify({
      query: query,
      conversationId: conversationId || '',
      userId: userId,
      inputs: inputs || {}
    }),
    signal: signal
  }).then(async resp => {
    if (!resp.ok) {
      const text = await resp.text().catch(() => '')
      throw new Error('HTTP ' + resp.status + ' ' + (text || resp.statusText))
    }
    if (!resp.body) {
      throw new Error('当前浏览器不支持流式响应（resp.body 为空）')
    }

    const reader = resp.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''
    let eventName = ''
    let dataLines = []

    // 一个 SSE 事件块以空行结束，取出 data 交给回调
    const dispatch = () => {
      if (dataLines.length === 0) {
        eventName = ''
        return
      }
      const raw = dataLines.join('\n')
      dataLines = []
      let payload
      try {
        payload = JSON.parse(raw)
      } catch (e) {
        payload = { raw: raw }
      }
      const name = eventName || (payload && payload.event) || 'message'
      eventName = ''
      if (typeof onEvent === 'function') {
        onEvent(name, payload)
      }
    }

    const handleLine = line => {
      if (line.endsWith('\r')) {
        line = line.slice(0, -1)
      }
      if (line === '') {
        dispatch()
        return
      }
      if (line.startsWith('event:')) {
        eventName = line.substring(6).trim()
      } else if (line.startsWith('data:')) {
        dataLines.push(line.substring(5).replace(/^\s/, ''))
      }
      // 其他行（如心跳注释 ":"）忽略
    }

    // eslint-disable-next-line no-constant-condition
    while (true) {
      const { done, value } = await reader.read()
      if (done) {
        break
      }
      buffer += decoder.decode(value, { stream: true })
      let idx = buffer.indexOf('\n')
      while (idx >= 0) {
        handleLine(buffer.slice(0, idx))
        buffer = buffer.slice(idx + 1)
        idx = buffer.indexOf('\n')
      }
    }

    // 收尾：可能还有没换行结束的最后一块
    if (buffer) {
      handleLine(buffer)
    }
    dispatch()
    return true
  })
}

/**
 * 2. 获取会话列表
 */
export function listDifyConversations({ userId, lastId, limit = 20 } = {}) {
  const params = new URLSearchParams()
  if (userId) params.append('userId', userId)
  if (lastId) params.append('lastId', lastId)
  if (limit) params.append('limit', limit)
  return fetch(BASE_API + '/ai/dify/conversations?' + params.toString(), {
    method: 'GET',
    headers: { ...authHeaders() }
  })
    .then(res => res.json())
    .then(res => {
      if (res.code !== 200) {
        throw new Error(res.msg || '获取会话列表失败')
      }
      // Dify 返回结构：{ data: [...], has_more: false, limit: 20 }
      return res.data || { data: [] }
    })
}

/**
 * 3. 获取会话历史消息
 */
export function listDifyMessages({ conversationId, userId, firstId, limit = 20 }) {
  if (!conversationId) {
    return Promise.reject(new Error('conversationId 不能为空'))
  }
  const params = new URLSearchParams()
  params.append('conversationId', conversationId)
  if (userId) params.append('userId', userId)
  if (firstId) params.append('firstId', firstId)
  if (limit) params.append('limit', limit)
  return fetch(BASE_API + '/ai/dify/messages?' + params.toString(), {
    method: 'GET',
    headers: { ...authHeaders() }
  })
    .then(res => res.json())
    .then(res => {
      if (res.code !== 200) {
        throw new Error(res.msg || '获取历史消息失败')
      }
      return res.data || { data: [] }
    })
}

/**
 * 4. 删除会话
 */
export function deleteDifyConversation({ conversationId, userId }) {
  if (!conversationId) {
    return Promise.reject(new Error('conversationId 不能为空'))
  }
  const params = new URLSearchParams()
  if (userId) params.append('userId', userId)
  return fetch(BASE_API + '/ai/dify/conversation/' + encodeURIComponent(conversationId) + '?' + params.toString(), {
    method: 'DELETE',
    headers: { ...authHeaders() }
  })
    .then(res => res.json())
    .then(res => {
      if (res.code !== 200) {
        throw new Error(res.msg || '删除会话失败')
      }
      return res.data
    })
}

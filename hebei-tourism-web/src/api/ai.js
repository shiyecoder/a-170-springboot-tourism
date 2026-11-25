import request from './request'

export function getRecommendation(data) {
  return request.post('/ai/recommend', data)
}

export function generateGuide(data) {
  return request.post('/ai/guide', data)
}

export function aiChat(data) {
  return request.post('/ai/chat', data)
}

async function postStream(url, data, handlers = {}) {
  const { onChunk, onDone, onError } = handlers
  const token = localStorage.getItem('token') || ''
  const response = await fetch(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: token } : {})
    },
    body: JSON.stringify(data)
  })

  if (!response.ok || !response.body) {
    throw new Error('流式请求失败')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''
  let doneCalled = false

  function consumeEventBlock(block) {
    if (!block) return
    let eventName = 'message'
    const dataLines = []
    block.split(/\r?\n/).forEach(line => {
      if (line.startsWith('event:')) eventName = line.slice(6).trim()
      else if (line.startsWith('data:')) dataLines.push(line.slice(5).trimStart())
    })
    const payload = dataLines.join('\n')
    if (eventName === 'chunk') onChunk && onChunk(payload)
    if (eventName === 'error') onError && onError(payload)
    if (eventName === 'done') {
      doneCalled = true
      onDone && onDone()
    }
  }

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })
    const blocks = buffer.split(/\r?\n\r?\n/)
    buffer = blocks.pop() || ''
    blocks.forEach(consumeEventBlock)
  }

  if (buffer.trim()) consumeEventBlock(buffer.trim())
  if (!doneCalled) onDone && onDone()
}

export async function aiChatStream(data, handlers = {}) {
  return postStream('/api/ai/chat/stream', data, handlers)
}

export async function recommendationStream(data, handlers = {}) {
  return postStream('/api/ai/recommend/stream', data, handlers)
}

export async function guideStream(data, handlers = {}) {
  return postStream('/api/ai/guide/stream', data, handlers)
}

export function autoCreatePlanByRecommendation(data) {
  return request.post('/ai/recommend/autoPlan', data)
}

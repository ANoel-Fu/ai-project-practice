import axios from 'axios'

// 根据环境变量设置 API 基础 URL
const API_BASE_URL = process.env.NODE_ENV === 'production' 
 ? '/api' // 生产环境使用相对路径，适用于前后端部署在同一域名下
 : 'http://localhost:8123/api' // 开发环境指向本地后端服务

// 创建axios实例
const request = axios.create({
  baseURL: API_BASE_URL,
  timeout: 60000
})

// 封装SSE连接
export const connectSSE = (url, params, onMessage, onError) => {
  // 构建带参数的URL
  const queryString = Object.keys(params)
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&')
  
  const fullUrl = `${API_BASE_URL}${url}?${queryString}`
  
  try {
    // 创建EventSource
    const eventSource = new EventSource(fullUrl)
    
    eventSource.onmessage = event => {
      let data = event.data
      
      // 检查是否是特殊标记
      if (data === '[DONE]') {
        if (onMessage) onMessage('[DONE]')
      } else {
        // 处理普通消息
        if (onMessage) onMessage(data)
      }
    }
    
    eventSource.onerror = error => {
      console.error('SSE连接错误:', error)
      // 提供更友好的错误信息
      if (onError) onError(new Error('AI服务暂时不可用，请稍后重试'))
      eventSource.close()
    }
    
    // 返回eventSource实例，以便后续可以关闭连接
    return eventSource
  } catch (error) {
    console.error('创建SSE连接失败:', error)
    if (onError) onError(new Error('无法连接到AI服务，请检查网络连接'))
    return null
  }
}

// AI恋爱大师聊天
export const chatWithLoveApp = (message, chatId) => {
  return connectSSE('/ai/love_app/chat/sse', { message, chatId })
}

// AI超级智能体聊天
export const chatWithManus = (message) => {
  return connectSSE('/ai/manus/chat', { message })
}

export default {
  chatWithLoveApp,
  chatWithManus
} 
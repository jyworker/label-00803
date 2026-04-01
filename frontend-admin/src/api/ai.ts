import request from './request'

export interface ChatParams {
  conversationId?: number
  message: string
  model?: string
}

export interface Conversation {
  id: number
  userId: number
  title: string
  model: string
  createTime: string
  updateTime: string
}

export interface Message {
  id: number
  conversationId: number
  role: 'user' | 'assistant' | 'system'
  content: string
  createTime: string
}

// AI 对话
export function chat(data: ChatParams): Promise<string> {
  return request.post('/ai/chat', data)
}

// 获取对话列表
export function getConversations(): Promise<Conversation[]> {
  return request.get('/ai/conversations')
}

// 获取对话消息
export function getConversationMessages(id: number): Promise<Message[]> {
  return request.get(`/ai/conversations/${id}`)
}

// 删除对话
export function deleteConversation(id: number): Promise<void> {
  return request.delete(`/ai/conversations/${id}`)
}

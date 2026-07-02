import { request } from './request'
import type { MessageVO, PageResult, TodoVO } from '@/types'

export function listMessages(params: { pageNum?: number; pageSize?: number; readStatus?: number }) {
  return request<PageResult<MessageVO>>({ url: '/notifications/messages', method: 'GET', params })
}

export function markMessageRead(id: number) {
  return request<void>({ url: `/notifications/messages/${id}/read`, method: 'PUT' })
}

export function listTodos(params: { pageNum?: number; pageSize?: number; status?: string }) {
  return request<PageResult<TodoVO>>({ url: '/notifications/todos', method: 'GET', params })
}

export function markTodoDone(id: number) {
  return request<void>({ url: `/notifications/todos/${id}/done`, method: 'PUT' })
}

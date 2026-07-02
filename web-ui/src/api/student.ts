import { request } from './request'
import type { PageResult, StudentVO } from '@/types'

export function listStudents(params: {
  pageNum?: number
  pageSize?: number
  status?: string
  keyword?: string
}) {
  return request<PageResult<StudentVO>>({ url: '/students', method: 'GET', params })
}

export function getStudent(id: number) {
  return request<StudentVO>({ url: `/students/${id}`, method: 'GET' })
}

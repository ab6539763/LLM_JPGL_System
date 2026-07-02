import { request } from './request'
import type { CourseVO, PageResult, TrainingClassVO } from '@/types'

export function listCourses(params: { pageNum?: number; pageSize?: number }) {
  return request<PageResult<CourseVO>>({ url: '/lms/courses', method: 'GET', params })
}

export function listClasses(courseId?: number) {
  return request<TrainingClassVO[]>({ url: '/lms/classes', method: 'GET', params: { courseId } })
}

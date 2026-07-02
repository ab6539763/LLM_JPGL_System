import { request } from './request'
import type {
  DashboardOverviewVO,
  EventFactVO,
  MetricDefinitionVO,
  MetricSnapshotVO,
  PageResult,
} from '@/types'

export function getDashboardOverview() {
  return request<DashboardOverviewVO>({ url: '/bi/dashboard/overview', method: 'GET' })
}

export function listMetrics() {
  return request<MetricDefinitionVO[]>({ url: '/bi/metrics', method: 'GET' })
}

export function listSnapshots(metricCode: string, from?: string, to?: string) {
  return request<MetricSnapshotVO[]>({
    url: `/bi/metrics/${metricCode}/snapshots`,
    method: 'GET',
    params: { from, to },
  })
}

export function generateSnapshots(snapshotDate?: string) {
  return request<MetricSnapshotVO[]>({
    url: '/bi/snapshots/generate',
    method: 'POST',
    data: snapshotDate ? { snapshotDate } : {},
  })
}

export function listEvents(params: { pageNum?: number; pageSize?: number; eventType?: string }) {
  return request<PageResult<EventFactVO>>({ url: '/bi/events', method: 'GET', params })
}

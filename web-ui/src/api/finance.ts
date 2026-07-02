import { request } from './request'
import type {
  EscrowAccountVO,
  EscrowLedgerVO,
  PageResult,
  RefundRequestVO,
  RevenueRecordVO,
} from '@/types'

export function getEscrowAccount(studentId: number) {
  return request<EscrowAccountVO>({ url: `/finance/escrow/accounts/${studentId}`, method: 'GET' })
}

export function listEscrowLedger(studentId: number) {
  return request<EscrowLedgerVO[]>({ url: `/finance/escrow/accounts/${studentId}/ledger`, method: 'GET' })
}

export function listRefunds(params: { pageNum?: number; pageSize?: number; status?: string }) {
  return request<PageResult<RefundRequestVO>>({ url: '/finance/refunds', method: 'GET', params })
}

export function listRevenueRecords(params: { pageNum?: number; pageSize?: number; studentId?: number }) {
  return request<PageResult<RevenueRecordVO>>({ url: '/finance/revenue/records', method: 'GET', params })
}

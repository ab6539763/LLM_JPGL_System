<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listRefunds } from '@/api/finance'
import type { RefundRequestVO } from '@/types'

const loading = ref(false)
const tableData = ref<RefundRequestVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, status: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await listRefunds(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="退费管理" />

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已退款" value="REFUNDED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="refundNo" label="退费单号" width="140" />
        <el-table-column prop="studentId" label="学员 ID" width="90" />
        <el-table-column prop="orderId" label="订单 ID" width="90" />
        <el-table-column prop="applyAmount" label="申请金额" width="110" />
        <el-table-column prop="calculatedAmount" label="试算金额" width="110" />
        <el-table-column prop="approvedAmount" label="审批金额" width="110" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="appliedAt" label="申请时间" min-width="160" />
      </el-table>

      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="loadData"
        @size-change="loadData"
      />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.filter-form {
  margin-bottom: 16px;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>

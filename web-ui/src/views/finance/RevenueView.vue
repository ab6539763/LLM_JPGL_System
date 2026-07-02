<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listRevenueRecords } from '@/api/finance'
import type { RevenueRecordVO } from '@/types'

const loading = ref(false)
const tableData = ref<RevenueRecordVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, studentId: undefined as number | undefined })

async function loadData() {
  loading.value = true
  try {
    const res = await listRevenueRecords(query)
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
    <PageHeader title="收入确认" />

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="学员 ID">
          <el-input-number v-model="query.studentId" :min="1" controls-position="right" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="studentId" label="学员 ID" width="90" />
        <el-table-column prop="scheduleId" label="课表 ID" width="90" />
        <el-table-column prop="recognizedAmount" label="确认金额" width="110" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="recognizedAt" label="确认时间" min-width="160" />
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

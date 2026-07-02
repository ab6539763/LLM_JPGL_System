<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listEvents } from '@/api/bi'
import type { EventFactVO } from '@/types'

const loading = ref(false)
const tableData = ref<EventFactVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, eventType: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await listEvents(query)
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
    <PageHeader title="事件明细" />

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="事件类型">
          <el-input v-model="query.eventType" placeholder="如 order.paid" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="eventType" label="事件类型" width="160" />
        <el-table-column prop="aggregateType" label="聚合类型" width="120" />
        <el-table-column prop="aggregateId" label="聚合 ID" width="100" />
        <el-table-column prop="eventTime" label="事件时间" width="170" />
        <el-table-column prop="payloadJson" label="载荷" min-width="200" show-overflow-tooltip />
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

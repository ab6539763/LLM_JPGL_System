<script setup lang="ts">
import { onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listEmploymentStatistics } from '@/api/career'
import type { EmploymentStatisticsVO } from '@/types'

const loading = ref(false)
const tableData = ref<EmploymentStatisticsVO[]>([])

async function loadData() {
  loading.value = true
  try {
    tableData.value = await listEmploymentStatistics()
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="就业统计" />

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="statPeriod" label="统计周期" width="140" />
        <el-table-column prop="totalGraduates" label="结业人数" width="110" />
        <el-table-column prop="employedCount" label="就业人数" width="110" />
        <el-table-column label="就业率" width="110">
          <template #default="{ row }">
            {{ (Number(row.employmentRate) * 100).toFixed(1) }}%
          </template>
        </el-table-column>
        <el-table-column prop="generatedAt" label="生成时间" min-width="160" />
      </el-table>
    </el-card>
  </div>
</template>

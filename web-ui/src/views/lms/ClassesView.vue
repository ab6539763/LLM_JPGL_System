<script setup lang="ts">
import { onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listClasses } from '@/api/lms'
import type { TrainingClassVO } from '@/types'

const loading = ref(false)
const tableData = ref<TrainingClassVO[]>([])

async function loadData() {
  loading.value = true
  try {
    tableData.value = await listClasses()
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="班级管理" />

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="classCode" label="班级编码" width="120" />
        <el-table-column prop="className" label="班级名称" min-width="140" />
        <el-table-column prop="courseName" label="所属课程" min-width="140" />
        <el-table-column prop="capacity" label="容量" width="80" />
        <el-table-column prop="enrolledCount" label="已报名" width="80" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="startDate" label="开班日期" width="120" />
        <el-table-column prop="endDate" label="结班日期" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listJobs } from '@/api/career'
import type { JobPostingVO } from '@/types'

const loading = ref(false)
const status = ref('')
const tableData = ref<JobPostingVO[]>([])

async function loadData() {
  loading.value = true
  try {
    tableData.value = await listJobs(status.value || undefined)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="招聘岗位" />

    <el-card shadow="never">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="status" clearable placeholder="全部" style="width: 120px">
            <el-option label="招聘中" value="OPEN" />
            <el-option label="已关闭" value="CLOSED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="jobTitle" label="岗位名称" min-width="140" />
        <el-table-column prop="companyName" label="企业" min-width="140" />
        <el-table-column prop="salaryRange" label="薪资范围" width="120" />
        <el-table-column prop="location" label="工作地点" width="120" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="publishedAt" label="发布时间" min-width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.filter-form {
  margin-bottom: 16px;
}
</style>

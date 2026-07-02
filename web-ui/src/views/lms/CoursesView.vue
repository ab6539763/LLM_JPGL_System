<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listCourses } from '@/api/lms'
import type { CourseVO } from '@/types'

const loading = ref(false)
const tableData = ref<CourseVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20 })

async function loadData() {
  loading.value = true
  try {
    const res = await listCourses(query)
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
    <PageHeader title="课程管理" />

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="courseCode" label="课程编码" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="160" />
        <el-table-column prop="courseType" label="类型" width="100" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="totalLessons" label="总课时" width="90" />
        <el-table-column prop="totalHours" label="总学时" width="90" />
        <el-table-column prop="price" label="价格" width="100" />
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
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>

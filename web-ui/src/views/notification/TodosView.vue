<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import { listTodos, markTodoDone } from '@/api/notification'
import type { TodoVO } from '@/types'

const loading = ref(false)
const tableData = ref<TodoVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, status: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await listTodos(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function handleDone(id: number) {
  await markTodoDone(id)
  ElMessage.success('待办已完成')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="待办事项" />

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已完成" value="DONE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="dueAt" label="截止时间" min-width="160" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status !== 'DONE'"
              type="primary"
              link
              @click="handleDone(row.id)"
            >
              完成
            </el-button>
          </template>
        </el-table-column>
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

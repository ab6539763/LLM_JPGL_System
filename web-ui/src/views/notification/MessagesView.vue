<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import { listMessages, markMessageRead } from '@/api/notification'
import type { MessageVO } from '@/types'

const loading = ref(false)
const tableData = ref<MessageVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, readStatus: undefined as number | undefined })

async function loadData() {
  loading.value = true
  try {
    const res = await listMessages(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function handleRead(id: number) {
  await markMessageRead(id)
  ElMessage.success('已标记为已读')
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="消息中心" />

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="query.readStatus" clearable placeholder="全部" style="width: 120px">
            <el-option label="未读" :value="0" />
            <el-option label="已读" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="messageType" label="类型" width="100" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.readStatus === 1 ? 'info' : 'warning'" size="small">
              {{ row.readStatus === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" min-width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.readStatus !== 1"
              type="primary"
              link
              @click="handleRead(row.id)"
            >
              标为已读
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

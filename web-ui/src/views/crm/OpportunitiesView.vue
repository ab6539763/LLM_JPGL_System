<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listOpportunities } from '@/api/crm'
import type { OpportunityVO } from '@/types'

const loading = ref(false)
const tableData = ref<OpportunityVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, stage: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await listOpportunities(query)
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
    <PageHeader title="商机管理" />

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="阶段">
          <el-select v-model="query.stage" clearable placeholder="全部" style="width: 140px">
            <el-option label="初步沟通" value="INITIAL" />
            <el-option label="需求确认" value="QUALIFIED" />
            <el-option label="方案报价" value="PROPOSAL" />
            <el-option label="谈判签约" value="NEGOTIATION" />
            <el-option label="已成交" value="WON" />
            <el-option label="已流失" value="LOST" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="opportunityNo" label="商机编号" width="140" />
        <el-table-column prop="customerName" label="客户" width="120" />
        <el-table-column prop="courseName" label="意向课程" min-width="140" />
        <el-table-column prop="stage" label="阶段" width="110" />
        <el-table-column prop="expectedAmount" label="预计金额" width="110" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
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

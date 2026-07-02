<script setup lang="ts">
import { onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listComplianceRules } from '@/api/admin'
import type { ComplianceRuleVO } from '@/types'

const loading = ref(false)
const ruleType = ref('')
const tableData = ref<ComplianceRuleVO[]>([])

async function loadData() {
  loading.value = true
  try {
    tableData.value = await listComplianceRules(ruleType.value || undefined)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="合规规则" />

    <el-card shadow="never">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="规则类型">
          <el-select v-model="ruleType" clearable placeholder="全部" style="width: 140px">
            <el-option label="内容审核" value="CONTENT" />
            <el-option label="营销合规" value="MARKETING" />
            <el-option label="退费合规" value="REFUND" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="ruleCode" label="规则编码" width="140" />
        <el-table-column prop="ruleName" label="规则名称" width="160" />
        <el-table-column prop="ruleType" label="类型" width="110" />
        <el-table-column prop="ruleContent" label="规则内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.filter-form {
  margin-bottom: 16px;
}
</style>

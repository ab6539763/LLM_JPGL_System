<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import { getEscrowAccount, listEscrowLedger } from '@/api/finance'
import type { EscrowAccountVO, EscrowLedgerVO } from '@/types'

const loading = ref(false)
const studentId = ref<number | undefined>()
const account = ref<EscrowAccountVO | null>(null)
const ledger = ref<EscrowLedgerVO[]>([])

async function handleQuery() {
  if (!studentId.value) {
    ElMessage.warning('请输入学员 ID')
    return
  }
  loading.value = true
  try {
    account.value = await getEscrowAccount(studentId.value)
    ledger.value = await listEscrowLedger(studentId.value)
  } catch {
    account.value = null
    ledger.value = []
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <PageHeader title="资金账户" subtitle="按学员 ID 查询托管账户与流水" />

    <el-card shadow="never" class="search-card">
      <el-form :inline="true">
        <el-form-item label="学员 ID">
          <el-input-number v-model="studentId" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row v-if="account" :gutter="16" class="account-row">
      <el-col :span="6">
        <el-statistic title="累计缴费" :value="account.totalPaid" :precision="2" prefix="¥" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="已课消" :value="account.consumedAmount" :precision="2" prefix="¥" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="可退余额" :value="account.refundableBalance" :precision="2" prefix="¥" />
      </el-col>
      <el-col :span="6">
        <el-statistic title="账户状态" :value="account.status" />
      </el-col>
    </el-row>

    <el-card v-if="ledger.length" shadow="never" class="ledger-card">
      <template #header>资金流水</template>
      <el-table :data="ledger" stripe>
        <el-table-column prop="transactionType" label="类型" width="120" />
        <el-table-column prop="amount" label="金额" width="110" />
        <el-table-column prop="balanceAfter" label="余额" width="110" />
        <el-table-column prop="referenceNo" label="关联单号" width="140" />
        <el-table-column prop="remark" label="备注" min-width="140" />
        <el-table-column prop="createdAt" label="时间" min-width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.search-card {
  margin-bottom: 16px;
}

.account-row {
  margin-bottom: 16px;
}

.ledger-card {
  border-radius: 8px;
}
</style>

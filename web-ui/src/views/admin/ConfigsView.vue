<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import { listConfigs, updateConfig } from '@/api/admin'
import type { ConfigVO } from '@/types'

const loading = ref(false)
const tableData = ref<ConfigVO[]>([])
const editingKey = ref('')
const editingValue = ref('')

async function loadData() {
  loading.value = true
  try {
    tableData.value = await listConfigs()
  } finally {
    loading.value = false
  }
}

function startEdit(row: ConfigVO) {
  editingKey.value = row.configKey
  editingValue.value = row.configValue
}

async function saveEdit() {
  await updateConfig(editingKey.value, editingValue.value)
  ElMessage.success('参数已更新')
  editingKey.value = ''
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="系统参数" />

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="configKey" label="参数键" min-width="180" />
        <el-table-column prop="configName" label="参数名" width="160" />
        <el-table-column label="参数值" min-width="200">
          <template #default="{ row }">
            <el-input
              v-if="editingKey === row.configKey"
              v-model="editingValue"
              size="small"
            />
            <span v-else>{{ row.configValue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="editingKey === row.configKey"
              type="primary"
              link
              @click="saveEdit"
            >
              保存
            </el-button>
            <el-button v-else type="primary" link @click="startEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

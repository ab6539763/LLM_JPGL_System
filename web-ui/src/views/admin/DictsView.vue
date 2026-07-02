<script setup lang="ts">
import { onMounted, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { listDicts, listDictItems } from '@/api/admin'
import type { DictItemVO, DictVO } from '@/types'

const loading = ref(false)
const dicts = ref<DictVO[]>([])
const items = ref<DictItemVO[]>([])
const selectedDictId = ref<number | null>(null)

async function loadDicts() {
  loading.value = true
  try {
    dicts.value = await listDicts()
    if (dicts.value.length) {
      selectedDictId.value = dicts.value[0].id
      await loadItems()
    }
  } finally {
    loading.value = false
  }
}

async function loadItems() {
  if (!selectedDictId.value) return
  items.value = await listDictItems(selectedDictId.value)
}

async function handleDictChange(id: number) {
  selectedDictId.value = id
  await loadItems()
}

onMounted(loadDicts)
</script>

<template>
  <div v-loading="loading">
    <PageHeader title="数据字典" />

    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>字典列表</template>
          <el-table
            :data="dicts"
            highlight-current-row
            @current-change="(row: DictVO) => row && handleDictChange(row.id)"
          >
            <el-table-column prop="dictCode" label="编码" />
            <el-table-column prop="dictName" label="名称" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>字典项</template>
          <el-table :data="items" stripe>
            <el-table-column prop="itemCode" label="项编码" width="120" />
            <el-table-column prop="itemLabel" label="标签" width="120" />
            <el-table-column prop="itemValue" label="值" width="120" />
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column prop="status" label="状态" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

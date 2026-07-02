<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import PageHeader from '@/components/PageHeader.vue'
import { listMetrics, listSnapshots } from '@/api/bi'
import type { MetricDefinitionVO } from '@/types'

const loading = ref(false)
const metrics = ref<MetricDefinitionVO[]>([])
const selectedCode = ref('')
const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

async function loadMetrics() {
  loading.value = true
  try {
    metrics.value = await listMetrics()
    if (metrics.value.length && !selectedCode.value) {
      selectedCode.value = metrics.value[0].metricCode
    }
  } finally {
    loading.value = false
  }
}

async function loadChart() {
  if (!selectedCode.value || !chartRef.value) return
  const snapshots = await listSnapshots(selectedCode.value)
  if (!chart) chart = echarts.init(chartRef.value)
  const metric = metrics.value.find((m) => m.metricCode === selectedCode.value)
  const isRate = selectedCode.value.includes('RATE')
  chart.setOption({
    title: { text: metric?.metricName || selectedCode.value, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis' },
    grid: { left: 48, right: 24, top: 48, bottom: 32 },
    xAxis: { type: 'category', data: snapshots.map((s) => s.snapshotDate) },
    yAxis: {
      type: 'value',
      axisLabel: isRate ? { formatter: (v: number) => `${(v * 100).toFixed(1)}%` } : undefined,
    },
    series: [
      {
        type: 'bar',
        data: snapshots.map((s) => Number(s.metricValue)),
        itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] },
      },
    ],
  })
}

function handleResize() {
  chart?.resize()
}

watch(selectedCode, loadChart)

onMounted(async () => {
  await loadMetrics()
  await loadChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<template>
  <div v-loading="loading">
    <PageHeader title="指标分析" />

    <el-card shadow="never">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="指标">
          <el-select v-model="selectedCode" style="width: 220px">
            <el-option
              v-for="m in metrics"
              :key="m.metricCode"
              :label="m.metricName"
              :value="m.metricCode"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <el-table :data="metrics" stripe class="metric-table">
        <el-table-column prop="metricCode" label="指标编码" width="180" />
        <el-table-column prop="metricName" label="指标名称" width="140" />
        <el-table-column prop="formula" label="计算公式" min-width="200" />
        <el-table-column prop="dimensions" label="维度" width="160" />
      </el-table>

      <div ref="chartRef" class="chart-container" />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.filter-form {
  margin-bottom: 16px;
}

.metric-table {
  margin-bottom: 20px;
}

.chart-container {
  width: 100%;
  height: 320px;
}
</style>

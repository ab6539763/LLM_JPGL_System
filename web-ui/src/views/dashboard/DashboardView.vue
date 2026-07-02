<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import StatCard from '@/components/StatCard.vue'
import { getDashboardOverview, listSnapshots, generateSnapshots } from '@/api/bi'

const KPI_LABELS: Record<string, { label: string; unit: string; color: string }> = {
  CAC: { label: '获客成本', unit: '元', color: '#409EFF' },
  LEAD_CONVERSION_RATE: { label: '线索转化率', unit: '%', color: '#67C23A' },
  COMPLETION_RATE: { label: '完课率', unit: '%', color: '#E6A23C' },
  REFUND_RATE: { label: '退费率', unit: '%', color: '#F56C6C' },
  EMPLOYMENT_RATE: { label: '就业率', unit: '%', color: '#909399' },
}

const loading = ref(false)
const generating = ref(false)
const snapshotDate = ref('')
const kpiCards = ref<{ code: string; label: string; value: string; unit: string; color: string }[]>([])
const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

async function loadOverview() {
  loading.value = true
  try {
    const overview = await getDashboardOverview()
    snapshotDate.value = overview.snapshotDate
    kpiCards.value = Object.entries(overview.kpis).map(([code, snap]) => {
      const meta = KPI_LABELS[code] || { label: code, unit: '', color: '#409EFF' }
      const val = Number(snap.metricValue)
      const display = meta.unit === '%' ? (val * 100).toFixed(1) : val.toFixed(2)
      return { code, label: meta.label, value: display, unit: meta.unit, color: meta.color }
    })
    await loadChart()
  } finally {
    loading.value = false
  }
}

async function loadChart() {
  if (!chartRef.value) return
  const codes = ['LEAD_CONVERSION_RATE', 'COMPLETION_RATE', 'EMPLOYMENT_RATE']
  const series: echarts.SeriesOption[] = []
  const dates = new Set<string>()

  const snapshotMap: Record<string, Record<string, number>> = {}
  for (const code of codes) {
    const snapshots = await listSnapshots(code)
    snapshotMap[code] = {}
    snapshots.forEach((s) => {
      dates.add(s.snapshotDate)
      snapshotMap[code][s.snapshotDate] = Number((Number(s.metricValue) * 100).toFixed(2))
    })
  }

  const sortedDates = [...dates].sort()
  for (const code of codes) {
    series.push({
      name: KPI_LABELS[code]?.label || code,
      type: 'line',
      smooth: true,
      data: sortedDates.map((d) => snapshotMap[code][d] ?? null),
    })
  }

  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: series.map((s) => s.name as string), bottom: 0 },
    grid: { left: 48, right: 24, top: 24, bottom: 48 },
    xAxis: { type: 'category', data: sortedDates },
    yAxis: { type: 'value', name: '%', axisLabel: { formatter: '{value}%' } },
    series,
  })
}

async function handleGenerate() {
  generating.value = true
  try {
    await generateSnapshots()
    ElMessage.success('指标快照已生成')
    await loadOverview()
  } finally {
    generating.value = false
  }
}

function handleResize() {
  chart?.resize()
}

onMounted(() => {
  loadOverview()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<template>
  <div v-loading="loading">
    <PageHeader title="经营驾驶舱" :subtitle="snapshotDate ? `数据日期：${snapshotDate}` : undefined">
      <template #actions>
        <el-button type="primary" :loading="generating" @click="handleGenerate">生成今日快照</el-button>
        <el-button @click="loadOverview">刷新</el-button>
      </template>
    </PageHeader>

    <el-row :gutter="16" class="kpi-row">
      <el-col v-for="kpi in kpiCards" :key="kpi.code" :xs="24" :sm="12" :md="8" :lg="4" :xl="4">
        <StatCard :label="kpi.label" :value="kpi.value" :unit="kpi.unit" :color="kpi.color" />
      </el-col>
      <el-col v-if="kpiCards.length === 0" :span="24">
        <el-empty description="暂无 KPI 快照数据，请点击「生成今日快照」" />
      </el-col>
    </el-row>

    <el-card shadow="never" class="chart-card">
      <template #header>
        <span>核心指标趋势</span>
      </template>
      <div ref="chartRef" class="chart-container" />
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.kpi-row {
  margin-bottom: 16px;

  .el-col {
    margin-bottom: 16px;
  }
}

.chart-card {
  border-radius: 8px;
}

.chart-container {
  width: 100%;
  height: 360px;
}
</style>

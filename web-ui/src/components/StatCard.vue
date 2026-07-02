<script setup lang="ts">
defineProps<{
  label: string
  value: string | number
  unit?: string
  color?: string
}>()
</script>

<template>
  <el-card shadow="hover" class="stat-card">
    <div class="stat-card__label">{{ label }}</div>
    <div class="stat-card__value" :style="{ color: color || '#409EFF' }">
      {{ value }}<span v-if="unit" class="stat-card__unit">{{ unit }}</span>
    </div>
  </el-card>
</template>

<style scoped lang="scss">
.stat-card {
  border-radius: 8px;

  &__label {
    font-size: 13px;
    color: #909399;
    margin-bottom: 8px;
  }

  &__value {
    font-size: 28px;
    font-weight: 700;
    line-height: 1.2;
  }

  &__unit {
    font-size: 14px;
    font-weight: 400;
    margin-left: 4px;
    color: #909399;
  }
}
</style>

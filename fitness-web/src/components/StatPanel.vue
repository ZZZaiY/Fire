<template>
  <div class="page">
    <h2 class="page-title">{{ title }}</h2>
    <p class="page-desc">{{ desc }}</p>

    <div class="panel">
      <div class="panel-title">
        <span>{{ dimensionLabel }}维度统计</span>
        <el-select v-model="schoolYear" size="small" style="width: 150px" @change="loadData">
          <el-option v-for="item in yearOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </div>

      <el-table v-loading="loading" :data="items" border stripe>
        <el-table-column :prop="nameKey" :label="dimensionLabel" min-width="150" />
        <el-table-column v-if="dimension === 'class'" prop="college" label="学院" min-width="150">
          <template #default="{ row }">{{ row.college || '--' }}</template>
        </el-table-column>
        <el-table-column label="学生数" width="100" align="center">
          <template #default="{ row }">{{ row.studentCount ?? row.total ?? '--' }}</template>
        </el-table-column>
        <el-table-column label="成绩记录" width="110" align="center">
          <template #default="{ row }">{{ row.recordCount ?? '--' }}</template>
        </el-table-column>
        <el-table-column label="平均分" width="110" align="center">
          <template #default="{ row }">
            <span class="avg-score">{{ formatScore(row.avgScore) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="最高分" width="100" align="center">
          <template #default="{ row }">{{ formatScore(row.maxScore) }}</template>
        </el-table-column>
        <el-table-column label="最低分" width="100" align="center">
          <template #default="{ row }">{{ formatScore(row.minScore) }}</template>
        </el-table-column>
        <el-table-column label="达标率" width="110" align="center">
          <template #default="{ row }">{{ formatPercent(row.passRate) }}</template>
        </el-table-column>
        <el-table-column label="优秀率" width="110" align="center">
          <template #default="{ row }">{{ formatPercent(row.excellentRate) }}</template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && !items.length" description="暂无统计数据，请先录入成绩" :image-size="90" />
    </div>

    <div class="chart-grid" v-loading="loading">
      <div class="panel">
        <h4 class="chart-title">{{ dimensionLabel }}平均分</h4>
        <BaseChart v-if="items.length" :option="avgOption" height="320px" />
        <el-empty v-else description="暂无数据" :image-size="70" />
      </div>
      <div class="panel">
        <h4 class="chart-title">{{ dimensionLabel }}达标率 / 优秀率</h4>
        <BaseChart v-if="items.length" :option="rateOption" height="320px" />
        <el-empty v-else description="暂无数据" :image-size="70" />
      </div>
      <div v-if="hasLevelCount" class="panel chart-wide">
        <h4 class="chart-title">成绩等级人数分布</h4>
        <BaseChart :option="levelOption" height="320px" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import type { EChartsCoreOption } from 'echarts/core'
import BaseChart from '@/components/BaseChart.vue'
import { getClassStatApi, getGradeStatApi, getOverviewApi, type StatListResponse } from '@/api/stat'
import type { ClassStatItem } from '@/api/types'
import {
  GRADE_LEVEL_COLORS,
  currentSchoolYear,
  formatPercent,
  formatScore,
  schoolYearOptions,
  toPercentNumber,
  toStatList
} from '@/utils/format'

const props = defineProps<{
  dimension: 'class' | 'grade'
  title: string
  desc: string
}>()

const dimensionLabel = computed(() => (props.dimension === 'class' ? '班级' : '年级'))
const nameKey = computed(() => (props.dimension === 'class' ? 'className' : 'grade'))

const schoolYear = ref(currentSchoolYear())
const yearOptions = schoolYearOptions(5)
const loading = ref(false)
const items = ref<ClassStatItem[]>([])

async function loadData() {
  loading.value = true
  try {
    const res = (props.dimension === 'class'
      ? await getClassStatApi(schoolYear.value)
      : await getGradeStatApi(schoolYear.value)) as unknown as StatListResponse<ClassStatItem>
    items.value = toStatList<ClassStatItem>(res)
  } catch {
    items.value = []
  } finally {
    loading.value = false
  }
}

const avgOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 20, top: 30, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'category',
    data: items.value.map((item) => String(item[nameKey.value] ?? '')),
    axisLabel: { interval: 0, rotate: items.value.length > 8 ? 30 : 0 }
  },
  yAxis: { type: 'value', max: 100, splitLine: { lineStyle: { type: 'dashed' } } },
  series: [
    {
      type: 'bar',
      name: '平均分',
      barMaxWidth: 26,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: '#2f6bff' },
      label: { show: true, position: 'top', formatter: '{c}' },
      data: items.value.map((item) => Number(item.avgScore ?? 0).toFixed(1))
    }
  ]
}))

const rateOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 20, top: 40, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', valueFormatter: (value: number) => `${value}%` },
  legend: { top: 0, icon: 'circle' },
  xAxis: {
    type: 'category',
    data: items.value.map((item) => String(item[nameKey.value] ?? '')),
    axisLabel: { interval: 0, rotate: items.value.length > 8 ? 30 : 0 }
  },
  yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
  series: [
    {
      type: 'line',
      name: '达标率',
      smooth: true,
      symbolSize: 7,
      lineStyle: { width: 2.5, color: '#36b37e' },
      itemStyle: { color: '#36b37e' },
      data: items.value.map((item) => toPercentNumber(item.passRate))
    },
    {
      type: 'line',
      name: '优秀率',
      smooth: true,
      symbolSize: 7,
      lineStyle: { width: 2.5, color: '#7c4dff' },
      itemStyle: { color: '#7c4dff' },
      data: items.value.map((item) => toPercentNumber(item.excellentRate))
    }
  ]
}))

const hasLevelCount = computed(() =>
  items.value.some(
    (item) =>
      item.excellentCount !== undefined ||
      item.goodCount !== undefined ||
      item.passCount !== undefined ||
      item.failCount !== undefined
  )
)

const levelOption = computed<EChartsCoreOption>(() => {
  const levels = [
    { name: '优秀', key: 'excellentCount', color: GRADE_LEVEL_COLORS['优秀'] },
    { name: '良好', key: 'goodCount', color: GRADE_LEVEL_COLORS['良好'] },
    { name: '及格', key: 'passCount', color: GRADE_LEVEL_COLORS['及格'] },
    { name: '不及格', key: 'failCount', color: GRADE_LEVEL_COLORS['不及格'] }
  ]
  return {
    grid: { left: 10, right: 20, top: 40, bottom: 10, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 0, icon: 'circle' },
    xAxis: {
      type: 'category',
      data: items.value.map((item) => String(item[nameKey.value] ?? '')),
      axisLabel: { interval: 0, rotate: items.value.length > 8 ? 30 : 0 }
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: levels.map((level) => ({
      type: 'bar' as const,
      name: level.name,
      stack: 'level',
      barMaxWidth: 32,
      itemStyle: { color: level.color },
      data: items.value.map((item) => Number(item[level.key] ?? 0))
    }))
  }
})

/** 后端总览返回的数据学年（如 2025-2026），优先用它作为默认学年，避免默认当前学年查空 */
async function init() {
  try {
    const overview = await getOverviewApi()
    if (overview?.schoolYear) schoolYear.value = overview.schoolYear
  } catch {
    // 保持 currentSchoolYear 兜底
  }
  loadData()
}

onMounted(init)
</script>

<style scoped>
.chart-grid {
  margin-top: 16px;
}

.chart-grid .panel {
  margin-top: 0;
}

.chart-wide {
  grid-column: 1 / -1;
}

.chart-title {
  margin: 0 0 10px;
  color: var(--text-sub);
  font-size: 13px;
  font-weight: 500;
}

.avg-score {
  font-weight: 600;
  color: var(--brand);
}
</style>

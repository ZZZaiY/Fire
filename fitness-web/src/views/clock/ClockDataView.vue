<template>
  <div class="page">
    <h2 class="page-title">打卡数据</h2>
    <p class="page-desc">查看学生运动方案打卡记录与整体打卡统计，用于掌握学生课外锻炼执行情况。</p>

    <div class="stat-cards" v-loading="statLoading">
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #2f6bff" />
        <div class="stat-card__label">打卡总次数</div>
        <div class="stat-card__value">
          {{ stat.totalRecords ?? '--' }}<span class="stat-card__unit">次</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #36b37e" />
        <div class="stat-card__label">打卡学生数</div>
        <div class="stat-card__value">
          {{ stat.studentCount ?? '--' }}<span class="stat-card__unit">人</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #7c4dff" />
        <div class="stat-card__label">平均单次时长</div>
        <div class="stat-card__value">
          {{ formatScore(stat.avgDuration) }}<span class="stat-card__unit">分钟</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #ffab00" />
        <div class="stat-card__label">累计锻炼时长</div>
        <div class="stat-card__value">
          {{ stat.totalDuration ?? '--' }}<span class="stat-card__unit">分钟</span>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="panel">
        <h4 class="chart-title">班级打卡次数</h4>
        <BaseChart v-if="classStats.length" :option="classCountOption" height="280px" />
        <el-empty v-else description="暂无班级打卡数据" :image-size="70" />
      </div>
      <div class="panel">
        <h4 class="chart-title">班级累计锻炼时长</h4>
        <BaseChart v-if="classStats.length" :option="classDurationOption" height="280px" />
        <el-empty v-else description="暂无班级打卡数据" :image-size="70" />
      </div>
    </div>

    <div class="chart-grid">
      <div class="panel">
        <h4 class="chart-title">近 7 天打卡趋势</h4>
        <BaseChart v-if="dailyTrend.length" :option="dailyTrendOption" height="280px" />
        <el-empty v-else description="暂无近期打卡数据" :image-size="70" />
      </div>
      <div class="panel">
        <h4 class="chart-title">运动方案打卡分布</h4>
        <BaseChart v-if="planDistribution.length" :option="planDistributionOption" height="280px" />
        <el-empty v-else description="暂无方案打卡数据" :image-size="70" />
      </div>
    </div>

    <div class="panel">
      <div class="filter-bar">
        <el-input v-model.trim="query.keyword" placeholder="学号 / 姓名" clearable @keyup.enter="handleSearch" />
        <el-input v-model.trim="query.className" placeholder="班级" clearable @keyup.enter="handleSearch" />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          range-separator="至"
          style="width: 260px"
        />
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column label="学号" width="130">
          <template #default="{ row }">{{ row.studentNo || '--' }}</template>
        </el-table-column>
        <el-table-column label="姓名" width="100">
          <template #default="{ row }">{{ row.name || '--' }}</template>
        </el-table-column>
        <el-table-column label="运动方案" min-width="180">
          <template #default="{ row }">{{ row.planTitle || `方案 #${row.planId}` }}</template>
        </el-table-column>
        <el-table-column prop="clockDate" label="打卡日期" width="130" />
        <el-table-column label="时长" width="100" align="center">
          <template #default="{ row }">{{ row.duration ?? '--' }} 分钟</template>
        </el-table-column>
        <el-table-column label="感受" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.feeling" :type="feelingTag(row.feeling)" size="small">
              {{ feelingText(row.feeling) }}
            </el-tag>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column label="打卡内容" min-width="220">
          <template #default="{ row }">{{ row.content || '--' }}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="170">
          <template #default="{ row }">{{ row.createTime || '--' }}</template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="loadList"
          @size-change="handleSearch"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import type { EChartsCoreOption } from 'echarts/core'
import BaseChart from '@/components/BaseChart.vue'
import { getClockRecordsApi, getClockStatApi } from '@/api/clock'
import type { ClockQuery, ClockRecord, ClockStat } from '@/api/types'
import { feelingText, formatScore } from '@/utils/format'

const loading = ref(false)
const statLoading = ref(false)

const list = ref<ClockRecord[]>([])
const total = ref(0)
const stat = ref<ClockStat>({})
const dateRange = ref<[string, string] | null>(null)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  className: ''
})

const classStats = computed(() => stat.value.classStats || [])
const dailyTrend = computed(() => stat.value.dailyTrend || [])
const planDistribution = computed(() => stat.value.planDistribution || [])

const classCountOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 20, top: 30, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'category',
    data: classStats.value.map((item) => item.className),
    axisLabel: { interval: 0, rotate: classStats.value.length > 8 ? 30 : 0 }
  },
  yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed' } } },
  series: [
    {
      type: 'bar',
      name: '打卡次数',
      barMaxWidth: 26,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: '#2f6bff' },
      data: classStats.value.map((item) => item.clockCount)
    }
  ]
}))

const classDurationOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 30, top: 30, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, valueFormatter: (value: number) => `${value} 分钟` },
  xAxis: {
    type: 'category',
    data: classStats.value.map((item) => item.className),
    axisLabel: { interval: 0, rotate: classStats.value.length > 8 ? 30 : 0 }
  },
  yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed' } } },
  series: [
    {
      type: 'bar',
      name: '累计时长',
      barMaxWidth: 26,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: '#36b37e' },
      data: classStats.value.map((item) => item.totalDuration)
    }
  ]
}))

function feelingTag(feeling: number): 'success' | 'primary' | 'warning' {
  if (feeling === 1) return 'success'
  if (feeling === 2) return 'primary'
  return 'warning'
}

/** 近 7 天打卡趋势（后端已按日期升序、缺日补 0） */
const dailyTrendOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 20, top: 30, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', valueFormatter: (value: number) => `${value} 次` },
  xAxis: {
    type: 'category',
    data: dailyTrend.value.map((item) => item.date.slice(5)),
    axisTick: { show: false }
  },
  yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed' } } },
  series: [
    {
      type: 'line',
      name: '打卡次数',
      smooth: true,
      symbolSize: 7,
      itemStyle: { color: '#2f6bff' },
      lineStyle: { width: 2.5, color: '#2f6bff' },
      areaStyle: { color: 'rgba(47, 107, 255, 0.12)' },
      data: dailyTrend.value.map((item) => item.count)
    }
  ]
}))

/** 运动方案打卡分布（后端按打卡次数降序） */
const planDistributionOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 40, top: 20, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, valueFormatter: (value: number) => `${value} 次` },
  xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed' } } },
  yAxis: {
    type: 'category',
    inverse: true,
    data: planDistribution.value.map((item) => item.planTitle),
    axisTick: { show: false }
  },
  series: [
    {
      type: 'bar',
      name: '打卡次数',
      barMaxWidth: 18,
      itemStyle: { borderRadius: [0, 6, 6, 0], color: '#7c4dff' },
      label: { show: true, position: 'right', formatter: '{c}' },
      data: planDistribution.value.map((item) => item.count)
    }
  ]
}))

function buildQuery(): ClockQuery {
  return {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    keyword: query.keyword || undefined,
    className: query.className || undefined,
    startDate: dateRange.value?.[0] || undefined,
    endDate: dateRange.value?.[1] || undefined
  }
}

async function loadList() {
  loading.value = true
  try {
    const res = await getClockRecordsApi(buildQuery())
    list.value = res?.list || []
    total.value = res?.total || 0
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadStat() {
  statLoading.value = true
  try {
    stat.value = (await getClockStatApi()) || {}
  } catch {
    stat.value = {}
  } finally {
    statLoading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadList()
}

function handleReset() {
  query.keyword = ''
  query.className = ''
  dateRange.value = null
  handleSearch()
}

onMounted(() => {
  loadList()
  loadStat()
})
</script>

<style scoped>
.chart-title {
  margin: 0 0 10px;
  color: var(--text-sub);
  font-size: 13px;
  font-weight: 500;
}

.chart-grid {
  margin-bottom: 16px;
}

.chart-grid .panel {
  margin-top: 0;
}
</style>

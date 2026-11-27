<template>
  <div class="page">
    <h2 class="page-title">数据总览</h2>
    <p class="page-desc">
      统计口径基于成绩记录的年级 / 班级快照字段（录入成绩时写入，此后不随学生信息修改而变）。
    </p>

    <div class="stat-cards" v-loading="overviewLoading">
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #2f6bff" />
        <div class="stat-card__label">学生总数</div>
        <div class="stat-card__value">
          {{ overview.studentTotal ?? '--' }}<span class="stat-card__unit">人</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #36b37e" />
        <div class="stat-card__label">已体测</div>
        <div class="stat-card__value">
          {{ overview.testedCount ?? '--' }}<span class="stat-card__unit">人</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #8c9bb5" />
        <div class="stat-card__label">未体测</div>
        <div class="stat-card__value">
          {{ overview.untestedCount ?? '--' }}<span class="stat-card__unit">人</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #00b8d9" />
        <div class="stat-card__label">成绩记录</div>
        <div class="stat-card__value">
          {{ overview.recordCount ?? '--' }}<span class="stat-card__unit">条</span>
        </div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #7c4dff" />
        <div class="stat-card__label">平均总分</div>
        <div class="stat-card__value">{{ hasScoreData ? formatScore(overview.avgScore) : '--' }}</div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #ffab00" />
        <div class="stat-card__label">达标率</div>
        <div class="stat-card__value">{{ hasScoreData ? formatRatioPercent(overview.passRate) : '--' }}</div>
      </div>
      <div class="stat-card">
        <span class="stat-card__bar" style="background: #f04e4e" />
        <div class="stat-card__label">运动打卡</div>
        <div class="stat-card__value">
          {{ overview.clockTotal ?? '--' }}<span class="stat-card__unit">次</span>
        </div>
      </div>
    </div>

    <div class="panel">
      <div class="panel-title">
        <span>学年统计图表</span>
        <el-select v-model="schoolYear" size="small" style="width: 150px" @change="handleYearChange">
          <el-option v-for="item in yearOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </div>

      <div class="chart-grid" v-loading="statLoading">
        <div>
          <h4 class="chart-title">成绩等级分布</h4>
          <BaseChart v-if="levelData.length" :option="levelOption" height="300px" />
          <el-empty v-else description="暂无体测数据" :image-size="80" />
        </div>
        <div>
          <h4 class="chart-title">各年级体测人数</h4>
          <BaseChart v-if="gradeItems.length" :option="gradeOption" height="300px" />
          <el-empty v-else description="暂无年级统计数据" :image-size="80" />
        </div>
      </div>
    </div>

    <div class="panel">
      <h4 class="chart-title">班级平均分</h4>
      <BaseChart v-if="classItems.length" :option="classOption" height="300px" v-loading="statLoading" />
      <el-empty v-else description="暂无班级统计数据" :image-size="80" />
    </div>

    <div class="panel">
      <div class="panel-title"><span>快捷入口</span></div>
      <div class="quick-links">
        <el-button @click="router.push('/scores/import')">导入体测成绩</el-button>
        <el-button @click="router.push('/students')">维护学生信息</el-button>
        <el-button @click="router.push('/stat/class')">查看班级统计</el-button>
        <el-button @click="router.push('/clock')">查看打卡数据</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { EChartsCoreOption } from 'echarts/core'
import BaseChart from '@/components/BaseChart.vue'
import { getClassStatApi, getGradeStatApi, getOverviewApi, type StatListResponse } from '@/api/stat'
import type { ClassStatItem, GradeStatItem, OverviewStat } from '@/api/types'
import {
  GRADE_LEVEL_COLORS,
  GRADE_OPTIONS,
  currentSchoolYear,
  formatRatioPercent,
  formatScore,
  schoolYearOptions,
  toStatList
} from '@/utils/format'

const router = useRouter()

const overview = ref<OverviewStat>({})
const overviewLoading = ref(false)

const schoolYear = ref(currentSchoolYear())
const yearOptions = schoolYearOptions(5)

const classStatRes = ref<StatListResponse<ClassStatItem> | null>(null)
const gradeStatRes = ref<StatListResponse<GradeStatItem> | null>(null)
const statLoading = ref(false)

const classItems = computed(() => toStatList<ClassStatItem>(classStatRes.value))

/** 有体测数据时才展示比率/均值类指标，否则统一显示 "--"（后端仍返回 0.0） */
const hasScoreData = computed(
  () => (overview.value.recordCount ?? 0) > 0 && (overview.value.testedCount ?? 0) > 0
)

/** #29 levelDistribution：成绩等级四档人数；四档全 0 时返回空数组以展示空状态 */
const levelData = computed(() => {
  const dist = overview.value.levelDistribution
  if (!dist) return []
  const list = [
    { gradeLevel: '优秀', count: dist.excellent ?? 0 },
    { gradeLevel: '良好', count: dist.good ?? 0 },
    { gradeLevel: '及格', count: dist.pass ?? 0 },
    { gradeLevel: '不及格', count: dist.fail ?? 0 }
  ]
  return list.some((item) => item.count > 0) ? list : []
})

const levelOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'item', formatter: '{b}：{c} 条（{d}%）' },
  legend: { bottom: 0, icon: 'circle' },
  series: [
    {
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '45%'],
      itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 4 },
      label: { formatter: '{b}\n{d}%' },
      data: levelData.value.map((item) => ({
        name: item.gradeLevel,
        value: item.count,
        itemStyle: { color: GRADE_LEVEL_COLORS[item.gradeLevel] || '#8c9bb5' }
      }))
    }
  ]
}))

/** #31 年级统计按大一→大四排序，未知年级排在最后 */
const gradeItems = computed(() =>
  toStatList<GradeStatItem>(gradeStatRes.value).slice().sort((a, b) => {
    const order = (grade: string) => {
      const index = GRADE_OPTIONS.indexOf(grade)
      return index === -1 ? GRADE_OPTIONS.length : index
    }
    return order(a.grade) - order(b.grade)
  })
)

/** 各年级体测人数：优先 studentCount，缺失时回退 recordCount */
const gradeOption = computed<EChartsCoreOption>(() => ({
  grid: { left: 10, right: 20, top: 40, bottom: 10, containLabel: true },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, valueFormatter: (value: number) => `${value} 人` },
  xAxis: {
    type: 'category',
    data: gradeItems.value.map((item) => item.grade),
    axisTick: { show: false }
  },
  yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed' } } },
  series: [
    {
      type: 'bar',
      name: '体测人数',
      barMaxWidth: 44,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: '#36b37e' },
      label: { show: true, position: 'top', formatter: '{c}' },
      data: gradeItems.value.map((item) => item.studentCount ?? item.recordCount ?? 0)
    }
  ]
}))

const classOption = computed<EChartsCoreOption>(() => {
  const list = classItems.value.slice(0, 10)
  return {
    grid: { left: 10, right: 20, top: 30, bottom: 10, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'value', max: 100, splitLine: { lineStyle: { type: 'dashed' } } },
    yAxis: {
      type: 'category',
      data: list.map((item) => item.className),
      axisTick: { show: false }
    },
    series: [
      {
        type: 'bar',
        name: '平均分',
        barWidth: 14,
        itemStyle: { borderRadius: [0, 6, 6, 0], color: '#2f6bff' },
        data: list.map((item) => Number(item.avgScore ?? 0))
      }
    ]
  }
})

async function loadOverview(schoolYearParam?: string) {
  overviewLoading.value = true
  try {
    overview.value = (await getOverviewApi(schoolYearParam)) || {}
    // 首次加载未指定学年时，用后端默认的“最新学年”初始化选择器
    if (!schoolYearParam && overview.value.schoolYear) schoolYear.value = overview.value.schoolYear
  } catch {
    overview.value = {}
  } finally {
    overviewLoading.value = false
  }
}

/** 切换学年时，概览卡片（#29 支持 schoolYear）、班级与年级图表一起刷新 */
async function handleYearChange(year: string) {
  await loadOverview(year)
  loadStats()
}

/** 班级统计（#30）与年级统计（#31）同时加载，均返回数组 */
async function loadStats() {
  statLoading.value = true
  try {
    const [classRes, gradeRes] = await Promise.all([
      getClassStatApi(schoolYear.value),
      getGradeStatApi(schoolYear.value)
    ])
    classStatRes.value = classRes
    gradeStatRes.value = gradeRes
  } catch {
    classStatRes.value = null
    gradeStatRes.value = null
  } finally {
    statLoading.value = false
  }
}

onMounted(async () => {
  await loadOverview()
  loadStats()
})
</script>

<style scoped>
.chart-title {
  margin: 0 0 6px;
  color: var(--text-sub);
  font-size: 13px;
  font-weight: 500;
}

.quick-links {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>

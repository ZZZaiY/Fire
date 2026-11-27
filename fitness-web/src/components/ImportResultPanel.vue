<template>
  <div v-if="result" class="import-result">
    <el-alert :type="alertType" :closable="false" show-icon class="import-result__alert">
      <template #title>
        <span v-if="result.failed > 0 && result.success > 0">
          部分导入成功：共 {{ result.total }} 行，成功入库 {{ result.success }} 行，校验未通过 {{ result.failed }} 行
        </span>
        <span v-else-if="result.failed > 0">
          导入失败：共 {{ result.total }} 行，校验未通过 {{ result.failed }} 行，全部数据未入库
        </span>
        <span v-else>
          导入成功：共 {{ result.total }} 行，成功入库 {{ result.success }} 行
        </span>
      </template>
    </el-alert>

    <div class="import-result__stats">
      <span>总行数 <b>{{ result.total }}</b></span>
      <span class="ok">成功 <b>{{ result.success }}</b></span>
      <span class="fail">失败 <b>{{ result.failed }}</b></span>
    </div>

    <template v-if="result.errors && result.errors.length">
      <div class="import-result__tip">
        错误行明细（row 为 Excel 物理行号，第 1 行为表头；field 为数据库字段名）：
      </div>
      <el-table :data="result.errors" border size="small" max-height="320">
        <el-table-column prop="row" label="行号" width="70" />
        <el-table-column label="学号" width="130">
          <template #default="{ row }">{{ row.studentNo || '--' }}</template>
        </el-table-column>
        <el-table-column label="字段" width="180">
          <template #default="{ row }">{{ fieldLabel(row.field) }}</template>
        </el-table-column>
        <el-table-column prop="msg" label="错误原因" min-width="260" />
      </el-table>
    </template>

    <el-alert
      v-if="result.warnings && result.warnings.length"
      type="info"
      :closable="false"
      show-icon
      class="import-result__warnings"
      title="提示"
    >
      <div v-for="(item, index) in result.warnings" :key="index">{{ item }}</div>
    </el-alert>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ImportResult } from '@/api/types'

const props = defineProps<{ result: ImportResult | null }>()

const alertType = computed(() => {
  const result = props.result
  if (!result || result.failed === 0) return 'success'
  return result.success > 0 ? 'warning' : 'error'
})

/** 数据库字段名 / Excel 列名 → 中文列名 */
const FIELD_LABELS: Record<string, string> = {
  student_no: '学号',
  studentNo: '学号',
  name: '姓名',
  gender: '性别',
  grade: '年级',
  class_name: '班级',
  className: '班级',
  college: '学院',
  height: '身高',
  weight: '体重',
  vital_capacity: '肺活量',
  vitalCapacity: '肺活量',
  run_50m: '50米跑',
  run50m: '50米跑',
  standing_jump: '立定跳远',
  standingJump: '立定跳远',
  sit_reach: '坐位体前屈',
  sitReach: '坐位体前屈',
  strength_value: '力量',
  strengthValue: '力量',
  endurance_run: '耐力跑',
  enduranceRun: '耐力跑',
  school_year: '学年',
  schoolYear: '学年',
  semester: '学期',
  test_date: '测试日期',
  testDate: '测试日期'
}

function fieldLabel(field: string): string {
  if (!field) return '--'
  return FIELD_LABELS[field] ? `${FIELD_LABELS[field]}（${field}）` : field
}
</script>

<style scoped>
.import-result {
  margin-top: 18px;
}

.import-result__alert {
  margin-bottom: 12px;
}

.import-result__stats {
  display: flex;
  gap: 24px;
  margin-bottom: 14px;
  color: var(--text-sub);
  font-size: 13px;
}

.import-result__stats b {
  color: var(--text-main);
  font-size: 15px;
}

.import-result__stats .ok b {
  color: #36b37e;
}

.import-result__stats .fail b {
  color: #f04e4e;
}

.import-result__tip {
  margin-bottom: 8px;
  color: var(--text-sub);
  font-size: 13px;
}

.import-result__warnings {
  margin-top: 12px;
}
</style>

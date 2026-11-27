<template>
  <div class="page">
    <h2 class="page-title">成绩管理</h2>
    <p class="page-desc">
      录入 / 修改学生体测成绩，单项分、总分与等级由后端按《国家学生体质健康标准（2014 年修订）》配置表计算。年级、班级、学院为录入时快照。
    </p>

    <div class="panel">
      <div class="filter-bar">
        <el-select v-model="query.schoolYear" placeholder="学年" clearable>
          <el-option v-for="item in yearOptions" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="query.semester" placeholder="学期" clearable>
          <el-option v-for="item in SEMESTER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.grade" placeholder="年级（快照）" clearable>
          <el-option v-for="item in GRADE_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <el-input v-model.trim="query.className" placeholder="班级（快照）" clearable @keyup.enter="handleSearch" />
        <el-input v-model.trim="query.keyword" placeholder="学号 / 姓名" clearable @keyup.enter="handleSearch" />
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <div class="filter-bar__spacer" />
        <el-button type="primary" plain @click="openCreate">录入成绩</el-button>
        <el-button :loading="templateLoading" @click="handleDownloadTemplate">下载模板</el-button>
        <el-button :loading="exporting" @click="handleExport">导出成绩</el-button>
        <el-button link type="primary" @click="router.push('/scores/import')">批量导入 →</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="score-detail">
              <el-descriptions :column="4" size="small" border>
                <el-descriptions-item label="身高 / 体重">
                  {{ formatScore(row.height) }} cm / {{ formatScore(row.weight) }} kg
                </el-descriptions-item>
                <el-descriptions-item label="BMI（得分）">
                  {{ formatScore(row.bmi) }}（{{ row.bmiScore ?? '--' }}）
                </el-descriptions-item>
                <el-descriptions-item label="肺活量（得分）">
                  {{ row.vitalCapacity ?? '--' }} ml（{{ row.vitalScore ?? '--' }}）
                </el-descriptions-item>
                <el-descriptions-item label="50米（得分）">
                  {{ formatScore(row.run50m) }} s（{{ row.run50Score ?? '--' }}）
                </el-descriptions-item>
                <el-descriptions-item label="立定跳远（得分）">
                  {{ row.standingJump ?? '--' }} cm（{{ row.jumpScore ?? '--' }}）
                </el-descriptions-item>
                <el-descriptions-item label="坐位体前屈（得分）">
                  {{ formatScore(row.sitReach) }} cm（{{ row.sitReachScore ?? '--' }}）
                </el-descriptions-item>
                <el-descriptions-item label="力量（得分）">
                  {{ row.strengthValue ?? '--' }}（{{ row.strengthScore ?? '--' }}）
                </el-descriptions-item>
                <el-descriptions-item label="耐力跑（得分）">
                  {{ row.enduranceRun || '--' }}（{{ row.enduranceScore ?? '--' }}）
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column label="姓名" width="90">
          <template #default="{ row }">{{ row.name || '--' }}</template>
        </el-table-column>
        <el-table-column label="学年 / 学期" width="150">
          <template #default="{ row }">{{ row.schoolYear }} / 第{{ row.semester }}学期</template>
        </el-table-column>
        <el-table-column prop="grade" label="年级" width="80" />
        <el-table-column prop="className" label="班级" min-width="130" />
        <el-table-column label="总分" width="90" align="center">
          <template #default="{ row }">
            <span class="total-score">{{ formatScore(row.totalScore) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gradeLevel" :type="GRADE_LEVEL_TAG[row.gradeLevel] || 'info'" size="small">
              {{ row.gradeLevel }}
            </el-tag>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column label="录入时间" width="160">
          <template #default="{ row }">{{ row.createTime || '--' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑成绩' : '录入成绩'" width="760px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学生" prop="studentId">
              <el-input v-if="editing" :model-value="`${form.studentNo || ''} ${form.studentName || ''}`" disabled />
              <el-select
                v-else
                v-model="form.studentId"
                filterable
                remote
                reserve-keyword
                placeholder="输入学号 / 姓名搜索"
                :remote-method="searchStudents"
                :loading="studentLoading"
                style="width: 100%"
                @change="handleStudentChange"
              >
                <el-option
                  v-for="item in studentOptions"
                  :key="item.id"
                  :label="`${item.studentNo} ${item.name}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="测试日期">
              <el-date-picker
                v-model="form.testDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学年" prop="schoolYear">
              <el-select v-model="form.schoolYear" placeholder="请选择学年" style="width: 100%">
                <el-option v-for="item in yearOptions" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学期" prop="semester">
              <el-select v-model="form.semester" style="width: 100%">
                <el-option v-for="item in SEMESTER_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身高(cm)" prop="height">
              <el-input-number v-model="form.height" :min="100" :max="250" :precision="1" :step="0.5" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)" prop="weight">
              <el-input-number v-model="form.weight" :min="25" :max="200" :precision="1" :step="0.5" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="肺活量(ml)" prop="vitalCapacity">
              <el-input-number v-model="form.vitalCapacity" :min="500" :max="9999" :step="50" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="50米(s)" prop="run50m">
              <el-input-number v-model="form.run50m" :min="5" :max="20" :precision="1" :step="0.1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="立定跳远(cm)" prop="standingJump">
              <el-input-number v-model="form.standingJump" :min="30" :max="400" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="坐位体前屈(cm)" prop="sitReach">
              <el-input-number v-model="form.sitReach" :min="-30" :max="40" :precision="1" :step="0.5" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="力量" prop="strengthValue">
              <el-input-number v-model="form.strengthValue" :min="0" :max="100" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="耐力跑" prop="enduranceRun">
              <el-input v-model.trim="form.enduranceRun" placeholder="mm:ss，如 3:45（分钟≤30、秒≤59）" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="保存后由后端按评分标准计算 BMI、单项得分、总分与等级，前端不参与计分。"
        />
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import {
  createScoreApi,
  deleteScoreApi,
  downloadScoreTemplateApi,
  exportScoresApi,
  getScoresApi,
  updateScoreApi
} from '@/api/scores'
import { getStudentsApi } from '@/api/students'
import type { FitnessRecord, ScoreForm, ScoreQuery, Student } from '@/api/types'
import {
  GRADE_LEVEL_TAG,
  GRADE_OPTIONS,
  SEMESTER_OPTIONS,
  currentSchoolYear,
  formatScore,
  schoolYearOptions
} from '@/utils/format'
import { downloadAs, withTimestamp } from '@/utils/download'

const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const exporting = ref(false)
const templateLoading = ref(false)

const list = ref<FitnessRecord[]>([])
const total = ref(0)

const yearOptions = schoolYearOptions(5)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  schoolYear: '',
  semester: '' as number | '',
  grade: '',
  className: '',
  keyword: ''
})

const dialogVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()

const studentOptions = ref<Student[]>([])
const studentLoading = ref(false)

const form = reactive<
  ScoreForm & {
    studentName?: string
  }
>({
  studentId: undefined,
  studentNo: '',
  schoolYear: currentSchoolYear(),
  semester: 1,
  testDate: '',
  height: undefined,
  weight: undefined,
  vitalCapacity: undefined,
  run50m: undefined,
  standingJump: undefined,
  sitReach: undefined,
  strengthValue: undefined,
  enduranceRun: ''
})

/** 数字区间校验（与执行书 6.7 Excel 校验规则一致） */
function numberRange(min: number, max: number, label: string) {
  return {
    validator: (_rule: unknown, value: number | undefined, callback: (error?: Error) => void) => {
      if (value === null || value === undefined) {
        callback(new Error(`请输入${label}`))
        return
      }
      if (value < min || value > max) {
        callback(new Error(`${label}应在 ${min}~${max} 之间`))
        return
      }
      callback()
    }
  }
}

/** 耐力跑格式校验：^\d{1,2}:\d{2}$，分钟≤30、秒≤59，总秒数 120~1800 */
function enduranceValidator(_rule: unknown, value: string, callback: (error?: Error) => void) {
  const text = (value || '').trim()
  if (!text) {
    callback(new Error('请输入耐力跑成绩'))
    return
  }
  const matched = /^(\d{1,2}):(\d{2})$/.exec(text)
  if (!matched) {
    callback(new Error('格式应为 mm:ss，如 3:45'))
    return
  }
  const minutes = Number(matched[1])
  const seconds = Number(matched[2])
  if (minutes > 30 || seconds > 59) {
    callback(new Error('分钟应≤30、秒应≤59'))
    return
  }
  const totalSeconds = minutes * 60 + seconds
  if (totalSeconds < 120 || totalSeconds > 1800) {
    callback(new Error('耐力跑成绩应在 2:00 ~ 30:00 之间'))
    return
  }
  callback()
}

const formRules: FormRules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  schoolYear: [{ required: true, message: '请选择学年', trigger: 'change' }],
  semester: [{ required: true, message: '请选择学期', trigger: 'change' }],
  height: [numberRange(100, 250, '身高')],
  weight: [numberRange(25, 200, '体重')],
  vitalCapacity: [numberRange(500, 9999, '肺活量')],
  run50m: [numberRange(5, 20, '50米成绩')],
  standingJump: [numberRange(30, 400, '立定跳远')],
  sitReach: [numberRange(-30, 40, '坐位体前屈')],
  strengthValue: [numberRange(0, 100, '力量')],
  enduranceRun: [{ validator: enduranceValidator, trigger: 'blur' }]
}

function buildQuery(): ScoreQuery {
  return {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    schoolYear: query.schoolYear || undefined,
    semester: query.semester === '' ? undefined : query.semester,
    grade: query.grade || undefined,
    className: query.className || undefined,
    keyword: query.keyword || undefined
  }
}

function buildExportQuery() {
  return {
    schoolYear: query.schoolYear || undefined,
    semester: query.semester === '' ? undefined : query.semester,
    grade: query.grade || undefined,
    className: query.className || undefined,
    keyword: query.keyword || undefined
  }
}

async function loadList() {
  loading.value = true
  try {
    const res = await getScoresApi(buildQuery())
    list.value = res?.list || []
    total.value = res?.total || 0
  } catch {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadList()
}

function handleReset() {
  query.schoolYear = ''
  query.semester = ''
  query.grade = ''
  query.className = ''
  query.keyword = ''
  handleSearch()
}

async function searchStudents(keyword: string) {
  studentLoading.value = true
  try {
    const res = await getStudentsApi({
      pageNum: 1,
      pageSize: 20,
      keyword: keyword || undefined,
      status: 1
    })
    studentOptions.value = res?.list || []
  } catch {
    studentOptions.value = []
  } finally {
    studentLoading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    id: undefined,
    studentId: undefined,
    studentNo: '',
    studentName: '',
    schoolYear: currentSchoolYear(),
    semester: 1,
    testDate: '',
    height: undefined,
    weight: undefined,
    vitalCapacity: undefined,
    run50m: undefined,
    standingJump: undefined,
    sitReach: undefined,
    strengthValue: undefined,
    enduranceRun: ''
  })
}

function handleStudentChange(id: number) {
  const stu = studentOptions.value.find((item) => item.id === id)
  form.studentNo = stu?.studentNo || ''
}

function openCreate() {
  editing.value = false
  resetForm()
  searchStudents('')
  dialogVisible.value = true
}

function openEdit(raw: unknown) {
  const row = raw as FitnessRecord
  editing.value = true
  studentOptions.value = []
  Object.assign(form, {
    id: row.id,
    studentId: row.studentId,
    studentNo: row.studentNo,
    studentName: row.name,
    schoolYear: row.schoolYear,
    semester: row.semester,
    testDate: row.testDate || '',
    height: row.height,
    weight: row.weight,
    vitalCapacity: row.vitalCapacity,
    run50m: row.run50m,
    standingJump: row.standingJump,
    sitReach: row.sitReach,
    strengthValue: row.strengthValue,
    enduranceRun: row.enduranceRun || ''
  })
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  const payload: ScoreForm = {
    id: form.id,
    studentId: form.studentId,
    studentNo: form.studentNo,
    schoolYear: form.schoolYear,
    semester: form.semester,
    testDate: form.testDate || undefined,
    height: form.height,
    weight: form.weight,
    vitalCapacity: form.vitalCapacity,
    run50m: form.run50m,
    standingJump: form.standingJump,
    sitReach: form.sitReach,
    strengthValue: form.strengthValue,
    enduranceRun: form.enduranceRun
  }

  saving.value = true
  try {
    if (editing.value && payload.id) {
      await updateScoreApi(payload)
      ElMessage.success('成绩已更新')
    } else {
      await createScoreApi(payload)
      ElMessage.success('成绩已录入')
    }
    dialogVisible.value = false
    loadList()
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(raw: unknown) {
  const row = raw as FitnessRecord
  try {
    await ElMessageBox.confirm(
      `确定删除「${row.name || row.studentNo}」${row.schoolYear} 第${row.semester}学期的成绩吗？`,
      '删除确认',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
  } catch {
    return
  }

  try {
    await deleteScoreApi(row.id)
    ElMessage.success('已删除')
    if (list.value.length === 1 && query.pageNum > 1) query.pageNum -= 1
    loadList()
  } catch {
    // 错误提示由拦截器统一处理
  }
}

async function handleDownloadTemplate() {
  templateLoading.value = true
  try {
    await downloadAs(downloadScoreTemplateApi(), withTimestamp('成绩导入模板', 'xlsx'))
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    templateLoading.value = false
  }
}

async function handleExport() {
  exporting.value = true
  try {
    await downloadAs(exportScoresApi(buildExportQuery()), withTimestamp('体测成绩', 'xlsx'))
    ElMessage.success('导出成功')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    exporting.value = false
  }
}

onMounted(loadList)
</script>

<style scoped>
.filter-bar__spacer {
  flex: 1;
}

.score-detail {
  padding: 6px 12px 10px;
}

.total-score {
  font-weight: 700;
  color: var(--brand);
}
</style>

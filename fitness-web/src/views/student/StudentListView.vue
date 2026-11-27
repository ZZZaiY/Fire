<template>
  <div class="page">
    <h2 class="page-title">学生管理</h2>
    <p class="page-desc">维护学生基本信息，支持 Excel 批量导入。修改学生信息不会回溯修改历史成绩的年级 / 班级快照。</p>

    <div class="panel">
      <div class="filter-bar">
        <el-input v-model.trim="query.keyword" placeholder="学号 / 姓名" clearable @keyup.enter="handleSearch" />
        <el-select v-model="query.grade" placeholder="年级" clearable>
          <el-option v-for="item in GRADE_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <el-input v-model.trim="query.className" placeholder="班级" clearable @keyup.enter="handleSearch" />
        <el-select v-model="query.status" placeholder="状态" clearable>
          <el-option label="正常" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <div class="filter-bar__spacer" />
        <el-button type="primary" plain @click="openCreate">新增学生</el-button>
        <el-button :loading="templateLoading" @click="handleDownloadTemplate">下载模板</el-button>
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :show-file-list="false"
          :limit="1"
          accept=".xlsx,.xls"
          :on-change="handleFileChange"
        >
          <el-button type="success" :loading="importing">导入学生</el-button>
        </el-upload>
      </div>

      <ImportResultPanel :result="importResult" />

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="grade" label="年级" width="80" />
        <el-table-column prop="className" label="班级" min-width="140" />
        <el-table-column prop="college" label="学院" min-width="150">
          <template #default="{ row }">{{ row.college || '--' }}</template>
        </el-table-column>
        <el-table-column label="微信绑定" width="100">
          <template #default="{ row }">
            <el-tag :type="row.openidBound ? 'success' : 'info'" size="small">
              {{ row.openidBound ? '已绑定' : '未绑定' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'primary' : 'info'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑学生' : '新增学生'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="88px">
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model.trim="form.studentNo" placeholder="如 2023001" :disabled="editing" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model.trim="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-select v-model="form.grade" placeholder="请选择年级" style="width: 100%">
            <el-option v-for="item in GRADE_OPTIONS" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model.trim="form.className" placeholder="如 计算机2301" />
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-input v-model.trim="form.college" placeholder="如 计算机学院" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="停用" />
        </el-form-item>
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
import type { FormInstance, FormRules, UploadFile, UploadInstance } from 'element-plus'
import ImportResultPanel from '@/components/ImportResultPanel.vue'
import { createStudentApi, deleteStudentApi, downloadStudentTemplateApi, getStudentsApi, importStudentsApi, updateStudentApi } from '@/api/students'
import type { ImportResult, Student, StudentForm, StudentQuery } from '@/api/types'
import { GRADE_OPTIONS, genderText } from '@/utils/format'
import { downloadAs, withTimestamp } from '@/utils/download'

const loading = ref(false)
const saving = ref(false)
const templateLoading = ref(false)
const importing = ref(false)

const list = ref<Student[]>([])
const total = ref(0)
const importResult = ref<ImportResult | null>(null)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  grade: '',
  className: '',
  status: '' as number | ''
})

const dialogVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()

const form = reactive<StudentForm>({
  studentNo: '',
  name: '',
  gender: 1,
  grade: '大一',
  className: '',
  college: '',
  status: 1
})

const formRules: FormRules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9]{4,20}$/, message: '学号为 4~20 位字母或数字', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名为 2~20 个字', trigger: 'blur' }
  ],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  grade: [{ required: true, message: '请选择年级', trigger: 'change' }],
  className: [
    { required: true, message: '请输入班级', trigger: 'blur' },
    { max: 50, message: '班级不超过 50 个字', trigger: 'blur' }
  ],
  college: [
    { required: true, message: '请输入学院', trigger: 'blur' },
    { max: 50, message: '学院不超过 50 个字', trigger: 'blur' }
  ]
}

function buildQuery(): StudentQuery {
  return {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    keyword: query.keyword || undefined,
    grade: query.grade || undefined,
    className: query.className || undefined,
    status: query.status === '' ? undefined : query.status
  }
}

async function loadList() {
  loading.value = true
  try {
    const res = await getStudentsApi(buildQuery())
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
  query.keyword = ''
  query.grade = ''
  query.className = ''
  query.status = ''
  handleSearch()
}

function openCreate() {
  editing.value = false
  Object.assign(form, {
    id: undefined,
    studentNo: '',
    name: '',
    gender: 1,
    grade: '大一',
    className: '',
    college: '',
    status: 1
  })
  dialogVisible.value = true
}

function openEdit(raw: unknown) {
  const row = raw as Student
  editing.value = true
  Object.assign(form, {
    id: row.id,
    studentNo: row.studentNo,
    name: row.name,
    gender: row.gender,
    grade: row.grade,
    className: row.className,
    college: row.college || '',
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (editing.value && form.id) {
      await updateStudentApi({ ...form })
      ElMessage.success('学生信息已更新')
    } else {
      await createStudentApi({ ...form })
      ElMessage.success('学生已新增')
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
  const row = raw as Student
  try {
    await ElMessageBox.confirm(`确定删除学生「${row.name}（${row.studentNo}）」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  try {
    await deleteStudentApi(row.id)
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
    await downloadAs(downloadStudentTemplateApi(), withTimestamp('学生导入模板', 'xlsx'))
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    templateLoading.value = false
  }
}

async function handleFileChange(file: UploadFile) {
  if (!file.raw) return
  importing.value = true
  importResult.value = null
  try {
    importResult.value = await importStudentsApi(file.raw)
    const result = importResult.value
    if (!result) return
    // 学生导入按 #21 契约是“合法行入库”的部分成功策略
    if (result.failed === 0) {
      ElMessage.success(`导入成功，共 ${result.success} 条`)
    } else if (result.success > 0) {
      ElMessage.warning(`部分导入成功：成功 ${result.success} 条，失败 ${result.failed} 条`)
    } else {
      ElMessage.error('全部行校验失败，未导入任何数据')
    }
    if (result.success > 0) handleSearch()
  } catch {
    importResult.value = null
  } finally {
    importing.value = false
    uploadRef.value?.clearFiles()
  }
}

onMounted(loadList)
</script>

<style scoped>
.filter-bar__spacer {
  flex: 1;
}
</style>

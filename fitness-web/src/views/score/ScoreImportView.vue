<template>
  <div class="page">
    <h2 class="page-title">成绩导入</h2>
    <p class="page-desc">
      通过 Excel 批量导入体测成绩。全部行校验通过才会落库，任意一行不通过则整体不导入（后端事务回滚）。
    </p>

    <div class="import-layout">
      <div class="panel import-main">
        <div class="panel-title">
          <span>上传成绩 Excel</span>
          <el-button link type="primary" :loading="templateLoading" @click="handleDownloadTemplate">
            下载导入模板
          </el-button>
        </div>

        <el-upload
          ref="uploadRef"
          drag
          :auto-upload="false"
          :limit="1"
          accept=".xlsx,.xls"
          :on-change="handleFileChange"
          :on-remove="handleRemove"
          :on-exceed="handleExceed"
        >
          <el-icon class="upload-icon"><UploadFilled /></el-icon>
          <div class="el-upload__text">将 Excel 文件拖到此处，或<em>点击选择文件</em></div>
          <template #tip>
            <div class="el-upload__tip">仅支持 .xlsx / .xls，单次上传一个文件；请先下载模板按列填写。</div>
          </template>
        </el-upload>

        <div class="import-actions">
          <el-button type="primary" :disabled="!selectedFile" :loading="importing" @click="handleImport">
            开始导入
          </el-button>
          <span v-if="selectedFile" class="muted">已选择：{{ selectedFile.name }}</span>
        </div>

        <ImportResultPanel :result="importResult" />
      </div>

      <div class="panel import-rules">
        <div class="panel-title"><span>导入校验规则</span></div>
        <ol class="rule-list">
          <li>学号必须存在且学生状态正常。</li>
          <li>同一学生 + 学年 + 学期不得重复录入。</li>
          <li>
            数值区间：身高 100~250、体重 25~200、肺活量 500~9999、50 米 5~20 秒、立定跳远 30~400、坐位体前屈
            -30~40、力量 0~100。
          </li>
          <li>
            耐力跑必须为 <code>mm:ss</code>（分钟≤30、秒≤59，总时长 2:00~30:00），
            <code>4:3</code>、<code>4:62</code>、<code>abc</code>、空白、纯数字均记为错误行并跳过。
          </li>
          <li>空值项跳过计分但会给出提示。</li>
          <li>年级 / 班级 / 学院为录入时快照，导入后不随学生信息变更。</li>
        </ol>

        <div class="panel-title rule-subtitle"><span>错误行返回结构</span></div>
        <el-table :data="errorStructDemo" border size="small">
          <el-table-column prop="field" label="字段" width="110" />
          <el-table-column prop="desc" label="含义" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { UploadFile, UploadInstance, UploadRawFile } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import ImportResultPanel from '@/components/ImportResultPanel.vue'
import { downloadScoreTemplateApi, importScoresApi } from '@/api/scores'
import type { ImportResult } from '@/api/types'
import { downloadAs, withTimestamp } from '@/utils/download'

const uploadRef = ref<UploadInstance>()
const selectedFile = ref<File | null>(null)
const importing = ref(false)
const templateLoading = ref(false)
const importResult = ref<ImportResult | null>(null)

const errorStructDemo = [
  { field: 'row', desc: 'Excel 物理行号（第 1 行为表头，第 2 行为第一条数据）' },
  { field: 'studentNo', desc: '出错行的学号，无法识别时可能为 null' },
  { field: 'field', desc: '出错的数据库字段名（如 student_no / vital_capacity / endurance_run），页面展示时映射为中文列名' },
  { field: 'msg', desc: '人类可读的错误原因' }
]

function handleFileChange(file: UploadFile) {
  selectedFile.value = file.raw || null
  importResult.value = null
}

function handleRemove() {
  selectedFile.value = null
}

function handleExceed(files: File[]) {
  uploadRef.value?.clearFiles()
  const raw = files[0] as UploadRawFile | undefined
  if (raw) {
    uploadRef.value?.handleStart(raw)
    selectedFile.value = raw
    importResult.value = null
  }
}

async function handleImport() {
  if (!selectedFile.value || importing.value) return
  importing.value = true
  importResult.value = null
  try {
    const result = await importScoresApi(selectedFile.value)
    importResult.value = result
    if (result && result.failed === 0) {
      ElMessage.success(`导入成功，共 ${result.success} 条`)
    } else {
      ElMessage.warning('存在校验失败的行，本次未导入任何数据')
    }
  } catch {
    importResult.value = null
  } finally {
    importing.value = false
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
</script>

<style scoped>
.import-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}

.import-main {
  margin-top: 0;
}

.upload-icon {
  font-size: 46px;
  color: #b7c2d8;
  margin-bottom: 8px;
}

.import-actions {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 16px;
}

.rule-list {
  margin: 0;
  padding-left: 20px;
  color: #4a5570;
  font-size: 13px;
  line-height: 1.9;
}

.rule-list code {
  padding: 1px 5px;
  border-radius: 4px;
  background: #f2f5fb;
  color: #d1477a;
  font-size: 12px;
}

.rule-subtitle {
  margin-top: 22px;
}

@media (max-width: 1100px) {
  .import-layout {
    grid-template-columns: 1fr;
  }

  .import-rules {
    margin-top: 0;
  }
}
</style>

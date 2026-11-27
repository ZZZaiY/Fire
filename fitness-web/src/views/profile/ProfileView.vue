<template>
  <div class="page">
    <h2 class="page-title">个人中心</h2>
    <p class="page-desc">查看当前登录教师信息、修改登录密码。修改密码后当前 Token 立即失效，需要重新登录。</p>

    <div class="profile-layout">
      <div class="panel profile-card">
        <el-avatar :size="72" class="profile-card__avatar">{{ userStore.displayName.slice(0, 1) }}</el-avatar>
        <h3 class="profile-card__name">{{ userStore.displayName }}</h3>
        <el-tag size="small" type="primary">教师 TEACHER</el-tag>

        <el-descriptions :column="1" border size="small" class="profile-card__info">
          <el-descriptions-item label="登录账号">{{ userStore.info?.username || '--' }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ userStore.info?.name || '--' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ userStore.info?.phone || '--' }}</el-descriptions-item>
          <el-descriptions-item label="用户 ID">{{ userStore.userId ?? '--' }}</el-descriptions-item>
        </el-descriptions>

        <div class="profile-card__actions">
          <el-button :loading="refreshing" @click="refreshInfo">刷新信息</el-button>
          <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
        </div>
      </div>

      <div class="panel profile-password">
        <div class="panel-title"><span>修改密码</span></div>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="96px"
          style="max-width: 460px"
          @keyup.enter="handleSubmit"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="form.newPassword" type="password" show-password placeholder="至少 6 位" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">确认修改</el-button>
            <el-button @click="resetPasswordForm">重置</el-button>
          </el-form-item>
        </el-form>

        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="密码修改成功后，后端会自增 Token 版本号，当前登录状态立即失效，需使用新密码重新登录。"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { changePasswordApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const refreshing = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6~20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的新密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

function resetPasswordForm() {
  form.oldPassword = ''
  form.newPassword = ''
  form.confirmPassword = ''
  formRef.value?.clearValidate()
}

async function refreshInfo() {
  refreshing.value = true
  try {
    await userStore.fetchMe()
    ElMessage.success('信息已刷新')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    refreshing.value = false
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await changePasswordApi({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.clear()
    router.replace('/login')
  } catch {
    // 错误提示由拦截器统一处理
  } finally {
    submitting.value = false
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  await userStore.logout()
  ElMessage.success('已退出登录')
  router.replace('/login')
}

onMounted(() => {
  if (userStore.isLoggedIn && !userStore.info?.username) {
    userStore.fetchMe().catch(() => undefined)
  }
})
</script>

<style scoped>
.profile-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}

.profile-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 28px 22px;
}

.profile-card__avatar {
  background: var(--brand);
  font-size: 26px;
}

.profile-card__name {
  margin: 14px 0 8px;
  font-size: 18px;
}

.profile-card__info {
  width: 100%;
  margin-top: 20px;
}

.profile-card__actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.profile-password {
  margin-top: 0;
}

@media (max-width: 900px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }
}
</style>

<template>
  <div class="login-page">
    <div class="login-page__intro">
      <div class="intro__logo">体</div>
      <h1>基于微信小程序的学生<br />体测成绩统计与运动指导系统</h1>
      <p>教师管理后台 · 成绩录入 / 统计分析 / 运动打卡</p>
      <ul class="intro__list">
        <li>学生与成绩管理，Excel 批量导入</li>
        <li>班级、年级维度统计与图表分析</li>
        <li>学生运动打卡数据查看</li>
      </ul>
    </div>

    <div class="login-page__form">
      <div class="login-card">
        <h2>教师登录</h2>
        <p class="login-card__sub">请使用教师账号登录管理后台</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @keyup.enter="handleSubmit"
        >
          <el-form-item label="账号" prop="username">
            <el-input v-model.trim="form.username" placeholder="请输入教师账号" autocomplete="username">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              autocomplete="current-password"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-button type="primary" class="login-card__submit" :loading="loading" @click="handleSubmit">
            登 录
          </el-button>
        </el-form>

        <p class="login-card__tip">初始教师账号见后端初始化数据（teacher / 123456）。</p>
      </div>
      <p class="login-page__copyright">国家学生体质健康标准（2014 年修订）· 配置化评分</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入教师账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ]
}

async function handleSubmit() {
  if (loading.value) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login({ ...form })
    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.replace(redirect)
  } catch {
    // 错误提示由 axios 拦截器统一处理（含 423 账号锁定 / 429 频率限制）
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: #0e1730;
}

.login-page__intro {
  position: relative;
  flex: 1 1 52%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 8vw;
  color: #fff;
  background: radial-gradient(circle at 20% 20%, #2f6bff 0, #16224a 45%, #0e1730 100%);
  overflow: hidden;
}

.login-page__intro::after {
  content: '';
  position: absolute;
  right: -120px;
  bottom: -140px;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  border: 60px solid rgba(255, 255, 255, 0.04);
}

.intro__logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  margin-bottom: 28px;
  border-radius: 12px;
  background: var(--brand);
  font-size: 20px;
  font-weight: 700;
}

.login-page__intro h1 {
  margin: 0 0 16px;
  font-size: 30px;
  font-weight: 600;
  line-height: 1.45;
}

.login-page__intro p {
  margin: 0 0 26px;
  color: #a9b6d6;
  font-size: 14px;
}

.intro__list {
  margin: 0;
  padding: 0;
  list-style: none;
  color: #c8d2ea;
  font-size: 13px;
  line-height: 2.1;
}

.intro__list li::before {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 10px;
  border-radius: 50%;
  background: var(--brand);
  vertical-align: middle;
}

.login-page__form {
  flex: 0 0 48%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  background: #f7f9fd;
}

.login-card {
  width: 100%;
  max-width: 380px;
  padding: 36px 32px 28px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 46px rgba(20, 38, 84, 0.1);
}

.login-card h2 {
  margin: 0 0 6px;
  font-size: 22px;
}

.login-card__sub {
  margin: 0 0 26px;
  color: var(--text-sub);
  font-size: 13px;
}

.login-card__submit {
  width: 100%;
  margin-top: 6px;
  letter-spacing: 4px;
}

.login-card__tip {
  margin: 22px 0 0;
  color: #94a0b8;
  font-size: 12px;
  line-height: 1.7;
}

.login-page__copyright {
  margin: 26px 0 0;
  color: #9aa5bd;
  font-size: 12px;
}

@media (max-width: 900px) {
  .login-page__intro {
    display: none;
  }

  .login-page__form {
    flex: 1 1 100%;
  }
}
</style>

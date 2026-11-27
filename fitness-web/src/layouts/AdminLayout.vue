<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="layout__aside">
      <div class="brand">
        <div class="brand__logo">体</div>
        <div v-show="!collapsed" class="brand__text">
          <strong>体测管理后台</strong>
          <span>教师端</span>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        router
        class="layout__menu"
      >
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout__header">
        <div class="layout__header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Expand v-if="collapsed" />
            <Fold v-else />
          </el-icon>
          <span class="layout__title">{{ currentTitle }}</span>
        </div>

        <el-dropdown trigger="click" @command="handleCommand">
          <span class="user-dropdown">
            <el-avatar :size="30" class="user-dropdown__avatar">{{ avatarText }}</el-avatar>
            <span class="user-dropdown__name">{{ userStore.displayName }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="layout__main">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowDown,
  Calendar,
  DataLine,
  Expand,
  Fold,
  Odometer,
  Setting,
  Tickets,
  TrendCharts,
  Upload,
  User
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const collapsed = ref(false)

const menuItems = [
  { path: '/dashboard', title: '数据总览', icon: Odometer },
  { path: '/students', title: '学生管理', icon: User },
  { path: '/scores', title: '成绩管理', icon: Tickets },
  { path: '/scores/import', title: '成绩导入', icon: Upload },
  { path: '/stat/class', title: '班级统计', icon: DataLine },
  { path: '/stat/grade', title: '年级统计', icon: TrendCharts },
  { path: '/clock', title: '打卡数据', icon: Calendar },
  { path: '/profile', title: '个人中心', icon: Setting }
]

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => (route.meta.title as string) || '数据总览')
const avatarText = computed(() => userStore.displayName.slice(0, 1))

onMounted(() => {
  // 刷新页面后补拉教师信息，失败时由请求拦截器统一提示
  if (userStore.isLoggedIn && !userStore.info?.username) {
    userStore.fetchMe().catch(() => undefined)
  }
})

async function handleCommand(command: string) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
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
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.layout__aside {
  background: #101a33;
  transition: width 0.2s ease;
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 60px;
  padding: 0 18px;
  color: #fff;
}

.brand__logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  flex: 0 0 30px;
  border-radius: 8px;
  background: var(--brand);
  font-weight: 700;
}

.brand__text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  white-space: nowrap;
}

.brand__text strong {
  font-size: 14px;
}

.brand__text span {
  color: #8b97b5;
  font-size: 11px;
}

.layout__menu {
  border-right: none;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #b9c2d8;
  --el-menu-hover-bg-color: #17233f;
  --el-menu-active-color: #ffffff;
}

.layout__menu :deep(.el-menu-item.is-active) {
  background: var(--brand);
}

.layout__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  background: #fff;
  border-bottom: 1px solid var(--border);
}

.layout__header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.collapse-btn {
  font-size: 18px;
  cursor: pointer;
  color: #5a6480;
}

.layout__title {
  font-size: 16px;
  font-weight: 600;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--text-main);
  outline: none;
}

.user-dropdown__avatar {
  background: var(--brand);
  font-size: 13px;
}

.user-dropdown__name {
  font-size: 14px;
}

.layout__main {
  padding: 0;
  background: var(--page-bg);
  overflow-y: auto;
}
</style>

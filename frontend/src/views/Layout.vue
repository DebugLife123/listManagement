<template>
  <div class="layout">
    <div class="sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon :size="24"><Calendar /></el-icon>
          <span>Schedule</span>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        @select="handleSelect"
        background-color="transparent"
        text-color="#8899aa"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/course">
          <el-icon><Grid /></el-icon>
          <span>课程表</span>
        </el-menu-item>
        <el-menu-item index="/task">
          <el-icon><List /></el-icon>
          <span>每日任务</span>
        </el-menu-item>
        <el-menu-item index="/pomodoro">
          <el-icon><Timer /></el-icon>
          <span>番茄钟</span>
        </el-menu-item>
        <el-menu-item index="/learn">
          <el-icon><Link /></el-icon>
          <span>学习拓展</span>
        </el-menu-item>
        <el-menu-item index="/note">
          <el-icon><Notebook /></el-icon>
          <span>学习笔记</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人信息</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <div class="user-info" @click="$router.push('/profile')">
          <div class="avatar">
            {{ userStore.user?.nickname?.charAt(0) || 'U' }}
          </div>
          <div class="info">
            <div class="name">{{ userStore.user?.nickname || userStore.user?.username }}</div>
            <div class="role">在线</div>
          </div>
        </div>
        <div class="footer-actions">
          <button class="theme-toggle" @click="themeStore.toggleTheme()" :title="themeStore.theme === 'dark' ? '切换浅色' : '切换深色'">
            <Transition name="theme-icon" mode="out-in">
              <el-icon :size="18" v-if="themeStore.theme === 'dark'" key="moon"><Moon /></el-icon>
              <el-icon :size="18" v-else key="sun"><Sunny /></el-icon>
            </Transition>
          </button>
          <el-button text @click="handleLogout" class="logout-btn">
            <el-icon><SwitchButton /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
    <div class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
    <MusicPlayer />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'
import { useThemeStore } from '../store/theme'
import MusicPlayer from './MusicPlayer.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const themeStore = useThemeStore()

const activeMenu = computed(() => route.path)

const handleSelect = (index) => {
  router.push(index)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // cancelled
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-primary);
}

.sidebar {
  width: 240px;
  background: var(--bg-secondary);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid var(--border-color);
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #409EFF;
  font-size: 20px;
  font-weight: 700;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  padding: 12px 8px;
}

.sidebar-menu .el-menu-item {
  border-radius: 12px;
  margin-bottom: 4px;
  height: 48px;
  line-height: 48px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.sidebar-menu .el-menu-item:hover {
  background: var(--bg-hover) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: rgba(64, 158, 255, 0.12) !important;
  font-weight: 600;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.theme-toggle {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
  background: var(--bg-hover);
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.theme-toggle:hover {
  color: var(--accent);
  border-color: var(--accent);
  background: rgba(64, 158, 255, 0.08);
  transform: rotate(15deg);
}

.theme-icon-enter-active {
  transition: all 0.25s ease;
}

.theme-icon-leave-active {
  transition: all 0.2s ease;
}

.theme-icon-enter-from {
  opacity: 0;
  transform: scale(0.5) rotate(-30deg);
}

.theme-icon-leave-to {
  opacity: 0;
  transform: scale(0.5) rotate(30deg);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.user-info:hover {
  opacity: 0.8;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #409EFF, #a78bfa);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 14px;
}

.info .name {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
}

.info .role {
  font-size: 12px;
  color: var(--success);
}

.logout-btn {
  color: var(--text-secondary);
  font-size: 18px;
}

.logout-btn:hover {
  color: var(--danger);
}

.main-content {
  flex: 1;
  margin-left: 240px;
  min-height: 100vh;
  padding-bottom: 72px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateX(10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>

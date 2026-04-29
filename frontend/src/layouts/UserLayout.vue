<template>
  <div class="user-layout-container">
    <header class="user-header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="28" color="#409eff"><OfficeBuilding /></el-icon>
        </div>
        <span class="logo-text">智能办公</span>
      </div>
      
      <nav class="header-nav">
        <router-link 
          v-for="item in navItems" 
          :key="item.path"
          :to="item.path"
          :class="['nav-item', { 'is-active': isActiveRoute(item.path) }]"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.name }}</span>
        </router-link>
      </nav>
      
      <div class="header-right">
        <el-badge :value="unreadCount" class="notification-badge">
          <el-icon class="header-icon" @click="handleNotificationClick"><Bell /></el-icon>
        </el-badge>
        
        <el-dropdown @command="handleCommand" placement="bottom-end">
          <div class="user-info">
            <el-avatar :size="36" class="user-avatar">
              <el-icon :size="20"><User /></el-icon>
            </el-avatar>
            <span class="username">{{ userStore.nickname || userStore.username }}</span>
            <el-icon class="arrow-icon"><ArrowDown /></el-icon>
          </div>
          
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="settings">
                <el-icon><Setting /></el-icon>
                个人设置
              </el-dropdown-item>
              <el-dropdown-item divided command="switchToAdmin" v-if="isAdmin">
                <el-icon><Management /></el-icon>
                进入管理端
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>
    
    <main class="user-main">
      <div class="page-header" v-if="currentRoute.meta?.title">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/user/home' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentRoute.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      
      <div class="page-content">
        <router-view />
      </div>
    </main>
    
    <footer class="user-footer">
      <div class="footer-content">
        <p>© 2024 智能办公系统 - 让工作更高效</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  OfficeBuilding,
  HomeFilled,
  Bell,
  Clock,
  Document,
  User,
  Setting,
  Management,
  ArrowDown,
  SwitchButton,
  FolderOpened
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const unreadCount = ref(3)
const currentRoute = computed(() => route)

const isAdmin = computed(() => {
  return userStore.role === 2
})

const navItems = computed(() => [
  { name: '首页', path: '/user/home', icon: 'HomeFilled' },
  { name: '项目管理', path: '/user/project', icon: 'FolderOpened' },
  { name: '任务管理', path: '/user/task', icon: 'List' },
  { name: '考勤签到', path: '/user/attendance', icon: 'Clock' },
  { name: '请假管理', path: '/user/leave', icon: 'Document' },
  { name: '公告通知', path: '/user/notice', icon: 'Bell' }
])

const isActiveRoute = (path) => {
  if (path === '/user/home') {
    return route.path === '/user/home'
  }
  return route.path.startsWith(path)
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'switchToAdmin':
      router.push('/dashboard')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await userStore.handleLogout()
        router.push('/login')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('退出登录失败', error)
        }
      }
      break
  }
}

const handleNotificationClick = () => {
  router.push('/user/notice')
}
</script>

<style lang="scss" scoped>
.user-layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.user-header {
  height: 64px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .logo {
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    .logo-text {
      margin-left: 12px;
      font-size: 20px;
      font-weight: 700;
      color: #333;
      letter-spacing: 1px;
    }
  }
  
  .header-nav {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .nav-item {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 10px 20px;
      border-radius: 8px;
      font-size: 15px;
      color: #606266;
      transition: all 0.3s;
      
      &:hover {
        background-color: #f5f7fa;
        color: #409eff;
      }
      
      &.is-active {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
        font-weight: 500;
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 24px;
    
    .notification-badge {
      cursor: pointer;
      
      .header-icon {
        font-size: 22px;
        color: #606266;
        transition: color 0.3s;
        
        &:hover {
          color: #409eff;
        }
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 6px 12px;
      border-radius: 8px;
      transition: background-color 0.3s;
      
      &:hover {
        background-color: #f5f7fa;
      }
      
      .user-avatar {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
      }
      
      .username {
        margin: 0 10px;
        font-size: 14px;
        color: #333;
        font-weight: 500;
      }
      
      .arrow-icon {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

.user-main {
  flex: 1;
  padding: 24px 32px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  
  .page-header {
    margin-bottom: 24px;
  }
  
  .page-content {
    min-height: calc(100vh - 200px);
  }
}

.user-footer {
  background-color: #fff;
  border-top: 1px solid #e4e7ed;
  padding: 20px 0;
  
  .footer-content {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 32px;
    text-align: center;
    
    p {
      margin: 0;
      font-size: 14px;
      color: #909399;
    }
  }
}

@media (max-width: 768px) {
  .user-header {
    padding: 0 16px;
    
    .header-nav {
      display: none;
    }
    
    .header-right {
      .user-info {
        .username {
          display: none;
        }
      }
    }
  }
  
  .user-main {
    padding: 16px;
  }
}
</style>

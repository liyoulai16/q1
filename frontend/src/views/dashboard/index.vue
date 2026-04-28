<template>
  <div class="dashboard-container">
    <div class="welcome-section">
      <el-card shadow="never" class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2 class="greeting">
              您好，{{ userStore.nickname || userStore.username }}！
              <el-icon class="wave-icon"><Odometer /></el-icon>
            </h2>
            <p class="subtitle">
              {{ currentDate }}，{{ greetingText }}
            </p>
            <p class="description">
              欢迎使用智能办公管理系统，今天是高效工作的一天！
            </p>
          </div>
          <div class="welcome-illustration">
            <el-icon :size="120" color="#409eff"><DataLine /></el-icon>
          </div>
        </div>
      </el-card>
    </div>
    
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-info">
                <div class="stat-value">128</div>
                <div class="stat-label">待办事项</div>
              </div>
              <div class="stat-icon todo">
                <el-icon :size="32"><Document /></el-icon>
              </div>
            </div>
            <div class="stat-footer">
              <span class="increase">
                <el-icon><ArrowUp /></el-icon> 12.5%
              </span>
              <span class="text">较昨日</span>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-info">
                <div class="stat-value">3</div>
                <div class="stat-label">未读通知</div>
              </div>
              <div class="stat-icon notice">
                <el-icon :size="32"><Bell /></el-icon>
              </div>
            </div>
            <div class="stat-footer">
              <span class="increase">
                <el-icon><ArrowUp /></el-icon> 50%
              </span>
              <span class="text">较昨日</span>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-info">
                <div class="stat-value">56</div>
                <div class="stat-label">项目文档</div>
              </div>
              <div class="stat-icon document">
                <el-icon :size="32"><Folder /></el-icon>
              </div>
            </div>
            <div class="stat-footer">
              <span class="decrease">
                <el-icon><ArrowDown /></el-icon> 5.2%
              </span>
              <span class="text">较昨日</span>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-info">
                <div class="stat-value">89%</div>
                <div class="stat-label">任务完成率</div>
              </div>
              <div class="stat-icon task">
                <el-icon :size="32"><CircleCheck /></el-icon>
              </div>
            </div>
            <div class="stat-footer">
              <span class="increase">
                <el-icon><ArrowUp /></el-icon> 8.3%
              </span>
              <span class="text">较昨日</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="content-section">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="24" :md="16" :lg="16">
          <el-card shadow="hover" class="content-card">
            <template #header>
              <div class="card-header">
                <span class="card-title">最新动态</span>
                <el-button type="primary" text>查看全部</el-button>
              </div>
            </template>
            
            <div class="activity-list">
              <div
                v-for="(activity, index) in activities"
                :key="index"
                class="activity-item"
              >
                <div class="activity-avatar">
                  <el-avatar :size="40" :style="{ backgroundColor: activity.color }">
                    <el-icon :size="20" color="#fff">
                      <component :is="activity.icon" />
                    </el-icon>
                  </el-avatar>
                </div>
                <div class="activity-content">
                  <div class="activity-title">
                    {{ activity.title }}
                  </div>
                  <div class="activity-time">
                    {{ activity.time }}
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :xs="24" :sm="24" :md="8" :lg="8">
          <el-card shadow="hover" class="content-card">
            <template #header>
              <div class="card-header">
                <span class="card-title">快捷入口</span>
              </div>
            </template>
            
            <div class="shortcut-grid">
              <div
                v-for="(shortcut, index) in shortcuts"
                :key="index"
                class="shortcut-item"
                @click="handleShortcut(shortcut)"
              >
                <el-icon :size="28" :color="shortcut.color">
                  <component :is="shortcut.icon" />
                </el-icon>
                <span class="shortcut-name">{{ shortcut.name }}</span>
              </div>
            </div>
          </el-card>
          
          <el-card shadow="hover" class="content-card mt-20">
            <template #header>
              <div class="card-header">
                <span class="card-title">系统公告</span>
                <el-button type="primary" text @click="handleViewAllNotices">更多</el-button>
              </div>
            </template>
            
            <div class="notice-list">
              <div
                v-if="notices.length === 0"
                class="notice-empty"
              >
                <span>暂无公告</span>
              </div>
              <div
                v-else
                v-for="(notice, index) in notices"
                :key="notice.id || index"
                class="notice-item"
                @click="handleNoticeClick(notice)"
              >
                <div class="notice-dot" :class="getTypeClass(notice.type)"></div>
                <div class="notice-content">
                  <div class="notice-title">{{ notice.title }}</div>
                  <div class="notice-time">{{ formatNoticeTime(notice.publishTime || notice.createTime) }}</div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'
import { getLatestNotices } from '@/api/notice'

const router = useRouter()
const userStore = useUserStore()

const currentDate = computed(() => {
  return dayjs().format('YYYY年MM月DD日 dddd')
})

const greetingText = computed(() => {
  const hour = dayjs().hour()
  if (hour < 6) return '夜深了，注意休息'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 17) return '下午好'
  if (hour < 19) return '傍晚好'
  return '晚上好'
})

const activities = ref([
  {
    title: '您有一个新的任务需要处理：项目文档审核',
    time: '10分钟前',
    icon: 'Document',
    color: '#409eff'
  },
  {
    title: '张三提交了周报，请查看',
    time: '30分钟前',
    icon: 'User',
    color: '#67c23a'
  },
  {
    title: '系统将于今晚22:00进行维护升级',
    time: '1小时前',
    icon: 'Setting',
    color: '#e6a23c'
  },
  {
    title: '您的请假申请已通过审批',
    time: '2小时前',
    icon: 'CircleCheck',
    color: '#909399'
  },
  {
    title: '财务部发布了新的报销政策通知',
    time: '昨天 16:30',
    icon: 'Bell',
    color: '#f56c6c'
  }
])

const shortcuts = ref([
  { name: '发起审批', icon: 'Edit', color: '#409eff', path: '/approval/create' },
  { name: '查看公告', icon: 'Bell', color: '#67c23a', path: '/office/notice' },
  { name: '文档管理', icon: 'Folder', color: '#e6a23c', path: '/document' },
  { name: '日程安排', icon: 'Calendar', color: '#f56c6c', path: '/schedule' },
  { name: '通讯录', icon: 'Phone', color: '#909399', path: '/contacts' },
  { name: '个人设置', icon: 'Setting', color: '#409eff', path: '/settings' }
])

const notices = ref([])

const getTypeClass = (type) => {
  const typeMap = {
    1: 'normal',
    2: 'important',
    3: 'warning'
  }
  return typeMap[type] || 'normal'
}

const formatNoticeTime = (time) => {
  if (!time) return ''
  const now = dayjs()
  const noticeTime = dayjs(time)
  const diffHours = now.diff(noticeTime, 'hour')
  const diffDays = now.diff(noticeTime, 'day')
  
  if (diffHours < 24 && noticeTime.isSame(now, 'day')) {
    return noticeTime.format('HH:mm')
  } else if (diffDays === 1) {
    return `昨天 ${noticeTime.format('HH:mm')}`
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else {
    return noticeTime.format('MM-DD')
  }
}

const fetchLatestNotices = async () => {
  try {
    const res = await getLatestNotices(5)
    if (res.code === 200) {
      notices.value = res.data || []
    }
  } catch (error) {
    console.error('获取最新公告失败', error)
  }
}

const handleShortcut = (shortcut) => {
  if (shortcut.path) {
    router.push(shortcut.path)
  }
}

const handleNoticeClick = (notice) => {
  if (notice.id) {
    router.push(`/office/notice/${notice.id}`)
  }
}

const handleViewAllNotices = () => {
  router.push('/office/notice')
}

onMounted(() => {
  fetchLatestNotices()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 0;
  
  .welcome-section {
    margin-bottom: 24px;
    
    .welcome-card {
      border-radius: 12px;
      border: none;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      
      :deep(.el-card__body) {
        padding: 24px;
      }
      
      .welcome-content {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .welcome-text {
          color: #fff;
          
          .greeting {
            font-size: 28px;
            font-weight: 600;
            margin: 0 0 8px;
            display: flex;
            align-items: center;
            
            .wave-icon {
              margin-left: 12px;
              animation: wave 2s ease-in-out infinite;
            }
          }
          
          .subtitle {
            font-size: 16px;
            margin: 0 0 12px;
            opacity: 0.9;
          }
          
          .description {
            font-size: 14px;
            margin: 0;
            opacity: 0.8;
          }
        }
        
        .welcome-illustration {
          opacity: 0.3;
        }
      }
    }
  }
  
  @keyframes wave {
    0%, 100% {
      transform: rotate(0deg);
    }
    25% {
      transform: rotate(15deg);
    }
    75% {
      transform: rotate(-15deg);
    }
  }
  
  .stats-section {
    margin-bottom: 24px;
    
    .stat-card {
      border-radius: 12px;
      border: none;
      
      :deep(.el-card__body) {
        padding: 20px;
      }
      
      .stat-content {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        
        .stat-info {
          .stat-value {
            font-size: 32px;
            font-weight: 700;
            color: #333;
            margin-bottom: 4px;
          }
          
          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
        
        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          
          &.todo {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
          }
          
          &.notice {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: #fff;
          }
          
          &.document {
            background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
            color: #fff;
          }
          
          &.task {
            background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
            color: #fff;
          }
        }
      }
      
      .stat-footer {
        display: flex;
        align-items: center;
        font-size: 12px;
        
        .increase {
          color: #67c23a;
          display: flex;
          align-items: center;
          margin-right: 8px;
        }
        
        .decrease {
          color: #f56c6c;
          display: flex;
          align-items: center;
          margin-right: 8px;
        }
        
        .text {
          color: #909399;
        }
      }
    }
  }
  
  .content-section {
    .content-card {
      border-radius: 12px;
      border: none;
      
      :deep(.el-card__header) {
        padding: 16px 20px;
        border-bottom: 1px solid #f0f2f5;
      }
      
      :deep(.el-card__body) {
        padding: 20px;
      }
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .card-title {
          font-size: 16px;
          font-weight: 600;
          color: #333;
        }
      }
      
      .activity-list {
        .activity-item {
          display: flex;
          padding: 12px 0;
          border-bottom: 1px solid #f0f2f5;
          
          &:last-child {
            border-bottom: none;
          }
          
          .activity-avatar {
            margin-right: 12px;
          }
          
          .activity-content {
            flex: 1;
            
            .activity-title {
              font-size: 14px;
              color: #333;
              margin-bottom: 4px;
              line-height: 1.5;
            }
            
            .activity-time {
              font-size: 12px;
              color: #909399;
            }
          }
        }
      }
      
      .shortcut-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 16px;
        
        .shortcut-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          padding: 16px 8px;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.3s;
          
          &:hover {
            background-color: #f5f7fa;
            transform: translateY(-2px);
          }
          
          .shortcut-name {
            margin-top: 8px;
            font-size: 13px;
            color: #606266;
          }
        }
      }
      
      .notice-list {
        .notice-item {
          display: flex;
          align-items: flex-start;
          padding: 12px 0;
          border-bottom: 1px solid #f0f2f5;
          
          &:last-child {
            border-bottom: none;
          }
          
          .notice-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            margin-right: 12px;
            margin-top: 6px;
            flex-shrink: 0;
            
            &.important {
              background-color: #f56c6c;
            }
            
            &.normal {
              background-color: #409eff;
            }
            
            &.warning {
              background-color: #e6a23c;
            }
          }
          
          .notice-content {
            flex: 1;
            
            .notice-title {
              font-size: 14px;
              color: #333;
              margin-bottom: 4px;
              line-height: 1.5;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
            
            .notice-time {
              font-size: 12px;
              color: #909399;
            }
          }
        }
      }
    }
  }
}
</style>

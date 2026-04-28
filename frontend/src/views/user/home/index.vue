<template>
  <div class="user-home-container">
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
              欢迎使用智能办公系统，祝您工作愉快！
            </p>
          </div>
          <div class="welcome-illustration">
            <el-icon :size="100" color="#fff"><DataLine /></el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <div class="quick-actions-section">
      <h3 class="section-title">快捷入口</h3>
      <div class="quick-actions-grid">
        <div
          v-for="(action, index) in quickActions"
          :key="index"
          class="action-card"
          @click="handleActionClick(action)"
        >
          <div class="action-icon" :style="{ background: action.gradient }">
            <el-icon :size="32" color="#fff">
              <component :is="action.icon" />
            </el-icon>
          </div>
          <div class="action-info">
            <span class="action-name">{{ action.name }}</span>
            <span class="action-desc">{{ action.description }}</span>
          </div>
          <el-icon class="action-arrow"><Right /></el-icon>
        </div>
      </div>
    </div>

    <div class="content-section">
      <el-row :gutter="24">
        <el-col :xs="24" :sm="24" :md="16" :lg="16">
          <el-card shadow="hover" class="notice-card">
            <template #header>
              <div class="card-header">
                <span class="card-title">最新公告</span>
                <el-button type="primary" text @click="handleViewAllNotices">
                  查看全部 <el-icon><Right /></el-icon>
                </el-button>
              </div>
            </template>

            <div class="notice-list">
              <div
                v-if="notices.length === 0"
                class="notice-empty"
              >
                <el-empty description="暂无公告" :image-size="60" />
              </div>
              <div
                v-else
                v-for="(notice, index) in notices"
                :key="notice.id || index"
                class="notice-item"
                @click="handleNoticeClick(notice)"
              >
                <div class="notice-type" :class="getTypeClass(notice.type)">
                  <el-tag :type="getTypeTagType(notice.type)" effect="dark" size="small">
                    {{ getTypeName(notice.type) }}
                  </el-tag>
                </div>
                <div class="notice-content">
                  <div class="notice-title">{{ notice.title }}</div>
                  <div class="notice-meta">
                    <span class="notice-author">
                      <el-icon><User /></el-icon> {{ notice.author || '系统管理员' }}
                    </span>
                    <span class="notice-time">
                      <el-icon><Calendar /></el-icon> {{ formatNoticeTime(notice.publishTime || notice.createTime) }}
                    </span>
                  </div>
                </div>
                <el-icon class="notice-arrow"><ArrowRight /></el-icon>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="24" :md="8" :lg="8">
          <el-card shadow="hover" class="stats-card">
            <template #header>
              <div class="card-header">
                <span class="card-title">工作概览</span>
              </div>
            </template>

            <div class="stats-list">
              <div class="stat-item">
                <div class="stat-icon notice">
                  <el-icon :size="24"><Bell /></el-icon>
                </div>
                <div class="stat-info">
                  <span class="stat-value">{{ unreadNotices }}</span>
                  <span class="stat-label">未读公告</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon document">
                  <el-icon :size="24"><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <span class="stat-value">{{ totalDocuments }}</span>
                  <span class="stat-label">文档数量</span>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon task">
                  <el-icon :size="24"><CircleCheck /></el-icon>
                </div>
                <div class="stat-info">
                  <span class="stat-value">{{ pendingTasks }}</span>
                  <span class="stat-label">待办事项</span>
                </div>
              </div>
            </div>
          </el-card>

          <el-card shadow="hover" class="info-card mt-20">
            <template #header>
              <div class="card-header">
                <span class="card-title">系统提示</span>
              </div>
            </template>

            <div class="info-content">
              <div class="info-item">
                <el-icon :size="18" color="#409eff"><InfoFilled /></el-icon>
                <span>系统将于本周六凌晨进行维护升级</span>
              </div>
              <div class="info-item">
                <el-icon :size="18" color="#e6a23c"><WarningFilled /></el-icon>
                <span>请及时修改初始密码以保障账户安全</span>
              </div>
              <div class="info-item">
                <el-icon :size="18" color="#67c23a"><SuccessFilled /></el-icon>
                <span>您的本月考勤正常</span>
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
import {
  Odometer,
  DataLine,
  Bell,
  Clock,
  Document,
  User,
  Calendar,
  Right,
  ArrowRight,
  CircleCheck,
  InfoFilled,
  WarningFilled,
  SuccessFilled
} from '@element-plus/icons-vue'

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

const quickActions = ref([
  {
    name: '考勤签到',
    description: '进行上下班签到签退',
    icon: 'Clock',
    path: '/user/attendance',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    name: '公告通知',
    description: '查看最新公告和通知',
    icon: 'Bell',
    path: '/user/notice',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    name: '文档中心',
    description: '管理和查看文档',
    icon: 'Document',
    path: '/office/document',
    gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  },
  {
    name: '个人中心',
    description: '查看和编辑个人信息',
    icon: 'User',
    path: '/profile',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  }
])

const notices = ref([
  {
    id: 1,
    title: '系统升级通知',
    content: '尊敬的用户：为了提升系统性能和用户体验，我们计划于2024年5月1日凌晨2:00-4:00进行系统升级维护。',
    author: '系统管理员',
    type: 1,
    status: 1,
    publishTime: new Date().toISOString(),
    createTime: new Date().toISOString()
  },
  {
    id: 2,
    title: '关于加强网络安全的公告',
    content: '各位同事：近期发现部分用户存在弱密码、共享账号等安全隐患，为保障系统安全，现做出以下规定...',
    author: '安全管理部',
    type: 2,
    status: 1,
    publishTime: dayjs().subtract(2, 'day').toISOString(),
    createTime: dayjs().subtract(2, 'day').toISOString()
  },
  {
    id: 3,
    title: '新员工入职培训安排',
    content: '各位新入职员工：欢迎加入我们的团队！为帮助大家尽快熟悉公司环境和工作流程...',
    author: '人力资源部',
    type: 1,
    status: 1,
    publishTime: dayjs().subtract(5, 'day').toISOString(),
    createTime: dayjs().subtract(5, 'day').toISOString()
  }
])

const unreadNotices = ref(3)
const totalDocuments = ref(56)
const pendingTasks = ref(12)

const getTypeName = (type) => {
  const typeMap = {
    1: '通知',
    2: '公告',
    3: '新闻'
  }
  return typeMap[type] || '其他'
}

const getTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'warning'
  }
  return typeMap[type] || 'info'
}

const getTypeClass = (type) => {
  const typeMap = {
    1: 'notice-type-notice',
    2: 'notice-type-announcement',
    3: 'notice-type-news'
  }
  return typeMap[type] || 'notice-type-notice'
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

const handleActionClick = (action) => {
  if (action.path) {
    router.push(action.path)
  }
}

const handleNoticeClick = (notice) => {
  if (notice.id) {
    router.push(`/user/notice/${notice.id}`)
  }
}

const handleViewAllNotices = () => {
  router.push('/user/notice')
}

onMounted(() => {
})
</script>

<style lang="scss" scoped>
.user-home-container {
  .welcome-section {
    margin-bottom: 24px;

    .welcome-card {
      border-radius: 16px;
      border: none;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

      :deep(.el-card__body) {
        padding: 32px;
      }

      .welcome-content {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .welcome-text {
          color: #fff;

          .greeting {
            font-size: 32px;
            font-weight: 700;
            margin: 0 0 12px;
            display: flex;
            align-items: center;

            .wave-icon {
              margin-left: 12px;
              animation: wave 2s ease-in-out infinite;
            }
          }

          .subtitle {
            font-size: 18px;
            margin: 0 0 12px;
            opacity: 0.9;
          }

          .description {
            font-size: 15px;
            margin: 0;
            opacity: 0.8;
          }
        }

        .welcome-illustration {
          opacity: 0.25;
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

  .quick-actions-section {
    margin-bottom: 24px;

    .section-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin: 0 0 16px;
    }

    .quick-actions-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
      gap: 16px;

      .action-card {
        display: flex;
        align-items: center;
        padding: 20px;
        background: #fff;
        border-radius: 12px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);

          .action-arrow {
            transform: translateX(4px);
          }
        }

        .action-icon {
          width: 56px;
          height: 56px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .action-info {
          flex: 1;
          margin-left: 16px;
          display: flex;
          flex-direction: column;

          .action-name {
            font-size: 16px;
            font-weight: 600;
            color: #333;
            margin-bottom: 4px;
          }

          .action-desc {
            font-size: 13px;
            color: #909399;
          }
        }

        .action-arrow {
          font-size: 20px;
          color: #c0c4cc;
          transition: transform 0.3s;
        }
      }
    }
  }

  .content-section {
    .notice-card,
    .stats-card,
    .info-card {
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
    }

    .notice-card {
      .notice-list {
        .notice-empty {
          padding: 20px 0;
        }

        .notice-item {
          display: flex;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid #f0f2f5;
          cursor: pointer;
          transition: all 0.3s;

          &:last-child {
            border-bottom: none;
          }

          &:hover {
            .notice-title {
              color: #409eff;
            }

            .notice-arrow {
              transform: translateX(4px);
            }
          }

          .notice-type {
            flex-shrink: 0;
            margin-right: 16px;
          }

          .notice-content {
            flex: 1;
            min-width: 0;

            .notice-title {
              font-size: 15px;
              font-weight: 500;
              color: #333;
              margin-bottom: 6px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              transition: color 0.3s;
            }

            .notice-meta {
              display: flex;
              gap: 16px;
              font-size: 13px;
              color: #909399;

              .notice-author,
              .notice-time {
                display: flex;
                align-items: center;
                gap: 4px;
              }
            }
          }

          .notice-arrow {
            font-size: 16px;
            color: #c0c4cc;
            flex-shrink: 0;
            margin-left: 12px;
            transition: transform 0.3s;
          }
        }
      }
    }

    .stats-card {
      .stats-list {
        .stat-item {
          display: flex;
          align-items: center;
          padding: 16px 0;
          border-bottom: 1px solid #f0f2f5;

          &:last-child {
            border-bottom: none;
          }

          .stat-icon {
            width: 48px;
            height: 48px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;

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

          .stat-info {
            flex: 1;
            margin-left: 16px;
            display: flex;
            flex-direction: column;

            .stat-value {
              font-size: 24px;
              font-weight: 700;
              color: #333;
              margin-bottom: 2px;
            }

            .stat-label {
              font-size: 13px;
              color: #909399;
            }
          }
        }
      }
    }

    .info-card {
      .info-content {
        .info-item {
          display: flex;
          align-items: flex-start;
          gap: 10px;
          padding: 12px 0;
          font-size: 14px;
          color: #606266;
          line-height: 1.5;
          border-bottom: 1px solid #f0f2f5;

          &:last-child {
            border-bottom: none;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .user-home-container {
    .welcome-section {
      .welcome-card {
        :deep(.el-card__body) {
          padding: 20px;
        }

        .welcome-content {
          .welcome-text {
            .greeting {
              font-size: 24px;
            }

            .subtitle {
              font-size: 16px;
            }
          }

          .welcome-illustration {
            display: none;
          }
        }
      }
    }

    .quick-actions-section {
      .quick-actions-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>

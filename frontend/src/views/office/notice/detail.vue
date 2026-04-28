<template>
  <div class="notice-detail-container">
    <el-card shadow="hover" class="detail-card">
      <template #header>
        <div class="card-header">
          <el-button type="primary" text @click="handleBack">
            <el-icon><ArrowLeft /></el-icon> 返回列表
          </el-button>
        </div>
      </template>

      <div v-loading="loading" class="notice-content">
        <div v-if="notice" class="detail-body">
          <div class="detail-header">
            <h1 class="detail-title">{{ notice.title }}</h1>
            <div class="detail-meta">
              <div class="meta-left">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  <span class="meta-label">发布人：</span>
                  <span class="meta-value">{{ notice.author || '系统管理员' }}</span>
                </span>
                <span class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  <span class="meta-label">发布时间：</span>
                  <span class="meta-value">{{ formatTime(notice.publishTime || notice.createTime) }}</span>
                </span>
                <span class="meta-item" v-if="notice.expireTime">
                  <el-icon><Timer /></el-icon>
                  <span class="meta-label">有效期至：</span>
                  <span class="meta-value">{{ formatTime(notice.expireTime) }}</span>
                </span>
              </div>
              <div class="meta-right">
                <el-tag :type="getTypeTagType(notice.type)" effect="dark" size="large">
                  {{ getTypeName(notice.type) }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="detail-content">
            <div class="content-text">{{ notice.content }}</div>
          </div>

          <div v-if="notice.linkUrl" class="detail-footer">
            <div class="footer-content">
              <el-icon :size="18" color="#409eff"><Link /></el-icon>
              <span class="footer-text">相关链接：</span>
              <el-button type="primary" text @click="handleLinkClick">
                {{ notice.linkUrl }}
                <el-icon><Right /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <el-empty v-else description="公告不存在或已被删除" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  User,
  Calendar,
  Timer,
  Link,
  Right
} from '@element-plus/icons-vue'
import { getNoticeById } from '@/api/notice'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const notice = ref(null)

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

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const fetchNoticeDetail = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('公告ID不存在')
    return
  }

  loading.value = true
  try {
    const res = await getNoticeById(id)
    if (res.code === 200) {
      notice.value = res.data
    } else {
      ElMessage.error(res.message || '获取公告详情失败')
    }
  } catch (error) {
    console.error('获取公告详情失败', error)
    ElMessage.error('获取公告详情失败')
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.back()
}

const handleLinkClick = () => {
  if (notice.value?.linkUrl) {
    window.open(notice.value.linkUrl, '_blank')
  }
}

onMounted(() => {
  fetchNoticeDetail()
})
</script>

<style lang="scss" scoped>
.notice-detail-container {
  .detail-card {
    border-radius: 12px;
    border: none;

    :deep(.el-card__header) {
      padding: 16px 24px;
      border-bottom: 1px solid #f0f2f5;
    }

    :deep(.el-card__body) {
      padding: 0;
    }

    .card-header {
      display: flex;
      justify-content: flex-start;
      align-items: center;
    }

    .notice-content {
      padding: 32px 48px;
    }

    .detail-body {
      max-width: 900px;
      margin: 0 auto;

      .detail-header {
        text-align: center;
        margin-bottom: 32px;
        padding-bottom: 24px;
        border-bottom: 2px solid #f0f2f5;

        .detail-title {
          font-size: 28px;
          font-weight: 700;
          color: #333;
          margin: 0 0 24px;
          line-height: 1.4;
        }

        .detail-meta {
          display: flex;
          justify-content: space-between;
          align-items: center;
          flex-wrap: wrap;
          gap: 16px;

          .meta-left {
            display: flex;
            flex-wrap: wrap;
            gap: 24px;

            .meta-item {
              display: flex;
              align-items: center;
              gap: 6px;
              font-size: 14px;
              color: #606266;

              .meta-label {
                color: #909399;
              }

              .meta-value {
                color: #333;
                font-weight: 500;
              }
            }
          }

          .meta-right {
            .el-tag {
              padding: 8px 16px;
              font-size: 14px;
            }
          }
        }
      }

      .detail-content {
        margin-bottom: 32px;

        .content-text {
          font-size: 16px;
          line-height: 2;
          color: #333;
          white-space: pre-wrap;
          word-break: break-word;
          text-align: justify;
        }
      }

      .detail-footer {
        padding: 20px 0;
        border-top: 1px solid #f0f2f5;

        .footer-content {
          display: flex;
          align-items: center;
          gap: 8px;

          .footer-text {
            font-size: 14px;
            color: #606266;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .notice-detail-container {
    .detail-card {
      .notice-content {
        padding: 16px;
      }

      .detail-body {
        .detail-header {
          .detail-title {
            font-size: 22px;
          }

          .detail-meta {
            flex-direction: column;
            align-items: flex-start;

            .meta-left {
              flex-direction: column;
              gap: 12px;
            }
          }
        }
      }
    }
  }
}
</style>

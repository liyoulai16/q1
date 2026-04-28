<template>
  <div class="user-notice-detail-container">
    <div class="detail-card">
      <div class="detail-header-bar">
        <el-button type="primary" text @click="handleBack">
          <el-icon><ArrowLeft /></el-icon> 返回公告列表
        </el-button>
        <div class="header-actions">
          <el-button type="default" :icon="Share" @click="handleShare">分享</el-button>
        </div>
      </div>

      <div v-loading="loading" class="detail-content">
        <div v-if="notice" class="notice-body">
          <div class="notice-header">
            <h1 class="notice-title">{{ notice.title }}</h1>
            <div class="notice-meta">
              <div class="meta-left">
                <div class="meta-item">
                <el-avatar :size="32" class="author-avatar">
                  <el-icon :size="18"><User /></el-icon>
                </el-avatar>
                <div class="author-info">
                  <span class="author-name">{{ notice.author || '系统管理员' }}</span>
                  <span class="publish-label">发布人</span>
                </div>
              </div>
              <div class="meta-divider"></div>
              <div class="meta-item">
                <el-icon :size="20" color="#909399"><Calendar /></el-icon>
                <div class="time-info">
                  <span class="time-value">{{ formatTime(notice.publishTime || notice.createTime) }}</span>
                  <span class="time-label">发布时间</span>
                </div>
              </div>
              <div v-if="notice.expireTime" class="meta-item">
                <el-icon :size="20" color="#909399"><Timer /></el-icon>
                <div class="time-info">
                  <span class="time-value">{{ formatTime(notice.expireTime) }}</span>
                  <span class="time-label">有效期至</span>
                </div>
              </div>
            </div>
            <div class="meta-right">
              <el-tag :type="getTypeTagType(notice.type)" effect="dark" size="large">
                {{ getTypeName(notice.type) }}
              </el-tag>
            </div>
          </div>

          <div class="notice-content-body">
            <div class="content-text">{{ notice.content }}</div>
          </div>

          <div v-if="notice.linkUrl" class="notice-footer">
            <div class="footer-content">
              <el-icon :size="20" color="#409eff"><Link /></el-icon>
              <span class="footer-label">相关链接：</span>
              <el-button type="primary" text @click="handleLinkClick">
                {{ notice.linkUrl }}
                <el-icon><Right /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <el-empty v-else description="公告不存在或已被删除" :image-size="100">
          <template #description>
            <p>抱歉，该公告不存在或已被删除</p>
          </template>
          <el-button type="primary" @click="handleBack">返回公告列表</el-button>
        </el-empty>
      </div>
    </div>

    <div class="related-section" v-if="relatedNotices.length > 0">
      <h3 class="section-title">相关公告</h3>
      <div class="related-list">
        <div
          v-for="item in relatedNotices"
          :key="item.id"
          class="related-item"
          @click="handleRelatedClick(item)"
        >
          <div class="related-icon">
            <el-icon :size="16" color="#409eff"><Document /></el-icon>
          </div>
          <div class="related-info">
            <span class="related-title">{{ item.title }}</span>
            <span class="related-time">{{ formatTime(item.publishTime) }}</span>
          </div>
          <el-icon class="related-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>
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
  Right,
  Share,
  Document,
  ArrowRight
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getNoticeById, getNotices } from '@/api/notice'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const notice = ref(null)
const relatedNotices = ref([])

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
  return dayjs(time).format('YYYY年MM月DD日 HH:mm')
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
    }
  } catch (error) {
    console.error('获取公告详情失败', error)
    ElMessage.error('获取公告详情失败')
  } finally {
    loading.value = false
  }
}

const fetchRelatedNotices = async () => {
  try {
    const res = await getNotices({ pageNum: 1, pageSize: 5 })
    if (res.code === 200) {
      const currentId = Number(route.params.id)
      relatedNotices.value = (res.data.records || [])
        .filter(n => n.id !== currentId)
        .slice(0, 3)
    }
  } catch (error) {
    console.error('获取相关公告失败', error)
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

const handleShare = () => {
  ElMessage.info('分享功能开发中...')
}

const handleRelatedClick = (item) => {
  router.push(`/user/notice/${item.id}`)
}

onMounted(() => {
  fetchNoticeDetail()
  fetchRelatedNotices()
})
</script>

<style lang="scss" scoped>
.user-notice-detail-container {
  max-width: 900px;
  margin: 0 auto;

  .detail-card {
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    overflow: hidden;

    .detail-header-bar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px 32px;
      border-bottom: 1px solid #f0f2f5;
    }

    .detail-content {
      padding: 32px;

      .notice-body {
        .notice-header {
          margin-bottom: 32px;
          padding-bottom: 24px;
          border-bottom: 2px solid #f0f2f5;

          .notice-title {
            font-size: 28px;
            font-weight: 700;
            color: #333;
            margin: 0 0 24px;
            line-height: 1.4;
          }

          .notice-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 20px;

            .meta-left {
              display: flex;
              align-items: center;
              flex-wrap: wrap;
              gap: 16px;

              .meta-item {
                display: flex;
                align-items: center;
                gap: 10px;

                .author-avatar {
                  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                  color: #fff;
                }

                .author-info {
                  display: flex;
                  flex-direction: column;

                  .author-name {
                    font-size: 15px;
                    font-weight: 600;
                    color: #333;
                  }

                  .publish-label {
                    font-size: 12px;
                    color: #909399;
                  }
                }

                .time-info {
                  display: flex;
                  flex-direction: column;

                  .time-value {
                    font-size: 15px;
                    font-weight: 500;
                    color: #333;
                  }

                  .time-label {
                    font-size: 12px;
                    color: #909399;
                  }
                }
              }

              .meta-divider {
                width: 1px;
                height: 36px;
                background-color: #e4e7ed;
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

        .notice-content-body {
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

        .notice-footer {
          padding: 20px 0;
          border-top: 1px solid #f0f2f5;

          .footer-content {
            display: flex;
            align-items: center;
            gap: 10px;

            .footer-label {
              font-size: 14px;
              color: #606266;
            }
          }
        }
      }
    }
  }

  .related-section {
    margin-top: 24px;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    padding: 24px 32px;

    .section-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin: 0 0 16px;
    }

    .related-list {
      .related-item {
        display: flex;
        align-items: center;
        padding: 14px 0;
        border-bottom: 1px solid #f0f2f5;
        cursor: pointer;
        transition: all 0.3s;

        &:last-child {
          border-bottom: none;
        }

        &:hover {
          .related-title {
            color: #409eff;
          }

          .related-arrow {
            transform: translateX(4px);
          }
        }

        .related-icon {
          width: 36px;
          height: 36px;
          border-radius: 8px;
          background-color: #ecf5ff;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .related-info {
          flex: 1;
          margin-left: 12px;
          display: flex;
          flex-direction: column;
          gap: 4px;

          .related-title {
            font-size: 15px;
            color: #333;
            transition: color 0.3s;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .related-time {
            font-size: 13px;
            color: #909399;
          }
        }

        .related-arrow {
          font-size: 16px;
          color: #c0c4cc;
          transition: transform 0.3s;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .user-notice-detail-container {
    .detail-card {
      .detail-header-bar {
        padding: 16px 20px;
      }

      .detail-content {
        padding: 20px;

        .notice-body {
          .notice-header {
            .notice-title {
              font-size: 22px;
            }

            .notice-meta {
              flex-direction: column;
              align-items: flex-start;

              .meta-left {
                flex-direction: column;
                align-items: flex-start;

                .meta-divider {
                  display: none;
                }
              }
            }
          }
        }
      }
    }

    .related-section {
      padding: 20px;
    }
  }
}
</style>

<template>
  <div class="user-notice-container">
    <div class="search-section">
      <el-card shadow="never" class="search-card">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="搜索">
            <el-input
              v-model="searchForm.keyword"
              placeholder="搜索公告标题或内容"
              clearable
              prefix-icon="Search"
              style="width: 320px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="类型">
            <el-select
              v-model="searchForm.type"
              placeholder="全部类型"
              clearable
              style="width: 140px"
              @change="handleSearch"
            >
              <el-option label="通知" :value="1" />
              <el-option label="公告" :value="2" />
              <el-option label="新闻" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <div class="notice-tabs">
      <div
        v-for="(tab, index) in tabs"
        :key="index"
        :class="['tab-item', { 'is-active': activeTab === tab.value }]"
        @click="handleTabChange(tab.value)"
      >
        <span class="tab-name">{{ tab.name }}</span>
        <el-tag v-if="tab.count > 0" :type="tab.type" effect="dark" size="small">{{ tab.count }}</el-tag>
      </div>
    </div>

    <div class="notice-list-section">
      <div v-loading="loading" class="notice-grid">
        <div
          v-if="noticeList.length === 0"
          class="notice-empty"
        >
          <el-empty description="暂无公告" :image-size="80" />
        </div>
        <div
          v-else
          v-for="notice in noticeList"
          :key="notice.id"
          class="notice-card"
          @click="handleViewDetail(notice)"
        >
          <div class="card-header">
            <div class="notice-type-badge">
              <el-tag :type="getTypeTagType(notice.type)" effect="dark">
                {{ getTypeName(notice.type) }}
              </el-tag>
            </div>
            <div class="notice-time">
              <el-icon><Clock /></el-icon>
              <span>{{ formatTime(notice.publishTime || notice.createTime) }}</span>
            </div>
          </div>

          <div class="card-body">
            <h3 class="notice-title">{{ notice.title }}</h3>
            <p class="notice-summary">{{ getSummary(notice.content) }}</p>
          </div>

          <div class="card-footer">
            <div class="notice-author">
              <el-avatar :size="24" class="author-avatar">
                <el-icon :size="14"><User /></el-icon>
              </el-avatar>
              <span class="author-name">{{ notice.author || '系统管理员' }}</span>
            </div>
            <div class="notice-action">
              <span>查看详情</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>

      <div v-if="noticeList.length > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Search,
  Refresh,
  Clock,
  User,
  ArrowRight
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getNotices } from '@/api/notice'

const router = useRouter()

const loading = ref(false)
const activeTab = ref('all')

const searchForm = reactive({
  keyword: '',
  type: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const noticeList = ref([])
const stats = reactive({
  total: 0,
  notice: 0,
  announcement: 0,
  news: 0
})

const tabs = computed(() => [
  { name: '全部公告', value: 'all', count: stats.total, type: '' },
  { name: '通知', value: 'notice', count: stats.notice, type: 'primary' },
  { name: '公告', value: 'announcement', count: stats.announcement, type: 'success' },
  { name: '新闻', value: 'news', count: stats.news, type: 'warning' }
])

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

const getSummary = (content) => {
  if (!content) return ''
  const maxLength = 120
  if (content.length <= maxLength) return content
  return content.substring(0, maxLength) + '...'
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const fetchNotices = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }

    if (searchForm.keyword) {
      params.title = searchForm.keyword
    }

    if (activeTab.value !== 'all') {
      const typeMap = {
        'notice': 1,
        'announcement': 2,
        'news': 3
      }
      params.type = typeMap[activeTab.value]
    }

    if (searchForm.type !== null) {
      params.type = searchForm.type
    }

    const res = await getNotices(params)
    if (res.code === 200) {
      noticeList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取公告列表失败', error)
    ElMessage.error('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await getNotices({ pageNum: 1, pageSize: 1000 })
    if (res.code === 200) {
      const records = res.data.records || []
      stats.total = records.length
      stats.notice = records.filter(n => n.type === 1).length
      stats.announcement = records.filter(n => n.type === 2).length
      stats.news = records.filter(n => n.type === 3).length
    }
  } catch (error) {
    console.error('获取统计数据失败', error)
  }
}

const handleTabChange = (tabValue) => {
  activeTab.value = tabValue
  pagination.currentPage = 1
  fetchNotices()
}

const handleSearch = () => {
  pagination.currentPage = 1
  fetchNotices()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.type = null
  activeTab.value = 'all'
  pagination.currentPage = 1
  fetchNotices()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  fetchNotices()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchNotices()
}

const handleViewDetail = (notice) => {
  if (notice.id) {
    router.push(`/user/notice/${notice.id}`)
  }
}

onMounted(() => {
  fetchStats()
  fetchNotices()
})
</script>

<style lang="scss" scoped>
.user-notice-container {
  .search-section {
    margin-bottom: 20px;

    .search-card {
      border-radius: 12px;
      border: none;
      background: #fff;

      :deep(.el-card__body) {
        padding: 16px 20px;
      }

      .search-form {
        :deep(.el-form-item) {
          margin-bottom: 0;
          margin-right: 16px;
        }
      }
    }
  }

  .notice-tabs {
    display: flex;
    gap: 8px;
    margin-bottom: 24px;
    background: #fff;
    padding: 8px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);

    .tab-item {
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 10px 20px;
      border-radius: 8px;
      font-size: 14px;
      color: #606266;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      &.is-active {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
        font-weight: 500;
      }

      .tab-name {
        font-size: 14px;
      }
    }
  }

  .notice-list-section {
    .notice-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
      gap: 20px;

      .notice-empty {
        grid-column: 1 / -1;
        padding: 40px 0;
      }

      .notice-card {
        background: #fff;
        border-radius: 12px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        overflow: hidden;
        cursor: pointer;
        transition: all 0.3s;
        display: flex;
        flex-direction: column;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);

          .notice-action {
            color: #409eff;
          }
        }

        .card-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 16px 20px;
          border-bottom: 1px solid #f0f2f5;

          .notice-time {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 13px;
            color: #909399;
          }
        }

        .card-body {
          padding: 16px 20px;
          flex: 1;

          .notice-title {
            font-size: 16px;
            font-weight: 600;
            color: #333;
            margin: 0 0 10px;
            line-height: 1.4;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }

          .notice-summary {
            font-size: 14px;
            color: #606266;
            margin: 0;
            line-height: 1.6;
            display: -webkit-box;
            -webkit-line-clamp: 3;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }
        }

        .card-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 20px;
          border-top: 1px solid #f0f2f5;

          .notice-author {
            display: flex;
            align-items: center;
            gap: 8px;

            .author-avatar {
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color: #fff;
            }

            .author-name {
              font-size: 13px;
              color: #606266;
            }
          }

          .notice-action {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 13px;
            color: #909399;
            transition: color 0.3s;
          }
        }
      }
    }

    .pagination-wrapper {
      display: flex;
      justify-content: center;
      margin-top: 32px;
    }
  }
}

@media (max-width: 768px) {
  .user-notice-container {
    .notice-tabs {
      overflow-x: auto;
      padding: 8px;

      .tab-item {
        padding: 8px 14px;
        white-space: nowrap;
      }
    }

    .notice-list-section {
      .notice-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>

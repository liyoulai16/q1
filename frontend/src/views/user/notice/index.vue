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
import {
  Search,
  Refresh,
  Clock,
  User,
  ArrowRight
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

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
  total: 15
})

const tabs = computed(() => [
  { name: '全部公告', value: 'all', count: 15, type: '' },
  { name: '通知', value: 'notice', count: 8, type: 'primary' },
  { name: '公告', value: 'announcement', count: 5, type: 'success' },
  { name: '新闻', value: 'news', count: 2, type: 'warning' }
])

const allNotices = ref([
  {
    id: 1,
    title: '系统升级通知',
    content: '尊敬的用户：为了提升系统性能和用户体验，我们计划于2024年5月1日凌晨2:00-4:00进行系统升级维护。在此期间，系统将暂停服务，请您提前做好相关工作安排，避免影响您的正常使用。',
    author: '系统管理员',
    type: 1,
    status: 1,
    publishTime: new Date().toISOString(),
    createTime: new Date().toISOString()
  },
  {
    id: 2,
    title: '关于加强网络安全的公告',
    content: '各位同事：近期发现部分用户存在弱密码、共享账号等安全隐患，为保障系统安全，现做出以下规定：1. 所有用户必须在一周内修改密码，密码长度不少于8位，包含大小写字母和数字；2. 禁止多人共享同一账号；3. 连续5次登录失败将锁定账号30分钟。',
    author: '安全管理部',
    type: 2,
    status: 1,
    publishTime: dayjs().subtract(1, 'day').toISOString(),
    createTime: dayjs().subtract(1, 'day').toISOString()
  },
  {
    id: 3,
    title: '新员工入职培训安排',
    content: '各位新入职员工：欢迎加入我们的团队！为帮助大家尽快熟悉公司环境和工作流程，现将入职培训安排如下：培训时间：2024年5月10日 上午9:00-12:00；培训地点：会议室A。',
    author: '人力资源部',
    type: 1,
    status: 1,
    publishTime: dayjs().subtract(2, 'day').toISOString(),
    createTime: dayjs().subtract(2, 'day').toISOString()
  },
  {
    id: 4,
    title: '2024年第二季度工作计划发布',
    content: '各位同事：公司2024年第二季度工作计划已发布，请各位同事及时查看并落实相关工作。重点工作包括：产品迭代、客户服务优化、团队建设等。',
    author: '总经理办公室',
    type: 2,
    status: 1,
    publishTime: dayjs().subtract(3, 'day').toISOString(),
    createTime: dayjs().subtract(3, 'day').toISOString()
  },
  {
    id: 5,
    title: '公司年会活动通知',
    content: '各位同事：2024年公司年会将于5月20日在XX大酒店举行，请各位同事提前做好准备。活动安排：14:00-16:00 年度总结大会；18:00-21:00 晚宴及抽奖环节。',
    author: '行政部',
    type: 1,
    status: 1,
    publishTime: dayjs().subtract(4, 'day').toISOString(),
    createTime: dayjs().subtract(4, 'day').toISOString()
  },
  {
    id: 6,
    title: '行业新闻：数字化转型趋势分析',
    content: '随着科技的不断发展，数字化转型已成为企业发展的必然趋势。本文将分析当前数字化转型的主要趋势，包括人工智能应用、云计算普及、数据安全等方面。',
    author: '市场部',
    type: 3,
    status: 1,
    publishTime: dayjs().subtract(5, 'day').toISOString(),
    createTime: dayjs().subtract(5, 'day').toISOString()
  },
  {
    id: 7,
    title: '办公系统使用培训',
    content: '为帮助大家更好地使用智能办公系统，IT部门将于本周四下午15:00-16:30举办系统使用培训。培训内容包括：文档管理、公告发布、审批流程等。请需要参加的同事提前报名。',
    author: 'IT部门',
    type: 1,
    status: 1,
    publishTime: dayjs().subtract(6, 'day').toISOString(),
    createTime: dayjs().subtract(6, 'day').toISOString()
  },
  {
    id: 8,
    title: '关于端午节放假安排的通知',
    content: '根据国家法定节假日安排，2024年端午节放假时间为6月10日（星期一），共1天。请各位同事提前安排好工作，确保各项工作正常进行。放假期间如有紧急事务，请联系值班人员。',
    author: '行政部',
    type: 2,
    status: 1,
    publishTime: dayjs().subtract(7, 'day').toISOString(),
    createTime: dayjs().subtract(7, 'day').toISOString()
  }
])

const noticeList = ref([])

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

const filterNotices = () => {
  let filtered = [...allNotices.value]

  if (activeTab.value !== 'all') {
    const typeMap = {
      'notice': 1,
      'announcement': 2,
      'news': 3
    }
    filtered = filtered.filter(n => n.type === typeMap[activeTab.value])
  }

  if (searchForm.keyword) {
    const keyword = searchForm.keyword.toLowerCase()
    filtered = filtered.filter(n =>
      n.title.toLowerCase().includes(keyword) ||
      n.content.toLowerCase().includes(keyword)
    )
  }

  if (searchForm.type !== null) {
    filtered = filtered.filter(n => n.type === searchForm.type)
  }

  pagination.total = filtered.length

  const startIndex = (pagination.currentPage - 1) * pagination.pageSize
  const endIndex = startIndex + pagination.pageSize
  noticeList.value = filtered.slice(startIndex, endIndex)
}

const handleTabChange = (tabValue) => {
  activeTab.value = tabValue
  pagination.currentPage = 1
  filterNotices()
}

const handleSearch = () => {
  pagination.currentPage = 1
  filterNotices()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.type = null
  pagination.currentPage = 1
  filterNotices()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.currentPage = 1
  filterNotices()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  filterNotices()
}

const handleViewDetail = (notice) => {
  if (notice.id) {
    router.push(`/user/notice/${notice.id}`)
  }
}

onMounted(() => {
  filterNotices()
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

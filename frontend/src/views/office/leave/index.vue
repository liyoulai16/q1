<template>
  <div class="leave-management-container">
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户ID">
          <el-input
            v-model.number="searchForm.userId"
            placeholder="请输入用户ID"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="请假类型">
          <el-select
            v-model="searchForm.type"
            placeholder="请选择类型"
            clearable
            style="width: 120px"
          >
            <el-option label="事假" :value="1" />
            <el-option label="病假" :value="2" />
            <el-option label="年假" :value="3" />
            <el-option label="婚假" :value="4" />
            <el-option label="产假" :value="5" />
            <el-option label="丧假" :value="6" />
            <el-option label="其他" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已撤销" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :clearable="true"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="stats-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">请假统计</span>
          <div class="date-selector">
            <el-date-picker
              v-model="statsDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              :clearable="true"
              @change="fetchStatistics"
            />
          </div>
        </div>
      </template>

      <div class="stats-content" v-loading="statsLoading">
        <el-row :gutter="24">
          <el-col :xs="12" :sm="6" :md="6" :lg="6">
            <div class="stat-item total">
              <div class="stat-icon"><el-icon :size="24"><Document /></el-icon></div>
              <div class="stat-text">
                <span class="stat-value">{{ statistics?.totalCount || 0 }}</span>
                <span class="stat-label">总申请数</span>
              </div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6" :md="6" :lg="6">
            <div class="stat-item pending">
              <div class="stat-icon"><el-icon :size="24"><Clock /></el-icon></div>
              <div class="stat-text">
                <span class="stat-value">{{ statistics?.pendingCount || 0 }}</span>
                <span class="stat-label">待审批</span>
              </div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6" :md="6" :lg="6">
            <div class="stat-item approved">
              <div class="stat-icon"><el-icon :size="24"><CircleCheck /></el-icon></div>
              <div class="stat-text">
                <span class="stat-value">{{ formatDays(statistics?.totalDays) }}</span>
                <span class="stat-label">已批天数</span>
              </div>
            </div>
          </el-col>
          <el-col :xs="12" :sm="6" :md="6" :lg="6">
            <div class="stat-item rejected">
              <div class="stat-icon"><el-icon :size="24"><CircleClose /></el-icon></div>
              <div class="stat-text">
                <span class="stat-value">{{ statistics?.rejectedCount || 0 }}</span>
                <span class="stat-label">已拒绝</span>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="statistics?.typeDays && Object.keys(statistics.typeDays).length > 0" class="type-stats">
          <h4 class="type-stats-title">按类型统计</h4>
          <div class="type-stats-list">
            <div
              v-for="(days, type) in statistics.typeDays"
              :key="type"
              class="type-stat-item"
            >
              <el-tag :type="getTypeTagType(Number(type))" effect="light" size="large">
                {{ getTypeText(Number(type)) }}
              </el-tag>
              <span class="type-days">{{ formatDays(days) }} 天</span>
              <span class="type-count">({{ statistics.typeCount?.[type] || 0 }} 次)</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">{{ isRecycleMode ? '回收站' : '请假列表' }}</span>
          <div class="header-buttons">
            <el-button
              :type="isRecycleMode ? 'danger' : 'default'"
              :icon="Delete"
              @click="toggleRecycleMode"
            >
              回收站
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="leaveList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="userId" label="用户ID" width="100" align="center" />
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" effect="light" size="small">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="80" align="center">
          <template #default="scope">
            {{ scope.row.days }}天
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" effect="dark" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" min-width="120">
          <template #default="scope">
            <el-tooltip :content="scope.row.reason" placement="top" effect="dark">
              <span>{{ truncateText(scope.row.reason, 15) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="approveComment" label="审批意见" min-width="120">
          <template #default="scope">
            <div v-if="scope.row.approveComment" class="comment-cell">
              <el-tooltip :content="scope.row.approveComment" placement="top" effect="dark">
                <span class="comment-text">{{ truncateText(scope.row.approveComment, 15) }}</span>
              </el-tooltip>
            </div>
            <span v-else class="text-muted">--</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right" align="center">
          <template #default="scope">
            <div class="action-buttons">
              <el-button
                type="primary"
                size="small"
                @click="handleView(scope.row)"
              >
                详情
              </el-button>
              <template v-if="!isRecycleMode">
                <el-button
                  v-if="scope.row.status === 0"
                  type="success"
                  size="small"
                  @click="handleApprove(scope.row)"
                >
                  审批
                </el-button>
                <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
              </template>
              <template v-else>
                <el-button type="success" size="small" @click="handleRestore(scope.row)">恢复</el-button>
                <el-button type="danger" size="small" @click="handlePermanentDelete(scope.row)">永久删除</el-button>
              </template>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="approveDialogVisible"
      title="审批请假"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="approveFormRef"
        :model="approveForm"
        :rules="approveRules"
        label-width="80px"
      >
        <el-form-item label="请假信息">
          <div class="leave-info">
            <span>用户ID: {{ currentLeave.userId }}</span>
            <span class="divider">|</span>
            <span>类型: {{ getTypeText(currentLeave.type) }}</span>
            <span class="divider">|</span>
            <span>{{ currentLeave.days }}天</span>
          </div>
        </el-form-item>
        <el-form-item label="审批结果" prop="status">
          <el-radio-group v-model="approveForm.status">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" prop="approveComment">
          <el-input
            v-model="approveForm.approveComment"
            type="textarea"
            :rows="4"
            placeholder="请输入审批意见（最多1000字）"
            :maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="approveLoading" @click="handleSubmitApprove">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="请假详情"
      width="650px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="leave-detail" v-if="currentLeave.id">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="请假ID">{{ currentLeave.id }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentLeave.userId }}</el-descriptions-item>
          <el-descriptions-item label="请假类型">
            <el-tag :type="getTypeTagType(currentLeave.type)" effect="light">
              {{ getTypeText(currentLeave.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审批状态">
            <el-tag :type="getStatusTagType(currentLeave.status)" effect="dark">
              {{ getStatusText(currentLeave.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDateTime(currentLeave.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDateTime(currentLeave.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="请假天数" :span="2">{{ currentLeave.days }} 天</el-descriptions-item>
          <el-descriptions-item label="请假原因" :span="2">
            {{ currentLeave.reason || '--' }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentLeave.approveComment || currentLeave.approveTime" class="comment-section">
          <h4 class="comment-title">审批信息</h4>
          <div class="comment-content">
            <p v-if="currentLeave.approveComment">{{ currentLeave.approveComment }}</p>
            <div class="comment-meta">
              <span v-if="currentLeave.approveTime">
                审批时间：{{ formatDateTime(currentLeave.approveTime) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Delete,
  Document,
  Clock,
  CircleCheck,
  CircleClose
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  getLeaves,
  getLeaveById,
  approveLeave,
  deleteLeave,
  deleteLeaves,
  getDeletedLeaves,
  restoreLeave,
  restoreLeaves,
  permanentDeleteLeave,
  permanentDeleteLeaves,
  getLeaveStatistics
} from '@/api/adminLeave'

const loading = ref(false)
const statsLoading = ref(false)
const approveLoading = ref(false)
const approveDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const approveFormRef = ref(null)
const selectedIds = ref([])
const currentLeave = ref({})
const isRecycleMode = ref(false)
const dateRange = ref([])
const statsDateRange = ref([])

const searchForm = reactive({
  userId: null,
  type: null,
  status: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const leaveList = ref([])
const statistics = ref({})

const approveForm = reactive({
  status: 1,
  approveComment: ''
})

const approveRules = {
  status: [
    { required: true, message: '请选择审批结果', trigger: 'change' }
  ]
}

const getTypeText = (type) => {
  const typeMap = {
    1: '事假',
    2: '病假',
    3: '年假',
    4: '婚假',
    5: '产假',
    6: '丧假',
    7: '其他'
  }
  return typeMap[type] || '未知'
}

const getTypeTagType = (type) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'primary',
    4: 'success',
    5: 'info',
    6: 'info',
    7: ''
  }
  return typeMap[type] || ''
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待审批',
    1: '已通过',
    2: '已拒绝',
    3: '已撤销'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
}

const truncateText = (text, maxLength) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

const formatDays = (days) => {
  if (days === undefined || days === null) return '0.0'
  return Number(days).toFixed(1)
}

const toggleRecycleMode = () => {
  isRecycleMode.value = !isRecycleMode.value
  pagination.currentPage = 1
  fetchLeaves()
}

const fetchLeaves = async () => {
  loading.value = true
  try {
    const params = {
      userId: searchForm.userId || undefined,
      type: searchForm.type,
      status: searchForm.status,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const res = isRecycleMode.value
      ? await getDeletedLeaves(params)
      : await getLeaves(params)
    if (res.code === 200) {
      leaveList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取请假列表失败')
    }
  } catch (error) {
    console.error('获取请假列表失败', error)
    ElMessage.error('获取请假列表失败')
  } finally {
    loading.value = false
  }
}

const fetchStatistics = async () => {
  statsLoading.value = true
  try {
    let startDate = null
    let endDate = null
    
    if (statsDateRange.value && statsDateRange.value.length === 2) {
      startDate = statsDateRange.value[0]
      endDate = statsDateRange.value[1]
    }
    
    const res = await getLeaveStatistics(startDate, endDate)
    if (res.code === 200) {
      statistics.value = res.data || {}
    }
  } catch (error) {
    console.error('获取请假统计失败', error)
  } finally {
    statsLoading.value = false
  }
}

const handleSearch = () => {
  pagination.currentPage = 1
  fetchLeaves()
}

const handleReset = () => {
  searchForm.userId = null
  searchForm.type = null
  searchForm.status = null
  dateRange.value = []
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchLeaves()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchLeaves()
}

const handleView = async (row) => {
  try {
    const res = await getLeaveById(row.id)
    if (res.code === 200) {
      currentLeave.value = res.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(res.message || '获取详情失败')
    }
  } catch (error) {
    console.error('获取请假详情失败', error)
    ElMessage.error('获取详情失败')
  }
}

const handleApprove = (row) => {
  currentLeave.value = row
  approveForm.status = 1
  approveForm.approveComment = ''
  approveDialogVisible.value = true
}

const handleSubmitApprove = async () => {
  if (!approveFormRef.value) return

  await approveFormRef.value.validate(async (valid) => {
    if (valid) {
      approveLoading.value = true
      try {
        const res = await approveLeave(currentLeave.value.id, {
          status: approveForm.status,
          approveComment: approveForm.approveComment
        })
        if (res.code === 200) {
          ElMessage.success('审批成功')
          approveDialogVisible.value = false
          fetchLeaves()
          fetchStatistics()
        } else {
          ElMessage.error(res.message || '审批失败')
        }
      } catch (error) {
        console.error('审批请假失败', error)
        ElMessage.error('审批失败')
      } finally {
        approveLoading.value = false
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除该请假申请吗？删除后可在回收站恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteLeave(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchLeaves()
      fetchStatistics()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除请假失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleRestore = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要恢复该请假申请吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await restoreLeave(row.id)
    if (res.code === 200) {
      ElMessage.success('恢复成功')
      fetchLeaves()
    } else {
      ElMessage.error(res.message || '恢复失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复请假失败', error)
      ElMessage.error('恢复失败')
    }
  }
}

const handlePermanentDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要永久删除该请假申请吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await permanentDeleteLeave(row.id)
    if (res.code === 200) {
      ElMessage.success('永久删除成功')
      fetchLeaves()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('永久删除请假失败', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchLeaves()
  fetchStatistics()
})
</script>

<style lang="scss" scoped>
.leave-management-container {
  .search-card {
    border-radius: 12px;
    border: none;
    margin-bottom: 24px;

    :deep(.el-card__body) {
      padding: 20px 24px;
    }

    .search-form {
      :deep(.el-form-item) {
        margin-bottom: 0;
        margin-right: 20px;
      }
    }
  }

  .stats-card {
    border-radius: 12px;
    border: none;
    margin-bottom: 24px;

    :deep(.el-card__header) {
      padding: 20px 24px;
      border-bottom: 1px solid #f0f2f5;
    }

    :deep(.el-card__body) {
      padding: 24px;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .card-title {
        font-size: 18px;
        font-weight: 600;
        color: #333;
      }
    }

    .stats-content {
      .stat-item {
        background: #f5f7fa;
        border-radius: 12px;
        padding: 20px;
        display: flex;
        align-items: center;
        gap: 16px;
        transition: all 0.3s;

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        .stat-icon {
          width: 48px;
          height: 48px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }

        .stat-text {
          display: flex;
          flex-direction: column;

          .stat-value {
            font-size: 24px;
            font-weight: 700;
            color: #333;
            line-height: 1.2;
          }

          .stat-label {
            font-size: 13px;
            color: #909399;
            margin-top: 4px;
          }
        }

        &.total {
          .stat-icon {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
          }
        }

        &.pending {
          .stat-icon {
            background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
            color: #fff;
          }
        }

        &.approved {
          .stat-icon {
            background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
            color: #fff;
          }
        }

        &.rejected {
          .stat-icon {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: #fff;
          }
        }
      }

      .type-stats {
        margin-top: 24px;
        padding-top: 20px;
        border-top: 1px solid #f0f2f5;

        .type-stats-title {
          font-size: 16px;
          font-weight: 600;
          color: #333;
          margin: 0 0 16px;
        }

        .type-stats-list {
          display: flex;
          flex-wrap: wrap;
          gap: 16px;

          .type-stat-item {
            display: flex;
            align-items: center;
            gap: 8px;
            background: #fff;
            padding: 12px 16px;
            border-radius: 8px;
            border: 1px solid #e4e7ed;

            .type-days {
              font-size: 15px;
              font-weight: 600;
              color: #333;
            }

            .type-count {
              font-size: 12px;
              color: #909399;
            }
          }
        }
      }
    }
  }

  .table-card {
    border-radius: 12px;
    border: none;

    :deep(.el-card__header) {
      padding: 20px 24px;
      border-bottom: 1px solid #f0f2f5;
    }

    :deep(.el-card__body) {
      padding: 24px;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .card-title {
        font-size: 18px;
        font-weight: 600;
        color: #333;
      }

      .header-buttons {
        display: flex;
        gap: 10px;
      }
    }

    .pagination-wrapper {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
    }

    .text-muted {
      color: #c0c4cc;
    }

    .comment-cell {
      display: flex;
      align-items: center;
      gap: 8px;

      .comment-text {
        color: #606266;
        cursor: help;
      }
    }

    .action-buttons {
      display: flex;
      justify-content: center;
      gap: 6px;
      flex-wrap: nowrap;

      .el-button {
        padding: 7px 10px;
        font-size: 12px;
      }
    }

    :deep(.el-table) {
      border-radius: 8px;
      overflow: hidden;

      th {
        background-color: #f5f7fa !important;
        font-weight: 600;
      }

      td, th {
        padding: 14px 16px;
      }
    }
  }

  .leave-info {
    font-size: 14px;
    color: #606266;

    .divider {
      margin: 0 8px;
      color: #dcdfe6;
    }
  }

  .leave-detail {
    .comment-section {
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px solid #f0f2f5;

      .comment-title {
        font-size: 16px;
        font-weight: 600;
        color: #333;
        margin: 0 0 12px;
      }

      .comment-content {
        background: #f5f7fa;
        border-radius: 8px;
        padding: 16px;

        p {
          margin: 0;
          font-size: 14px;
          color: #333;
          line-height: 1.6;
          white-space: pre-wrap;
        }

        .comment-meta {
          margin-top: 12px;
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .leave-management-container {
    .search-card {
      .search-form {
        :deep(.el-form-item) {
          margin-right: 0;
          margin-bottom: 16px;
          width: 100%;
        }
      }
    }

    .stats-card {
      .stats-content {
        .stat-item {
          margin-bottom: 16px;
        }

        .type-stats {
          .type-stats-list {
            flex-direction: column;
          }
        }
      }
    }
  }
}
</style>

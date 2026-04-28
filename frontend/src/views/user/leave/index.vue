<template>
  <div class="user-leave-container">
    <div class="apply-section">
      <el-card shadow="never" class="apply-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">请假申请</span>
          </div>
        </template>

        <div class="apply-content" v-loading="applyLoading">
          <el-form
            ref="leaveFormRef"
            :model="leaveForm"
            :rules="leaveRules"
            label-width="100px"
            class="leave-form"
          >
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="请假类型" prop="type">
                  <el-select
                    v-model="leaveForm.type"
                    placeholder="请选择请假类型"
                    style="width: 100%"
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
              </el-col>
              <el-col :span="12">
                <el-form-item label="请假天数">
                  <el-input
                    v-model="leaveDays"
                    placeholder="自动计算"
                    disabled
                    prefix-icon="Calendar"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="开始时间" prop="startTime">
                  <el-date-picker
                    v-model="leaveForm.startTime"
                    type="datetime"
                    placeholder="选择开始时间"
                    format="YYYY-MM-DD HH:mm"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    :clearable="false"
                    :disabled-date="disabledStartDate"
                    style="width: 100%"
                    @change="calculateDays"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="结束时间" prop="endTime">
                  <el-date-picker
                    v-model="leaveForm.endTime"
                    type="datetime"
                    placeholder="选择结束时间"
                    format="YYYY-MM-DD HH:mm"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    :clearable="false"
                    :disabled-date="disabledEndDate"
                    style="width: 100%"
                    @change="calculateDays"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="请假原因" prop="reason">
              <el-input
                v-model="leaveForm.reason"
                type="textarea"
                :rows="4"
                placeholder="请输入请假原因（最多1000字）"
                :maxlength="1000"
                show-word-limit
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="submitLoading" size="large" @click="handleSubmit">
                提交申请
              </el-button>
              <el-button size="large" @click="resetForm">
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>
    </div>

    <div class="stats-section">
      <el-row :gutter="24">
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics?.totalCount || 0 }}</span>
              <span class="stat-label">总申请</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card approved">
            <div class="stat-icon">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ formatDays(statistics?.totalDays) }}</span>
              <span class="stat-label">已批天数</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card pending">
            <div class="stat-icon">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ getTypeCount(3) }}</span>
              <span class="stat-label">年假已用</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card sick">
            <div class="stat-icon">
              <el-icon :size="28"><FirstAidKit /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ getTypeCount(2) }}</span>
              <span class="stat-label">病假已用</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="record-section">
      <el-card shadow="hover" class="record-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">请假记录</span>
            <div class="filter-section">
              <el-select
                v-model="filterForm.type"
                placeholder="请假类型"
                clearable
                style="width: 120px"
                @change="handleFilterChange"
              >
                <el-option label="事假" :value="1" />
                <el-option label="病假" :value="2" />
                <el-option label="年假" :value="3" />
                <el-option label="其他" :value="7" />
              </el-select>
              <el-select
                v-model="filterForm.status"
                placeholder="审批状态"
                clearable
                style="width: 120px"
                @change="handleFilterChange"
              >
                <el-option label="待审批" :value="0" />
                <el-option label="已通过" :value="1" />
                <el-option label="已拒绝" :value="2" />
                <el-option label="已撤销" :value="3" />
              </el-select>
              <el-date-picker
                v-model="selectedMonth"
                type="month"
                placeholder="选择月份"
                format="YYYY年MM月"
                value-format="YYYY-MM"
                :clearable="false"
                style="width: 160px"
                @change="handleMonthChange"
              />
            </div>
          </div>
        </template>

        <div class="record-table" v-loading="recordLoading">
          <el-table
            :data="leaveList"
            :empty-text="暂无请假记录"
            style="width: 100%"
          >
            <el-table-column prop="type" label="请假类型" width="100" align="center">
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
            <el-table-column prop="status" label="审批状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)" effect="dark" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reason" label="请假原因" min-width="150">
              <template #default="scope">
                <el-tooltip :content="scope.row.reason" placement="top" effect="dark">
                  <span>{{ truncateText(scope.row.reason, 20) }}</span>
                </el-tooltip>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right" align="center">
              <template #default="scope">
                <div class="action-buttons">
                  <el-button
                    type="primary"
                    size="small"
                    @click="handleView(scope.row)"
                  >
                    详情
                  </el-button>
                  <el-button
                    v-if="scope.row.status === 0"
                    type="warning"
                    size="small"
                    @click="handleCancel(scope.row)"
                  >
                    撤销
                  </el-button>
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

          <div v-if="leaveList.length === 0" class="empty-record">
            <el-empty description="暂无请假记录" :image-size="80" />
          </div>
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      title="请假详情"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="leave-detail" v-if="currentLeave.id">
        <el-descriptions :column="2" border>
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
  Document,
  CircleCheck,
  Clock,
  FirstAidKit,
  Calendar
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  createLeave,
  getLeaveList,
  getLeaveStatistics,
  cancelLeave,
  getLeaveById
} from '@/api/leave'

const applyLoading = ref(false)
const submitLoading = ref(false)
const recordLoading = ref(false)
const leaveFormRef = ref(null)
const detailDialogVisible = ref(false)
const currentLeave = ref({})

const leaveForm = reactive({
  type: null,
  startTime: null,
  endTime: null,
  reason: ''
})

const leaveDays = ref('0.0')

const filterForm = reactive({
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
const selectedMonth = ref(dayjs().format('YYYY-MM'))

const leaveRules = {
  type: [
    { required: true, message: '请选择请假类型', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入请假原因', trigger: 'blur' },
    { max: 1000, message: '请假原因不能超过1000个字符', trigger: 'blur' }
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

const getTypeCount = (type) => {
  if (!statistics.value || !statistics.value.typeDays) return '0.0'
  const days = statistics.value.typeDays[type]
  return days ? Number(days).toFixed(1) : '0.0'
}

const disabledStartDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const disabledEndDate = (time) => {
  if (leaveForm.startTime) {
    return time.getTime() < new Date(leaveForm.startTime).getTime() - 8.64e7
  }
  return time.getTime() < Date.now() - 8.64e7
}

const calculateDays = () => {
  if (leaveForm.startTime && leaveForm.endTime) {
    const start = dayjs(leaveForm.startTime)
    const end = dayjs(leaveForm.endTime)
    const hours = end.diff(start, 'hour')
    if (hours > 0) {
      const days = (hours / 24).toFixed(1)
      leaveDays.value = days
    } else {
      leaveDays.value = '0.0'
    }
  } else {
    leaveDays.value = '0.0'
  }
}

const resetForm = () => {
  if (leaveFormRef.value) {
    leaveFormRef.value.resetFields()
  }
  leaveDays.value = '0.0'
}

const fetchLeaves = async () => {
  recordLoading.value = true
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      type: filterForm.type || undefined,
      status: filterForm.status || undefined
    }
    
    if (selectedMonth.value) {
      const monthDate = dayjs(selectedMonth.value)
      params.startDate = monthDate.startOf('month').format('YYYY-MM-DD')
      params.endDate = monthDate.endOf('month').format('YYYY-MM-DD')
    }
    
    const res = await getLeaveList(params)
    if (res.code === 200) {
      leaveList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取请假记录失败')
    }
  } catch (error) {
    console.error('获取请假记录失败', error)
    ElMessage.error('获取请假记录失败')
  } finally {
    recordLoading.value = false
  }
}

const fetchStatistics = async () => {
  try {
    const monthDate = selectedMonth.value + '-01'
    const res = await getLeaveStatistics(monthDate)
    if (res.code === 200) {
      statistics.value = res.data || {}
    }
  } catch (error) {
    console.error('获取请假统计失败', error)
  }
}

const handleSubmit = async () => {
  if (!leaveFormRef.value) return

  await leaveFormRef.value.validate(async (valid) => {
    if (valid) {
      if (parseFloat(leaveDays.value) <= 0) {
        ElMessage.warning('结束时间必须晚于开始时间')
        return
      }

      const now = dayjs()
      const start = dayjs(leaveForm.startTime)
      
      if (start.isBefore(now)) {
        ElMessage.warning('开始时间不能早于当前时间')
        return
      }

      try {
        await ElMessageBox.confirm('确定要提交请假申请吗？', '提交确认', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        })
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
        }
        return
      }

      submitLoading.value = true
      try {
        const submitData = {
          type: leaveForm.type,
          startTime: leaveForm.startTime,
          endTime: leaveForm.endTime,
          reason: leaveForm.reason
        }
        
        const res = await createLeave(submitData)
        if (res.code === 200) {
          ElMessage.success('请假申请提交成功！')
          resetForm()
          fetchLeaves()
          fetchStatistics()
        } else {
          ElMessage.error(res.message || '提交失败')
        }
      } catch (error) {
        console.error('提交请假申请失败', error)
        ElMessage.error('提交失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要撤销该请假申请吗？`, '撤销确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
    return
  }

  try {
    const res = await cancelLeave(row.id)
    if (res.code === 200) {
      ElMessage.success('撤销成功')
      fetchLeaves()
      fetchStatistics()
    } else {
      ElMessage.error(res.message || '撤销失败')
    }
  } catch (error) {
    console.error('撤销请假申请失败', error)
    ElMessage.error('撤销失败')
  }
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

const handleFilterChange = () => {
  pagination.currentPage = 1
  fetchLeaves()
}

const handleMonthChange = () => {
  pagination.currentPage = 1
  fetchLeaves()
  fetchStatistics()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchLeaves()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchLeaves()
}

onMounted(() => {
  fetchLeaves()
  fetchStatistics()
})
</script>

<style lang="scss" scoped>
.user-leave-container {
  .apply-section {
    margin-bottom: 24px;

    .apply-card {
      border-radius: 16px;
      border: none;

      :deep(.el-card__header) {
        padding: 20px 32px;
        border-bottom: 1px solid #f0f2f5;
      }

      :deep(.el-card__body) {
        padding: 32px;
      }

      .card-header {
        .card-title {
          font-size: 18px;
          font-weight: 600;
          color: #333;
        }
      }

      .leave-form {
        max-width: 800px;
        margin: 0 auto;
      }
    }
  }

  .stats-section {
    margin-bottom: 24px;

    .stat-card {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 16px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
      transition: all 0.3s;
      cursor: pointer;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
      }

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .stat-info {
        display: flex;
        flex-direction: column;

        .stat-value {
          font-size: 28px;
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

      &.approved {
        .stat-icon {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
          color: #fff;
        }
      }

      &.pending {
        .stat-icon {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
          color: #fff;
        }
      }

      &.sick {
        .stat-icon {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
          color: #fff;
        }
      }
    }
  }

  .record-section {
    .record-card {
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
        flex-wrap: wrap;
        gap: 16px;

        .card-title {
          font-size: 16px;
          font-weight: 600;
          color: #333;
        }

        .filter-section {
          display: flex;
          gap: 12px;
        }
      }

      .record-table {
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

        .text-muted {
          color: #c0c4cc;
        }

        .empty-record {
          padding: 20px 0;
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
      }

      .pagination-wrapper {
        display: flex;
        justify-content: flex-end;
        margin-top: 20px;
      }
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
  .user-leave-container {
    .apply-section {
      .apply-card {
        :deep(.el-card__header) {
          padding: 16px 20px;
        }

        :deep(.el-card__body) {
          padding: 20px;
        }
      }
    }

    .stats-section {
      .stat-card {
        margin-bottom: 16px;
      }
    }

    .record-section {
      .record-card {
        .card-header {
          .filter-section {
            flex-wrap: wrap;
          }
        }
      }
    }
  }
}
</style>

<template>
  <div class="attendance-management-container">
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
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="未签到" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="迟到" :value="2" />
            <el-option label="早退" :value="3" />
            <el-option label="缺勤" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">{{ isRecycleMode ? '回收站' : '考勤列表' }}</span>
          <div class="header-buttons">
            <el-button
              :type="isRecycleMode ? 'danger' : 'default'"
              :icon="Delete"
              @click="toggleRecycleMode"
            >
              回收站
            </el-button>
            <el-button
              v-if="!isRecycleMode"
              type="primary"
              :icon="Plus"
              @click="handleAdd"
            >
              新增考勤
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="attendanceList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="userId" label="用户ID" width="100" align="center" />
        <el-table-column prop="date" label="日期" width="130">
          <template #default="scope">
            {{ formatDate(scope.row.date) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkInTime" label="上班时间" width="110" align="center">
          <template #default="scope">
            <span :class="{ 'text-muted': !scope.row.checkInTime }">
              {{ scope.row.checkInTime ? formatTime(scope.row.checkInTime) : '--:--' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="checkOutTime" label="下班时间" width="110" align="center">
          <template #default="scope">
            <span :class="{ 'text-muted': !scope.row.checkOutTime }">
              {{ scope.row.checkOutTime ? formatTime(scope.row.checkOutTime) : '--:--' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" effect="dark" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="adminComment" label="批注" min-width="150">
          <template #default="scope">
            <div v-if="scope.row.adminComment" class="comment-cell">
              <el-tooltip :content="scope.row.adminComment" placement="top" effect="dark">
                <span class="comment-text">{{ truncateText(scope.row.adminComment, 20) }}</span>
              </el-tooltip>
              <el-tag v-if="scope.row.commentTime" type="info" size="small" class="comment-time-tag">
                已批注
              </el-tag>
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
                  type="success"
                  size="small"
                  @click="handleComment(scope.row)"
                >
                  批注
                </el-button>
                <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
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
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="attendanceFormRef"
        :model="attendanceForm"
        :rules="attendanceRules"
        label-width="100px"
        class="attendance-form"
      >
        <el-form-item label="用户ID" prop="userId">
          <el-input
            v-model.number="attendanceForm.userId"
            placeholder="请输入用户ID"
            clearable
          />
        </el-form-item>
        <el-form-item label="考勤日期" prop="date">
          <el-date-picker
            v-model="attendanceForm.date"
            type="date"
            placeholder="选择考勤日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="上班时间">
              <el-time-picker
                v-model="attendanceForm.checkInTime"
                placeholder="选择上班时间"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下班时间">
              <el-time-picker
                v-model="attendanceForm.checkOutTime"
                placeholder="选择下班时间"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="考勤状态" prop="status">
          <el-select v-model="attendanceForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="未签到" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="迟到" :value="2" />
            <el-option label="早退" :value="3" />
            <el-option label="缺勤" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="签到位置">
          <el-input
            v-model="attendanceForm.location"
            placeholder="请输入签到位置"
            clearable
          />
        </el-form-item>
        <el-form-item label="用户备注">
          <el-input
            v-model="attendanceForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="commentDialogVisible"
      title="添加批注"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="commentFormRef"
        :model="commentForm"
        :rules="commentRules"
        label-width="80px"
      >
        <el-form-item label="考勤信息">
          <div class="attendance-info">
            <span>用户ID: {{ currentAttendance.userId }}</span>
            <span class="divider">|</span>
            <span>日期: {{ formatDate(currentAttendance.date) }}</span>
          </div>
        </el-form-item>
        <el-form-item label="批注内容" prop="adminComment">
          <el-input
            v-model="commentForm.adminComment"
            type="textarea"
            :rows="5"
            placeholder="请输入批注内容（最多1000字）"
            :maxlength="1000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="commentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="commentLoading" @click="handleSubmitComment">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="考勤详情"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="attendance-detail" v-if="currentAttendance.id">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="考勤ID">{{ currentAttendance.id }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentAttendance.userId }}</el-descriptions-item>
          <el-descriptions-item label="考勤日期">{{ formatDate(currentAttendance.date) }}</el-descriptions-item>
          <el-descriptions-item label="考勤状态">
            <el-tag :type="getStatusTagType(currentAttendance.status)" effect="dark">
              {{ getStatusText(currentAttendance.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="上班时间">{{ currentAttendance.checkInTime || '--:--' }}</el-descriptions-item>
          <el-descriptions-item label="下班时间">{{ currentAttendance.checkOutTime || '--:--' }}</el-descriptions-item>
          <el-descriptions-item label="签到位置" :span="2">
            {{ currentAttendance.location || '--' }}
          </el-descriptions-item>
          <el-descriptions-item label="用户备注" :span="2">
            {{ currentAttendance.remark || '--' }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentAttendance.adminComment" class="comment-section">
          <h4 class="comment-title">管理员批注</h4>
          <div class="comment-content">
            <p>{{ currentAttendance.adminComment }}</p>
            <div class="comment-meta">
              <span v-if="currentAttendance.commentTime">
                批注时间：{{ formatDateTime(currentAttendance.commentTime) }}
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
  Plus,
  Delete
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  getAttendances,
  createAttendance,
  updateAttendance,
  deleteAttendance,
  addComment,
  getDeletedAttendances,
  restoreAttendance,
  restoreAttendances,
  permanentDeleteAttendance,
  permanentDeleteAttendances,
  deleteAttendances
} from '@/api/adminAttendance'

const loading = ref(false)
const submitLoading = ref(false)
const commentLoading = ref(false)
const dialogVisible = ref(false)
const commentDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const attendanceFormRef = ref(null)
const commentFormRef = ref(null)
const selectedIds = ref([])
const currentEditAttendance = ref(null)
const currentAttendance = ref({})
const isRecycleMode = ref(false)
const dateRange = ref([])

const isEdit = computed(() => currentEditAttendance.value !== null)
const dialogTitle = computed(() => isEdit.value ? '编辑考勤' : '新增考勤')

const searchForm = reactive({
  userId: null,
  status: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const attendanceList = ref([])

const attendanceForm = reactive({
  userId: null,
  date: null,
  checkInTime: null,
  checkOutTime: null,
  status: 0,
  location: '',
  remark: ''
})

const commentForm = reactive({
  adminComment: ''
})

const attendanceRules = {
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' },
    { type: 'number', min: 1, message: '用户ID必须大于0', trigger: 'blur' }
  ],
  date: [
    { required: true, message: '请选择考勤日期', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const commentRules = {
  adminComment: [
    { required: true, message: '请输入批注内容', trigger: 'blur' },
    { max: 1000, message: '批注内容不能超过1000个字符', trigger: 'blur' }
  ]
}

const getStatusText = (status) => {
  const statusMap = {
    0: '未签到',
    1: '正常',
    2: '迟到',
    3: '早退',
    4: '缺勤'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger',
    4: 'info'
  }
  return typeMap[status] || 'info'
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

const formatTime = (time) => {
  if (!time) return '--:--'
  return dayjs(time, 'HH:mm:ss').format('HH:mm')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

const truncateText = (text, maxLength) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

const toggleRecycleMode = () => {
  isRecycleMode.value = !isRecycleMode.value
  pagination.currentPage = 1
  fetchAttendances()
}

const fetchAttendances = async () => {
  loading.value = true
  try {
    const params = {
      userId: searchForm.userId || undefined,
      status: searchForm.status,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    
    const res = isRecycleMode.value
      ? await getDeletedAttendances(params)
      : await getAttendances(params)
    if (res.code === 200) {
      attendanceList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取考勤列表失败')
    }
  } catch (error) {
    console.error('获取考勤列表失败', error)
    ElMessage.error('获取考勤列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.currentPage = 1
  fetchAttendances()
}

const handleReset = () => {
  searchForm.userId = null
  searchForm.status = null
  dateRange.value = []
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchAttendances()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchAttendances()
}

const resetAttendanceForm = () => {
  attendanceForm.userId = null
  attendanceForm.date = null
  attendanceForm.checkInTime = null
  attendanceForm.checkOutTime = null
  attendanceForm.status = 0
  attendanceForm.location = ''
  attendanceForm.remark = ''
  currentEditAttendance.value = null
}

const handleAdd = () => {
  resetAttendanceForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentEditAttendance.value = row
  attendanceForm.userId = row.userId
  attendanceForm.date = row.date ? dayjs(row.date).format('YYYY-MM-DD') : null
  attendanceForm.checkInTime = row.checkInTime
  attendanceForm.checkOutTime = row.checkOutTime
  attendanceForm.status = row.status || 0
  attendanceForm.location = row.location || ''
  attendanceForm.remark = row.remark || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!attendanceFormRef.value) return

  await attendanceFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        let res
        if (isEdit.value) {
          const updateData = {
            userId: attendanceForm.userId,
            date: attendanceForm.date ? dayjs(attendanceForm.date).toDate() : null,
            checkInTime: attendanceForm.checkInTime,
            checkOutTime: attendanceForm.checkOutTime,
            status: attendanceForm.status,
            location: attendanceForm.location,
            remark: attendanceForm.remark
          }
          res = await updateAttendance(currentEditAttendance.value.id, updateData)
        } else {
          const createData = {
            userId: attendanceForm.userId,
            date: attendanceForm.date ? dayjs(attendanceForm.date).toDate() : null,
            checkInTime: attendanceForm.checkInTime,
            checkOutTime: attendanceForm.checkOutTime,
            status: attendanceForm.status,
            location: attendanceForm.location,
            remark: attendanceForm.remark
          }
          res = await createAttendance(createData)
        }

        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchAttendances()
        } else {
          ElMessage.error(res.message || (isEdit.value ? '更新失败' : '创建失败'))
        }
      } catch (error) {
        console.error(isEdit.value ? '更新考勤失败' : '创建考勤失败', error)
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除该考勤记录吗？删除后可在回收站恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteAttendance(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchAttendances()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除考勤失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleRestore = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要恢复该考勤记录吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await restoreAttendance(row.id)
    if (res.code === 200) {
      ElMessage.success('恢复成功')
      fetchAttendances()
    } else {
      ElMessage.error(res.message || '恢复失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复考勤失败', error)
      ElMessage.error('恢复失败')
    }
  }
}

const handlePermanentDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要永久删除该考勤记录吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await permanentDeleteAttendance(row.id)
    if (res.code === 200) {
      ElMessage.success('永久删除成功')
      fetchAttendances()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('永久删除考勤失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleComment = (row) => {
  currentAttendance.value = row
  commentForm.adminComment = row.adminComment || ''
  commentDialogVisible.value = true
}

const handleSubmitComment = async () => {
  if (!commentFormRef.value) return

  await commentFormRef.value.validate(async (valid) => {
    if (valid) {
      commentLoading.value = true
      try {
        const res = await addComment(currentAttendance.value.id, commentForm.adminComment)
        if (res.code === 200) {
          ElMessage.success('批注成功')
          commentDialogVisible.value = false
          fetchAttendances()
        } else {
          ElMessage.error(res.message || '批注失败')
        }
      } catch (error) {
        console.error('添加批注失败', error)
        ElMessage.error('批注失败')
      } finally {
        commentLoading.value = false
      }
    }
  })
}

const handleView = (row) => {
  currentAttendance.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  fetchAttendances()
})
</script>

<style lang="scss" scoped>
.attendance-management-container {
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

      .comment-time-tag {
        flex-shrink: 0;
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
  }

  .attendance-form {
    padding: 10px 0;
  }

  .attendance-info {
    font-size: 14px;
    color: #606266;

    .divider {
      margin: 0 8px;
      color: #dcdfe6;
    }
  }

  .attendance-detail {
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
</style>

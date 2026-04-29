<template>
  <div class="user-task-container">
    <div class="stats-section">
      <el-row :gutter="16">
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon :size="28"><List /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ taskStats.total || 0 }}</span>
              <span class="stat-label">全部任务</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card pending">
            <div class="stat-icon">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ taskStats.pending || 0 }}</span>
              <span class="stat-label">待开始</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card in-progress">
            <div class="stat-icon">
              <el-icon :size="28"><Loading /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ taskStats.inProgress || 0 }}</span>
              <span class="stat-label">进行中</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card completed">
            <div class="stat-icon">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ taskStats.completed || 0 }}</span>
              <span class="stat-label">已完成</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="标题">
          <el-input
            v-model="searchForm.title"
            placeholder="请输入标题"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="项目">
          <el-select
            v-model="searchForm.projectId"
            placeholder="请选择项目"
            clearable
            style="width: 140px"
          >
            <el-option 
              v-for="project in projectList" 
              :key="project.id" 
              :label="project.name" 
              :value="project.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select
            v-model="searchForm.priority"
            placeholder="请选择优先级"
            clearable
            style="width: 100px"
          >
            <el-option label="低" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="高" :value="3" />
            <el-option label="紧急" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 100px"
          >
            <el-option label="待开始" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已暂停" :value="5" />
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
          <span class="card-title">我的任务</span>
          <el-button
            type="primary"
            :icon="Plus"
            @click="handleAdd"
          >
            新建任务
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="taskList"
        style="width: 100%"
      >
        <el-table-column prop="title" label="任务标题" min-width="180">
          <template #default="scope">
            <span
              class="task-title"
              @click="handleView(scope.row)"
            >
              {{ scope.row.title }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="所属项目" width="140">
          <template #default="scope">
            <span>{{ getProjectName(scope.row.projectId) || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="90" align="center">
          <template #default="scope">
            <el-tag :type="getPriorityTagType(scope.row.priority)" effect="dark" size="small">
              {{ getPriorityName(scope.row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" effect="dark" size="small">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="140">
          <template #default="scope">
            <div class="progress-wrapper">
              <el-progress 
                :percentage="scope.row.progress || 0" 
                :stroke-width="8"
                :color="getProgressColor(scope.row.progress)"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="截止时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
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
                type="success"
                size="small"
                @click="handleAdvance(scope.row)"
              >
                推进
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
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
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="taskFormRef"
        :model="taskForm"
        :rules="taskRules"
        label-width="100px"
        class="task-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="taskForm.title"
            placeholder="请输入任务标题"
            clearable
          />
        </el-form-item>
        <el-form-item label="所属项目">
          <el-select v-model="taskForm.projectId" placeholder="请选择所属项目" clearable style="width: 100%">
            <el-option 
              v-for="project in projectList" 
              :key="project.id" 
              :label="project.name" 
              :value="project.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="taskForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入任务描述"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="taskForm.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="高" :value="3" />
                <el-option label="紧急" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止时间">
              <el-date-picker
                v-model="taskForm.endTime"
                type="datetime"
                placeholder="选择截止时间"
                style="width: 100%"
                :disabled-date="disabledDate"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="advanceDialogVisible"
      title="推进任务"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="advanceFormRef"
        :model="advanceForm"
        :rules="advanceRules"
        label-width="100px"
        class="advance-form"
      >
        <el-form-item label="新状态">
          <el-select v-model="advanceForm.newStatus" placeholder="请选择新状态" style="width: 100%">
            <el-option label="待开始" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已暂停" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="进度">
          <el-slider v-model="advanceForm.progress" :max="100" :show-tooltip="true" />
          <span style="margin-left: 10px">{{ advanceForm.progress }}%</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="advanceForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入推进备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="advanceDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleAdvanceSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="任务详情"
      width="800px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="task-detail" v-if="currentTask">
        <el-descriptions :column="3" border size="small">
          <el-descriptions-item label="任务标题">{{ currentTask.title }}</el-descriptions-item>
          <el-descriptions-item label="所属项目">{{ getProjectName(currentTask.projectId) || '无' }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="getPriorityTagType(currentTask.priority)" effect="dark" size="small">
              {{ getPriorityName(currentTask.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentTask.status)" effect="dark" size="small">
              {{ getStatusName(currentTask.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="进度" :span="2">
            <el-progress 
              :percentage="currentTask.progress || 0" 
              :stroke-width="10"
              :color="getProgressColor(currentTask.progress)"
              style="width: 200px"
            />
          </el-descriptions-item>
          <el-descriptions-item label="截止时间">{{ formatTime(currentTask.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ formatTime(currentTask.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="任务描述" :span="3">{{ currentTask.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider>进展记录</el-divider>
        <el-timeline>
          <el-timeline-item
            v-for="(progress, index) in taskProgressList"
            :key="progress.id"
            :timestamp="formatTime(progress.createTime)"
            placement="top"
          >
            <el-card shadow="hover" :body-style="{ padding: '12px' }">
              <h4 style="margin-bottom: 6px; font-size: 14px">
                <el-tag :type="getActionTypeTagType(progress.actionType)" effect="dark" size="small">
                  {{ getActionTypeName(progress.actionType) }}
                </el-tag>
                <span style="margin-left: 8px">{{ progress.actionContent }}</span>
              </h4>
              <div style="color: #909399; font-size: 12px">
                操作人ID: {{ progress.userId }}
              </div>
              <div v-if="progress.oldStatus !== null || progress.newStatus !== null" style="color: #909399; font-size: 12px">
                状态: {{ getStatusName(progress.oldStatus) }} → {{ getStatusName(progress.newStatus) }}
              </div>
              <div v-if="progress.oldProgress !== null || progress.newProgress !== null" style="color: #909399; font-size: 12px">
                进度: {{ progress.oldProgress }}% → {{ progress.newProgress }}%
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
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
  List,
  Document,
  Loading,
  CircleCheck
} from '@element-plus/icons-vue'
import {
  getTasks,
  createTask,
  advanceTask,
  getTaskProgress,
  getTaskStatistics
} from '@/api/task'
import {
  getProjects as getProjectList
} from '@/api/project'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const advanceDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const taskFormRef = ref(null)
const advanceFormRef = ref(null)
const currentEditTask = ref(null)
const currentTask = ref({})
const taskProgressList = ref([])
const projectList = ref([])

const taskStats = ref({
  total: 0,
  pending: 0,
  inProgress: 0,
  completed: 0
})

const isEdit = computed(() => currentEditTask.value !== null)
const dialogTitle = computed(() => isEdit.value ? '编辑任务' : '新建任务')

const searchForm = reactive({
  title: '',
  projectId: null,
  priority: null,
  status: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const taskList = ref([])

const taskForm = reactive({
  title: '',
  description: '',
  projectId: null,
  priority: 2,
  status: 1,
  progress: 0,
  endTime: null
})

const advanceForm = reactive({
  taskId: null,
  newStatus: null,
  progress: null,
  remark: ''
})

const taskRules = {
  title: [
    { required: true, message: '请输入任务标题', trigger: 'blur' },
    { max: 200, message: '任务标题长度不能超过200个字符', trigger: 'blur' }
  ],
  priority: [
    { required: true, message: '请选择优先级', trigger: 'change' }
  ]
}

const advanceRules = {
}

const getPriorityName = (priority) => {
  const priorityMap = {
    1: '低',
    2: '中',
    3: '高',
    4: '紧急'
  }
  return priorityMap[priority] || '未知'
}

const getPriorityTagType = (priority) => {
  const priorityMap = {
    1: 'info',
    2: 'primary',
    3: 'warning',
    4: 'danger'
  }
  return priorityMap[priority] || 'info'
}

const getStatusName = (status) => {
  if (status === null || status === undefined) return '无'
  const statusMap = {
    1: '待开始',
    2: '进行中',
    3: '已完成',
    4: '已取消',
    5: '已暂停'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const statusMap = {
    1: 'info',
    2: 'primary',
    3: 'success',
    4: 'danger',
    5: 'warning'
  }
  return statusMap[status] || 'info'
}

const getProgressColor = (progress) => {
  if (progress === null || progress === undefined) return '#409eff'
  if (progress >= 80) return '#67c23a'
  if (progress >= 50) return '#e6a23c'
  return '#409eff'
}

const getActionTypeName = (actionType) => {
  const actionMap = {
    1: '创建',
    2: '更新',
    3: '状态变更',
    4: '进度更新',
    5: '添加成员',
    6: '移除成员',
    7: '评论',
    8: '推进任务'
  }
  return actionMap[actionType] || '未知'
}

const getActionTypeTagType = (actionType) => {
  const actionMap = {
    1: 'success',
    2: 'primary',
    3: 'warning',
    4: 'info',
    5: 'success',
    6: 'danger',
    7: 'primary',
    8: 'primary'
  }
  return actionMap[actionType] || 'info'
}

const getProjectName = (projectId) => {
  if (!projectId) return ''
  const project = projectList.value.find(p => p.id === projectId)
  return project ? project.name : ''
}

const fetchProjects = async () => {
  try {
    const res = await getProjectList({ pageNum: 1, pageSize: 1000 })
    if (res.code === 200) {
      projectList.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取项目列表失败', error)
  }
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

const fetchTasks = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    const res = await getTasks(params)
    if (res.code === 200) {
      taskList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取任务列表失败')
    }
  } catch (error) {
    console.error('获取任务列表失败', error)
    ElMessage.error('获取任务列表失败')
  } finally {
    loading.value = false
  }
}

const fetchStatistics = async () => {
  try {
    const res = await getTaskStatistics()
    if (res.code === 200) {
      taskStats.value = res.data || {
        total: 0,
        pending: 0,
        inProgress: 0,
        completed: 0
      }
    }
  } catch (error) {
    console.error('获取任务统计失败', error)
  }
}

const handleSearch = () => {
  pagination.currentPage = 1
  fetchTasks()
}

const handleReset = () => {
  searchForm.title = ''
  searchForm.projectId = null
  searchForm.priority = null
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchTasks()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchTasks()
}

const resetTaskForm = () => {
  taskForm.title = ''
  taskForm.description = ''
  taskForm.projectId = null
  taskForm.priority = 2
  taskForm.status = 1
  taskForm.progress = 0
  taskForm.endTime = null
  currentEditTask.value = null
}

const handleAdd = () => {
  resetTaskForm()
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!taskFormRef.value) return

  await taskFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const createData = {
          title: taskForm.title,
          description: taskForm.description,
          projectId: taskForm.projectId,
          priority: taskForm.priority,
          status: taskForm.status,
          progress: taskForm.progress,
          endTime: taskForm.endTime
        }
        const res = await createTask(createData)

        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchTasks()
          fetchStatistics()
        } else {
          ElMessage.error(res.message || '创建失败')
        }
      } catch (error) {
        console.error('创建任务失败', error)
        ElMessage.error('创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleAdvance = (row) => {
  advanceForm.taskId = row.id
  advanceForm.newStatus = row.status
  advanceForm.progress = row.progress || 0
  advanceForm.remark = ''
  advanceDialogVisible.value = true
}

const handleAdvanceSubmit = async () => {
  submitLoading.value = true
  try {
    const data = {
      taskId: advanceForm.taskId,
      newStatus: advanceForm.newStatus,
      progress: advanceForm.progress,
      remark: advanceForm.remark
    }
    const res = await advanceTask(data)
    if (res.code === 200) {
      ElMessage.success('推进成功')
      advanceDialogVisible.value = false
      fetchTasks()
      fetchStatistics()
    } else {
      ElMessage.error(res.message || '推进失败')
    }
  } catch (error) {
    console.error('推进任务失败', error)
    ElMessage.error('推进失败')
  } finally {
    submitLoading.value = false
  }
}

const handleView = async (row) => {
  currentTask.value = row
  detailDialogVisible.value = true
  
  try {
    const progressRes = await getTaskProgress(row.id)
    if (progressRes.code === 200) {
      taskProgressList.value = progressRes.data || []
    }
  } catch (error) {
    console.error('获取任务详情失败', error)
  }
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

onMounted(() => {
  fetchProjects()
  fetchTasks()
  fetchStatistics()
})
</script>

<style lang="scss" scoped>
.user-task-container {
  .stats-section {
    margin-bottom: 24px;

    .stat-card {
      display: flex;
      align-items: center;
      padding: 20px;
      background: #fff;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
      transition: all 0.3s;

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
        color: #fff;
      }

      .stat-info {
        flex: 1;
        margin-left: 16px;
        display: flex;
        flex-direction: column;

        .stat-value {
          font-size: 28px;
          font-weight: 700;
          color: #333;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }

      &.total {
        .stat-icon {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
      }

      &.pending {
        .stat-icon {
          background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
        }
      }

      &.in-progress {
        .stat-icon {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
      }

      &.completed {
        .stat-icon {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
        }
      }
    }
  }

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
    }

    .pagination-wrapper {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
    }

    .task-title {
      color: #409eff;
      cursor: pointer;
      text-decoration: none;
      transition: color 0.3s;

      &:hover {
        color: #66b1ff;
        text-decoration: underline;
      }
    }

    .progress-wrapper {
      padding: 0 10px;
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

  .task-form {
    padding: 10px 0;
  }

  .advance-form {
    padding: 10px 0;
  }

  .task-detail {
    :deep(.el-descriptions) {
      margin-bottom: 20px;
    }

    :deep(.el-divider) {
      margin: 20px 0;
    }

    :deep(.el-timeline-item) {
      padding-bottom: 20px;
    }

    :deep(.el-card) {
      border-radius: 8px;
    }
  }
}
</style>

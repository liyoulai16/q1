<template>
  <div class="task-management-container">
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
            style="width: 180px"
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
            style="width: 120px"
          >
            <el-option label="低" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="高" :value="3" />
            <el-option label="紧急" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isRecycleMode" label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="待开始" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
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
          <span class="card-title">{{ isRecycleMode ? '回收站' : '任务列表' }}</span>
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
              新增任务
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="taskList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="scope">
            <span
              class="task-title"
              @click="handleView(scope.row)"
            >
              {{ scope.row.title }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="所属项目" width="180">
          <template #default="scope">
            <span>{{ getProjectName(scope.row.projectId) || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getPriorityTagType(scope.row.priority)" effect="dark">
              {{ getPriorityName(scope.row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" effect="dark">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="150">
          <template #default="scope">
            <div class="progress-wrapper">
              <el-progress 
                :percentage="scope.row.progress || 0" 
                :stroke-width="10"
                :color="getProgressColor(scope.row.progress)"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="截止时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="操作时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.updateTime || scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="380" fixed="right" align="center">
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
                  @click="handleAdvance(scope.row)"
                >
                  推进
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
      width="900px"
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
          <el-col :span="8">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="taskForm.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="高" :value="3" />
                <el-option label="紧急" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="taskForm.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="待开始" :value="1" />
                <el-option label="进行中" :value="2" />
                <el-option label="已完成" :value="3" />
                <el-option label="已暂停" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="进度">
              <el-slider v-model="taskForm.progress" :max="100" :show-tooltip="true" />
              <span style="margin-left: 10px">{{ taskForm.progress }}%</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间">
              <el-date-picker
                v-model="taskForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%"
                :disabled-date="disabledDate"
              />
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
      width="600px"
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
            :rows="3"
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
      width="900px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="task-detail" v-if="currentTask">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="任务标题">{{ currentTask.title }}</el-descriptions-item>
          <el-descriptions-item label="所属项目">{{ getProjectName(currentTask.projectId) || '无' }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="getPriorityTagType(currentTask.priority)" effect="dark">
              {{ getPriorityName(currentTask.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentTask.status)" effect="dark">
              {{ getStatusName(currentTask.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="进度">
            <el-progress 
              :percentage="currentTask.progress || 0" 
              :stroke-width="10"
              :color="getProgressColor(currentTask.progress)"
              style="width: 200px"
            />
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatTime(currentTask.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="截止时间">{{ formatTime(currentTask.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ formatTime(currentTask.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="任务描述" :span="3">{{ currentTask.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider>任务成员</el-divider>
        <el-table :data="taskMembers" style="width: 100%" size="small">
          <el-table-column prop="userId" label="用户ID" width="100" />
          <el-table-column prop="role" label="角色" width="120">
            <template #default="scope">
              <el-tag :type="getMemberRoleTagType(scope.row.role)" effect="dark">
                {{ getMemberRoleName(scope.row.role) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="joinTime" label="加入时间">
            <template #default="scope">
              {{ formatTime(scope.row.joinTime) }}
            </template>
          </el-table-column>
        </el-table>

        <el-divider>进展记录</el-divider>
        <el-timeline>
          <el-timeline-item
            v-for="(progress, index) in taskProgressList"
            :key="progress.id"
            :timestamp="formatTime(progress.createTime)"
            placement="top"
          >
            <el-card shadow="hover">
              <h4 style="margin-bottom: 8px">
                <el-tag :type="getActionTypeTagType(progress.actionType)" effect="dark" size="small">
                  {{ getActionTypeName(progress.actionType) }}
                </el-tag>
                <span style="margin-left: 10px; font-size: 14px">{{ progress.actionContent }}</span>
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Plus,
  Delete
} from '@element-plus/icons-vue'
import {
  getTasks,
  createTask,
  updateTask,
  deleteTask,
  advanceTask,
  getTaskMembers,
  getTaskProgress,
  getDeletedTasks,
  restoreTask,
  restoreTasks,
  permanentDeleteTask,
  permanentDeleteTasks
} from '@/api/adminTask'
import {
  getProjects as getProjectList
} from '@/api/adminProject'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const advanceDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const taskFormRef = ref(null)
const advanceFormRef = ref(null)
const selectedIds = ref([])
const currentEditTask = ref(null)
const currentTask = ref({})
const taskMembers = ref([])
const taskProgressList = ref([])
const isRecycleMode = ref(false)

const projectList = ref([])

const isEdit = computed(() => currentEditTask.value !== null)
const dialogTitle = computed(() => isEdit.value ? '编辑任务' : '新增任务')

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
  startTime: null,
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
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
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

const getMemberRoleName = (role) => {
  const roleMap = {
    1: '负责人',
    2: '参与者',
    3: '观察者'
  }
  return roleMap[role] || '未知'
}

const getMemberRoleTagType = (role) => {
  const roleMap = {
    1: 'danger',
    2: 'primary',
    3: 'info'
  }
  return roleMap[role] || 'info'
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

const toggleRecycleMode = () => {
  isRecycleMode.value = !isRecycleMode.value
  pagination.currentPage = 1
  fetchTasks()
}

const fetchTasks = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    const res = isRecycleMode.value
      ? await getDeletedTasks(params)
      : await getTasks(params)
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

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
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
  taskForm.startTime = null
  taskForm.endTime = null
  currentEditTask.value = null
}

const handleAdd = () => {
  resetTaskForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentEditTask.value = row
  taskForm.title = row.title
  taskForm.description = row.description || ''
  taskForm.projectId = row.projectId || null
  taskForm.priority = row.priority || 2
  taskForm.status = row.status || 1
  taskForm.progress = row.progress || 0
  taskForm.startTime = row.startTime ? new Date(row.startTime) : null
  taskForm.endTime = row.endTime ? new Date(row.endTime) : null
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!taskFormRef.value) return

  await taskFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        let res
        if (isEdit.value) {
          const updateData = {
            title: taskForm.title,
            description: taskForm.description,
            projectId: taskForm.projectId,
            priority: taskForm.priority,
            status: taskForm.status,
            progress: taskForm.progress,
            startTime: taskForm.startTime,
            endTime: taskForm.endTime
          }
          res = await updateTask(currentEditTask.value.id, updateData)
        } else {
          const createData = {
            title: taskForm.title,
            description: taskForm.description,
            projectId: taskForm.projectId,
            priority: taskForm.priority,
            status: taskForm.status,
            progress: taskForm.progress,
            startTime: taskForm.startTime,
            endTime: taskForm.endTime
          }
          res = await createTask(createData)
        }

        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchTasks()
        } else {
          ElMessage.error(res.message || (isEdit.value ? '更新失败' : '创建失败'))
        }
      } catch (error) {
        console.error(isEdit.value ? '更新任务失败' : '创建任务失败', error)
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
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

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除任务 "${row.title}" 吗？删除后可在回收站恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteTask(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchTasks()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除任务失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleRestore = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要恢复任务 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await restoreTask(row.id)
    if (res.code === 200) {
      ElMessage.success('恢复成功')
      fetchTasks()
    } else {
      ElMessage.error(res.message || '恢复失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复任务失败', error)
      ElMessage.error('恢复失败')
    }
  }
}

const handlePermanentDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要永久删除任务 "${row.title}" 吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await permanentDeleteTask(row.id)
    if (res.code === 200) {
      ElMessage.success('永久删除成功')
      fetchTasks()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('永久删除任务失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleView = async (row) => {
  currentTask.value = row
  detailDialogVisible.value = true
  
  try {
    const [membersRes, progressRes] = await Promise.all([
      getTaskMembers(row.id),
      getTaskProgress(row.id)
    ])
    
    if (membersRes.code === 200) {
      taskMembers.value = membersRes.data || []
    }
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
})
</script>

<style lang="scss" scoped>
.task-management-container {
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

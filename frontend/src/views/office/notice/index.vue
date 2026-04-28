<template>
  <div class="notice-management-container">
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
        <el-form-item label="作者">
          <el-input
            v-model="searchForm.author"
            placeholder="请输入作者"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.type"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="通知" :value="1" />
            <el-option label="公告" :value="2" />
            <el-option label="新闻" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isRecycleMode" label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已撤销" :value="2" />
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
          <span class="card-title">{{ isRecycleMode ? '回收站' : '公告列表' }}</span>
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
              新增公告
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="noticeList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="scope">
            <span
              class="notice-title"
              @click="handleView(scope.row)"
            >
              {{ scope.row.title }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getTypeTagType(scope.row.type)" effect="dark">
              {{ getTypeName(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column v-if="!isRecycleMode" prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" effect="dark">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="操作时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.updateTime || scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right" align="center">
          <template #default="scope">
            <div class="action-buttons">
              <el-button
                type="primary"
                size="small"
                @click="handleView(scope.row)"
              >
                查看
              </el-button>
              <template v-if="!isRecycleMode">
                <el-button
                  v-if="scope.row.status === 0"
                  type="success"
                  size="small"
                  @click="handlePublish(scope.row)"
                >
                  发布
                </el-button>
                <el-button
                  v-if="scope.row.status === 1"
                  type="warning"
                  size="small"
                  @click="handleRevoke(scope.row)"
                >
                  撤销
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
      width="800px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="noticeFormRef"
        :model="noticeForm"
        :rules="noticeRules"
        label-width="100px"
        class="notice-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="noticeForm.title"
            placeholder="请输入标题"
            clearable
          />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="作者">
              <el-input
                v-model="noticeForm.author"
                placeholder="请输入作者"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="noticeForm.type" placeholder="请选择类型" style="width: 100%">
                <el-option label="通知" :value="1" />
                <el-option label="公告" :value="2" />
                <el-option label="新闻" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="noticeForm.status">
                <el-radio :value="0">草稿</el-radio>
                <el-radio :value="1">发布</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过期时间">
              <el-date-picker
                v-model="noticeForm.expireTime"
                type="datetime"
                placeholder="选择过期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="跳转链接">
          <el-input
            v-model="noticeForm.linkUrl"
            placeholder="请输入跳转链接（可选）"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="公告详情"
      width="700px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="notice-detail">
        <div class="detail-header">
          <h3 class="detail-title">{{ currentNotice.title }}</h3>
          <div class="detail-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon> {{ currentNotice.author || '系统' }}
            </span>
            <span class="meta-item">
              <el-icon><Calendar /></el-icon> {{ formatTime(currentNotice.publishTime || currentNotice.createTime) }}
            </span>
            <span class="meta-item">
              <el-tag :type="getTypeTagType(currentNotice.type)" effect="dark" size="small">
                {{ getTypeName(currentNotice.type) }}
              </el-tag>
            </span>
          </div>
        </div>
        <div class="detail-content">
          <div class="content-text">{{ currentNotice.content }}</div>
        </div>
        <div v-if="currentNotice.linkUrl" class="detail-footer">
          <el-button type="primary" @click="handleLinkClick">
            <el-icon><Link /></el-icon> 查看相关链接
          </el-button>
        </div>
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
  User,
  Calendar,
  Link,
  Delete
} from '@element-plus/icons-vue'
import {
  getNotices,
  createNotice,
  updateNotice,
  deleteNotice,
  publishNotice,
  revokeNotice,
  getDeletedNotices,
  restoreNotice,
  restoreNotices,
  permanentDeleteNotice,
  permanentDeleteNotices
} from '@/api/adminNotice'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const noticeFormRef = ref(null)
const selectedIds = ref([])
const currentEditNotice = ref(null)
const currentNotice = ref({})
const isRecycleMode = ref(false)

const isEdit = computed(() => currentEditNotice.value !== null)
const dialogTitle = computed(() => isEdit.value ? '编辑公告' : '新增公告')

const searchForm = reactive({
  title: '',
  author: '',
  type: null,
  status: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const noticeList = ref([])

const noticeForm = reactive({
  title: '',
  content: '',
  author: '',
  type: 1,
  status: 0,
  expireTime: null,
  linkUrl: ''
})

const noticeRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 200, message: '标题长度不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const getTypeName = (type) => {
  const typeMap = {
    1: '通知',
    2: '公告',
    3: '新闻'
  }
  return typeMap[type] || '未知'
}

const getTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'warning'
  }
  return typeMap[type] || 'info'
}

const getStatusName = (status) => {
  const statusMap = {
    0: '草稿',
    1: '已发布',
    2: '已撤销'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const statusMap = {
    0: 'info',
    1: 'success',
    2: 'warning'
  }
  return statusMap[status] || 'info'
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
  fetchNotices()
}

const fetchNotices = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    const res = isRecycleMode.value
      ? await getDeletedNotices(params)
      : await getNotices(params)
    if (res.code === 200) {
      noticeList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取公告列表失败')
    }
  } catch (error) {
    console.error('获取公告列表失败', error)
    ElMessage.error('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.currentPage = 1
  fetchNotices()
}

const handleReset = () => {
  searchForm.title = ''
  searchForm.author = ''
  searchForm.type = null
  searchForm.status = null
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchNotices()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchNotices()
}

const getDefaultAuthor = () => {
  return userStore.nickname || userStore.username || '系统管理员'
}

const getDefaultExpireTime = () => {
  const now = new Date()
  now.setDate(now.getDate() + 1)
  return now
}

const resetNoticeForm = () => {
  noticeForm.title = ''
  noticeForm.content = ''
  noticeForm.author = getDefaultAuthor()
  noticeForm.type = 1
  noticeForm.status = 0
  noticeForm.expireTime = getDefaultExpireTime()
  noticeForm.linkUrl = ''
  currentEditNotice.value = null
}

const handleAdd = () => {
  resetNoticeForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentEditNotice.value = row
  noticeForm.title = row.title
  noticeForm.content = row.content
  noticeForm.author = row.author || getDefaultAuthor()
  noticeForm.type = row.type || 1
  noticeForm.status = row.status || 0
  noticeForm.expireTime = row.expireTime ? new Date(row.expireTime) : getDefaultExpireTime()
  noticeForm.linkUrl = row.linkUrl || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!noticeFormRef.value) return

  await noticeFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        let res
        if (isEdit.value) {
          const updateData = {
            title: noticeForm.title,
            content: noticeForm.content,
            author: noticeForm.author,
            type: noticeForm.type,
            status: noticeForm.status,
            expireTime: noticeForm.expireTime,
            linkUrl: noticeForm.linkUrl
          }
          res = await updateNotice(currentEditNotice.value.id, updateData)
        } else {
          const createData = {
            title: noticeForm.title,
            content: noticeForm.content,
            author: noticeForm.author,
            type: noticeForm.type,
            status: noticeForm.status,
            expireTime: noticeForm.expireTime,
            linkUrl: noticeForm.linkUrl
          }
          res = await createNotice(createData)
        }

        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchNotices()
        } else {
          ElMessage.error(res.message || (isEdit.value ? '更新失败' : '创建失败'))
        }
      } catch (error) {
        console.error(isEdit.value ? '更新公告失败' : '创建公告失败', error)
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除公告 "${row.title}" 吗？删除后可在回收站恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchNotices()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除公告失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleRestore = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要恢复公告 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await restoreNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('恢复成功')
      fetchNotices()
    } else {
      ElMessage.error(res.message || '恢复失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复公告失败', error)
      ElMessage.error('恢复失败')
    }
  }
}

const handlePermanentDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要永久删除公告 "${row.title}" 吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await permanentDeleteNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('永久删除成功')
      fetchNotices()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('永久删除公告失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要发布公告 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await publishNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      fetchNotices()
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布公告失败', error)
      ElMessage.error('发布失败')
    }
  }
}

const handleRevoke = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要撤销公告 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await revokeNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('撤销成功')
      fetchNotices()
    } else {
      ElMessage.error(res.message || '撤销失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤销公告失败', error)
      ElMessage.error('撤销失败')
    }
  }
}

const handleView = (row) => {
  currentNotice.value = row
  detailDialogVisible.value = true
}

const handleLinkClick = () => {
  if (currentNotice.value.linkUrl) {
    window.open(currentNotice.value.linkUrl, '_blank')
  }
}

onMounted(() => {
  fetchNotices()
})
</script>

<style lang="scss" scoped>
.notice-management-container {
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

    .notice-title {
      color: #409eff;
      cursor: pointer;
      text-decoration: none;
      transition: color 0.3s;

      &:hover {
        color: #66b1ff;
        text-decoration: underline;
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

  .notice-form {
    padding: 10px 0;
  }

  .notice-detail {
    .detail-header {
      text-align: center;
      margin-bottom: 24px;
      padding-bottom: 20px;
      border-bottom: 1px solid #f0f2f5;

      .detail-title {
        font-size: 22px;
        font-weight: 600;
        color: #333;
        margin: 0 0 16px;
      }

      .detail-meta {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 20px;
        color: #909399;
        font-size: 14px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }

    .detail-content {
      .content-text {
        font-size: 15px;
        line-height: 1.8;
        color: #333;
        white-space: pre-wrap;
        word-break: break-word;
      }
    }

    .detail-footer {
      margin-top: 24px;
      padding-top: 20px;
      border-top: 1px solid #f0f2f5;
      text-align: center;
    }
  }
}
</style>

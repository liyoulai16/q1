<template>
  <div class="document-management-container">
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="标题">
          <el-input
            v-model="searchForm.title"
            placeholder="请输入标题"
            clearable
            style="width: 120px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="作者">
          <el-input
            v-model="searchForm.author"
            placeholder="请输入作者"
            clearable
            style="width: 100px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="searchForm.type"
            placeholder="请选择类型"
            clearable
            style="width: 100px"
          >
            <el-option label="文档" :value="1" />
            <el-option label="报告" :value="2" />
            <el-option label="合同" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isRecycleMode" label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 100px"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已撤销" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="文件类型">
          <el-select
            v-model="searchForm.fileType"
            placeholder="请选择文件类型"
            clearable
            style="width: 100px"
          >
            <el-option label="PDF" value="pdf" />
            <el-option label="Word" value="doc" />
            <el-option label="Excel" value="xls" />
            <el-option label="PPT" value="ppt" />
            <el-option label="文本" value="txt" />
          </el-select>
        </el-form-item>
        <el-form-item class="search-buttons">
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">{{ isRecycleMode ? '回收站' : '文档列表' }}</span>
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
              新增文档
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="documentList"
        @selection-change="handleSelectionChange"
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="scope">
            <span
              class="document-title"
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
        <el-table-column prop="fileType" label="文件类型" width="100" align="center">
          <template #default="scope">
            <el-tag type="info" effect="dark" size="small">
              {{ scope.row.fileType || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="文件大小" width="120" align="center">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="100" align="center" />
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
        <el-table-column label="操作" width="380" fixed="right" align="center">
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
                <el-button
                  v-if="scope.row.fileUrl"
                  type="info"
                  size="small"
                  @click="handleDownload(scope.row)"
                >
                  下载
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
        ref="documentFormRef"
        :model="documentForm"
        :rules="documentRules"
        label-width="100px"
        class="document-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="documentForm.title"
            placeholder="请输入标题"
            clearable
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="documentForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入文档描述"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="作者">
              <el-input
                v-model="documentForm.author"
                placeholder="请输入作者"
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="documentForm.type" placeholder="请选择类型" style="width: 100%">
                <el-option label="文档" :value="1" />
                <el-option label="报告" :value="2" />
                <el-option label="合同" :value="3" />
                <el-option label="其他" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="documentForm.status">
                <el-radio :value="0">草稿</el-radio>
                <el-radio :value="1">发布</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过期时间">
              <el-date-picker
                v-model="documentForm.expireTime"
                type="datetime"
                placeholder="选择过期时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="文件路径" prop="filePath">
          <el-input
            v-model="documentForm.filePath"
            placeholder="请输入文件路径"
            clearable
          >
            <template #append>
              <el-button :icon="Folder" @click="openFileSelector" />
            </template>
          </el-input>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="文件类型">
              <el-select v-model="documentForm.fileType" placeholder="请选择文件类型" clearable style="width: 100%">
                <el-option label="PDF" value="pdf" />
                <el-option label="Word" value="doc" />
                <el-option label="Excel" value="xls" />
                <el-option label="PPT" value="ppt" />
                <el-option label="文本" value="txt" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="文件大小">
              <el-input-number
                v-model="documentForm.fileSize"
                :min="0"
                placeholder="文件大小（字节）"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="文件URL">
          <el-input
            v-model="documentForm.fileUrl"
            placeholder="请输入文件访问URL"
            clearable
          />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="documentForm.keywords"
            placeholder="请输入关键词，用逗号分隔"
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
      title="文档详情"
      width="700px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="document-detail">
        <div class="detail-header">
          <h3 class="detail-title">{{ currentDocument.title }}</h3>
          <div class="detail-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon> {{ currentDocument.author || '系统' }}
            </span>
            <span class="meta-item">
              <el-icon><Calendar /></el-icon> {{ formatTime(currentDocument.publishTime || currentDocument.createTime) }}
            </span>
            <span class="meta-item">
              <el-tag :type="getTypeTagType(currentDocument.type)" effect="dark" size="small">
                {{ getTypeName(currentDocument.type) }}
              </el-tag>
            </span>
            <span class="meta-item">
              <el-tag type="info" effect="dark" size="small">
                {{ currentDocument.fileType || '未知' }}
              </el-tag>
            </span>
            <span class="meta-item">
              <el-icon><Download /></el-icon> {{ currentDocument.downloadCount || 0 }} 次
            </span>
          </div>
        </div>
        <div class="detail-content">
          <div class="content-section">
            <h4 class="section-title">文件信息</h4>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">文件大小：</span>
                <span class="info-value">{{ formatFileSize(currentDocument.fileSize) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">过期时间：</span>
                <span class="info-value">{{ formatTime(currentDocument.expireTime) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">文件路径：</span>
                <span class="info-value">{{ currentDocument.filePath || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">关键词：</span>
                <span class="info-value">{{ currentDocument.keywords || '-' }}</span>
              </div>
            </div>
          </div>
          <div v-if="currentDocument.description" class="content-section">
            <h4 class="section-title">文档描述</h4>
            <div class="content-text">{{ currentDocument.description }}</div>
          </div>
        </div>
        <div v-if="currentDocument.fileUrl" class="detail-footer">
          <el-button type="primary" @click="handleDownload(currentDocument)">
            <el-icon><Download /></el-icon> 下载文档
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="fileSelectorVisible"
      title="选择文件路径"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="file-selector">
        <div class="path-display">
          <span class="path-label">当前路径：</span>
          <span class="path-value">{{ currentSelectPath }}</span>
        </div>
        <el-tree
          ref="fileTreeRef"
          :data="fileTreeData"
          :props="treeProps"
          node-key="id"
          @node-click="handleNodeClick"
          class="file-tree"
          default-expand-all
        />
      </div>
      <template #footer>
        <el-button @click="fileSelectorVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSelectPath">确定</el-button>
      </template>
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
  Download,
  Delete,
  Folder
} from '@element-plus/icons-vue'
import {
  getDocuments,
  createDocument,
  updateDocument,
  deleteDocument,
  publishDocument,
  revokeDocument,
  getDeletedDocuments,
  restoreDocument,
  restoreDocuments,
  permanentDeleteDocument,
  permanentDeleteDocuments
} from '@/api/adminDocument'
import { recordDownload } from '@/api/document'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const fileSelectorVisible = ref(false)
const documentFormRef = ref(null)
const fileTreeRef = ref(null)
const selectedIds = ref([])
const currentEditDocument = ref(null)
const currentDocument = ref({})
const isRecycleMode = ref(false)
const currentSelectPath = ref('/')
const selectedNode = ref(null)

const treeProps = {
  label: 'label',
  children: 'children'
}

const fileTreeData = ref([
  {
    id: 1,
    label: '根目录',
    path: '/',
    children: [
      {
        id: 2,
        label: '文档',
        path: '/documents',
        children: [
          { id: 5, label: '办公文档', path: '/documents/office', children: [] },
          { id: 6, label: '技术文档', path: '/documents/tech', children: [] },
          { id: 7, label: '合同协议', path: '/documents/contracts', children: [] }
        ]
      },
      {
        id: 3,
        label: '报告',
        path: '/reports',
        children: [
          { id: 8, label: '周报', path: '/reports/weekly', children: [] },
          { id: 9, label: '月报', path: '/reports/monthly', children: [] },
          { id: 10, label: '年度报告', path: '/reports/annual', children: [] }
        ]
      },
      {
        id: 4,
        label: '附件',
        path: '/attachments',
        children: [
          { id: 11, label: '图片', path: '/attachments/images', children: [] },
          { id: 12, label: '视频', path: '/attachments/videos', children: [] },
          { id: 13, label: '其他', path: '/attachments/others', children: [] }
        ]
      }
    ]
  }
])

const isEdit = computed(() => currentEditDocument.value !== null)
const dialogTitle = computed(() => isEdit.value ? '编辑文档' : '新增文档')

const searchForm = reactive({
  title: '',
  author: '',
  type: null,
  status: null,
  fileType: null
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const documentList = ref([])

const documentForm = reactive({
  title: '',
  description: '',
  author: '',
  type: 1,
  status: 0,
  filePath: '',
  fileType: '',
  fileSize: 0,
  fileUrl: '',
  expireTime: null,
  keywords: ''
})

const documentRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 200, message: '标题长度不能超过200个字符', trigger: 'blur' }
  ],
  filePath: [
    { required: true, message: '请输入文件路径', trigger: 'blur' }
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
    1: '文档',
    2: '报告',
    3: '合同',
    4: '其他'
  }
  return typeMap[type] || '未知'
}

const getTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'info'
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

const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const toggleRecycleMode = () => {
  isRecycleMode.value = !isRecycleMode.value
  pagination.currentPage = 1
  fetchDocuments()
}

const fetchDocuments = async () => {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    const res = isRecycleMode.value
      ? await getDeletedDocuments(params)
      : await getDocuments(params)
    if (res.code === 200) {
      documentList.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取文档列表失败')
    }
  } catch (error) {
    console.error('获取文档列表失败', error)
    ElMessage.error('获取文档列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.currentPage = 1
  fetchDocuments()
}

const handleReset = () => {
  searchForm.title = ''
  searchForm.author = ''
  searchForm.type = null
  searchForm.status = null
  searchForm.fileType = null
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchDocuments()
}

const handleCurrentChange = (page) => {
  pagination.currentPage = page
  fetchDocuments()
}

const getDefaultAuthor = () => {
  return userStore.nickname || userStore.username || '系统管理员'
}

const getDefaultExpireTime = () => {
  const now = new Date()
  now.setDate(now.getDate() + 30)
  return now
}

const resetDocumentForm = () => {
  documentForm.title = ''
  documentForm.description = ''
  documentForm.author = getDefaultAuthor()
  documentForm.type = 1
  documentForm.status = 0
  documentForm.filePath = ''
  documentForm.fileType = ''
  documentForm.fileSize = 0
  documentForm.fileUrl = ''
  documentForm.expireTime = getDefaultExpireTime()
  documentForm.keywords = ''
  currentEditDocument.value = null
}

const handleAdd = () => {
  resetDocumentForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentEditDocument.value = row
  documentForm.title = row.title
  documentForm.description = row.description || ''
  documentForm.author = row.author || getDefaultAuthor()
  documentForm.type = row.type || 1
  documentForm.status = row.status || 0
  documentForm.filePath = row.filePath || ''
  documentForm.fileType = row.fileType || ''
  documentForm.fileSize = row.fileSize || 0
  documentForm.fileUrl = row.fileUrl || ''
  documentForm.expireTime = row.expireTime ? new Date(row.expireTime) : getDefaultExpireTime()
  documentForm.keywords = row.keywords || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!documentFormRef.value) return

  await documentFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        let res
        if (isEdit.value) {
          const updateData = {
            title: documentForm.title,
            description: documentForm.description,
            author: documentForm.author,
            type: documentForm.type,
            status: documentForm.status,
            filePath: documentForm.filePath,
            fileType: documentForm.fileType,
            fileSize: documentForm.fileSize,
            fileUrl: documentForm.fileUrl,
            expireTime: documentForm.expireTime,
            keywords: documentForm.keywords
          }
          res = await updateDocument(currentEditDocument.value.id, updateData)
        } else {
          const createData = {
            title: documentForm.title,
            description: documentForm.description,
            author: documentForm.author,
            type: documentForm.type,
            status: documentForm.status,
            filePath: documentForm.filePath,
            fileType: documentForm.fileType,
            fileSize: documentForm.fileSize,
            fileUrl: documentForm.fileUrl,
            expireTime: documentForm.expireTime,
            keywords: documentForm.keywords
          }
          res = await createDocument(createData)
        }

        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          dialogVisible.value = false
          fetchDocuments()
        } else {
          ElMessage.error(res.message || (isEdit.value ? '更新失败' : '创建失败'))
        }
      } catch (error) {
        console.error(isEdit.value ? '更新文档失败' : '创建文档失败', error)
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除文档 "${row.title}" 吗？删除后可在回收站恢复。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteDocument(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchDocuments()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文档失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleRestore = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要恢复文档 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await restoreDocument(row.id)
    if (res.code === 200) {
      ElMessage.success('恢复成功')
      fetchDocuments()
    } else {
      ElMessage.error(res.message || '恢复失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('恢复文档失败', error)
      ElMessage.error('恢复失败')
    }
  }
}

const handlePermanentDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要永久删除文档 "${row.title}" 吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await permanentDeleteDocument(row.id)
    if (res.code === 200) {
      ElMessage.success('永久删除成功')
      fetchDocuments()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('永久删除文档失败', error)
      ElMessage.error('删除失败')
    }
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要发布文档 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    const res = await publishDocument(row.id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      fetchDocuments()
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布文档失败', error)
      ElMessage.error('发布失败')
    }
  }
}

const handleRevoke = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要撤销文档 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await revokeDocument(row.id)
    if (res.code === 200) {
      ElMessage.success('撤销成功')
      fetchDocuments()
    } else {
      ElMessage.error(res.message || '撤销失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤销文档失败', error)
      ElMessage.error('撤销失败')
    }
  }
}

const handleView = (row) => {
  currentDocument.value = row
  detailDialogVisible.value = true
}

const handleDownload = async (row) => {
  try {
    if (row.fileUrl) {
      await recordDownload(row.id)
      window.open(row.fileUrl, '_blank')
      ElMessage.success('开始下载')
    } else {
      ElMessage.warning('文件URL不存在')
    }
  } catch (error) {
    console.error('下载文档失败', error)
    ElMessage.error('下载失败')
  }
}

const openFileSelector = () => {
  currentSelectPath.value = '/'
  selectedNode.value = null
  fileSelectorVisible.value = true
}

const handleNodeClick = (node) => {
  selectedNode.value = node
  currentSelectPath.value = node.path || '/'
}

const confirmSelectPath = () => {
  if (selectedNode.value) {
    documentForm.filePath = selectedNode.value.path || '/'
    ElMessage.success('路径已选择')
  } else {
    ElMessage.warning('请选择一个路径')
    return
  }
  fileSelectorVisible.value = false
}

onMounted(() => {
  fetchDocuments()
})
</script>

<style lang="scss" scoped>
.document-management-container {
  .search-card {
    border-radius: 12px;
    border: none;
    margin-bottom: 24px;

    :deep(.el-card__body) {
      padding: 20px 24px;
    }

    .search-form {
      display: flex;
      flex-wrap: nowrap;
      align-items: center;
      gap: 10px;

      :deep(.el-form-item) {
        margin-bottom: 0;
        margin-right: 0;
        flex-shrink: 0;

        :deep(.el-form-item__label) {
          padding-right: 8px;
        }
      }

      .search-buttons {
        margin-left: auto;
        flex-shrink: 0;
      }
    }
  }

  .file-selector {
    .path-display {
      margin-bottom: 16px;
      padding: 12px 16px;
      background-color: #f5f7fa;
      border-radius: 6px;

      .path-label {
        color: #909399;
        font-weight: 500;
      }

      .path-value {
        color: #409eff;
        font-family: 'Consolas', 'Monaco', monospace;
      }
    }

    .file-tree {
      border: 1px solid #e4e7ed;
      border-radius: 6px;
      padding: 12px;
      max-height: 300px;
      overflow-y: auto;

      :deep(.el-tree-node__content) {
        height: 36px;

        &:hover {
          background-color: #ecf5ff;
        }
      }

      :deep(.el-tree-node.is-current > .el-tree-node__content) {
        background-color: #409eff;
        color: #fff;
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

    .document-title {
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

  .document-form {
    padding: 10px 0;
  }

  .document-detail {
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
        flex-wrap: wrap;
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
      .content-section {
        margin-bottom: 24px;

        .section-title {
          font-size: 16px;
          font-weight: 600;
          color: #333;
          margin-bottom: 12px;
          padding-left: 8px;
          border-left: 3px solid #409eff;
        }

        .info-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 12px;
        }

        .info-item {
          display: flex;
          align-items: center;

          .info-label {
            color: #909399;
            font-weight: 500;
          }

          .info-value {
            color: #333;
          }
        }
      }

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

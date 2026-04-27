<template>
  <div class="settings-container">
    <el-row :gutter="24">
      <el-col :xs="24" :sm="24" :md="14" :lg="14">
        <el-card shadow="hover" class="settings-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">修改密码</span>
            </div>
          </template>
          
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            class="password-form"
            label-width="100px"
          >
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入旧密码"
                show-password
                clearable
                size="large"
              />
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
                clearable
                size="large"
              />
              <div class="password-tip">密码长度为 6-20 个字符</div>
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
                clearable
                size="large"
              />
            </el-form-item>
            
            <el-form-item class="form-action">
              <el-button type="primary" :loading="loading" @click="handleChangePassword" size="large">
                确认修改
              </el-button>
              <el-button @click="handleReset" size="large">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="24" :md="10" :lg="10">
        <el-card shadow="hover" class="settings-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">账号信息</span>
            </div>
          </template>
          
          <el-descriptions :column="1" border class="info-descriptions">
            <el-descriptions-item label="用户名">
              {{ userStore.username }}
            </el-descriptions-item>
            <el-descriptions-item label="昵称">
              {{ userStore.nickname || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userStore.email || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userStore.phone || '未设置' }}
            </el-descriptions-item>
          </el-descriptions>
          
          <div class="action-section">
            <el-button type="primary" @click="goToProfile" size="large">
              <el-icon><Edit /></el-icon>
              编辑个人信息
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const passwordFormRef = ref(null)
const loading = ref(false)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await changePassword(passwordForm)
        if (res.code === 200) {
          ElMessage.success('密码修改成功')
          handleReset()
        } else {
          ElMessage.error(res.message || '密码修改失败')
        }
      } catch (error) {
        console.error('修改密码失败', error)
        ElMessage.error('修改密码失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleReset = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

const goToProfile = () => {
  router.push('/profile')
}
</script>

<style lang="scss" scoped>
.settings-container {
  padding: 0;
  display: flex;
  flex-direction: column;
  
  .settings-card {
    border-radius: 12px;
    border: none;
    height: 100%;
    
    :deep(.el-card__header) {
      padding: 20px 32px;
      border-bottom: 1px solid #f0f2f5;
    }
    
    :deep(.el-card__body) {
      padding: 32px;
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
    
    .password-form {
      width: 100%;
      
      :deep(.el-form-item) {
        margin-bottom: 28px;
      }
      
      :deep(.el-input__wrapper) {
        border-radius: 8px;
        padding: 0 20px;
        height: 48px;
        box-shadow: 0 0 0 1px #dcdfe6 inset;
        
        &:hover {
          box-shadow: 0 0 0 1px #c0c4cc inset;
        }
        
        &.is-focus {
          box-shadow: 0 0 0 1px #409eff inset;
        }
      }
      
      :deep(.el-form-item__label) {
        font-size: 15px;
        color: #606266;
      }
      
      .password-tip {
        font-size: 12px;
        color: #909399;
        margin-top: 6px;
      }
      
      .form-action {
        margin-top: 20px;
        
        .el-button {
          height: 44px;
          padding: 0 32px;
          font-size: 15px;
        }
      }
    }
    
    .info-descriptions {
      :deep(.el-descriptions__label) {
        width: 100px;
        background-color: #fafafa;
        font-size: 14px;
      }
      
      :deep(.el-descriptions__content) {
        color: #333;
        font-size: 14px;
      }
      
      :deep(.el-descriptions__cell) {
        padding: 16px 20px;
      }
    }
    
    .action-section {
      margin-top: 24px;
      text-align: center;
      
      .el-button {
        height: 44px;
        padding: 0 24px;
        font-size: 15px;
      }
    }
  }
}
</style>

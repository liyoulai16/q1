<template>
  <div class="profile-container">
    <el-row :gutter="24">
      <el-col :xs="24" :sm="24" :md="10" :lg="10">
        <el-card shadow="hover" class="info-card">
          <div class="avatar-section">
            <el-avatar :size="120" class="user-avatar">
              <template v-if="userStore.avatar">
                <img :src="userStore.avatar" alt="头像" />
              </template>
              <template v-else>
                <el-icon :size="60"><User /></el-icon>
              </template>
            </el-avatar>
            <h3 class="user-name">{{ userStore.nickname || userStore.username }}</h3>
            <p class="user-username">@{{ userStore.username }}</p>
          </div>
          
          <el-divider></el-divider>
          
          <div class="info-list">
            <div class="info-item">
              <div class="info-left">
                <el-icon class="info-icon"><User /></el-icon>
                <span class="info-label">用户名</span>
              </div>
              <span class="info-value">{{ userStore.username }}</span>
            </div>
            <div class="info-item">
              <div class="info-left">
                <el-icon class="info-icon"><Message /></el-icon>
                <span class="info-label">邮箱</span>
              </div>
              <span class="info-value">{{ userStore.email || '未设置' }}</span>
            </div>
            <div class="info-item">
              <div class="info-left">
                <el-icon class="info-icon"><Phone /></el-icon>
                <span class="info-label">手机号</span>
              </div>
              <span class="info-value">{{ userStore.phone || '未设置' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="24" :md="14" :lg="14">
        <el-card shadow="hover" class="edit-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">编辑个人信息</span>
            </div>
          </template>
          
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            class="profile-form"
            label-width="100px"
          >
            <el-form-item label="昵称" prop="nickname">
              <el-input
                v-model="profileForm.nickname"
                placeholder="请输入昵称"
                clearable
                size="large"
              />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input
                v-model="profileForm.email"
                placeholder="请输入邮箱"
                clearable
                size="large"
              />
            </el-form-item>
            
            <el-form-item label="手机号" prop="phone">
              <el-input
                v-model="profileForm.phone"
                placeholder="请输入手机号"
                clearable
                maxlength="11"
                size="large"
              />
            </el-form-item>
            
            <el-form-item class="form-action">
              <el-button type="primary" :loading="loading" @click="handleSubmit" size="large">
                保存修改
              </el-button>
              <el-button @click="handleReset" size="large">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { checkEmailExcludeSelf, checkPhoneExcludeSelf } from '@/api/user'

const userStore = useUserStore()

const profileFormRef = ref(null)
const loading = ref(false)

const profileForm = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const validateEmail = async (rule, value, callback) => {
  if (!value) {
    callback()
    return
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(value)) {
    callback(new Error('请输入正确的邮箱地址'))
    return
  }
  try {
    const res = await checkEmailExcludeSelf(value)
    if (res.code === 200 && res.data) {
      callback(new Error('该邮箱已被使用'))
    } else {
      callback()
    }
  } catch (error) {
    callback(new Error('邮箱验证失败'))
  }
}

const validatePhone = async (rule, value, callback) => {
  if (!value) {
    callback()
    return
  }
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(value)) {
    callback(new Error('请输入正确的手机号'))
    return
  }
  try {
    const res = await checkPhoneExcludeSelf(value)
    if (res.code === 200 && res.data) {
      callback(new Error('该手机号已被使用'))
    } else {
      callback()
    }
  } catch (error) {
    callback(new Error('手机号验证失败'))
  }
}

const profileRules = {
  nickname: [
    { max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ]
}

const initForm = () => {
  profileForm.nickname = userStore.userInfo?.nickname || ''
  profileForm.email = userStore.userInfo?.email || ''
  profileForm.phone = userStore.userInfo?.phone || ''
}

const handleSubmit = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const success = await userStore.updateUserInfo(profileForm)
        if (success) {
          initForm()
        }
      } catch (error) {
        console.error('更新个人信息失败', error)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleReset = () => {
  initForm()
  ElMessage.info('已重置')
}

onMounted(() => {
  initForm()
})
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 0;
  display: flex;
  flex-direction: column;
  
  .info-card {
    border-radius: 12px;
    border: none;
    height: 100%;
    
    :deep(.el-card__body) {
      padding: 32px;
    }
    
    .avatar-section {
      text-align: center;
      padding: 24px 0;
      
      .user-avatar {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: #fff;
        margin-bottom: 20px;
      }
      
      .user-name {
        font-size: 26px;
        font-weight: 600;
        color: #333;
        margin: 0 0 10px;
      }
      
      .user-username {
        font-size: 16px;
        color: #909399;
        margin: 0;
      }
    }
    
    .info-list {
      .info-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 20px 0;
        border-bottom: 1px solid #f0f2f5;
        
        &:last-child {
          border-bottom: none;
        }
        
        .info-left {
          display: flex;
          align-items: center;
        }
        
        .info-icon {
          width: 28px;
          height: 28px;
          color: #409eff;
          margin-right: 16px;
        }
        
        .info-label {
          font-size: 15px;
          color: #909399;
        }
        
        .info-value {
          font-size: 15px;
          color: #333;
          font-weight: 500;
        }
      }
    }
  }
  
  .edit-card {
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
    
    .profile-form {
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
      
      .form-action {
        margin-top: 20px;
        
        .el-button {
          height: 44px;
          padding: 0 32px;
          font-size: 15px;
        }
      }
    }
  }
}
</style>

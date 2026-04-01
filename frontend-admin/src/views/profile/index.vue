<template>
  <div class="profile-page">
    <div class="profile-card">
      <div class="profile-header">
        <el-avatar :size="80" :src="userStore.userInfo?.avatar">
          {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
        </el-avatar>
        <div class="profile-info">
          <h2>{{ userStore.userInfo?.nickname || '用户' }}</h2>
          <p class="username">@{{ userStore.userInfo?.username }}</p>
          <div class="roles">
            <el-tag v-for="role in userStore.userInfo?.roles" :key="role" size="small" type="info">
              {{ role }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <el-divider />
      
      <el-form :model="form" label-width="100px" class="profile-form">
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="loading">保存修改</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="profile-card">
      <h3>修改密码</h3>
      <el-form :model="passwordForm" label-width="100px" class="profile-form">
        <el-form-item label="旧密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/api/request'

const userStore = useUserStore()
const loading = ref(false)
const passwordLoading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(() => {
  if (userStore.userInfo) {
    form.username = userStore.userInfo.username
    form.nickname = userStore.userInfo.nickname || ''
    form.email = userStore.userInfo.email || ''
    form.phone = userStore.userInfo.phone || ''
  }
})

const handleSave = async () => {
  loading.value = true
  try {
    await request.put('/user/profile', {
      nickname: form.nickname,
      email: form.email,
      phone: form.phone
    })
    ElMessage.success('保存成功')
    await userStore.getUserInfo()
  } finally {
    loading.value = false
  }
}

const handleChangePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('请填写密码')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('密码长度至少6位')
    return
  }
  
  passwordLoading.value = true
  try {
    await request.put('/user/password', {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } finally {
    passwordLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: $spacing-lg;
  max-width: 600px;
}

.profile-card {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-lg;
  padding: $spacing-xl;
  
  h3 {
    margin: 0 0 $spacing-lg 0;
    color: $text-primary;
  }
}

.profile-header {
  display: flex;
  align-items: center;
  gap: $spacing-lg;
  
  .profile-info {
    h2 {
      margin: 0 0 $spacing-xs 0;
      color: $text-primary;
    }
    
    .username {
      color: $text-muted;
      margin: 0 0 $spacing-sm 0;
    }
    
    .roles {
      display: flex;
      gap: $spacing-xs;
    }
  }
}

.profile-form {
  margin-top: $spacing-md;
}
</style>

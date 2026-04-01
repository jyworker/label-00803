<template>
  <div class="login-container">
    <!-- 背景动画 -->
    <div class="bg-animation">
      <div class="grid-lines"></div>
      <div class="glow-orb orb-1"></div>
      <div class="glow-orb orb-2"></div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="card-header">
        <div class="logo">
          <el-icon :size="40"><Connection /></el-icon>
        </div>
        <h1 class="title">LINK</h1>
        <p class="subtitle">智能管理平台</p>
      </div>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="social-login">
        <div class="divider">
          <span>其他登录方式</span>
        </div>
        <div class="social-icons">
          <el-tooltip content="GitHub 登录" placement="top">
            <div class="social-icon" @click="socialLogin('github')">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                <path d="M12 0C5.37 0 0 5.37 0 12c0 5.31 3.435 9.795 8.205 11.385.6.105.825-.255.825-.57 0-.285-.015-1.23-.015-2.235-3.015.555-3.795-.735-4.035-1.41-.135-.345-.72-1.41-1.23-1.695-.42-.225-1.02-.78-.015-.795.945-.015 1.62.87 1.845 1.23 1.08 1.815 2.805 1.305 3.495.99.105-.78.42-1.305.765-1.605-2.67-.3-5.46-1.335-5.46-5.925 0-1.305.465-2.385 1.23-3.225-.12-.3-.54-1.53.12-3.18 0 0 1.005-.315 3.3 1.23.96-.27 1.98-.405 3-.405s2.04.135 3 .405c2.295-1.56 3.3-1.23 3.3-1.23.66 1.65.24 2.88.12 3.18.765.84 1.23 1.905 1.23 3.225 0 4.605-2.805 5.625-5.475 5.925.435.375.81 1.095.81 2.22 0 1.605-.015 2.895-.015 3.3 0 .315.225.69.825.57A12.02 12.02 0 0024 12c0-6.63-5.37-12-12-12z"/>
              </svg>
            </div>
          </el-tooltip>
          <el-tooltip content="Gitee 登录" placement="top">
            <div class="social-icon" @click="socialLogin('gitee')">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                <path d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm6.24 14.4H12c-.48 0-.84-.36-.84-.84V8.4c0-.48.36-.84.84-.84h6.24c.48 0 .84.36.84.84v5.16c0 .48-.36.84-.84.84z"/>
              </svg>
            </div>
          </el-tooltip>
        </div>
      </div>
      
      <div class="footer-text">
        <span>默认账号: admin / admin123</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: 'admin123'
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      await userStore.login(form)
      ElMessage.success('登录成功')
      
      const redirect = route.query.redirect as string
      router.push(redirect || '/')
    } catch (error) {
      // 错误已在拦截器处理
    } finally {
      loading.value = false
    }
  })
}

const socialLogin = (type: string) => {
  window.location.href = `/api/auth/oauth2/${type}`
}
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: $bg-darker;
  position: relative;
  overflow: hidden;
}

// 背景动画
.bg-animation {
  position: absolute;
  inset: 0;
  pointer-events: none;
  
  .grid-lines {
    position: absolute;
    inset: 0;
    background-image: 
      linear-gradient(rgba(0, 240, 255, 0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(0, 240, 255, 0.03) 1px, transparent 1px);
    background-size: 50px 50px;
    animation: gridMove 20s linear infinite;
  }
  
  .glow-orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.4;
    animation: float 8s ease-in-out infinite;
    
    &.orb-1 {
      width: 400px;
      height: 400px;
      background: $primary-color;
      top: -100px;
      right: -100px;
    }
    
    &.orb-2 {
      width: 300px;
      height: 300px;
      background: $accent-color;
      bottom: -50px;
      left: -50px;
      animation-delay: -4s;
    }
  }
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(30px, -30px); }
}

// 登录卡片
.login-card {
  width: 420px;
  padding: $spacing-xl;
  background: rgba(18, 18, 26, 0.9);
  border: 1px solid $border-color;
  border-radius: $radius-xl;
  box-shadow: $shadow-card, $shadow-glow;
  backdrop-filter: blur(20px);
  position: relative;
  z-index: 1;
  
  &::before {
    content: '';
    position: absolute;
    inset: -1px;
    border-radius: $radius-xl;
    padding: 1px;
    background: linear-gradient(135deg, $primary-color, transparent 50%, $accent-color);
    -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    -webkit-mask-composite: xor;
    mask-composite: exclude;
    pointer-events: none;
  }
}

.card-header {
  text-align: center;
  margin-bottom: $spacing-xl;
  
  .logo {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 72px;
    height: 72px;
    background: $primary-light;
    border-radius: 50%;
    color: $primary-color;
    margin-bottom: $spacing-md;
    box-shadow: $shadow-glow-strong;
    animation: pulse 2s ease-in-out infinite;
  }
  
  .title {
    font-size: 32px;
    font-weight: 700;
    letter-spacing: 8px;
    background: linear-gradient(90deg, $primary-color, $accent-color);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: $spacing-xs;
  }
  
  .subtitle {
    color: $text-muted;
    font-size: $font-size-sm;
  }
}

@keyframes pulse {
  0%, 100% { box-shadow: $shadow-glow; }
  50% { box-shadow: $shadow-glow-strong; }
}

.login-form {
  .el-form-item {
    margin-bottom: $spacing-lg;
  }
  
  .login-btn {
    width: 100%;
    height: 48px;
    font-size: $font-size-lg;
    font-weight: 500;
    letter-spacing: 4px;
  }
}

.social-login {
  margin-top: $spacing-lg;
  
  .divider {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-md;
    
    &::before,
    &::after {
      content: '';
      flex: 1;
      height: 1px;
      background: $border-color;
    }
    
    span {
      padding: 0 $spacing-md;
      color: $text-muted;
      font-size: $font-size-xs;
    }
  }
  
  .social-icons {
    display: flex;
    justify-content: center;
    gap: $spacing-md;
    
    .social-icon {
      width: 44px;
      height: 44px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: $bg-input;
      border: 1px solid $border-color;
      border-radius: $radius-md;
      color: $text-secondary;
      cursor: pointer;
      transition: all $transition-normal;
      
      &:hover {
        color: $primary-color;
        border-color: $primary-color;
        box-shadow: $shadow-glow;
        transform: translateY(-2px);
      }
    }
  }
}

.footer-text {
  margin-top: $spacing-lg;
  text-align: center;
  color: $text-muted;
  font-size: $font-size-xs;
}
</style>

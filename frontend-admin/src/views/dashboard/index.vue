<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">
          欢迎回来，<span class="highlight">{{ userStore.userInfo?.nickname || '用户' }}</span>
        </h1>
        <p class="welcome-desc">今天是个好日子，让我们开始工作吧！</p>
      </div>
      <div class="welcome-illustration">
        <el-icon :size="80" class="glow-icon"><Cpu /></el-icon>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.title">
        <div class="stat-icon" :style="{ background: stat.bgColor }">
          <el-icon :size="24" :style="{ color: stat.color }">
            <component :is="stat.icon" />
          </el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-title">{{ stat.title }}</div>
        </div>
        <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
          <el-icon><CaretTop v-if="stat.trend > 0" /><CaretBottom v-else /></el-icon>
          {{ Math.abs(stat.trend) }}%
        </div>
      </div>
    </div>
    
    <!-- 内容区域 -->
    <div class="content-grid">
      <!-- 快捷操作 -->
      <div class="card quick-actions">
        <div class="card-header">
          <h3>快捷操作</h3>
        </div>
        <div class="actions-grid">
          <div class="action-item" v-for="action in quickActions" :key="action.title" @click="handleAction(action)">
            <div class="action-icon" :style="{ background: action.bgColor }">
              <el-icon :size="20" :style="{ color: action.color }">
                <component :is="action.icon" />
              </el-icon>
            </div>
            <span class="action-title">{{ action.title }}</span>
          </div>
        </div>
      </div>
      
      <!-- AI 助手入口 -->
      <div class="card ai-entry" @click="$router.push('/ai/chat')">
        <div class="ai-content">
          <div class="ai-icon">
            <el-icon :size="48"><ChatDotRound /></el-icon>
          </div>
          <div class="ai-info">
            <h3>AI 智能助手</h3>
            <p>与 AI 对话，获取智能帮助</p>
          </div>
        </div>
        <div class="ai-arrow">
          <el-icon :size="24"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>
    
    <!-- 系统信息 -->
    <div class="card system-info">
      <div class="card-header">
        <h3>系统信息</h3>
      </div>
      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">系统版本</span>
          <span class="info-value">Link v1.0.0</span>
        </div>
        <div class="info-item">
          <span class="info-label">技术栈</span>
          <span class="info-value">Spring Boot 3 + Vue 3</span>
        </div>
        <div class="info-item">
          <span class="info-label">当前角色</span>
          <span class="info-value">
            <el-tag v-for="role in userStore.userInfo?.roles" :key="role" size="small">
              {{ role }}
            </el-tag>
          </span>
        </div>
        <div class="info-item">
          <span class="info-label">登录时间</span>
          <span class="info-value">{{ new Date().toLocaleString() }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const stats = ref([
  { title: '用户总数', value: '1,234', icon: 'User', color: '#00f0ff', bgColor: 'rgba(0, 240, 255, 0.15)', trend: 12 },
  { title: '今日访问', value: '856', icon: 'View', color: '#bf00ff', bgColor: 'rgba(191, 0, 255, 0.15)', trend: 8 },
  { title: 'AI 对话数', value: '2,456', icon: 'ChatDotRound', color: '#00ff88', bgColor: 'rgba(0, 255, 136, 0.15)', trend: 23 },
  { title: '系统消息', value: '12', icon: 'Bell', color: '#ffaa00', bgColor: 'rgba(255, 170, 0, 0.15)', trend: -5 }
])

const quickActions = ref([
  { title: '用户管理', icon: 'User', color: '#00f0ff', bgColor: 'rgba(0, 240, 255, 0.15)', path: '/system/user' },
  { title: '角色管理', icon: 'UserFilled', color: '#bf00ff', bgColor: 'rgba(191, 0, 255, 0.15)', path: '/system/role' },
  { title: '菜单管理', icon: 'Menu', color: '#00ff88', bgColor: 'rgba(0, 255, 136, 0.15)', path: '/system/menu' },
  { title: 'AI 对话', icon: 'ChatDotRound', color: '#ffaa00', bgColor: 'rgba(255, 170, 0, 0.15)', path: '/ai/chat' }
])

const handleAction = (action: any) => {
  router.push(action.path)
}
</script>

<style lang="scss" scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: $spacing-lg;
}

// 欢迎区域
.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-xl;
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.1) 0%, rgba(191, 0, 255, 0.1) 100%);
  border: 1px solid $border-color;
  border-radius: $radius-xl;
  
  .welcome-title {
    font-size: $font-size-xxl;
    font-weight: 600;
    margin-bottom: $spacing-sm;
    
    .highlight {
      color: $primary-color;
      text-shadow: 0 0 20px rgba(0, 240, 255, 0.5);
    }
  }
  
  .welcome-desc {
    color: $text-secondary;
  }
  
  .glow-icon {
    color: $primary-color;
    filter: drop-shadow(0 0 20px $primary-color);
    animation: float 3s ease-in-out infinite;
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

// 统计卡片
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-lg;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  padding: $spacing-lg;
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-lg;
  transition: all $transition-normal;
  
  &:hover {
    border-color: $primary-color;
    box-shadow: $shadow-hover;
    transform: translateY(-2px);
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: $radius-md;
  }
  
  .stat-info {
    flex: 1;
    
    .stat-value {
      font-size: $font-size-xl;
      font-weight: 600;
      color: $text-primary;
    }
    
    .stat-title {
      font-size: $font-size-sm;
      color: $text-muted;
    }
  }
  
  .stat-trend {
    font-size: $font-size-sm;
    display: flex;
    align-items: center;
    gap: 2px;
    
    &.up {
      color: $success-color;
    }
    
    &.down {
      color: $danger-color;
    }
  }
}

// 内容区域
.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: $spacing-lg;
}

.card {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  
  .card-header {
    margin-bottom: $spacing-md;
    
    h3 {
      font-size: $font-size-lg;
      font-weight: 500;
      color: $text-primary;
    }
  }
}

// 快捷操作
.quick-actions {
  .actions-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: $spacing-md;
  }
  
  .action-item {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    padding: $spacing-md;
    background: $bg-input;
    border-radius: $radius-md;
    cursor: pointer;
    transition: all $transition-normal;
    
    &:hover {
      background: $bg-card-hover;
      transform: translateX(4px);
      
      .action-icon {
        box-shadow: $shadow-glow;
      }
    }
    
    .action-icon {
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: $radius-md;
      transition: box-shadow $transition-normal;
    }
    
    .action-title {
      font-size: $font-size-sm;
      color: $text-secondary;
    }
  }
}

// AI 入口
.ai-entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  background: linear-gradient(135deg, rgba(0, 240, 255, 0.1) 0%, rgba(191, 0, 255, 0.1) 100%);
  transition: all $transition-normal;
  
  &:hover {
    border-color: $primary-color;
    box-shadow: $shadow-glow;
    
    .ai-arrow {
      transform: translateX(4px);
    }
  }
  
  .ai-content {
    display: flex;
    align-items: center;
    gap: $spacing-lg;
  }
  
  .ai-icon {
    width: 80px;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: $primary-light;
    border-radius: $radius-lg;
    color: $primary-color;
    box-shadow: $shadow-glow;
  }
  
  .ai-info {
    h3 {
      font-size: $font-size-lg;
      font-weight: 500;
      margin-bottom: $spacing-xs;
    }
    
    p {
      color: $text-muted;
      font-size: $font-size-sm;
    }
  }
  
  .ai-arrow {
    color: $text-muted;
    transition: transform $transition-normal;
  }
}

// 系统信息
.system-info {
  .info-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: $spacing-lg;
  }
  
  .info-item {
    display: flex;
    flex-direction: column;
    gap: $spacing-xs;
    
    .info-label {
      font-size: $font-size-sm;
      color: $text-muted;
    }
    
    .info-value {
      font-size: $font-size-base;
      color: $text-primary;
    }
  }
}

// 响应式
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .content-grid {
    grid-template-columns: 1fr;
  }
  
  .system-info .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

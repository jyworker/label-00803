<template>
  <div class="layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo">
        <div class="logo-icon">
          <el-icon :size="28"><Connection /></el-icon>
        </div>
        <span v-show="!isCollapsed" class="logo-text">LINK</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        router
      >
        <!-- 动态菜单 -->
        <template v-for="menu in userMenus" :key="menu.id">
          <!-- 目录类型 -->
          <el-sub-menu v-if="menu.menuType === 'M' && menu.children?.length" :index="menu.path">
            <template #title>
              <el-icon v-if="isValidIcon(menu.icon)"><component :is="menu.icon" /></el-icon>
              <el-icon v-else><Folder /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item 
              v-for="child in menu.children.filter((c: any) => c.menuType === 'C')" 
              :key="child.id" 
              :index="menu.path + '/' + child.path"
            >
              <el-icon v-if="isValidIcon(child.icon)"><component :is="child.icon" /></el-icon>
              <el-icon v-else><Document /></el-icon>
              <template #title>{{ child.menuName }}</template>
            </el-menu-item>
          </el-sub-menu>
          <!-- 菜单类型（顶级） -->
          <el-menu-item v-else-if="menu.menuType === 'C'" :index="menu.path">
            <el-icon v-if="isValidIcon(menu.icon)"><component :is="menu.icon" /></el-icon>
            <el-icon v-else><Document /></el-icon>
            <template #title>{{ menu.menuName }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>
    
    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 头部 -->
      <header class="header">
        <div class="header-left">
          <el-icon 
            class="collapse-btn" 
            :size="20" 
            @click="isCollapsed = !isCollapsed"
          >
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRoute?.meta?.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <!-- 内容区 -->
      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapsed = ref(false)

const activeMenu = computed(() => route.path)
const currentRoute = computed(() => route)

// 用户菜单
const userMenus = computed(() => userStore.userInfo?.menus || [])

// 验证图标名称是否为有效的 Element Plus 图标
const isValidIcon = (icon: string) => {
  if (!icon) return false
  return /^[A-Z][a-zA-Z]*$/.test(icon)
}

// 获取用户信息
onMounted(async () => {
  if (userStore.token && !userStore.userInfo) {
    await userStore.getUserInfo()
  }
})

const handleCommand = async (command: string) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await userStore.logout()
      router.push('/login')
    } catch {
      // 取消
    }
  }
}
</script>

<style lang="scss" scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: $sidebar-width;
  height: 100%;
  background: linear-gradient(180deg, $bg-darker 0%, $bg-dark 100%);
  border-right: 1px solid $border-color;
  transition: width $transition-normal;
  display: flex;
  flex-direction: column;
  
  &.collapsed {
    width: $sidebar-collapsed-width;
    
    .logo-text {
      display: none;
    }
  }
}

.logo {
  height: $header-height;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: $spacing-sm;
  border-bottom: 1px solid $border-color;
  
  .logo-icon {
    color: $primary-color;
    filter: drop-shadow(0 0 8px $primary-color);
  }
  
  .logo-text {
    font-size: $font-size-xl;
    font-weight: 700;
    color: $text-primary;
    letter-spacing: 4px;
    background: linear-gradient(90deg, $primary-color, $accent-color);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    text-shadow: 0 0 20px rgba(0, 240, 255, 0.5);
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: $header-height;
  padding: 0 $spacing-lg;
  background: $bg-card;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    
    .collapse-btn {
      cursor: pointer;
      color: $text-secondary;
      transition: color $transition-fast;
      
      &:hover {
        color: $primary-color;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      cursor: pointer;
      padding: $spacing-xs $spacing-sm;
      border-radius: $radius-md;
      transition: background $transition-fast;
      
      &:hover {
        background: $bg-card-hover;
      }
      
      .username {
        color: $text-primary;
        font-size: $font-size-sm;
      }
    }
  }
}

.content {
  flex: 1;
  padding: $spacing-lg;
  overflow: auto;
  background: $bg-dark;
}

// 路由过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// Element Plus 面包屑样式覆盖
:deep(.el-breadcrumb) {
  .el-breadcrumb__item {
    .el-breadcrumb__inner {
      color: $text-muted;
      
      &.is-link:hover {
        color: $primary-color;
      }
    }
    
    &:last-child .el-breadcrumb__inner {
      color: $text-secondary;
    }
  }
  
  .el-breadcrumb__separator {
    color: $text-muted;
  }
}
</style>

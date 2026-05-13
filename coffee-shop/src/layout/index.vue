<template>
  <div class="layout-container">
    <el-container class="main-container">
      <el-aside 
        :width="sidebarWidth"
        :class="{ 'sidebar-collapsed': isCollapsed }"
        class="sidebar"
      >
        <div class="logo-container">
          <div class="logo-content">
            <el-icon :size="32" color="#fff"><CoffeeCup /></el-icon>
            <span v-if="!isCollapsed" class="logo-text">咖啡店管理</span>
          </div>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapsed"
          :collapse-transition="false"
          router
          class="sidebar-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#ffd04b"
        >
          <template v-for="route in menuRoutes" :key="route.path">
            <el-sub-menu 
              v-if="route.children && route.children.length > 1"
              :index="route.path"
            >
              <template #title>
                <el-icon><component :is="route.meta.icon" /></el-icon>
                <span>{{ route.meta.title }}</span>
              </template>
              <el-menu-item
                v-for="child in route.children"
                :key="child.path"
                :index="`${route.path}/${child.path}`"
              >
                <span>{{ child.meta.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            
            <el-menu-item
              v-else
              :index="route.children ? `${route.path}/${route.children[0].path}` : route.path"
            >
              <el-icon><component :is="route.meta.icon" /></el-icon>
              <template #title>
                <span>{{ route.meta.title }}</span>
              </template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>
      
      <el-container class="main-content">
        <el-header class="header">
          <div class="header-left">
            <el-icon 
              class="collapse-btn"
              @click="toggleSidebar"
            >
              <Fold v-if="!isCollapsed" />
              <Expand v-else />
            </el-icon>
            <el-breadcrumb separator="/" class="breadcrumb">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-for="item in breadcrumbList" :key="item.path">
                {{ item.meta.title }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" icon="UserFilled" />
                <span class="username">{{ userInfo?.nickname || '管理员' }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="setting">
                    <el-icon><Setting /></el-icon>
                    系统设置
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="content-area">
          <router-view v-slot="{ Component, route }">
            <transition name="fade" mode="out-in">
              <component :is="Component" :key="route.fullPath" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAppStore } from '@/store/modules/app'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const isCollapsed = computed(() => appStore.sidebarCollapsed)
const sidebarWidth = computed(() => appStore.sidebarWidth)
const userInfo = computed(() => userStore.userInfo)

const menuRoutes = computed(() => {
  const routes = router.options.routes.filter(r => {
    return r.path !== '/login' && 
           r.path !== '/404' && 
           !r.meta?.hidden
  })
  
  return routes.map(r => {
    if (r.path === '/') {
      return {
        path: '/dashboard',
        meta: { title: '数据控制台', icon: 'DataBoard' },
        children: [{ path: '', meta: { title: '数据控制台' } }]
      }
    }
    if (!r.meta || !r.meta.icon) {
      r.meta = { ...r.meta, icon: 'Menu' }
    }
    return r
  })
})

const activeMenu = computed(() => {
  const path = route.path
  if (path === '/' || path === '/dashboard') return '/dashboard'
  return path
})

const breadcrumbList = computed(() => {
  return route.matched.filter(r => r.meta?.title)
})

const toggleSidebar = () => {
  appStore.toggleSidebar()
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      ElMessage.info('个人中心功能开发中')
      break
    case 'setting':
      router.push('/setting/store')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
        ElMessage.success('已退出登录')
        router.push('/login')
      }).catch(() => {})
      break
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  width: 100%;
  height: 100%;
}

.main-container {
  height: 100%;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  
  &.sidebar-collapsed {
    .logo-text {
      display: none;
    }
  }
}

.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4a;
  border-bottom: 1px solid #1f2d3d;
  
  .logo-content {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .logo-text {
      color: #fff;
      font-size: 18px;
      font-weight: 600;
      white-space: nowrap;
    }
  }
}

.sidebar-menu {
  border: none;
  flex: 1;
  
  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 50px;
    line-height: 50px;
    
    &:hover {
      background-color: rgba(255, 255, 255, 0.1);
    }
  }
  
  :deep(.el-menu-item.is-active) {
    background-color: #409eff;
  }
}

.main-content {
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.header {
  height: 60px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .collapse-btn {
    font-size: 20px;
    cursor: pointer;
    color: #606266;
    
    &:hover {
      color: #409eff;
    }
  }
  
  .breadcrumb {
    font-size: 14px;
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    padding: 0 8px;
    border-radius: 4px;
    
    &:hover {
      background-color: #f5f7fa;
    }
    
    .username {
      font-size: 14px;
      color: #606266;
    }
  }
}

.content-area {
  padding: 0;
  overflow: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

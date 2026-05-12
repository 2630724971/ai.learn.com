<template>
  <div class="main-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <!-- Logo区域 -->
      <div class="sidebar-logo">
        <div class="logo-icon">🍜</div>
        <Transition name="fade">
          <span v-if="!isCollapsed" class="logo-text">餐饮管理系统</span>
        </Transition>
      </div>

      <!-- 导航菜单 -->
      <nav class="sidebar-nav">
        <RouterLink
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
        >
          <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
          <Transition name="fade">
            <span v-if="!isCollapsed" class="nav-label">{{ item.title }}</span>
          </Transition>
          <Transition name="fade">
            <span v-if="!isCollapsed && item.badge" class="nav-badge">{{ item.badge }}</span>
          </Transition>
        </RouterLink>
      </nav>

      <!-- 收缩按钮 -->
      <button class="collapse-btn" @click="toggleCollapse">
        <el-icon><ArrowLeft v-if="!isCollapsed" /><ArrowRight v-else /></el-icon>
      </button>
    </aside>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部导航栏 -->
      <header class="topbar">
        <div class="topbar-left">
          <!-- 面包屑 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="topbar-right">
          <!-- 消息提示 -->
          <el-badge :value="pendingOrders" :hidden="!pendingOrders" class="topbar-btn">
            <el-button circle text>
              <el-icon size="18"><Bell /></el-icon>
            </el-button>
          </el-badge>

          <!-- 全屏 -->
          <el-button circle text class="topbar-btn" @click="toggleFullscreen">
            <el-icon size="18"><FullScreen /></el-icon>
          </el-button>

          <!-- 用户信息 -->
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ authStore.realName?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ authStore.realName || authStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人信息
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon> 修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区域 -->
      <main class="content-area">
        <RouterView v-slot="{ Component }">
          <Transition name="slide-fade" mode="out-in">
            <component :is="Component" />
          </Transition>
        </RouterView>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isCollapsed = ref(false)
const pendingOrders = ref(0)

const menuItems = [
  { path: '/dashboard', title: '首页概况', icon: 'Odometer' },
  { path: '/dish', title: '菜品管理', icon: 'Food' },
  { path: '/order', title: '订单管理', icon: 'List' },
  { path: '/kitchen', title: '厨房看板', icon: 'SetUp' },
  { path: '/member', title: '会员管理', icon: 'User' },
  { path: '/inventory', title: '库存管理', icon: 'Box' },
  { path: '/report', title: '数据报表', icon: 'TrendCharts' },
  { path: '/system', title: '系统管理', icon: 'Setting' }
]

const currentTitle = computed(() => route.meta.title || '')

const isActive = (path) => route.path.startsWith(path)

const toggleCollapse = () => { isCollapsed.value = !isCollapsed.value }

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

const handleUserCommand = async (command) => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    authStore.logout()
    router.push('/login')
    ElMessage.success('已退出登录')
  }
}
</script>

<style scoped lang="scss">
.main-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* ===== 侧边栏 ===== */
.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #1E2235 0%, #16192A 100%);
  display: flex;
  flex-direction: column;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  position: relative;
  z-index: 100;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.3);

  &.collapsed {
    width: 64px;
  }
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  height: 70px;
  overflow: hidden;

  .logo-icon {
    font-size: 28px;
    flex-shrink: 0;
    width: 32px;
    text-align: center;
  }

  .logo-text {
    font-size: 16px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
    background: linear-gradient(135deg, #FF6B35, #FFA07A);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.sidebar-nav {
  flex: 1;
  padding: 12px 8px;
  overflow-y: auto;
  overflow-x: hidden;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 12px;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.65);
  text-decoration: none;
  margin-bottom: 4px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  overflow: hidden;
  position: relative;

  &:hover {
    background: rgba(255, 107, 53, 0.15);
    color: rgba(255, 255, 255, 0.9);
  }

  &.active {
    background: linear-gradient(135deg, #FF6B35, #E55A25);
    color: #fff;
    box-shadow: 0 4px 12px rgba(255, 107, 53, 0.4);

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 3px;
      height: 60%;
      background: #fff;
      border-radius: 0 2px 2px 0;
    }
  }
}

.nav-icon {
  font-size: 18px !important;
  flex-shrink: 0;
}

.nav-label {
  font-size: 14px;
  font-weight: 500;
}

.nav-badge {
  margin-left: auto;
  background: #FF6B35;
  color: white;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 10px;
}

.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px;
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  transition: color 0.2s;
  border-top: 1px solid rgba(255, 255, 255, 0.08);

  &:hover { color: rgba(255, 255, 255, 0.8); }
}

/* ===== 主内容 ===== */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

/* ===== 顶部导航 ===== */
.topbar {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #EBEEF5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.topbar-btn {
  margin: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;

  &:hover { background: #F5F7FA; }
}

.user-avatar {
  background: linear-gradient(135deg, #FF6B35, #E55A25);
  font-weight: 700;
  font-size: 14px;
}

.user-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

/* ===== 内容区域 ===== */
.content-area {
  flex: 1;
  overflow-y: auto;
  background: #F5F6F8;
}
</style>

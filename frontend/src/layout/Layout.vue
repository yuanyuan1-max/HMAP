<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
      <!-- <div class="logo">
        <img src="/logo.png" alt="HMap" v-if="!isCollapse" />
        <span v-if="!isCollapse">HMap</span>
        <el-icon v-else><Grid /></el-icon>
      </div> -->
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        
        <!-- 学生端菜单 -->
        <template v-if="userStore.userType === 'student'">
          <el-menu-item index="/teams">
            <el-icon><UserFilled /></el-icon>
            <span>团队管理</span>
          </el-menu-item>
          
          <el-menu-item index="/projects">
            <el-icon><FolderOpened /></el-icon>
            <span>项目管理</span>
          </el-menu-item>
          
          <el-menu-item index="/modules">
            <el-icon><Document /></el-icon>
            <span>模块管理</span>
          </el-menu-item>
          
          <el-menu-item index="/questions">
            <el-icon><QuestionFilled /></el-icon>
            <span>引导性题目</span>
          </el-menu-item>
          
          <!-- <el-menu-item index="/files">
            <el-icon><Folder /></el-icon>
            <span>文件管理</span>
          </el-menu-item> -->
        </template>
        
        <!-- 老师端菜单 -->
        <template v-if="userStore.userType === 'teacher'">
          <el-menu-item index="/teams">
            <el-icon><UserFilled /></el-icon>
            <span>团队管理</span>
          </el-menu-item>
          
          <el-menu-item index="/modules">
            <el-icon><Document /></el-icon>
            <span>模块管理</span>
          </el-menu-item>
          
          <!-- <el-menu-item index="/comments">
            <el-icon><ChatDotRound /></el-icon>
            <span>评论管理</span>
          </el-menu-item> -->
        </template>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-button
            type="text"
            @click="toggleCollapse"
            class="collapse-btn"
          >
            <el-icon><Expand v-if="isCollapse" /><Fold v-else /></el-icon>
          </el-button>
          
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item
              v-for="item in breadcrumbList"
              :key="item.path"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <!-- 制作者信息 -->
          <div class="creator-info">
            <span class="creator-label">制作者：</span>
            <span 
              class="creator-name" 
              @click="goToFeedback"
              title="点击反馈"
            >卢俊洋</span>
            <span class="creator-separator">·</span>
            <span 
              class="creator-name" 
              @click="goToFeedback"
              title="点击反馈"
            >张思远</span>
            <span class="creator-separator">·</span>
            <span 
              class="creator-name" 
              @click="goToFeedback"
              title="点击反馈"
            >窦鑫瑞</span>
          </div>
          
          <!-- 主题切换 -->
          <el-switch
            v-model="isDark"
            inline-prompt
            :active-icon="Moon"
            :inactive-icon="Sunny"
            @change="toggleTheme"
            class="theme-switch"
          />
          
          <!-- 用户信息 -->
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :src="userStore.avatar" :size="32">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  House,
  UserFilled,
  FolderOpened,
  Document,
  QuestionFilled,
  Folder,
  ChatDotRound,
  Expand,
  Fold,
  Moon,
  Sunny,
  User,
  ArrowDown,
  SwitchButton,
  Grid
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapse = ref(false)
const isDark = ref(false)

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 面包屑导航
const breadcrumbList = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched.map(item => ({
    path: item.path,
    title: item.meta.title
  }))
})

// 切换侧边栏折叠状态
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 切换主题
const toggleTheme = (value) => {
  const html = document.documentElement
  if (value) {
    html.classList.add('dark')
  } else {
    html.classList.remove('dark')
  }
  localStorage.setItem('theme', value ? 'dark' : 'light')
}

// 跳转到反馈页面
const goToFeedback = () => {
  router.push('/feedback')
}

// 处理用户下拉菜单命令
const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        userStore.logout()
        ElMessage.success('退出成功')
        router.push('/login')
      } catch {
        // 用户取消
      }
      break
  }
}

// 初始化主题
const initTheme = () => {
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme === 'dark') {
    isDark.value = true
    document.documentElement.classList.add('dark')
  }
}

// 监听路由变化，更新面包屑
watch(route, () => {
  // 路由变化时的处理逻辑
}, { immediate: true })

// 初始化
initTheme()
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background: var(--background-lighter);
  border-right: 1px solid var(--border-lighter);
  transition: width 0.3s;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid var(--border-lighter);
    
    img {
      height: 32px;
      margin-right: 8px;
    }
    
    span {
      font-size: 18px;
      font-weight: bold;
      color: var(--primary-color);
    }
  }
  
  .sidebar-menu {
    border: none;
    height: calc(100vh - 60px);
  }
}

.header {
  background: var(--background-lighter);
  border-bottom: 1px solid var(--border-lighter);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    
    .collapse-btn {
      margin-right: 20px;
      font-size: 18px;
    }
    
    .breadcrumb {
      font-size: 14px;
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .creator-info {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 6px 12px;
      background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
      border-radius: 20px;
      border: 1px solid #dee2e6;
      
      .creator-label {
        font-size: 12px;
        color: #6c757d;
        font-weight: 500;
      }
      
      .creator-name {
        font-size: 13px;
        color: #409eff;
        font-weight: 600;
        cursor: pointer;
        padding: 2px 6px;
        border-radius: 8px;
        transition: all 0.3s ease;
        
        &:hover {
          background: rgba(64, 158, 255, 0.1);
          color: #337ecc;
          transform: translateY(-1px);
        }
      }
      
      .creator-separator {
        color: #adb5bd;
        font-weight: bold;
        font-size: 14px;
      }
    }
    
    .theme-switch {
      --el-switch-on-color: var(--primary-color);
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 8px 12px;
      border-radius: 6px;
      transition: background-color 0.3s;
      
      &:hover {
        background: var(--background-light);
      }
      
      .username {
        font-size: 14px;
        color: var(--text-primary);
      }
    }
  }
}

.main-content {
  background: var(--background-base);
  padding: 0;
  overflow-y: auto;
}

// 响应式
@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    height: 100vh;
    z-index: 1000;
    transform: translateX(-100%);
    transition: transform 0.3s;
    
    &.show {
      transform: translateX(0);
    }
  }
  
  .header {
    padding: 0 15px;
    
    .header-left {
      .breadcrumb {
        display: none;
      }
    }
    
    .header-right {
      gap: 15px;
      
      .user-info .username {
        display: none;
      }
    }
  }
}
</style>

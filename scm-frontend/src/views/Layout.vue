<template>
  <div class="layout-container">
    <!-- 左侧导航菜单 -->
    <el-aside width="200px" class="layout-aside">
      <div class="aside-logo">
        <h3>SCM系统</h3>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical-demo"
        router
        @open="handleOpen"
        @close="handleClose"
      >
        <el-menu-item index="/dashboard">
          <el-icon><House /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-sub-menu index="2">
          <template #title>
            <el-icon><ShoppingCart /></el-icon>
            <span>采购管理</span>
          </template>
          <el-menu-item index="2-1">采购订单</el-menu-item>
          <el-menu-item index="2-2">供应商管理</el-menu-item>
          <el-menu-item index="2-3">采购报表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>库存管理</span>
          </template>
          <el-menu-item index="3-1">库存查询</el-menu-item>
          <el-menu-item index="3-2">库存预警</el-menu-item>
          <el-menu-item index="3-3">库存报表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="4">
          <template #title>
            <el-icon><Goods /></el-icon>
            <span>销售管理</span>
          </template>
          <el-menu-item index="4-1">销售订单</el-menu-item>
          <el-menu-item index="4-2">客户管理</el-menu-item>
          <el-menu-item index="4-3">销售报表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="5">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="5-1">用户管理</el-menu-item>
          <el-menu-item index="5-2">角色管理</el-menu-item>
          <el-menu-item index="5-3">菜单管理</el-menu-item>
          <el-menu-item index="5-4">租户管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <!-- 右侧主内容区 -->
    <el-container class="layout-main">
      <!-- 顶部Header -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="header-toggle" @click="toggleCollapse">
            <Menu /></el-icon>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="header-user">
              <el-icon><User /></el-icon>
              管理员
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>设置</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="layout-content">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { House, ShoppingCart, Box, Goods, Setting, Menu, User, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const isCollapse = ref(false)

// 计算当前激活的菜单
const activeMenu = computed(() => {
  const path = route.path
  if (path === '/') return '/dashboard'
  return path
})

const handleOpen = (key, keyPath) => {
  console.log(key, keyPath)
}

const handleClose = (key, keyPath) => {
  console.log(key, keyPath)
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleLogout = () => {
  localStorage.removeItem('token')
  ElMessage.success('退出登录成功')
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.layout-aside {
  background-color: #001529;
  color: #fff;
}

.aside-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 60px;
  background-color: #002140;
}

.aside-logo h3 {
  margin: 0;
  color: #fff;
  font-size: 18px;
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.layout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-toggle {
  cursor: pointer;
  font-size: 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.header-user {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.3s;
}

.header-user:hover {
  background-color: #f5f7fa;
}

.header-user .el-icon {
  margin-right: 5px;
}

.layout-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
}

:deep(.el-menu) {
  background-color: #001529;
  border-right: none;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  color: #fff;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: #002140;
}

:deep(.el-menu-item.is-active) {
  background-color: #1890ff;
  color: #fff;
}

:deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
  background-color: #002140;
}
</style>
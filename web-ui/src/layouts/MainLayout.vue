<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as Icons from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { filterMenus } from '@/router'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const menus = computed(() => filterMenus(auth.permissions))
const activeMenu = computed(() => route.path)

function resolveIcon(name: string) {
  return (Icons as Record<string, unknown>)[name]
}

function handleLogout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="layout__aside">
      <div class="layout__brand">
        <span class="layout__brand-icon">AI</span>
        <span class="layout__brand-text">技能培训平台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#001529"
        text-color="#ffffffa6"
        active-text-color="#fff"
        class="layout__menu"
      >
        <template v-for="item in menus" :key="item.path">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              <el-icon><component :is="resolveIcon(child.icon)" /></el-icon>
              <span>{{ child.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout__header">
        <div class="layout__header-left">
          <span class="layout__page-title">{{ route.meta.title }}</span>
        </div>
        <div class="layout__header-right">
          <el-dropdown>
            <span class="layout__user">
              <el-icon><User /></el-icon>
              {{ auth.displayName }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout__main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped lang="scss">
.layout {
  min-height: 100vh;

  &__aside {
    background: #001529;
    display: flex;
    flex-direction: column;
  }

  &__brand {
    height: 56px;
    display: flex;
    align-items: center;
    padding: 0 16px;
    gap: 10px;
    border-bottom: 1px solid #ffffff14;
  }

  &__brand-icon {
    width: 32px;
    height: 32px;
    background: #409eff;
    border-radius: 6px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-weight: 700;
    font-size: 13px;
  }

  &__brand-text {
    color: #fff;
    font-size: 15px;
    font-weight: 600;
    white-space: nowrap;
  }

  &__menu {
    border-right: none;
    flex: 1;
    overflow-y: auto;
  }

  &__header {
    background: #fff;
    border-bottom: 1px solid #ebeef5;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    height: 56px;
  }

  &__page-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  &__user {
    display: flex;
    align-items: center;
    gap: 6px;
    cursor: pointer;
    color: #606266;
  }

  &__main {
    background: #f5f7fa;
    padding: 20px;
    min-height: calc(100vh - 56px);
  }
}
</style>

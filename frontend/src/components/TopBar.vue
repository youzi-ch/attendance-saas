<template>
  <header class="topbar">
    <h2 class="topbar__title">{{ title }}</h2>
    <div class="topbar__right">
      <el-input class="topbar__search" placeholder="搜索" :prefix-icon="Search" />
      <el-badge :value="3" class="topbar__bell">
        <el-icon :size="18"><Bell /></el-icon>
      </el-badge>
      <el-dropdown @command="onCmd">
        <span class="topbar__user">
          <el-avatar :size="32" class="av">{{ initial }}</el-avatar>
          <span>{{ name }}</span>
          <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, Bell, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

const title = computed(() => route.meta.title || '工作台')
const name = computed(() => user.name || '用户')
const initial = computed(() => (name.value || '用').slice(0, 1))

function onCmd(cmd) {
  if (cmd === 'logout') {
    user.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.topbar {
  height: 64px;
  background: var(--surface);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
}
.topbar__title { font-size: 18px; font-weight: 600; margin: 0; color: var(--text-1); }
.topbar__right { display: flex; align-items: center; gap: 20px; }
.topbar__search { width: 240px; }
.topbar__bell { display: flex; align-items: center; color: var(--text-2); cursor: pointer; }
.topbar__user {
  display: flex; align-items: center; gap: 8px;
  cursor: pointer; color: var(--text-1); font-size: 14px;
}
.topbar__user .av { background: var(--brand); color: #fff; font-size: 14px; }
</style>

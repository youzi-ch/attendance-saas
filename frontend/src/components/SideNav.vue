<template>
  <aside class="sidenav">
    <div class="sidenav__logo">
      <span class="dot" /> 考勤审批
    </div>
    <nav class="sidenav__nav">
      <router-link v-for="item in items" :key="item.to" :to="item.to" class="sidenav__item">
        <span class="bar" />
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
      </router-link>
    </nav>
    <div class="sidenav__foot">v1.0 · 多租户 SaaS</div>
  </aside>
</template>

<script setup>
import { Odometer, Clock, Tickets, User, DataLine } from '@element-plus/icons-vue'

const items = [
  { to: '/dashboard', label: '工作台', icon: Odometer },
  { to: '/attendance', label: '考勤打卡', icon: Clock },
  { to: '/approval', label: '审批中心', icon: Tickets },
  { to: '/organization', label: '组织管理', icon: User },
  { to: '/report', label: '数据看板', icon: DataLine }
]
</script>

<style scoped>
.sidenav {
  width: var(--sidebar-w);
  background: var(--surface);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  padding: 16px 12px;
  flex-shrink: 0;
}
.sidenav__logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  font-size: 16px;
  padding: 8px 12px 20px;
  color: var(--text-1);
}
.sidenav__logo .dot {
  width: 14px; height: 14px;
  border-radius: 5px;
  background: linear-gradient(135deg, var(--brand), var(--gold));
}
.sidenav__nav { display: flex; flex-direction: column; gap: 4px; flex: 1; }
.sidenav__item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  height: 44px;
  padding: 0 12px;
  border-radius: 8px;
  color: var(--text-2);
  font-size: 14px;
}
.sidenav__item .bar {
  position: absolute;
  left: 0; top: 9px; bottom: 9px;
  width: 3px;
  border-radius: 3px;
  background: var(--brand);
  opacity: 0;
}
.sidenav__item:hover { background: var(--bg); color: var(--text-1); }
.sidenav__item.router-link-active {
  background: var(--brand-tint);
  color: var(--brand-hover);
  font-weight: 600;
}
.sidenav__item.router-link-active .bar { opacity: 1; }
.sidenav__foot { color: var(--text-3); font-size: 12px; padding: 12px; }
</style>

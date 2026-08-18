<template>
  <div class="dashboard">
    <div class="stat-row">
      <AppCard v-for="s in stats" :key="s.label" :title="s.label">
        <div class="stat">
          <div class="stat__num" :style="{ color: s.color }">{{ s.value }}</div>
          <div class="stat__sub">{{ s.sub }}</div>
        </div>
      </AppCard>
    </div>

    <div class="block-row">
      <AppCard title="今日打卡" class="block-row__clock">
        <div class="clock">
          <div class="clock__time">{{ now }}</div>
          <StatusPill status="pending" label="未打卡" />
          <AppButton class="clock__btn" @click="onClock">立即打卡</AppButton>
        </div>
      </AppCard>

      <AppCard title="待我审批" class="block-row__todo">
        <el-empty description="暂无待办（M2 审批模块接入后展示）" :image-size="80" />
      </AppCard>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import AppCard from '@/components/AppCard.vue'
import StatusPill from '@/components/StatusPill.vue'
import AppButton from '@/components/AppButton.vue'

const stats = [
  { label: '今日打卡', value: '未打', sub: '点击右侧立即打卡', color: 'var(--text-1)' },
  { label: '待我审批', value: '0', sub: '本周', color: 'var(--brand)' },
  { label: '本月出勤率', value: '—', sub: 'M2 统计接入', color: 'var(--success)' },
  { label: '异常次数', value: '0', sub: '迟到/缺卡', color: 'var(--danger)' }
]

const now = ref('')
let timer = null
function tick() {
  now.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
}
function onClock() {
  ElMessage.info('打卡接口将在 M3 考勤模块接入')
}

onMounted(() => { tick(); timer = setInterval(tick, 1000) })
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 24px; }
.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.stat__num { font-size: 30px; font-weight: 700; line-height: 1.2; }
.stat__sub { font-size: 12px; color: var(--text-3); margin-top: 4px; }
.block-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.clock { display: flex; flex-direction: column; align-items: center; gap: 16px; padding: 12px 0; }
.clock__time { font-size: 40px; font-weight: 700; font-variant-numeric: tabular-nums; color: var(--text-1); }
.clock__btn { width: 220px; }
</style>

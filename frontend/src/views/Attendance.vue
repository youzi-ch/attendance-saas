<template>
  <div class="att">
    <!-- 上行：今日打卡 + 本月统计 -->
    <div class="att__top">
      <AppCard class="att__clock" title="今日打卡">
        <div class="clock">
          <div class="clock__time">{{ nowTime }}</div>
          <div class="clock__date">{{ nowDate }}</div>
          <div class="clock__status">
            <StatusPill :status="todayMeta.key" :label="todayMeta.label" />
          </div>
          <div v-if="today.clockIn" class="clock__row">上班：{{ today.clockIn }}</div>
          <div v-if="today.clockOut" class="clock__row">下班：{{ today.clockOut }}</div>
          <div class="clock__actions">
            <AppButton type="primary" block :disabled="today.clockedIn" @click="onClock">
              {{ today.clockedIn ? '已上班打卡' : '上班打卡' }}
            </AppButton>
            <AppButton type="success" block :disabled="!today.clockedIn || today.clockedOut" @click="onClock">
              {{ today.clockedOut ? '已下班打卡' : '下班打卡' }}
            </AppButton>
          </div>
        </div>
      </AppCard>

      <AppCard class="att__stat" title="本月统计">
        <div class="kpi-grid">
          <div class="kpi">
            <div class="kpi__num">{{ stats.attendanceRate }}<span class="kpi__unit">%</span></div>
            <div class="kpi__label">出勤率</div>
          </div>
          <div class="kpi">
            <div class="kpi__num">{{ stats.avgWorkHours }}<span class="kpi__unit">h</span></div>
            <div class="kpi__label">平均工时</div>
          </div>
          <div class="kpi kpi--normal">
            <div class="kpi__num">{{ stats.normalCount }}</div>
            <div class="kpi__label">正常</div>
          </div>
          <div class="kpi kpi--late">
            <div class="kpi__num">{{ stats.lateCount }}</div>
            <div class="kpi__label">迟到</div>
          </div>
          <div class="kpi kpi--early">
            <div class="kpi__num">{{ stats.earlyCount }}</div>
            <div class="kpi__label">早退</div>
          </div>
          <div class="kpi kpi--total">
            <div class="kpi__num">{{ stats.totalDays }}</div>
            <div class="kpi__label">打卡天数</div>
          </div>
        </div>
      </AppCard>
    </div>

    <!-- 下行：本月打卡记录 -->
    <AppCard class="att__records" title="本月打卡记录">
      <template #header>
        <div class="card-head">
          <span>本月打卡记录</span>
          <div class="filters">
            <el-date-picker
              v-model="month"
              type="month"
              value-format="YYYY-MM"
              placeholder="选择月份"
              @change="loadAll"
              style="width: 150px"
            />
            <el-select
              v-if="!isStaff"
              v-model="filterDeptId"
              placeholder="全部部门"
              clearable
              @change="loadAll"
              style="width: 180px"
            >
              <el-option v-for="d in flatDepts" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="records" class="rec-table" row-key="id">
        <el-table-column prop="date" label="日期" min-width="120" />
        <el-table-column label="上班" min-width="150">
          <template #default="{ row }">{{ row.clockIn || '—' }}</template>
        </el-table-column>
        <el-table-column label="下班" min-width="150">
          <template #default="{ row }">{{ row.clockOut || '—' }}</template>
        </el-table-column>
        <el-table-column label="工时" min-width="90">
          <template #default="{ row }">{{ row.workHours != null ? row.workHours + ' h' : '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <StatusPill :status="statusMeta(row.status).key" :label="statusMeta(row.status).label" />
          </template>
        </el-table-column>
        <template #empty><el-empty description="本月暂无打卡记录" /></template>
      </el-table>

      <el-pagination
        class="rec-pager"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="onPageChange"
      />
    </AppCard>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import AppCard from '@/components/AppCard.vue'
import AppButton from '@/components/AppButton.vue'
import StatusPill from '@/components/StatusPill.vue'
import { useUserStore } from '@/store/user'
import { clockIn as apiClockIn, getToday, getRecords, getStatistics } from '@/api/attendance'
import { getDeptTree } from '@/api/organization'

const user = useUserStore()
const isStaff = computed(() => user.role === 'STAFF')

// 实时时钟
const now = ref(new Date())
let timer = null
const pad = (n) => String(n).padStart(2, '0')
const nowTime = computed(() => `${pad(now.value.getHours())}:${pad(now.value.getMinutes())}:${pad(now.value.getSeconds())}`)
const nowDate = computed(() =>
  `${now.value.getFullYear()}年${now.value.getMonth() + 1}月${now.value.getDate()}日 周${'日一二三四五六'[now.value.getDay()]}`)

const STATUS_META = {
  NORMAL: { key: 'normal', label: '正常' },
  LATE: { key: 'late', label: '迟到' },
  EARLY: { key: 'late', label: '早退' },
  ABSENT: { key: 'disabled', label: '缺勤' }
}
const statusMeta = (s) => STATUS_META[s] || { key: 'disabled', label: s || '—' }

const today = reactive({ date: '', clockIn: '', clockOut: '', status: '', clockedIn: false, clockedOut: false })
const todayMeta = computed(() => {
  if (!today.clockedIn) return { key: 'disabled', label: '未打卡' }
  if (!today.clockedOut) return { key: 'normal', label: '已上班' }
  return { key: 'normal', label: '已下班' }
})

const stats = reactive({ totalDays: 0, normalCount: 0, lateCount: 0, earlyCount: 0, absentCount: 0, avgWorkHours: 0, attendanceRate: 0 })

const records = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const month = ref(currentMonth())
const filterDeptId = ref(null)
const loading = ref(false)

const deptTree = ref([])
const flatDepts = computed(() => {
  const out = []
  const walk = (list) => list.forEach((d) => { out.push(d); if (d.children?.length) walk(d.children) })
  walk(deptTree.value)
  return out
})

function currentMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}`
}

onMounted(() => {
  timer = setInterval(() => { now.value = new Date() }, 1000)
  if (!isStaff.value) loadTree()
  loadAll()
})
onUnmounted(() => timer && clearInterval(timer))

async function loadTree() {
  deptTree.value = await getDeptTree()
}
async function loadAll() {
  await Promise.all([loadToday(), loadRecords(), loadStats()])
}
async function loadToday() {
  const t = await getToday()
  Object.assign(today, { date: t.date || '', clockIn: t.clockIn || '', clockOut: t.clockOut || '', status: t.status || '', clockedIn: !!t.clockedIn, clockedOut: !!t.clockedOut })
}
async function loadRecords() {
  loading.value = true
  try {
    const res = await getRecords({ month: month.value, deptId: filterDeptId.value || undefined, page: page.value, size: size.value })
    records.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}
async function loadStats() {
  const s = await getStatistics({ month: month.value, deptId: filterDeptId.value || undefined })
  Object.assign(stats, s)
}
async function onClock() {
  const res = await apiClockIn()
  const tip = res.type === 'IN' ? '上班打卡成功' : res.type === 'OUT' ? '下班打卡成功' : '今日打卡已完成'
  ElMessage.success(tip)
  await loadAll()
}
function onPageChange(p) {
  page.value = p
  loadRecords()
}
</script>

<style scoped>
.att { display: flex; flex-direction: column; gap: 16px; }
.att__top { display: grid; grid-template-columns: 360px 1fr; gap: 16px; align-items: stretch; }

.clock { display: flex; flex-direction: column; align-items: center; gap: 10px; padding: 8px 0; }
.clock__time { font-size: 40px; font-weight: 700; color: var(--brand-hover); font-variant-numeric: tabular-nums; }
.clock__date { font-size: 14px; color: var(--text-2); }
.clock__status { margin: 4px 0 8px; }
.clock__row { font-size: 13px; color: var(--text-2); }
.clock__actions { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; width: 100%; margin-top: 12px; }

.kpi-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; padding: 6px 0; }
.kpi { background: var(--bg); border: 1px solid var(--border); border-radius: var(--radius-card); padding: 16px; text-align: center; }
.kpi__num { font-size: 28px; font-weight: 700; color: var(--text-1); font-variant-numeric: tabular-nums; }
.kpi__unit { font-size: 14px; font-weight: 500; color: var(--text-3); margin-left: 2px; }
.kpi__label { margin-top: 4px; font-size: 13px; color: var(--text-2); }
.kpi--normal .kpi__num { color: var(--success); }
.kpi--late .kpi__num { color: var(--danger); }
.kpi--early .kpi__num { color: var(--warning); }

.card-head { display: flex; align-items: center; justify-content: space-between; width: 100%; }
.filters { display: flex; gap: 10px; }
.rec-table { width: 100%; }
.rec-pager { margin-top: 14px; justify-content: flex-end; }

@media (max-width: 920px) {
  .att__top { grid-template-columns: 1fr; }
  .kpi-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>

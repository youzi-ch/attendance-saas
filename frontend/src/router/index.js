import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'
import MainLayout from '@/layout/MainLayout.vue'
import Login from '@/views/Login.vue'
import Dashboard from '@/views/Dashboard.vue'
import Attendance from '@/views/Attendance.vue'
import Approval from '@/views/Approval.vue'
import Organization from '@/views/Organization.vue'
import Report from '@/views/Report.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: Dashboard, meta: { title: '工作台' } },
      { path: 'attendance', name: 'Attendance', component: Attendance, meta: { title: '考勤打卡' } },
      { path: 'approval', name: 'Approval', component: Approval, meta: { title: '审批中心' } },
      { path: 'organization', name: 'Organization', component: Organization, meta: { title: '组织管理' } },
      { path: 'report', name: 'Report', component: Report, meta: { title: '数据看板' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = getToken()
  if (!token && to.name !== 'Login') return { name: 'Login' }
  if (token && to.name === 'Login') return { name: 'Dashboard' }
  return true
})

export default router

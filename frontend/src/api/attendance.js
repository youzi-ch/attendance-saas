import request from '@/utils/request'

// 上班/下班打卡
export function clockIn() {
  return request.post('/attendance/clock-in')
}
// 当前用户今日状态
export function getToday() {
  return request.get('/attendance/today')
}
// 打卡记录（?month&deptId&page&size）
export function getRecords(params) {
  return request.get('/attendance/records', { params })
}
// 月度统计（?month&deptId）
export function getStatistics(params) {
  return request.get('/attendance/statistics', { params })
}

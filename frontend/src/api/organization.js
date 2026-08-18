import request from '@/utils/request'

// 部门树
export function getDeptTree() {
  return request.get('/organization/departments/tree')
}
export function createDept(data) {
  return request.post('/organization/departments', data)
}
export function updateDept(id, data) {
  return request.put(`/organization/departments/${id}`, data)
}
export function deleteDept(id) {
  return request.delete(`/organization/departments/${id}`)
}

// 员工
export function getEmployees(params) {
  return request.get('/organization/employees', { params })
}
export function getLeaders() {
  return request.get('/organization/employees/leaders')
}
export function createEmployee(data) {
  return request.post('/organization/employees', data)
}
export function updateEmployee(id, data) {
  return request.put(`/organization/employees/${id}`, data)
}
export function changeRole(id, data) {
  return request.post(`/organization/employees/${id}/role`, data)
}

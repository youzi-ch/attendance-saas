// token 存取（localStorage 持久化）
const KEY = 'attendance_token'

export function getToken() {
  return localStorage.getItem(KEY)
}
export function setToken(token) {
  localStorage.setItem(KEY, token)
}
export function removeToken() {
  localStorage.removeItem(KEY)
}

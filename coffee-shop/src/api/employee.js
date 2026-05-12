import http from '@/utils/request'

export function getEmployeeList(params) {
  return http.get('/admin/employee/list', { params })
}

export function getEmployeeDetail(id) {
  return http.get(`/admin/employee/info/${id}`)
}

export function addEmployee(data) {
  return http.post('/admin/employee/add', data)
}

export function updateEmployee(data) {
  return http.post('/admin/employee/update', data)
}

export function deleteEmployee(id) {
  return http.post(`/admin/employee/delete/${id}`)
}

export function toggleEmployeeStatus(id, status) {
  return http.post(`/admin/employee/toggle/${id}?status=${status}`)
}

export function resetPassword(id) {
  return http.post(`/admin/employee/reset/${id}`)
}

export function getRoleList(params) {
  return http.get('/admin/employee/roles', { params })
}

export function getRoleDetail(id) {
  return http.get(`/admin/role/detail/${id}`)
}

export function addRole(data) {
  return http.post('/admin/role/add', data)
}

export function updateRole(data) {
  return http.post('/admin/role/update', data)
}

export function deleteRole(id) {
  return http.post(`/admin/role/delete/${id}`)
}

export function getPermissionList() {
  return http.get('/admin/role/permissions')
}

export function getRolePermissions(roleId) {
  return http.get(`/admin/role/permissionIds/${roleId}`)
}

export function assignPermissions(data) {
  return http.post('/admin/role/assignPermissions', data)
}

export default {
  getEmployeeList,
  getEmployeeDetail,
  addEmployee,
  updateEmployee,
  deleteEmployee,
  toggleEmployeeStatus,
  resetPassword,
  getRoleList,
  getRoleDetail,
  addRole,
  updateRole,
  deleteRole,
  getPermissionList,
  getRolePermissions,
  assignPermissions
}

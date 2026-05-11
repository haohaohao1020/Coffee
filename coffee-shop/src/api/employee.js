import http from '@/utils/request'

export function getEmployeeList(params) {
  return http.get('/employee/list', { params })
}

export function getEmployeeDetail(id) {
  return http.get(`/employee/detail/${id}`)
}

export function addEmployee(data) {
  return http.post('/employee/add', data)
}

export function updateEmployee(data) {
  return http.post('/employee/update', data)
}

export function deleteEmployee(id) {
  return http.post('/employee/delete', { id })
}

export function toggleEmployeeStatus(id, status) {
  return http.post('/employee/status', { id, status })
}

export function getRoleList(params) {
  return http.get('/role/list', { params })
}

export function getRoleDetail(id) {
  return http.get(`/role/detail/${id}`)
}

export function addRole(data) {
  return http.post('/role/add', data)
}

export function updateRole(data) {
  return http.post('/role/update', data)
}

export function deleteRole(id) {
  return http.post('/role/delete', { id })
}

export function getPermissionList() {
  return http.get('/permission/list')
}

export default {
  getEmployeeList,
  getEmployeeDetail,
  addEmployee,
  updateEmployee,
  deleteEmployee,
  toggleEmployeeStatus,
  getRoleList,
  getRoleDetail,
  addRole,
  updateRole,
  deleteRole,
  getPermissionList
}

import request from '@/utils/request'

export const userApi = {
  list: (params) => request.get('/api/users/list', { params }),
  create: (data) => request.post('/api/users', data),
  update: (id, data) => request.put(`/api/users/${id}`, data),
  remove: (id) => request.delete(`/api/users/${id}`),
  changeStatus: (id, status) => request.put(`/api/users/${id}/status`, null, { params: { status } }),
  tree: () => request.get('/api/users/tree'),
  develop: (data) => request.post('/api/users/develop', data),
  myChain: () => request.get('/api/users/my-chain')
}

import request from '@/utils/request'

export const businessApi = {
  submit: (data) => request.post('/api/business/submit', data),
  myList: (params) => request.get('/api/business/my-list', { params }),
  pending: (params) => request.get('/api/business/pending', { params }),
  approve: (id) => request.put(`/api/business/${id}/approve`),
  reject: (id, data) => request.put(`/api/business/${id}/reject`, data),
  list: (params) => request.get('/api/business/list', { params })
}

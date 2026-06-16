import request from '@/utils/request'

export const commissionApi = {
  my: (params) => request.get('/api/commission/my', { params }),
  myStats: () => request.get('/api/commission/my-stats'),
  config: () => request.get('/api/commission/config'),
  updateConfig: (id, data) => request.put(`/api/commission/config/${id}`, data)
}

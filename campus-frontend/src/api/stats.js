import request from '@/utils/request'

export const statsApi = {
  overview: () => request.get('/api/stats/overview'),
  byCampus: () => request.get('/api/stats/by-campus'),
  byTime: (granularity) => request.get('/api/stats/by-time', { params: { granularity } }),
  byPerson: () => request.get('/api/stats/by-person'),
  exportBusiness: (params) => request.get('/api/stats/export/business', { params, responseType: 'blob' }),
  exportCommission: (params) => request.get('/api/stats/export/commission', { params, responseType: 'blob' })
}

import request from '@/utils/request'

export const authApi = {
  login: (data) => request.post('/api/auth/login', data),
  me: () => request.get('/api/auth/me'),
  logout: () => request.post('/api/auth/logout'),
  changePassword: (data) => request.put('/api/auth/password', data)
}

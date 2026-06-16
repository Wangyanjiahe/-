import request from '@/utils/request'

export const systemApi = {
  logs: (params) => request.get('/api/system/logs', { params }),
  campusList: () => request.get('/api/system/campus/list')
}

export const noticeApi = {
  // silent: 后台轮询，失败不弹错误提示
  unread: () => request.get('/api/notice/unread', { silent: true })
}

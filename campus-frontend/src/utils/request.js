import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'

const service = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 15000
})

// 请求拦截器：自动加 token
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = 'Bearer ' + userStore.token
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理
service.interceptors.response.use(
  (response) => {
    // 文件下载（blob）直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code === 200) {
      return res
    }
    // 401 未登录
    if (res.code === 401) {
      handleUnauthorized()
      return Promise.reject(new Error(res.message || '未登录'))
    }
    // silent 请求（如后台轮询）不弹错误提示
    if (!response.config.silent) {
      ElMessage.error(res.message || '请求失败')
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const code = error.response?.data?.code
    if (status === 401 || code === 401) {
      handleUnauthorized()
    } else if (!error.config?.silent) {
      ElMessage.error(error.response?.data?.message || error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

function handleUnauthorized() {
  const userStore = useUserStore()
  userStore.clear()
  ElMessage.error('登录已过期，请重新登录')
  router.replace('/login')
}

export default service

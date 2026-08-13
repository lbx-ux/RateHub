import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 5000
})

const MINIO_BASE = import.meta.env.VITE_MINIO_URL || 'http://192.168.146.130:9005'

// 自动拼接 Minio 图片前缀
const formatImagePaths = (data) => {
  if (!data) return
  if (Array.isArray(data)) {
    data.forEach(item => formatImagePaths(item))
  } else if (typeof data === 'object') {
    for (const key in data) {
      if (['icon', 'images', 'avatar', 'img'].includes(key) && typeof data[key] === 'string') {
        const paths = data[key].split(',')
        data[key] = paths.map(p => {
          if (p && !p.startsWith('http') && !p.startsWith('data:')) {
            return p.startsWith('/') ? MINIO_BASE + p : MINIO_BASE + '/' + p
          }
          return p
        }).join(',')
      } else if (typeof data[key] === 'object') {
        formatImagePaths(data[key])
      }
    }
  }
}

// 自动剔除 Minio 图片前缀 (保存时剥离)
const stripImagePaths = (data) => {
  if (!data) return
  if (Array.isArray(data)) {
    data.forEach(item => stripImagePaths(item))
  } else if (typeof data === 'object') {
    for (const key in data) {
      if (['icon', 'images', 'avatar', 'img'].includes(key) && typeof data[key] === 'string') {
        const paths = data[key].split(',')
        data[key] = paths.map(p => {
          if (p && p.startsWith(MINIO_BASE)) {
            return p.substring(MINIO_BASE.length)
          }
          return p
        }).join(',')
      } else if (typeof data[key] === 'object') {
        stripImagePaths(data[key])
      }
    }
  }
}

import { useUserStore } from '../stores/user'

// 请求拦截器
request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['authorization'] = userStore.token
    }
    // 发送给后端保存时，剥离前缀，确保只存相对路径
    if (config.data && typeof config.data === 'object' && !(config.data instanceof FormData)) {
      stripImagePaths(config.data)
    }
    return config
  },
  error => {
    console.error(error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 如果业务逻辑失败
    if (res.code !== 200) {
      return Promise.reject(res.message || '业务处理失败')
    }
    
    // 自动为数据中的相对图片路径拼接 Minio 完整前缀
    if (res.data) {
      if (
        typeof res.data === 'string' && 
        /\.(jpeg|jpg|gif|png|webp)$/i.test(res.data) &&
        !res.data.startsWith('http') && 
        !res.data.startsWith('data:')
      ) {
        res.data = res.data.startsWith('/') ? MINIO_BASE + res.data : MINIO_BASE + '/' + res.data
      } else {
        formatImagePaths(res.data)
      }
    }
    
    return res
  },
  error => {
    console.error('API Error:', error)
    if (error.response) {
      if (error.response.status === 401) {
        ElMessage.error('请先登录')
        const userStore = useUserStore()
        userStore.clearUser()
        // 延迟跳转登录页 (Hash 路由模式下)
        setTimeout(() => {
          window.location.href = '#/login'
        }, 800)
        return Promise.reject('请先登录')
      }
    }
    ElMessage.error(error.message || '系统繁忙，请稍后再试')
    return Promise.reject(error)
  }
)

export default request

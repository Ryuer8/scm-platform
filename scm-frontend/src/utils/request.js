import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '../router'

// 创建axios实例
const request = axios.create({
  baseURL: process.env.VITE_API_BASE_URL || '/api', // 接口基础路径
  timeout: 5000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      // 添加token到请求头
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    // 处理请求错误
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 处理响应数据
    const res = response.data
    
    // 检查响应状态码
    if (res.code !== 200) {
      // 显示错误信息
      ElMessage({
        message: res.message || '操作失败',
        type: 'error',
        duration: 3 * 1000
      })
      
      // 处理特定错误码
      switch (res.code) {
        case 401: // 未授权
          handleUnauthorized()
          break
        case 403: // 禁止访问
          ElMessage({
            message: '权限不足，请联系管理员',
            type: 'error',
            duration: 3 * 1000
          })
          break
        case 404: // 资源不存在
          ElMessage({
            message: '请求的资源不存在',
            type: 'error',
            duration: 3 * 1000
          })
          break
        case 500: // 服务器错误
          ElMessage({
            message: '服务器错误，请稍后重试',
            type: 'error',
            duration: 3 * 1000
          })
          break
        default:
          break
      }
      
      return Promise.reject(new Error(res.message || '操作失败'))
    } else {
      return res
    }
  },
  error => {
    // 处理响应错误
    console.error('响应拦截器错误:', error)
    
    let message = '网络请求失败，请检查网络连接'
    if (error.response) {
      // 服务器返回了错误状态码
      const status = error.response.status
      switch (status) {
        case 401:
          handleUnauthorized()
          break
        case 403:
          message = '权限不足，请联系管理员'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = '服务器错误，请稍后重试'
          break
        case 502:
          message = '网关错误，请稍后重试'
          break
        case 503:
          message = '服务不可用，请稍后重试'
          break
        case 504:
          message = '网关超时，请稍后重试'
          break
        default:
          message = `请求失败 (${status})`
          break
      }
    } else if (error.request) {
      // 请求已发送，但没有收到响应
      message = '服务器无响应，请稍后重试'
    } else {
      // 请求配置出错
      message = `请求错误: ${error.message}`
    }
    
    ElMessage({
      message: message,
      type: 'error',
      duration: 3 * 1000
    })
    
    return Promise.reject(error)
  }
)

// 处理未授权错误
const handleUnauthorized = () => {
  // 清除本地token
  localStorage.removeItem('token')
  
  // 弹出确认框
  ElMessageBox.confirm('登录已过期，请重新登录', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 跳转到登录页
    router.push('/login')
  }).catch(() => {
    // 用户取消，也跳转到登录页
    router.push('/login')
  })
}

export default request
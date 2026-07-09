import axios from 'axios'

export const API_ORIGIN = 'api'

const request = axios.create({
  baseURL: 'api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(response => {
  const body = response.data
  if (body && body.status !== 200) {
    return Promise.reject(new Error(body.msg || '请求失败'))
  }
  return body.data
}, error => {
  if (error.response && error.response.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    window.location.href = '/#/login'
  }
  return Promise.reject(new Error(error.response?.data?.msg || error.message || '网络异常'))
})

export default request

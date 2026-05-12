import axios from 'axios'
import { updateToken } from './auth'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080'
})

api.interceptors.request.use(async (config) => {
  try {
    const token = await updateToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
  } catch (error) {
    console.error(error)
  }
  return config
})

export default api
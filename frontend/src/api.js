import axios from 'axios'
import { updateToken } from './auth'
import { useToast } from './toast'

const { addToast } = useToast()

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

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      const status = error.response.status
      const data = error.response.data

      if (status === 429) {
        addToast('Rate limit exceeded. Please wait a moment before trying again.', 'warning')
      } else if (status >= 500) {
        addToast('A server error occurred. Our team has been notified.', 'error')
      } else if (status === 403 || status === 401) {
        addToast('You do not have permission to perform this action.', 'error')
      } else if (status === 404) {
        addToast('The requested resource was not found.', 'warning')
      } else if (status === 400) {
        addToast(data?.message || 'Invalid request parameters.', 'error')
      } else {
        addToast('An unexpected error occurred.', 'error')
      }
    } else if (error.request) {
      addToast('Network error: Unable to reach the server.', 'error')
    }
    return Promise.reject(error)
  }
)

export default api
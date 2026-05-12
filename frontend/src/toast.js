import { ref } from 'vue'

export const toasts = ref([])

export const useToast = () => {
  const addToast = (message, type = 'error', duration = 5000) => {
    const id = Date.now()
    toasts.value.push({ id, message, type })
    setTimeout(() => removeToast(id), duration)
  }

  const removeToast = (id) => {
    toasts.value = toasts.value.filter(t => t.id !== id)
  }

  return { toasts, addToast, removeToast }
}
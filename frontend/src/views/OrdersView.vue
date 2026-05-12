<template>
  <div class="space-y-8 relative">
    <div class="flex justify-between items-center flex-wrap gap-4">
      <div>
        <h1 class="text-on-dark text-[32px] md:text-[40px] font-bold tracking-tight uppercase">Orders</h1>
        <p class="text-muted text-sm md:text-base">Manage customer transactions and returns.</p>
      </div>
      <div class="flex gap-4 w-full sm:w-auto">
        <button @click="fetchOrders" :disabled="isLoading" class="flex-1 sm:flex-none bg-surface-elevated text-on-dark border border-hairline h-[52px] px-6 rounded-md font-bold text-sm uppercase transition-colors hover:border-primary disabled:opacity-50">
          Refresh
        </button>
      </div>
    </div>

    <div class="bg-surface-elevated rounded-lg shadow-soft border border-hairline overflow-x-auto">
      <table class="w-full text-left border-collapse min-w-[800px]">
        <thead>
          <tr class="bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-widest font-bold">
            <th class="p-5">Order ID</th>
            <th class="p-5">Customer</th>
            <th class="p-5">Date</th>
            <th class="p-5 text-right">Amount</th>
            <th class="p-5 text-center">Status</th>
            <th v-if="isAdmin" class="p-5 text-right">Actions</th>
          </tr>
        </thead>
        
        <tbody v-if="isLoading">
          <tr v-for="i in 10" :key="i" class="border-b border-hairline">
            <td v-for="j in (isAdmin ? 6 : 5)" :key="j" class="p-5">
              <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]" :class="{'ml-auto': j === 4 || (isAdmin && j === 6)}"></div>
            </td>
          </tr>
        </tbody>

        <tbody v-else>
          <tr v-for="order in orders" :key="order.orderId" @click="goToDetail(order.orderId)" class="border-b border-hairline hover:bg-surface-soft/50 transition-colors text-[14px] cursor-pointer">
            <td class="p-5 font-mono text-primary font-bold">{{ order.orderId }}</td>
            <td class="p-5">{{ order.customerId }}</td>
            <td class="p-5 text-muted">{{ order.orderDate }}</td>
            <td class="p-5 text-right font-bold">${{ order.totalAmount.toLocaleString() }}</td>
            <td class="p-5 text-center">
              <span v-if="order.returned === 'Yes'" class="bg-warning/10 text-warning px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-warning/20">Returned</span>
              <span v-else-if="order.returned === 'Cancelled'" class="bg-error/10 text-error px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-error/20">Cancelled</span>
              <span v-else class="bg-primary/10 text-primary px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-primary/20">Completed</span>
            </td>
            <td v-if="isAdmin" class="p-5 text-right" @click.stop>
              <button 
                v-if="order.returned !== 'Yes' && order.returned !== 'Cancelled'"
                @click="triggerAction('return', order.orderId)" 
                class="text-xs font-black uppercase text-muted hover:text-warning transition-colors mr-4">
                Return
              </button>
              <button 
                v-if="order.returned !== 'Cancelled'"
                @click="triggerAction('cancel', order.orderId)" 
                class="text-xs font-black uppercase text-muted hover:text-error transition-colors">
                Cancel
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <ConfirmModal 
      :is-open="modalState.isOpen"
      :title="modalState.title"
      :message="modalState.message"
      @confirm="handleConfirm"
      @cancel="modalState.isOpen = false"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import { hasRole } from '../auth'
import ConfirmModal from '../components/ConfirmModal.vue'

const router = useRouter()
const orders = ref([])
const isLoading = ref(true)

const isAdmin = computed(() => hasRole('admin'))

const modalState = reactive({
  isOpen: false,
  type: '',
  activeId: null,
  title: '',
  message: ''
})

const fetchOrders = async () => {
  isLoading.value = true
  try {
    const res = await api.get('/orders')
    orders.value = res.data.items || []
  } catch (err) {
  } finally {
    isLoading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/orders/${id}`)
}

const triggerAction = (type, id) => {
  modalState.type = type
  modalState.activeId = id
  modalState.isOpen = true
  
  if (type === 'return') {
    modalState.title = 'Confirm Return'
    modalState.message = `Mark order ${id} as returned? This will update business intelligence metrics.`
  } else {
    modalState.title = 'Confirm Cancellation'
    modalState.message = `Cancel order ${id}? The record will be kept for analytical purposes but marked as inactive.`
  }
}

const handleConfirm = async () => {
  try {
    if (modalState.type === 'return') {
      await api.put(`/orders/${modalState.activeId}/return`)
    } else {
      await api.put(`/orders/${modalState.activeId}/cancel`)
    }
    await fetchOrders()
  } catch (err) {
  } finally {
    modalState.isOpen = false
  }
}

onMounted(fetchOrders)
</script>
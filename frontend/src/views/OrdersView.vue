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

    <div class="bg-surface-elevated rounded-lg shadow-soft border border-hairline overflow-hidden flex flex-col">
      <div 
        class="grid bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-widest font-bold pr-4"
        :class="isAdmin ? 'grid-cols-[1.5fr_1.5fr_1fr_1fr_1.5fr_1.5fr]' : 'grid-cols-[1.5fr_1.5fr_1fr_1fr_1.5fr]'"
      >
        <div class="p-5">Order ID</div>
        <div class="p-5">Customer</div>
        <div class="p-5">Date</div>
        <div class="p-5 text-right">Amount</div>
        <div class="p-5 text-center">Status</div>
        <div v-if="isAdmin" class="p-5 text-right">Actions</div>
      </div>
      
      <div v-if="isLoading" class="divide-y divide-hairline">
        <div 
          v-for="i in 10" :key="i" 
          class="grid items-center"
          :class="isAdmin ? 'grid-cols-[1.5fr_1.5fr_1fr_1fr_1.5fr_1.5fr]' : 'grid-cols-[1.5fr_1.5fr_1fr_1fr_1.5fr]'"
        >
          <div v-for="j in (isAdmin ? 6 : 5)" :key="j" class="p-5">
            <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]" :class="{'ml-auto': j === 4 || (isAdmin && j === 6)}"></div>
          </div>
        </div>
      </div>

      <div v-else v-bind="containerProps" class="h-[600px] overflow-y-auto">
        <div v-bind="wrapperProps" class="divide-y divide-hairline">
          <div 
            v-for="item in virtualOrders" 
            :key="item.data.orderId" 
            @click="goToDetail(item.data.orderId)" 
            class="grid items-center hover:bg-surface-soft/50 transition-colors text-[14px] cursor-pointer"
            :class="isAdmin ? 'grid-cols-[1.5fr_1.5fr_1fr_1fr_1.5fr_1.5fr]' : 'grid-cols-[1.5fr_1.5fr_1fr_1fr_1.5fr]'"
          >
            <div class="p-5 font-mono text-primary font-bold truncate">{{ item.data.orderId }}</div>
            <div class="p-5 truncate">{{ item.data.customerId }}</div>
            <div class="p-5 text-muted truncate">{{ item.data.orderDate }}</div>
            <div class="p-5 text-right font-bold truncate">${{ item.data.totalAmount.toLocaleString() }}</div>
            <div class="p-5 flex justify-center">
              <span v-if="item.data.returned === 'Yes'" class="bg-warning/10 text-warning px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-warning/20 whitespace-nowrap">Returned</span>
              <span v-else-if="item.data.returned === 'Cancelled'" class="bg-error/10 text-error px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-error/20 whitespace-nowrap">Cancelled</span>
              <span v-else class="bg-primary/10 text-primary px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-primary/20 whitespace-nowrap">Completed</span>
            </div>
            <div v-if="isAdmin" class="p-5 text-right flex justify-end gap-4" @click.stop>
              <button 
                v-if="item.data.returned !== 'Yes' && item.data.returned !== 'Cancelled'"
                @click="triggerAction('return', item.data.orderId)" 
                class="text-xs font-black uppercase text-muted hover:text-warning transition-colors">
                Return
              </button>
              <button 
                v-if="item.data.returned !== 'Cancelled'"
                @click="triggerAction('cancel', item.data.orderId)" 
                class="text-xs font-black uppercase text-muted hover:text-error transition-colors">
                Cancel
              </button>
            </div>
          </div>
        </div>
      </div>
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
import { useVirtualList } from '@vueuse/core'
import api from '../api'
import { hasRole } from '../auth'
import ConfirmModal from '../components/ConfirmModal.vue'

const router = useRouter()
const orders = ref([])
const isLoading = ref(true)

const isAdmin = computed(() => hasRole('SUPERADMIN'))

const { list: virtualOrders, containerProps, wrapperProps } = useVirtualList(
  orders,
  {
    itemHeight: 73
  }
)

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

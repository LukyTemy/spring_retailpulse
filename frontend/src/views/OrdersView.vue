<template>
  <div class="space-y-8">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight leading-tight uppercase">Orders</h1>
        <p class="text-muted text-[16px] mt-2">Showing latest transactions from {{ totalCount }} total records.</p>
      </div>
      <button @click="fetchOrders" :disabled="isLoading" class="bg-surface-elevated text-on-dark border border-hairline h-[52px] px-7 rounded-md font-bold text-[15px] hover:border-primary transition-colors">
        Refresh
      </button>
    </div>

    <div class="bg-surface-elevated rounded-lg shadow-soft border border-hairline overflow-x-auto">
      <table class="w-full text-left border-collapse min-w-[600px]">
        <thead>
          <tr class="bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-wide font-bold">
            <th class="p-4">ID</th>
            <th class="p-4">Customer</th>
            <th class="p-4">Date</th>
            <th class="p-4">Total</th>
            <th class="p-4">Status</th>
            <th class="p-4 text-right">Actions</th>
          </tr>
        </thead>

        <tbody v-if="isLoading">
          <tr v-for="i in 10" :key="i" class="border-b border-hairline">
            <td v-for="j in 6" :key="j" class="p-4"><div class="h-4 bg-surface-soft rounded animate-pulse" :class="j === 6 ? 'w-full' : 'w-24'"></div></td>
          </tr>
        </tbody>

        <tbody v-else>
          <tr v-for="order in orders.slice(0, 50)" :key="order.orderId" class="border-b border-hairline hover:bg-surface-soft transition-colors text-body text-[14px]">
            <td class="p-4 font-medium text-on-dark">{{ order.orderId }}</td>
            <td class="p-4">{{ order.customerId }}</td>
            <td class="p-4 text-muted">{{ order.orderDate }}</td>
            <td class="p-4 text-primary font-bold">${{ order.totalAmount?.toFixed(2) }}</td>
            <td class="p-4">
              <span :class="order.returned === 'Yes' ? 'text-error' : 'text-success'" class="text-[12px] font-bold uppercase">
                {{ order.returned === 'Yes' ? 'Returned' : 'Completed' }}
              </span>
            </td>
            <td class="p-4 text-right space-x-4">
              <button @click="markReturned(order.orderId)" class="text-warning hover:text-primary transition-colors">Return</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const orders = ref([])
const totalCount = ref(0)
const isLoading = ref(true)

const fetchOrders = async () => {
  isLoading.value = true
  try {
    const res = await api.get('/orders')
    orders.value = res.data.items || []
    totalCount.value = res.data.count || 0
  } catch (error) {
    console.error(error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => fetchOrders())
</script>
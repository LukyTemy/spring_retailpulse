<template>
  <div class="space-y-8">
    <div class="flex items-center gap-6">
      <button @click="router.back()" class="w-12 h-12 bg-surface-elevated hover:bg-surface-soft border border-hairline rounded-md flex items-center justify-center text-muted hover:text-on-dark transition-colors">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
      </button>
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight uppercase">Customer Details</h1>
        <p class="text-muted text-sm uppercase tracking-widest mt-1">{{ route.params.id }}</p>
      </div>
    </div>

    <div v-if="isLoading" class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div class="h-64 bg-surface-elevated rounded-lg border border-hairline animate-pulse"></div>
      <div class="h-64 bg-surface-elevated rounded-lg border border-hairline animate-pulse"></div>
    </div>

    <div v-else-if="customer" class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
        <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Demographics</h3>
        <div class="space-y-4">
          <div class="flex justify-between items-center border-b border-hairline pb-4">
            <span class="text-muted text-xs uppercase tracking-wider">Region</span>
            <span class="text-on-dark font-bold">{{ customer.region || 'N/A' }}</span>
          </div>
          <div class="flex justify-between items-center pt-2">
            <span class="text-muted text-xs uppercase tracking-wider">Age</span>
            <span class="text-on-dark font-bold">{{ customer.age || 'N/A' }}</span>
          </div>
        </div>
      </div>
    </div>
    <div class="mt-4 bg-surface-elevated p-6 rounded-lg shadow-soft border border-hairline">

      <div v-if="isLoading" class="divide-y divide-hairline">
        <div v-for="i in 6" :key="i" class="grid items-center grid-cols-[1fr_1fr_1fr_1fr] p-5">
          <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]"></div>
          <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]"></div>
          <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]"></div>
          <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]"></div>
        </div>
      </div>

      <div v-else-if="customer && customer.orders && customer.orders.length">
        <table class="w-full text-left">
          <thead>
            <tr class="text-muted text-xs uppercase tracking-wider">
              <th class="pb-2">Order ID</th>
              <th class="pb-2">Date</th>
              <th class="pb-2">Total</th>
              <th class="pb-2">Status</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="o in customer.orders"
              :key="o.orderId"
              @click="goToOrder(o.orderId)"
              @keyup.enter="goToOrder(o.orderId)"
              role="button"
              tabindex="0"
              class="border-t border-hairline hover:bg-surface-soft/50 cursor-pointer"
            >
              <td class="py-3 font-mono text-primary font-bold">{{ o.orderId }}</td>
              <td class="py-3">{{ o.orderDate }}</td>
              <td class="py-3">${{ o.totalAmount?.toLocaleString() || '0' }}</td>
              <td class="py-3">{{ o.returned }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="text-muted">No orders available.</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'

const route = useRoute()
const router = useRouter()
const customer = ref(null)
const isLoading = ref(true)

function goToOrder(id) {
  router.push({ name: 'OrderDetail', params: { id } })
}

onMounted(async () => {
  try {
    const res = await api.get(`/customers/${route.params.id}`)
    customer.value = res.data.content || res.data
  } catch (err) {
  } finally {
    isLoading.value = false
  }
})
</script>
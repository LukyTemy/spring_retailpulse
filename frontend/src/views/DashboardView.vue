<template>
  <div class="space-y-8">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight leading-tight uppercase">Overview</h1>
        <p class="text-muted text-[16px] mt-2">High-level business metrics and catalog status.</p>
      </div>
      <button @click="fetchData" :disabled="isLoading" class="bg-surface-elevated text-on-dark border border-hairline h-[52px] px-7 rounded-md font-bold text-[15px] hover:border-primary transition-colors disabled:opacity-50 flex items-center gap-2">
        <span v-if="isLoading" class="animate-spin h-4 w-4 border-2 border-primary border-t-transparent rounded-full"></span>
        {{ isLoading ? 'Loading...' : 'Refresh Data' }}
      </button>
    </div>

    <div v-if="isLoading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
      <div v-for="i in 3" :key="i" class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline h-[142px]">
        <div class="h-5 w-32 bg-surface-soft rounded animate-pulse mb-4"></div>
        <div class="h-10 w-24 bg-surface-soft rounded animate-pulse"></div>
      </div>
    </div>

    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Total Customers</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ totalCustomers }}</p>
      </div>
      
      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Total Orders</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ totalOrders }}</p>
      </div>

      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Active Products</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ totalProducts }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const isLoading = ref(true)
const totalCustomers = ref(0)
const totalOrders = ref(0)
const totalProducts = ref(0)

const fetchData = async () => {
  isLoading.value = true
  try {
    const [customersRes, ordersRes, productsRes] = await Promise.all([
      api.get('/customers'),
      api.get('/orders'),
      api.get('/products')
    ])

    totalCustomers.value = customersRes.data.count || 0
    totalOrders.value = ordersRes.data.count || 0
    totalProducts.value = productsRes.data.count || 0
  } catch (error) {
    console.error("Dashboard Fetch Error:", error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => fetchData())
</script>
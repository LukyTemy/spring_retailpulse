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
      <div
        class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group cursor-pointer"
        role="button"
        tabindex="0"
        aria-label="View customers list"
        @click="goToCustomers"
        @keyup.enter="goToCustomers"
      >
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Total Customers</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ totalCustomers }}</p>
      </div>

      <div
        class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group cursor-pointer"
        role="button"
        tabindex="0"
        aria-label="View orders list"
        @click="goToOrders"
        @keyup.enter="goToOrders"
      >
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Total Orders</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ totalOrders }}</p>
      </div>

      <div
        class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group cursor-pointer"
        role="button"
        tabindex="0"
        aria-label="View products list"
        @click="goToProducts"
        @keyup.enter="goToProducts"
      >
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Active Products</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ totalProducts }}</p>
      </div>
    </div>
    
    <div v-if="isLoading" class="bg-surface-elevated p-10 rounded-lg shadow-soft border border-hairline mt-8">
      <div class="space-y-5">
        <div class="h-6 w-1/3 bg-surface-soft rounded animate-pulse"></div>
        <div class="h-4 w-full bg-surface-soft rounded animate-pulse"></div>
        <div class="h-4 w-full bg-surface-soft rounded animate-pulse"></div>
        <div class="h-4 w-5/6 bg-surface-soft rounded animate-pulse"></div>

        <div class="grid grid-cols-1 xl:grid-cols-2 gap-6">
          <div class="space-y-3">
            <div class="h-4 w-2/3 bg-surface-soft rounded animate-pulse"></div>
            <div class="h-3 w-full bg-surface-soft rounded animate-pulse"></div>
            <div class="h-3 w-4/5 bg-surface-soft rounded animate-pulse"></div>
            <div class="h-3 w-3/4 bg-surface-soft rounded animate-pulse"></div>
          </div>
          <div class="space-y-3">
            <div class="h-4 w-2/3 bg-surface-soft rounded animate-pulse"></div>
            <div class="h-3 w-full bg-surface-soft rounded animate-pulse"></div>
            <div class="h-3 w-4/5 bg-surface-soft rounded animate-pulse"></div>
            <div class="h-3 w-3/4 bg-surface-soft rounded animate-pulse"></div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="bg-surface-elevated p-10 rounded-lg shadow-soft border border-hairline mt-8">
      <h3 class="text-on-dark text-[20px] font-semibold mb-6">Project Summary & Capabilities</h3>

      <div class="grid grid-cols-1 xl:grid-cols-2 gap-8">
        <div>
          <p class="text-muted text-[15px] leading-relaxed mb-5">
            RetailPulse Analytics provides a clear view of sales data and tools for analyzing business performance. Data can be loaded from CSV or via API, stored in PostgreSQL, and visualized in the dashboard with exportable reports.
          </p>

          <h4 class="text-on-dark font-medium mb-3">Analytics</h4>
          <ul class="list-disc list-inside marker:text-emerald-500 marker:text-lg text-[15px] text-muted space-y-2 mb-6">
            <li>Regional profitability — compare markets and regions</li>
            <li>Sales trends — time series of orders and revenue</li>
            <li>Customer Lifetime Value (CLV) — prediction and segmentation</li>
            <li>Return & risk analysis — return rates and risky orders</li>
            <li>Top Gold Customers — ranking of high-value customers</li>
          </ul>

          <h4 class="text-on-dark font-medium mb-3">Products</h4>
          <ul class="list-disc list-inside marker:text-emerald-500 marker:text-lg text-[15px] text-muted space-y-2 mb-6">
            <li>Product list with filtering and full-text search</li>
            <li>Create / Edit / Delete products</li>
            <li>Product detail with historical sales and related orders</li>
          </ul>
        </div>

        <div>
          <h4 class="text-on-dark font-medium mb-3">Orders</h4>
          <ul class="list-disc list-inside marker:text-emerald-500 marker:text-lg text-[15px] text-muted space-y-2 mb-6">
            <li>Order list with search, sorting and filters</li>
            <li>Order detail: items, payments, shipping and customer</li>
            <li>Actions: Return item / Cancel order / Create new order</li>
            <li>Quick links to customer and products (full-row navigation)</li>
          </ul>

          <h4 class="text-on-dark font-medium mb-3">Customers</h4>
          <ul class="list-disc list-inside marker:text-emerald-500 marker:text-lg text-[15px] text-muted space-y-2 mb-6">
            <li>Customer management: Create / Edit / Delete</li>
            <li>Order history and CLV metrics per customer</li>
            <li>Search and segmentation (top, high-risk, churn)</li>
          </ul>

          <h4 class="text-on-dark font-medium mb-3">Global Features</h4>
          <ul class="list-disc list-inside marker:text-emerald-500 marker:text-lg text-[15px] text-muted space-y-2">
            <li>Global create buttons across lists (products, orders, customers)</li>
            <li>Full-text search, column sorting and multi-state filters</li>
            <li>Export data to CSV and generate reports</li>
            <li>Keyboard accessibility: full rows are clickable and activate with Enter</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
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

    totalCustomers.value = customersRes.data.totalCount || 0
    totalOrders.value = ordersRes.data.totalCount || 0
    totalProducts.value = productsRes.data.totalCount || 0
  } catch (error) {
    console.error("Dashboard Fetch Error:", error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => fetchData())

const router = useRouter()
const goToCustomers = () => router.push({ path: '/customers' })
const goToOrders = () => router.push({ path: '/orders' })
const goToProducts = () => router.push({ path: '/products' })
</script>
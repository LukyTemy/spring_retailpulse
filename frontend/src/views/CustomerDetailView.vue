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

    <div v-if="isLoading" class="h-64 bg-surface-elevated rounded-lg border border-hairline animate-pulse"></div>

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
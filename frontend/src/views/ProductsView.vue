<template>
  <div class="space-y-8">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight leading-tight uppercase">Products</h1>
        <p class="text-muted text-[16px] mt-2">Manage catalog and base pricing.</p>
      </div>
      <div class="flex gap-4">
        <button @click="fetchProducts" :disabled="isLoading" class="bg-surface-elevated text-on-dark border border-hairline h-[52px] px-7 rounded-md font-bold text-[15px] hover:border-primary transition-colors disabled:opacity-50 flex items-center gap-2">
          <span v-if="isLoading" class="animate-spin h-4 w-4 border-2 border-primary border-t-transparent rounded-full"></span>
          {{ isLoading ? 'Loading...' : 'Refresh' }}
        </button>
        <button class="bg-primary text-on-primary h-[52px] px-7 rounded-md font-bold text-[15px] hover:bg-primary-active transition-colors shadow-glow">
          Add Product
        </button>
      </div>
    </div>

    <div class="bg-surface-elevated rounded-lg shadow-soft border border-hairline overflow-x-auto">
      <table class="w-full text-left border-collapse min-w-[600px]">
        <thead>
          <tr class="bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-wide font-bold">
            <th class="p-4 w-[25%]">ID</th>
            <th class="p-4 w-[50%]">Category</th>
            <th class="p-4 w-[25%] text-right">Actions</th>
          </tr>
        </thead>
        
        <tbody v-if="isLoading">
          <tr v-for="i in 10" :key="`skeleton-${i}`" class="border-b border-hairline">
            <td class="p-4"><div class="h-4 w-24 bg-surface-soft rounded animate-pulse"></div></td>
            <td class="p-4"><div class="h-6 w-32 bg-surface-soft rounded-full animate-pulse"></div></td>
            <td class="p-4 flex justify-end gap-4">
              <div class="h-4 w-8 bg-surface-soft rounded animate-pulse"></div>
              <div class="h-4 w-12 bg-surface-soft rounded animate-pulse"></div>
            </td>
          </tr>
        </tbody>

        <tbody v-else>
          <tr v-for="product in products" :key="product.productId" class="border-b border-hairline hover:bg-surface-soft transition-colors text-body text-[14px]">
            <td class="p-4 font-medium text-on-dark">{{ product.productId }}</td>
            <td class="p-4">
              <span class="bg-surface-dark border border-hairline px-3 py-1 rounded-full text-[12px] font-bold uppercase tracking-wide text-primary">
                {{ product.category }}
              </span>
            </td>
            <td class="p-4 text-right space-x-4">
              <button class="text-muted hover:text-on-dark font-medium transition-colors">Edit</button>
              <button @click="deleteProduct(product.productId)" class="text-error hover:text-[#f87171] font-medium transition-colors">Delete</button>
            </td>
          </tr>
          <tr v-if="products.length === 0">
            <td colspan="3" class="p-8 text-center text-muted">No products found.</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const products = ref([])
const isLoading = ref(true)

const fetchProducts = async () => {
  isLoading.value = true
  try {
    const res = await api.get('/products')
    products.value = res.data.items || []
  } catch (error) {
    console.error("Product Fetch Error:", error)
  } finally {
    isLoading.value = false
  }
}

const deleteProduct = async (id) => {
  try {
    await api.delete(`/products/${id}`)
    fetchProducts()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchProducts()
})
</script>
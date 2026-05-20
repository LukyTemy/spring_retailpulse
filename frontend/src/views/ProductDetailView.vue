<template>
  <div class="space-y-8">
    <div class="flex items-center gap-6 justify-between">
      <div class="flex items-center gap-6">
        <button @click="router.back()" class="w-12 h-12 bg-surface-elevated hover:bg-surface-soft border border-hairline rounded-md flex items-center justify-center text-muted hover:text-on-dark transition-colors">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
      </button>
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight uppercase">Product Details</h1>
        <p class="text-muted text-sm uppercase tracking-widest mt-1">{{ route.params.id }}</p>
      </div>
    </div>
    <div v-if="isAdmin" class="flex items-center gap-3">
        <button @click="openEditModal(product)" class="bg-surface-elevated h-10 px-4 rounded-md text-sm font-bold hover:bg-surface-soft">Edit</button>
        <button @click="confirmDeleteProduct" class="bg-error/10 text-error h-10 px-4 rounded-md text-sm font-bold hover:bg-error/20">Delete</button>
      </div>
  </div>
  
    <ProductModal 
      :isOpen="isModalOpen" 
      :product="selectedProduct" 
      @close="isModalOpen = false" 
      @save="handleProductSave"
    />

    <ConfirmModal
      :isOpen="isDeleteModalOpen"
      title="Delete Product"
      message="Are you sure you want to permanently delete this product?"
      @cancel="cancelDelete"
      @confirm="executeDelete"
    />

    <div v-if="isLoading" class="h-64 max-w-3xl bg-surface-elevated rounded-lg border border-hairline animate-pulse"></div>

    <div v-else-if="product" class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
        <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Catalog Info</h3>
        <div class="space-y-4">
          <div class="flex justify-between items-center border-b border-hairline pb-4">
            <span class="text-muted text-xs uppercase tracking-wider">Category</span>
            <span class="bg-surface-dark border border-hairline px-3 py-1 rounded-md text-[11px] font-bold uppercase tracking-wider text-on-dark-soft">
              {{ product.category }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import { hasRole } from '../auth'
import ProductModal from '../components/ProductModal.vue'
import ConfirmModal from '../components/ConfirmModal.vue'
import { useToast } from '../toast'

const route = useRoute()
const router = useRouter()
const { addToast } = useToast()
const product = ref(null)
const isLoading = ref(true)
const isModalOpen = ref(false)
const isDeleteModalOpen = ref(false)
const selectedProduct = ref(null)
const idToDelete = ref(null)
const isAdmin = computed(() => hasRole('SUPERADMIN'))

onMounted(async () => {
  try {
    const res = await api.get(`/products/${route.params.id}`)
    product.value = res.data.content || res.data
  } catch (err) {
  } finally {
    isLoading.value = false
  }
})

const openEditModal = (p) => {
  selectedProduct.value = p
  isModalOpen.value = true
}

const confirmDeleteProduct = () => {
  idToDelete.value = route.params.id
  isDeleteModalOpen.value = true
}

const cancelDelete = () => {
  isDeleteModalOpen.value = false
  idToDelete.value = null
}

const executeDelete = async () => {
  try {
    await api.delete(`/products/${idToDelete.value}`)
    addToast('Product deleted successfully.', 'success')
    router.push('/products')
  } catch (err) {
  } finally {
    cancelDelete()
  }
}

const handleProductSave = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await api.put(`/products/${formData.productId}`, { category: formData.category })
      addToast('Product updated successfully.', 'success')
    } else {
      await api.post(`/products`, { category: formData.category })
      addToast('Product created successfully.', 'success')
    }
    const res = await api.get(`/products/${route.params.id}`)
    product.value = res.data.content || res.data
  } catch (e) {}
}
</script>
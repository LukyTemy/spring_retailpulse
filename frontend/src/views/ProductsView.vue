<template>
  <div class="space-y-8 relative">
    <div class="flex justify-between items-center flex-wrap gap-4">
      <div>
        <h1 class="text-on-dark text-[32px] md:text-[40px] font-bold tracking-tight uppercase">Products</h1>
        <p class="text-muted text-sm md:text-base">Manage catalog and base pricing.</p>
      </div>
      <div class="flex gap-4 w-full sm:w-auto">
        <button @click="fetchProducts" :disabled="isLoading" class="flex-1 sm:flex-none bg-surface-elevated text-on-dark border border-hairline h-[52px] px-6 rounded-md font-bold text-sm uppercase transition-colors hover:border-primary disabled:opacity-50">
          Refresh
        </button>
        <button v-if="isAdmin" @click="openCreateModal" class="flex-1 sm:flex-none bg-primary text-on-primary h-[52px] px-6 rounded-md font-black text-sm uppercase shadow-glow hover:bg-primary-active transition-colors">
          Add Product
        </button>
      </div>
    </div>

    <div class="bg-surface-elevated rounded-lg shadow-soft border border-hairline overflow-hidden flex flex-col">
      <div 
        class="grid bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-widest font-bold pr-4"
        :class="isAdmin ? 'grid-cols-[1.5fr_2fr_1.5fr]' : 'grid-cols-[1.5fr_2fr]'"
      >
        <div class="p-5">Product ID</div>
        <div class="p-5">Category</div>
        <div v-if="isAdmin" class="p-5 text-right">Actions</div>
      </div>
      
      <div v-if="isLoading" class="divide-y divide-hairline">
        <div 
          v-for="i in 10" :key="i" 
          class="grid items-center"
          :class="isAdmin ? 'grid-cols-[1.5fr_2fr_1.5fr]' : 'grid-cols-[1.5fr_2fr]'"
        >
          <div v-for="j in (isAdmin ? 3 : 2)" :key="j" class="p-5">
            <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]" :class="{'ml-auto': isAdmin && j === 3}"></div>
          </div>
        </div>
      </div>

      <div v-else v-bind="containerProps" class="h-[600px] overflow-y-auto">
        <div v-bind="wrapperProps" class="divide-y divide-hairline">
          <div 
            v-for="item in virtualProducts" 
            :key="item.data.productId" 
            @click="goToDetail(item.data.productId)" 
            class="grid items-center hover:bg-surface-soft/50 transition-colors text-[14px] cursor-pointer"
            :class="isAdmin ? 'grid-cols-[1.5fr_2fr_1.5fr]' : 'grid-cols-[1.5fr_2fr]'"
          >
            <div class="p-5 font-mono text-primary font-bold truncate">{{ item.data.productId }}</div>
            <div class="p-5 flex items-center">
              <span class="bg-surface-dark border border-hairline px-3 py-1 rounded-md text-[11px] font-bold uppercase tracking-wider text-on-dark-soft whitespace-nowrap">
                {{ item.data.category }}
              </span>
            </div>
            <div v-if="isAdmin" class="p-5 text-right flex justify-end gap-4" @click.stop>
              <button @click="openEditModal(item.data)" class="text-xs font-black uppercase text-muted hover:text-on-dark transition-colors">Edit</button>
              <button @click="handleDelete(item.data.productId)" class="text-xs font-black uppercase text-error/60 hover:text-error transition-colors">Delete</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <ProductModal 
      :isOpen="isModalOpen" 
      :product="selectedProduct" 
      @close="isModalOpen = false" 
      @save="handleSave"
    />

    <ConfirmModal
      :isOpen="isDeleteModalOpen"
      title="Delete Product"
      :message="`Are you sure you want to permanently delete product ${idToDelete}? All associated data will be removed.`"
      @cancel="cancelDelete"
      @confirm="executeDelete"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useVirtualList } from '@vueuse/core'
import api from '../api'
import { hasRole } from '../auth'
import ProductModal from '../components/ProductModal.vue'
import ConfirmModal from '../components/ConfirmModal.vue'

const router = useRouter()
const products = ref([])
const isLoading = ref(true)
const isModalOpen = ref(false)
const isDeleteModalOpen = ref(false)
const selectedProduct = ref(null)
const idToDelete = ref(null)

const isAdmin = computed(() => hasRole('admin'))

const { list: virtualProducts, containerProps, wrapperProps } = useVirtualList(
  products,
  {
    itemHeight: 73
  }
)

const fetchProducts = async () => {
  isLoading.value = true
  try {
    const res = await api.get('/products')
    products.value = res.data.items || []
  } catch (error) {
  } finally {
    isLoading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/products/${id}`)
}

const openCreateModal = () => {
  selectedProduct.value = null
  isModalOpen.value = true
}

const openEditModal = (product) => {
  selectedProduct.value = product
  isModalOpen.value = true
}

const handleSave = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await api.put(`/products/${formData.productId}`, { category: formData.category })
    } else {
      await api.post(`/products`, { category: formData.category })
    }
    await fetchProducts()
  } catch (error) {
  }
}

const handleDelete = (id) => {
  idToDelete.value = id
  isDeleteModalOpen.value = true
}

const cancelDelete = () => {
  isDeleteModalOpen.value = false
  idToDelete.value = null
}

const executeDelete = async () => {
  try {
    await api.delete(`/products/${idToDelete.value}`)
    await fetchProducts()
  } catch (error) {
  } finally {
    cancelDelete()
  }
}

onMounted(fetchProducts)
</script>
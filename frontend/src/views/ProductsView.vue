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
      <div class="flex gap-3 p-4 border-b border-hairline bg-surface-dark">
        <input
          v-model="search"
          @keyup.enter="applyFilters"
          type="search"
          placeholder="Search products"
          class="flex-1 h-[44px] bg-surface-elevated border border-hairline rounded-md px-4 text-sm text-on-dark placeholder:text-muted focus:outline-none focus:border-primary"
        />
        <button
          @click="applyFilters"
          :disabled="isLoading"
          class="h-[44px] bg-primary text-on-primary px-6 rounded-md font-black text-xs uppercase transition-colors hover:bg-primary-active disabled:opacity-50"
        >
          Search
        </button>
      </div>

      <div
        class="grid bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-widest font-bold pr-4"
        :class="isAdmin ? 'grid-cols-[1.5fr_2fr_1.5fr]' : 'grid-cols-[1.5fr_2fr]'"
      >
        <div class="p-5 cursor-pointer hover:text-on-dark select-none transition-colors" @click="toggleSort('productId')">
          <span class="flex items-center gap-1.5">Product ID<SortArrows column="productId" :sort="sort" :direction="direction" /></span>
        </div>
        <div class="p-5 cursor-pointer hover:text-on-dark select-none transition-colors" @click="toggleSort('category')">
          <span class="flex items-center gap-1.5">Category<SortArrows column="category" :sort="sort" :direction="direction" /></span>
        </div>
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
            @keyup.enter="goToDetail(item.data.productId)"
            role="button"
            tabindex="0"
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

      <div class="flex items-center justify-between gap-4 p-4 border-t border-hairline bg-surface-dark">
        <button
          @click="previousPage"
          :disabled="isLoading || currentPage <= 1"
          class="h-[40px] px-4 rounded-md border border-hairline bg-surface-elevated text-xs font-black uppercase text-on-dark transition-colors hover:border-primary disabled:opacity-40"
        >
          Previous
        </button>
        <span class="text-muted text-xs font-bold uppercase tracking-widest">
          Page {{ currentPage }}
        </span>
        <button
          @click="nextPage"
          :disabled="isLoading || !hasNextPage"
          class="h-[40px] px-4 rounded-md border border-hairline bg-surface-elevated text-xs font-black uppercase text-on-dark transition-colors hover:border-primary disabled:opacity-40"
        >
          Next
        </button>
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
      message="Are you sure you want to permanently delete this product?"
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
import SortArrows from '../components/SortArrows.vue'
import { useToast } from '../toast'

const router = useRouter()
const products = ref([])
const isLoading = ref(true)
const isModalOpen = ref(false)
const isDeleteModalOpen = ref(false)
const selectedProduct = ref(null)
const idToDelete = ref(null)
const currentPage = ref(1)
const pageSize = 10
const search = ref('')
const sort = ref('productId')
const direction = ref('asc')

const isAdmin = computed(() => hasRole('SUPERADMIN'))
const hasNextPage = computed(() => products.value.length === pageSize)
const { addToast } = useToast()

const { list: virtualProducts, containerProps, wrapperProps } = useVirtualList(
  products,
  {
    itemHeight: 73
  }
)

const fetchProducts = async () => {
  isLoading.value = true
  try {
    const res = await api.get('/products', {
      params: {
        page: currentPage.value,
        search: search.value || undefined,
        sort: sort.value,
        direction: direction.value
      }
    })
    products.value = res.data.items || []
    currentPage.value = res.data.page || currentPage.value
  } catch (error) {
  } finally {
    isLoading.value = false
  }
}

const applyFilters = async () => {
  currentPage.value = 1
  await fetchProducts()
}

const toggleSort = (column) => {
  if (sort.value === column) {
    direction.value = direction.value === 'asc' ? 'desc' : 'asc'
  } else {
    sort.value = column
    direction.value = 'asc'
  }
  applyFilters()
}

const previousPage = async () => {
  if (currentPage.value <= 1) return
  currentPage.value -= 1
  await fetchProducts()
}

const nextPage = async () => {
  if (!hasNextPage.value) return
  currentPage.value += 1
  await fetchProducts()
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
      addToast('Product updated successfully.', 'success')
    } else {
      await api.post(`/products`, { category: formData.category })
      addToast('Product created successfully.', 'success')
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
    addToast('Product deleted successfully.', 'success')
  } catch (error) {
  } finally {
    cancelDelete()
  }
}

onMounted(fetchProducts)
</script>

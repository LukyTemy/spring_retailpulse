<template>
  <div class="space-y-8 relative">
    <div class="flex justify-between items-center flex-wrap gap-4">
      <div>
        <h1 class="text-on-dark text-[32px] md:text-[40px] font-bold tracking-tight uppercase">Customers</h1>
        <p class="text-muted text-sm md:text-base">Manage customer profiles and demographics.</p>
      </div>
      <div class="flex gap-4 w-full sm:w-auto">
        <button @click="fetchCustomers" :disabled="isLoading" class="flex-1 sm:flex-none bg-surface-elevated text-on-dark border border-hairline h-[52px] px-6 rounded-md font-bold text-sm uppercase transition-colors hover:border-primary disabled:opacity-50">
          Refresh
        </button>
        <button v-if="isAdmin" @click="openCreateModal" class="flex-1 sm:flex-none bg-primary text-on-primary h-[52px] px-6 rounded-md font-black text-sm uppercase shadow-glow hover:bg-primary-active transition-colors">
          Add Customer
        </button>
      </div>
    </div>

    <div class="bg-surface-elevated rounded-lg shadow-soft border border-hairline overflow-x-auto">
      <table class="w-full text-left border-collapse min-w-[600px]">
        <thead>
          <tr class="bg-surface-dark border-b border-hairline text-muted uppercase text-[12px] tracking-widest font-bold">
            <th class="p-5">Customer ID</th>
            <th class="p-5">Region</th>
            <th class="p-5">Age</th>
            <th v-if="isAdmin" class="p-5 text-right">Actions</th>
          </tr>
        </thead>
        <tbody v-if="isLoading">
          <tr v-for="i in 10" :key="i" class="border-b border-hairline">
            <td v-for="j in (isAdmin ? 4 : 3)" :key="j" class="p-5">
              <div class="h-4 bg-surface-soft rounded animate-pulse w-full max-w-[120px]"></div>
            </td>
          </tr>
        </tbody>
        <tbody v-else>
          <tr v-for="customer in customers" :key="customer.customerId" @click="goToDetail(customer.customerId)" class="border-b border-hairline hover:bg-surface-soft/50 transition-colors text-[14px] cursor-pointer">
            <td class="p-5 font-mono text-primary font-bold">{{ customer.customerId }}</td>
            <td class="p-5">
              <span class="bg-surface-dark border border-hairline px-3 py-1 rounded-md text-[11px] font-bold uppercase tracking-wider text-on-dark-soft">
                {{ customer.region || 'N/A' }}
              </span>
            </td>
            <td class="p-5">{{ customer.age || 'N/A' }}</td>
            <td v-if="isAdmin" class="p-5 text-right" @click.stop>
              <button @click="openEditModal(customer)" class="text-xs font-black uppercase text-muted hover:text-on-dark transition-colors mr-4">Edit</button>
              <button @click="handleDelete(customer.customerId)" class="text-xs font-black uppercase text-error/60 hover:text-error transition-colors">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <CustomerModal 
      :isOpen="isModalOpen" 
      :customer="selectedCustomer" 
      @close="isModalOpen = false" 
      @save="handleSave"
    />

    <ConfirmModal
      :isOpen="isDeleteModalOpen"
      title="Delete Customer"
      :message="`Are you sure you want to permanently delete customer ${idToDelete}? All associated data will be removed.`"
      @cancel="cancelDelete"
      @confirm="executeDelete"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import { hasRole } from '../auth'
import CustomerModal from '../components/CustomerModal.vue'
import ConfirmModal from '../components/ConfirmModal.vue'

const router = useRouter()
const customers = ref([])
const isLoading = ref(true)
const isModalOpen = ref(false)
const isDeleteModalOpen = ref(false)
const selectedCustomer = ref(null)
const idToDelete = ref(null)

const isAdmin = computed(() => hasRole('admin'))

const fetchCustomers = async () => {
  isLoading.value = true
  try {
    const res = await api.get('/customers')
    customers.value = res.data.items || []
  } catch (error) {
  } finally {
    isLoading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/customers/${id}`)
}

const openCreateModal = () => {
  selectedCustomer.value = null
  isModalOpen.value = true
}

const openEditModal = (customer) => {
  selectedCustomer.value = customer
  isModalOpen.value = true
}

const handleSave = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await api.put(`/customers/${formData.customerId}`, formData)
    } else {
      await api.post(`/customers`, formData)
    }
    await fetchCustomers()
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
    await api.delete(`/customers/${idToDelete.value}`)
    await fetchCustomers()
  } catch (error) {
  } finally {
    cancelDelete()
  }
}

onMounted(fetchCustomers)
</script>
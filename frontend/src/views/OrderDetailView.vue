<template>
  <div class="space-y-8">
    <div class="flex items-center gap-6 justify-between">
      <div class="flex gap-4">
        <button @click="router.back()" class="w-12 h-12 my-auto bg-surface-elevated hover:bg-surface-soft border border-hairline rounded-md flex items-center justify-center text-muted hover:text-on-dark transition-colors">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
        </svg>
        </button>
        <div>
          <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight uppercase">Order Details</h1>
          <p class="text-muted text-sm uppercase tracking-widest mt-1">{{ route.params.id }}</p>
        </div>
      </div>
      <div v-if="isAdmin && !isLoading" class="flex items-center gap-3">
        <button v-if="order && order.returned !== 'Yes'" @click="confirmReturn" class="bg-warning/10 text-warning h-10 px-4 rounded-md text-sm font-bold hover:bg-warning/20">Return</button>
        <button v-if="order && order.returned !== 'Cancelled'" @click="confirmCancel" class="bg-error/10 text-error h-10 px-4 rounded-md text-sm font-bold hover:bg-error/20">Cancel</button>
      </div>
    </div>

    <div v-if="isLoading">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
        <div class="h-64 bg-surface-elevated rounded-lg border border-hairline animate-pulse"></div>
        <div class="h-64 bg-surface-elevated rounded-lg border border-hairline animate-pulse"></div>
      </div>

      <div class="grid grid-cols-1 gap-8 mt-4">
        <div class="bg-surface-elevated p-6 rounded-lg shadow-soft border border-hairline">
          <div class="h-4 bg-surface-soft rounded animate-pulse w-1/4 mb-4"></div>
          <div class="divide-y divide-hairline">
            <div v-for="i in 4" :key="i" class="grid grid-cols-4 gap-4 items-center p-5">
              <div class="h-4 bg-surface-soft rounded animate-pulse w-full"></div>
              <div class="h-4 bg-surface-soft rounded animate-pulse w-full"></div>
              <div class="h-4 bg-surface-soft rounded animate-pulse w-full"></div>
              <div class="h-4 bg-surface-soft rounded animate-pulse w-full"></div>
            </div>
          </div>
        </div>

        <div class="bg-surface-elevated p-6 rounded-lg shadow-soft border border-hairline">
          <div class="h-4 bg-surface-soft rounded animate-pulse w-1/3 mb-4"></div>
          <div class="space-y-3 text-sm">
            <div class="h-4 bg-surface-soft rounded animate-pulse w-full"></div>
            <div class="h-4 bg-surface-soft rounded animate-pulse w-1/2"></div>
            <div class="h-4 bg-surface-soft rounded animate-pulse w-3/4"></div>
          </div>
        </div>
      </div>
    </div>

    <div v-else-if="order">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Summary</h3>
          <div class="space-y-4">
            <div class="flex justify-between items-center border-b border-hairline pb-4">
              <span class="text-muted text-xs uppercase tracking-wider">Date</span>
              <span class="text-on-dark font-bold">{{ order.orderDate }}</span>
            </div>
            <div
              class="flex justify-between items-center border-b border-hairline py-4 hover:bg-surface-soft/50 cursor-pointer"
              role="button"
              tabindex="0"
              @click="goToCustomer(order.customerId)"
              @keyup.enter="goToCustomer(order.customerId)"
              aria-label="Open customer details"
            >
              <span class="text-muted text-xs uppercase tracking-wider">Customer</span>
              <span class="text-primary font-mono font-bold">{{ order.customerId }}</span>
            </div>
            <div class="flex justify-between items-center border-b border-hairline py-4">
              <span class="text-muted text-xs uppercase tracking-wider">Status</span>
              <span v-if="order.returned === 'Yes'" class="bg-warning/10 text-warning px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-warning/20">Returned</span>
              <span v-else-if="order.returned === 'Cancelled'" class="bg-error/10 text-error px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-error/20">Cancelled</span>
              <span v-else class="bg-primary/10 text-primary px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-widest border border-primary/20">Completed</span>
            </div>
            <div class="flex justify-between items-center border-b border-hairline py-4">
              <span class="text-muted text-xs uppercase tracking-wider">Delivery Time</span>
              <span class="text-on-dark font-bold">{{ order.deliveryTimeDays }} Days</span>
            </div>
          </div>
        </div>

        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Financials</h3>
          <div class="space-y-4">
            <div class="flex justify-between items-center border-b border-hairline pb-4">
              <span class="text-muted text-xs uppercase tracking-wider">Base Price</span>
              <span class="text-on-dark font-bold">${{ order.price?.toLocaleString() || '0' }}</span>
            </div>
            <div class="flex justify-between items-center border-b border-hairline py-4">
              <span class="text-muted text-xs uppercase tracking-wider">Quantity</span>
              <span class="text-on-dark font-bold">{{ order.quantity }}</span>
            </div>
            <div class="flex justify-between items-center border-b border-hairline py-4">
              <span class="text-muted text-xs uppercase tracking-wider">Discount</span>
              <span class="text-warning font-bold">{{ order.discount }}%</span>
            </div>
            <div class="flex justify-between items-center border-b border-hairline py-4">
              <span class="text-muted text-xs uppercase tracking-wider">Shipping Cost</span>
              <span class="text-on-dark font-bold">${{ order.shippingCost?.toLocaleString() || '0' }}</span>
            </div>
            <div class="flex justify-between items-center pt-2">
              <span class="text-muted text-sm font-black uppercase tracking-wider">Total Amount</span>
              <span class="text-primary text-xl font-black">${{ order.totalAmount?.toLocaleString() || '0' }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-1 gap-8 mt-4">
        <div class="bg-surface-elevated p-6 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-4 uppercase tracking-wide">Order Items</h3>
          <div v-if="order.orderItems && order.orderItems.length">
            <table class="w-full text-left">
              <thead>
                <tr class="text-muted text-xs uppercase tracking-wider">
                  <th class="pb-2">Product</th>
                  <th class="pb-2">Quantity</th>
                  <th class="pb-2">Discount</th>
                  <th class="pb-2">Total</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="item in order.orderItems"
                  :key="item.orderItemId"
                  @click="goToProduct(item.productId)"
                  @keyup.enter="goToProduct(item.productId)"
                  role="button"
                  tabindex="0"
                  class="border-t border-hairline hover:bg-surface-soft/50 cursor-pointer"
                >
                  <td class="py-3 font-mono text-primary font-bold">{{ item.productId }}</td>
                  <td class="py-3">{{ item.quantity }}</td>
                  <td class="py-3">{{ item.discountApplied ?? order.discount ?? 0 }}%</td>
                  <td class="py-3">${{ (item.totalAmount || 0).toLocaleString() }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-else class="text-muted">No order items available.</div>
        </div>

        <div class="bg-surface-elevated p-6 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-4 uppercase tracking-wide">Shipping Details</h3>
          <div v-if="order.shippingDetail">
            <div class="space-y-3 text-sm">
              <div class="flex justify-between">
                <span class="text-muted uppercase tracking-wider">Shipping Cost</span>
                <span class="font-bold">${{ order.shippingDetail.shippingCost?.toLocaleString() || order.shippingCost?.toLocaleString() || '0' }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-muted uppercase tracking-wider">Delivery Time</span>
                <span class="font-bold">{{ order.shippingDetail.deliveryTimeDays ?? order.deliveryTimeDays }} Days</span>
              </div>
              <div class="flex justify-between">
                <span class="text-muted uppercase tracking-wider">Returned</span>
                <span class="font-bold">{{ order.shippingDetail.returned ?? order.returned }}</span>
              </div>
            </div>
          </div>
          <div v-else class="text-muted">No shipping detail available.</div>
        </div>
      </div>
    </div>
    
    <ConfirmModal
      :isOpen="isReturnModalOpen"
      title="Return Order"
      message="Are you sure you want to mark this order as returned?"
      @cancel="() => { isReturnModalOpen = false }"
      @confirm="executeReturn"
    />

    <ConfirmModal
      :isOpen="isCancelModalOpen"
      title="Cancel Order"
      message="Are you sure you want to cancel this order?"
      @cancel="() => { isCancelModalOpen = false }"
      @confirm="executeCancel"
    />

  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'

import { hasRole } from '../auth'
import ConfirmModal from '../components/ConfirmModal.vue'
import { useToast } from '../toast'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const isLoading = ref(true)
const isReturnModalOpen = ref(false)
const isCancelModalOpen = ref(false)
const isAdmin = computed(() => hasRole('SUPERADMIN'))
const { addToast } = useToast()

const goToProduct = (id) => {
  if (!id) return
  router.push({ name: 'ProductDetail', params: { id } })
}

const goToCustomer = (id) => {
  if (!id) return
  router.push({ name: 'CustomerDetail', params: { id } })
}

onMounted(async () => {
  try {
    const res = await api.get(`/orders/${route.params.id}`)
    order.value = res.data.content || res.data
  } catch (err) {
  } finally {
    isLoading.value = false
  }
})

const confirmReturn = () => {
  isReturnModalOpen.value = true
}

const confirmCancel = () => {
  isCancelModalOpen.value = true
}

const executeReturn = async () => {
  try {
    await api.put(`/orders/${route.params.id}/return`)
    const res = await api.get(`/orders/${route.params.id}`)
    order.value = res.data.content || res.data
    addToast('Order marked as returned.', 'success')
  } catch (err) {
  } finally {
    isReturnModalOpen.value = false
  }
}

const executeCancel = async () => {
  try {
    await api.put(`/orders/${route.params.id}/cancel`)
    const res = await api.get(`/orders/${route.params.id}`)
    order.value = res.data.content || res.data
    addToast('Order cancelled successfully.', 'success')
  } catch (err) {
  } finally {
    isCancelModalOpen.value = false
  }
}

</script>
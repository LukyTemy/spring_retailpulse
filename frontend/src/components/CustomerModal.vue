<template>
  <div v-if="isOpen" class="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-canvas/60 backdrop-blur-md">
    <div class="bg-surface-elevated border border-hairline w-full max-w-md p-8 rounded-lg shadow-elevated relative">
      <h2 class="text-xl font-bold uppercase mb-6 text-on-dark tracking-tight">{{ isEdit ? 'Edit Customer' : 'Add Customer' }}</h2>
      
      <form @submit.prevent="submitForm" class="space-y-5">
        <div>
          <label class="block text-xs font-bold uppercase text-muted mb-2 tracking-wider">Customer ID</label>
          <input v-model="formData.customerId" type="text" required :disabled="isEdit" class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none transition-colors disabled:bg-surface-dark/50 disabled:text-muted disabled:cursor-not-allowed">
        </div>
        
        <div>
          <label class="block text-xs font-bold uppercase text-muted mb-2 tracking-wider">Region</label>
          <input v-model="formData.region" type="text" required class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none transition-colors">
        </div>

        <div>
          <label class="block text-xs font-bold uppercase text-muted mb-2 tracking-wider">Gender</label>
          <select v-model="formData.gender" required class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none transition-colors">
            <option disabled value="">Select gender</option>
            <option value="Female">Female</option>
            <option value="Male">Male</option>
            <option value="Other">Other</option>
          </select>
        </div>
        
        <div>
          <label class="block text-xs font-bold uppercase text-muted mb-2 tracking-wider">Age</label>
          <input v-model.number="formData.age" type="number" required min="0" class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none transition-colors">
        </div>

        <div class="flex justify-end gap-4 mt-8 pt-4">
          <button type="button" @click="$emit('close')" class="h-[48px] px-6 text-muted font-bold hover:text-on-dark transition-colors uppercase text-xs tracking-widest">
            Cancel
          </button>
          <button type="submit" class="h-[48px] px-8 rounded bg-primary text-background font-black hover:opacity-90 transition-opacity uppercase text-xs tracking-widest shadow-glow">
            Save
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  isOpen: Boolean,
  customer: Object
})

const emit = defineEmits(['close', 'save'])

const formData = ref({
  customerId: '',
  region: '',
  gender: '',
  age: 0
})

const isEdit = computed(() => !!props.customer)

watch(() => props.isOpen, (newVal) => {
  if (newVal) {
    if (props.customer) {
      formData.value = { ...props.customer }
    } else {
      formData.value = {
        customerId: '',
        region: '',
        gender: '',
        age: 0
      }
    }
  }
})

const submitForm = () => {
  emit('save', formData.value, isEdit.value)
  emit('close')
}
</script>

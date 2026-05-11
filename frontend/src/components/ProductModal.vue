<template>
  <Transition name="fade">
    <div v-if="isOpen" class="fixed inset-0 z-[100] flex justify-end">
      <div class="absolute inset-0 bg-canvas/80 backdrop-blur-sm" @click="close"></div>
      
      <Transition name="slide">
        <div class="relative w-full max-w-md bg-surface-elevated border-l border-hairline h-full shadow-elevated p-8 flex flex-col">
          <div class="flex justify-between items-center mb-8">
            <h2 class="text-on-dark text-2xl font-bold uppercase tracking-tight">
              {{ isEdit ? 'Edit Product' : 'Add New Product' }}
            </h2>
            <button @click="close" class="text-muted hover:text-on-dark transition-colors text-2xl">&times;</button>
          </div>

          <form @submit.prevent="handleSubmit" class="space-y-6 flex-1">
            <div class="space-y-2">
              <label class="text-xs font-bold uppercase tracking-widest text-muted">Category</label>
              <input 
                v-model="form.category" 
                type="text" 
                placeholder="e.g. Electronics"
                class="w-full bg-surface-dark border border-hairline rounded-md h-12 px-4 text-on-dark focus:border-primary outline-none transition-colors"
                required
              />
            </div>

            <div class="pt-8 space-y-4">
              <button 
                type="submit" 
                :disabled="isSubmitting"
                class="w-full bg-primary text-on-primary h-14 rounded-md font-black uppercase tracking-widest hover:bg-primary-active transition-colors shadow-glow disabled:opacity-50"
              >
                {{ isSubmitting ? 'Saving...' : (isEdit ? 'Update Product' : 'Create Product') }}
              </button>
              <button 
                type="button" 
                @click="close"
                class="w-full bg-transparent text-muted h-12 font-bold uppercase text-xs tracking-widest hover:text-on-dark transition-colors"
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      </Transition>
    </div>
  </Transition>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'

const props = defineProps(['isOpen', 'product'])
const emit = defineEmits(['close', 'save'])

const isEdit = ref(false)
const isSubmitting = ref(false)
const form = reactive({
  productId: '',
  category: ''
})

watch(() => props.product, (newVal) => {
  if (newVal) {
    isEdit.value = true
    form.productId = newVal.productId
    form.category = newVal.category
  } else {
    isEdit.value = false
    form.productId = ''
    form.category = ''
  }
}, { immediate: true })

const close = () => emit('close')

const handleSubmit = async () => {
  isSubmitting.value = true
  await emit('save', { ...form }, isEdit.value)
  isSubmitting.value = false
  close()
}
</script>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

.slide-enter-active, .slide-leave-active { transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1); }
.slide-enter-from, .slide-leave-to { transform: translateX(100%); }
</style>
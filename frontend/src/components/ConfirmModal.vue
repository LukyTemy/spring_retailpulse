<template>
  <Transition name="fade">
    <div v-if="isOpen" class="fixed inset-0 z-[110] flex items-center justify-center p-4">
      <div class="absolute inset-0 bg-canvas/60 backdrop-blur-md" @click="cancel"></div>
      
      <Transition name="zoom">
        <div class="relative w-full max-w-md bg-surface-elevated border border-hairline rounded-lg shadow-elevated p-8 overflow-hidden">
          
          <div class="text-center">
            <div class="mb-6 flex justify-center">
              <div class="w-16 h-16 rounded-full bg-error/10 border border-error/20 flex items-center justify-center text-error">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
              </div>
            </div>
            
            <h3 class="text-on-dark text-xl font-bold uppercase tracking-tight mb-2">{{ title }}</h3>
            <p class="text-muted text-sm leading-relaxed mb-8">{{ message }}</p>
            
            <div class="grid grid-cols-2 gap-4">
              <button 
                @click="cancel" 
                class="bg-surface-dark text-muted h-12 rounded-md font-bold uppercase text-xs tracking-widest hover:text-on-dark transition-colors border border-hairline"
              >
                Cancel
              </button>
              <button 
                @click="confirm" 
                class="bg-error/20 text-error border border-error/50 h-12 rounded-md font-black uppercase text-xs tracking-widest hover:bg-error/30 transition-colors"
              >
                {{ confirmText }}
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </div>
  </Transition>
</template>

<script setup>
const props = defineProps({
  isOpen: Boolean,
  title: { type: String, default: 'Confirm Action' },
  message: { type: String, default: 'Are you sure you want to proceed?' },
  confirmText: { type: String, default: 'Confirm' }
})

const emit = defineEmits(['confirm', 'cancel'])

const confirm = () => emit('confirm')
const cancel = () => emit('cancel')
</script>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

.zoom-enter-active, .zoom-leave-active { transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1); }
.zoom-enter-from, .zoom-leave-to { transform: scale(0.9); opacity: 0; }
</style>
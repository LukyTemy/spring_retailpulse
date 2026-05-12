<template>
  <div class="fixed bottom-6 right-6 z-[120] flex flex-col gap-3 pointer-events-none">
    <TransitionGroup name="toast">
      <div
        v-for="toast in toasts"
        :key="toast.id"
        class="pointer-events-auto flex items-center justify-between p-4 rounded-md shadow-elevated min-w-[320px] max-w-md border backdrop-blur-xl"
        :class="{
          'bg-error/10 text-error border-error/30': toast.type === 'error',
          'bg-warning/10 text-warning border-warning/30': toast.type === 'warning',
          'bg-primary/10 text-primary border-primary/30': toast.type === 'success',
          'bg-surface-elevated text-on-dark border-hairline': toast.type === 'info'
        }"
      >
        <span class="font-bold text-sm tracking-wide">{{ toast.message }}</span>
        <button @click="removeToast(toast.id)" class="ml-4 hover:opacity-70 transition-opacity">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>
    </TransitionGroup>
  </div>
</template>

<script setup>
import { useToast } from '../toast'

const { toasts, removeToast } = useToast()
</script>

<style scoped>
.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.toast-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}
.toast-leave-to {
  opacity: 0;
  transform: translateY(-10px) scale(0.95);
}
</style>
<template>
  <nav class="bg-surface-elevated border-b border-hairline sticky top-0 z-50 px-4 py-3 lg:px-8">
    <div class="max-w-[1600px] mx-auto flex justify-between items-center">
      <div class="flex items-center gap-4">
        <button @click="isMenuOpen = !isMenuOpen" class="lg:hidden text-on-dark p-2 hover:bg-surface-soft rounded-md transition-colors">
          <svg v-if="!isMenuOpen" xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16m-7 6h7" />
          </svg>
          <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
        <span class="text-primary font-black text-xl tracking-tighter uppercase"><span class="text-white">Retail</span>Pulse</span>
      </div>

      <div class="hidden lg:flex items-center gap-8">
        <router-link v-for="link in navLinks" :key="link.path" :to="link.path" class="text-sm font-bold uppercase tracking-widest hover:text-primary transition-colors" active-class="text-primary">
          {{ link.name }}
        </router-link>
        <button @click="logout" class="bg-primary text-on-primary px-4 py-2 rounded-md font-bold text-xs uppercase shadow-glow">Sign Out</button>
      </div>
    </div>

    <Transition name="menu-slide">
      <div v-if="isMenuOpen" class="lg:hidden absolute top-full left-0 w-full bg-surface-elevated border-b border-hairline p-6 space-y-4 shadow-elevated z-40">
        <router-link v-for="link in navLinks" :key="link.path" :to="link.path" @click="isMenuOpen = false" class="block text-lg font-bold uppercase tracking-widest text-on-dark hover:text-primary transition-colors">
          {{ link.name }}
        </router-link>
        <hr class="border-hairline">
        <button @click="logout" class="w-full bg-error/10 text-error border border-error/30 py-3 rounded-md font-bold text-sm uppercase tracking-wider hover:bg-error/20 transition-colors">
          Sign Out
        </button>
      </div>
    </Transition>
  </nav>
</template>

<script setup>
import { ref } from 'vue'
import { logout } from '../auth'

const isMenuOpen = ref(false)
const navLinks = [
  { name: 'Dashboard', path: '/' },
  { name: 'Analytics', path: '/analytics' },
  { name: 'Products', path: '/products' },
  { name: 'Orders', path: '/orders' }
]
</script>

<style scoped>
/* Transition Logic */
.menu-slide-enter-active,
.menu-slide-leave-active {
  transition: all 0.3s ease-out;
}

.menu-slide-enter-from,
.menu-slide-leave-to {
  transform: translateY(-20px);
  opacity: 0;
}

.menu-slide-enter-to,
.menu-slide-leave-from {
  transform: translateY(0);
  opacity: 1;
}
</style>
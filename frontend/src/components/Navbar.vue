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

      <div class="hidden lg:flex items-center gap-6">
        <router-link 
          v-for="link in navLinks" 
          :key="link.path" 
          :to="link.path" 
          class="text-sm font-bold uppercase tracking-widest hover:text-primary transition-colors" 
          :class="isActive(link.path) ? 'text-primary' : ''"
        >
          {{ link.name }}
        </router-link>
        
        <div class="h-8 w-px bg-hairline mx-2"></div>
        
        <div class="flex flex-col items-end mr-2">
          <span class="text-on-dark text-sm font-bold tracking-tight">{{ user.name }}</span>
          <span class="text-primary text-[10px] uppercase tracking-widest font-bold">
            {{ isAdmin ? 'Admin' : 'User' }}
          </span>
        </div>

        <button @click="isLogoutModalOpen = true" class="bg-surface-dark border border-hairline hover:border-error/50 text-muted hover:text-error px-4 py-2 rounded-md font-bold text-xs uppercase transition-colors">
          Sign Out
        </button>
      </div>
    </div>

    <Transition name="menu-slide">
      <div v-if="isMenuOpen" class="lg:hidden absolute top-full left-0 w-full bg-surface-elevated border-b border-hairline p-6 space-y-4 shadow-elevated z-40">
        <div class="flex flex-col mb-4 pb-4 border-b border-hairline">
          <span class="text-on-dark text-sm font-bold tracking-tight">{{ user.name }}</span>
          <span class="text-primary text-[10px] uppercase tracking-widest font-bold">
            {{ isAdmin ? 'Admin' : 'User' }}
          </span>
        </div>
        <router-link 
          v-for="link in navLinks" 
          :key="link.path" 
          :to="link.path" 
          @click="isMenuOpen = false" 
          class="block text-lg font-bold uppercase tracking-widest hover:text-primary transition-colors"
          :class="isActive(link.path) ? 'text-primary' : 'text-on-dark'"
        >
          {{ link.name }}
        </router-link>
        <hr class="border-hairline">
        <button @click="isLogoutModalOpen = true" class="w-full bg-error/10 text-error border border-error/30 py-3 rounded-md font-bold text-sm uppercase tracking-wider hover:bg-error/20 transition-colors">
          Sign Out
        </button>
      </div>
    </Transition>

    <ConfirmModal 
      :is-open="isLogoutModalOpen"
      title="Secure Sign Out"
      message="Are you sure you want to securely log out of the system? You will need to re-authenticate to access the dashboard."
      confirm-text="Sign Out"
      @confirm="executeLogout"
      @cancel="isLogoutModalOpen = false"
    />
  </nav>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { logout, getUserProfile, hasRole } from '../auth'
import ConfirmModal from '../components/ConfirmModal.vue'

const route = useRoute()
const isMenuOpen = ref(false)
const isLogoutModalOpen = ref(false)
const user = ref({ name: '', roles: [] })

const navLinks = [
  { name: 'Dashboard', path: '/' },
  { name: 'Analytics', path: '/analytics' },
  { name: 'Products', path: '/products' },
  { name: 'Orders', path: '/orders' },
  { name: 'Customers', path: '/customers' }
]

const isAdmin = computed(() => {
  return user.value.roles.includes('SUPERADMIN') || hasRole('SUPERADMIN')
})

const isActive = (path) => {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

const executeLogout = () => {
  logout()
}

onMounted(() => {
  user.value = getUserProfile()
})
</script>

<style scoped>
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

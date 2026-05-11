<template>
  <div class="min-h-screen bg-canvas flex flex-col">
    <header class="h-[72px] bg-surface-dark border-b border-hairline flex items-center justify-between px-8 sticky top-0 z-50">
      <div class="text-on-dark text-[24px] font-extrabold tracking-tight uppercase">
        Retail<span class="text-primary">Pulse</span>
      </div>
      <nav class="flex items-center gap-8">
        <router-link to="/" class="text-body hover:text-primary transition-colors text-[14px] font-medium uppercase tracking-wide" active-class="text-primary">Dashboard</router-link>
        <router-link to="/analytics" class="text-body hover:text-primary transition-colors text-[14px] font-medium uppercase tracking-wide" active-class="text-primary">Analytics</router-link>
        <router-link to="/products" class="text-body hover:text-primary transition-colors text-[14px] font-medium uppercase tracking-wide" active-class="text-primary">Products</router-link>
        <router-link to="/orders" class="text-body hover:text-primary transition-colors text-[14px] font-medium uppercase tracking-wide" active-class="text-primary">Orders</router-link>
        <button @click="handleLogout" class="bg-primary text-on-primary h-[40px] px-6 rounded-md font-bold text-[14px] hover:bg-primary-active transition-colors shadow-glow ml-4">
          Sign Out
        </button>
      </nav>
    </header>
    
    <main class="flex-1 w-full max-w-[1280px] mx-auto p-8">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { logout } from './auth'

const handleLogout = () => {
  logout()
}
</script>
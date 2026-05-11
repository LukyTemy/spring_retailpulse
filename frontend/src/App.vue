<template>
  <div class="min-h-screen bg-canvas flex flex-col">
    <header class="h-[72px] bg-surface-dark border-b border-hairline flex items-center justify-between px-8 sticky top-0 z-50">
      <div class="text-on-dark text-[24px] font-extrabold tracking-tight uppercase">
        System<span class="text-primary">Admin</span>
      </div>
      <nav class="flex items-center gap-6">
        <button @click="handleLogout" class="bg-primary text-on-primary h-[40px] px-6 rounded-md font-bold text-[14px] hover:bg-primary-active transition-colors shadow-glow">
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
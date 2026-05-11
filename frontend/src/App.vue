<template>
  <div class="min-h-screen bg-canvas flex flex-col">
    <Navbar />
    <main class="flex-1 w-full max-w-[1600px] mx-auto p-4 md:p-8 lg:p-12">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import Navbar from './components/Navbar.vue'
</script>
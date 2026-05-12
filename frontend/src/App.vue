<template>
  <div class="min-h-screen bg-background">
    <Navbar />
    <main class="max-w-[1600px] mx-auto px-4 py-8 lg:px-8">
      <router-view />
    </main>
    <ToastContainer />
  </div>
</template>

<script setup>
import Navbar from './components/Navbar.vue'
import ToastContainer from './components/ToastContainer.vue'
</script>
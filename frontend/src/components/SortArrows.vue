<template>
  <span class="inline-flex flex-col gap-[2px] shrink-0">
    <svg width="7" height="4" viewBox="0 0 7 4" fill="none" :class="isAsc ? 'text-primary' : 'text-muted/30'">
      <path d="M3.5 0L7 4H0L3.5 0Z" fill="currentColor" />
    </svg>
    <svg width="7" height="4" viewBox="0 0 7 4" fill="none" :class="isDesc ? 'text-primary' : 'text-muted/30'">
      <path d="M3.5 4L0 0H7L3.5 4Z" fill="currentColor" />
    </svg>
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  column: { type: String, required: true },
  sort: { type: String, required: true },
  direction: { type: String, required: true }
})

const isAsc = computed(() => props.sort === props.column && props.direction === 'asc')
const isDesc = computed(() => props.sort === props.column && props.direction === 'desc')
</script>

<template>
  <div class="space-y-8">
    <div>
      <h1 class="text-on-dark text-[40px] font-bold tracking-tight leading-[1.1] uppercase">Overview</h1>
      <p class="text-muted text-[16px] mt-2">Monitor key metrics and system performance.</p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Total Users</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">1,248</p>
      </div>
      
      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">Active Sessions</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">342</p>
      </div>

      <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
        <div class="absolute inset-0 border border-primary/0 group-hover:border-primary/50 transition-colors rounded-lg"></div>
        <h3 class="text-on-dark text-[18px] font-semibold mb-2">System Load</h3>
        <p class="text-primary text-[40px] font-extrabold tracking-tight">12%</p>
      </div>
    </div>
  </div>
</template>
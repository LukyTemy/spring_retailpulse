<template>
  <div class="space-y-8">
    <div class="flex justify-between items-center">
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight leading-tight uppercase">Analytics</h1>
        <p class="text-muted text-[16px] mt-2">Business intelligence and computational metrics.</p>
      </div>
      <button @click="fetchData" :disabled="isLoading" class="bg-surface-elevated text-on-dark border border-hairline h-[52px] px-7 rounded-md font-bold text-[15px] hover:border-primary transition-colors disabled:opacity-50 flex items-center gap-2">
        <span v-if="isLoading" class="animate-spin h-4 w-4 border-2 border-primary border-t-transparent rounded-full"></span>
        {{ isLoading ? 'Calculating...' : 'Refresh Data' }}
      </button>
    </div>

    <div v-if="isLoading" class="space-y-8">
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline flex flex-col h-[418px]">
          <div class="h-5 w-40 bg-surface-soft rounded animate-pulse mb-6"></div>
          <div class="flex-1 bg-surface-dark/50 rounded animate-pulse border border-hairline"></div>
        </div>
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline flex flex-col h-[418px]">
          <div class="h-5 w-48 bg-surface-soft rounded animate-pulse mb-6"></div>
          <div class="flex-1 bg-surface-dark/50 rounded animate-pulse border border-hairline"></div>
        </div>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
        <div v-for="i in 3" :key="i" class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline h-[142px]">
          <div class="h-5 w-32 bg-surface-soft rounded animate-pulse mb-4"></div>
          <div class="h-10 w-24 bg-surface-soft rounded animate-pulse"></div>
        </div>
      </div>
    </div>

    <div v-else class="space-y-8">
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Seasonal Trends</h3>
          <apexchart type="area" height="300" :options="trendOptions" :series="trendSeries"></apexchart>
        </div>

        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Category Performance</h3>
          <apexchart type="bar" height="300" :options="categoryOptions" :series="categorySeries"></apexchart>
        </div>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
          <h3 class="text-on-dark text-[18px] font-semibold mb-2">Avg Delivery Latency</h3>
          <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ deliveryLatency }} d</p>
        </div>
        
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
          <h3 class="text-on-dark text-[18px] font-semibold mb-2">Global Return Risk Score</h3>
          <p class="text-warning text-[40px] font-extrabold tracking-tight">{{ riskScore }} / 100</p>
        </div>

        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline relative overflow-hidden group">
          <h3 class="text-on-dark text-[18px] font-semibold mb-2">Discount Efficiency</h3>
          <p class="text-primary text-[40px] font-extrabold tracking-tight">{{ discountEfficiency }}%</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const isLoading = ref(true)
const deliveryLatency = ref(0)
const riskScore = ref(0)
const discountEfficiency = ref(0)

const trendSeries = ref([{ name: 'EMA Revenue', data: [] }])
const trendOptions = ref({
  chart: { 
    toolbar: { show: false }, 
    background: 'transparent', 
    foreColor: '#8c96a0' 
  },
  colors: ['#b8ff2c'],
  stroke: { curve: 'smooth', width: 3 },
  dataLabels: {
    enabled: true,
    style: {
      fontSize: '12px',
      fontFamily: 'Inter, sans-serif',
      fontWeight: 700,
      colors: ['#b8ff2c']
    },
    background: {
      enabled: true,
      foreColor: '#0b0d0f',
      padding: 6,
      borderRadius: 4,
      borderWidth: 1,
      borderColor: '#2d343c',
      opacity: 1,
      dropShadow: {
        enabled: true,
        top: 1,
        left: 1,
        blur: 1,
        color: '#000',
        opacity: 0.45
      }
    },
    offsetY: -10
  },
  markers: {
    size: 4,
    colors: ['#0b0d0f'],
    strokeColors: '#b8ff2c',
    strokeWidth: 2,
    hover: { size: 6 }
  },
  fill: { 
    type: 'gradient', 
    gradient: { 
      shadeIntensity: 1, 
      opacityFrom: 0.45, 
      opacityTo: 0.05, 
      stops: [20, 100] 
    } 
  },
  grid: { borderColor: '#2d343c' },
  xaxis: { 
    categories: [],
    axisBorder: { show: false },
    axisTicks: { show: false }
  },
  yaxis: {
    labels: {
      formatter: (val) => `$${val}`
    }
  },
  tooltip: { theme: 'dark' }
})

const categorySeries = ref([{ name: 'Loss', data: [] }])
const categoryOptions = ref({
  chart: { toolbar: { show: false }, background: 'transparent', foreColor: '#8c96a0' },
  dataLabels: {
    enabled: true,
    style: {
      colors: ['#d8dee4'],
      fontWeight: 'bold',
      fontSize: '12px'
    }
  },
  colors: ['#f59e0b'],
  grid: { borderColor: '#2d343c' },
  plotOptions: { bar: { borderRadius: 4, horizontal: true } },
  xaxis: { categories: [] },
  tooltip: { theme: 'dark' }
})

const fetchData = async () => {
  isLoading.value = true
  try {
    const [riskRes, latRes, trendsRes, catRes] = await Promise.all([
      api.get('/api/v1/analytics/risk-assessment'),
      api.get('/api/v1/analytics/delivery-report'),
      api.get('/api/v1/analytics/seasonal-trends'),
      api.get('/api/v1/analytics/category-performance')
    ])

    riskScore.value = riskRes.data.globalScore || 42
    deliveryLatency.value = latRes.data.globalAverage || 3.4
    
    trendSeries.value = [{ name: 'EMA Revenue', data: trendsRes.data.values || [1200, 2100, 1800, 3200, 4500] }]
    trendOptions.value.xaxis.categories = trendsRes.data.labels || ['Jan', 'Feb', 'Mar', 'Apr', 'May']

    categorySeries.value = [{ name: 'Loss', data: catRes.data.losses || [400, 300, 800, 200] }]
    categoryOptions.value.xaxis.categories = catRes.data.categories || ['Electronics', 'Clothing', 'Home', 'Sports']
    discountEfficiency.value = catRes.data.efficiencyScore || 87

  } catch (error) {
    console.error(error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>
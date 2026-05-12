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
        <div v-for="i in 2" :key="i" class="bg-surface-elevated p-8 rounded-lg border border-hairline h-[418px]">
          <div class="h-5 w-40 bg-surface-soft rounded animate-pulse mb-6"></div>
          <div class="flex-1 bg-surface-dark/50 rounded animate-pulse border border-hairline"></div>
        </div>
      </div>
    </div>

    <div v-else class="space-y-8">
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Seasonal Trends (EMA)</h3>
          <apexchart type="area" height="300" :options="trendOptions" :series="trendSeries"></apexchart>
        </div>

        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Category Revenue Loss</h3>
          <apexchart type="bar" height="300" :options="categoryOptions" :series="categorySeries"></apexchart>
        </div>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div class="lg:col-span-2 bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">Top Gold Customers</h3>
          <div class="overflow-x-auto">
            <table class="w-full text-left border-collapse">
              <thead>
                <tr class="border-b border-hairline text-muted uppercase text-[12px] tracking-wider">
                  <th class="py-4 font-semibold">Customer ID</th>
                  <th class="py-4 font-semibold">Orders</th>
                  <th class="py-4 font-semibold">Total Spent</th>
                </tr>
              </thead>
              <tbody class="text-on-dark text-[14px]">
                <tr v-for="customer in topCustomers" :key="customer.customerId" class="border-b border-hairline/50 hover:bg-surface-soft/30 transition-colors">
                  <td class="py-4 font-mono text-primary">{{ customer.customerId }}</td>
                  <td class="py-4">{{ customer.orderCount }}</td>
                  <td class="py-4 font-bold">${{ customer.totalSpent.toLocaleString() }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="space-y-6">
          <div class="bg-surface-elevated p-6 rounded-lg border border-hairline">
            <h3 class="text-muted text-[14px] font-semibold uppercase mb-1">Avg Delivery Latency</h3>
            <p class="text-on-dark text-[32px] font-bold">{{ deliveryLatency }} <span class="text-[16px] text-muted">days</span></p>
          </div>
          <div class="bg-surface-elevated p-6 rounded-lg border border-hairline">
            <h3 class="text-muted text-[14px] font-semibold uppercase mb-1">Max Regional Profit</h3>
            <p class="text-primary text-[32px] font-bold">${{ maxRegionalProfit.toLocaleString() }}</p>
            <p class="text-[12px] text-muted mt-1 uppercase">{{ topRegion }} Region</p>
          </div>
          <div class="bg-surface-elevated p-6 rounded-lg border border-hairline">
            <h3 class="text-muted text-[14px] font-semibold uppercase mb-1">Global Return Risk</h3>
            <p class="text-warning text-[32px] font-bold">{{ globalRiskScore }}%</p>
          </div>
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
const globalRiskScore = ref(0)
const maxRegionalProfit = ref(0)
const topRegion = ref('')
const topCustomers = ref([])

const trendSeries = ref([{ name: 'Revenue', data: [] }])
const trendOptions = ref({
  chart: { toolbar: { show: false }, background: 'transparent', foreColor: '#8c96a0' },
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
  fill: { type: 'gradient', gradient: { opacityFrom: 0.4, opacityTo: 0.05 } },
  grid: { borderColor: '#2d343c', strokeDashArray: 4 },
  xaxis: { categories: [], axisBorder: { show: false } },
  yaxis: { labels: { formatter: (v) => `$${v.toFixed(0)}` } },
  tooltip: { theme: 'dark' }
})

const categorySeries = ref([{ name: 'Revenue Loss', data: [] }])
const categoryOptions = ref({
  chart: { toolbar: { show: false }, background: 'transparent', foreColor: '#8c96a0' },
  colors: ['#f59e0b'],
  plotOptions: { bar: { borderRadius: 4, horizontal: true } },
  grid: { borderColor: '#2d343c' },
  xaxis: { categories: [] },
  tooltip: { theme: 'dark' }
})

const fetchData = async () => {
  isLoading.value = true
  try {
    const [riskRes, latRes, trendsRes, catRes, topCustRes] = await Promise.all([
      api.get('/api/v1/analytics/risk-assessment'),
      api.get('/api/v1/analytics/delivery-report'),
      api.get('/api/v1/analytics/seasonal-trends'),
      api.get('/api/v1/analytics/category-performance'),
      api.get('/api/v1/analytics/top-customers')
    ])

    const risks = riskRes.data.items || []
    globalRiskScore.value = risks.length > 0 
      ? (risks.reduce((acc, curr) => acc + curr.riskScore, 0) / risks.length).toFixed(1)
      : 0

    const deliveries = latRes.data.items || []
    deliveryLatency.value = deliveries.length > 0
      ? (deliveries.reduce((acc, curr) => acc + curr.weightedAverageDeliveryDays, 0) / deliveries.length).toFixed(1)
      : 0

    const trends = trendsRes.data.items || []
    trendSeries.value = [{ name: 'EMA Revenue', data: trends.map(t => t.ema) }]
    trendOptions.value = { ...trendOptions.value, xaxis: { categories: trends.map(t => t.month) } }

    const categories = catRes.data.items || []
    categorySeries.value = [{ name: 'Total Loss', data: categories.map(c => c.totalRevenueLoss) }]
    categoryOptions.value = { ...categoryOptions.value, xaxis: { categories: categories.map(c => c.category) } }

    topCustomers.value = (topCustRes.data.items || []).slice(0, 5)

    const regions = ['North', 'South', 'East', 'West', 'Central']
    const regionPromises = regions.map(r => api.get(`/api/v1/analytics/profit/${r}`))
    const regionResults = await Promise.all(regionPromises)
    
    let highestProfit = -Infinity
    let bestRegion = 'N/A'
    regionResults.forEach(res => {
      if (res.data.content.netProfitability > highestProfit) {
        highestProfit = res.data.content.netProfitability
        bestRegion = res.data.content.region
      }
    })
    maxRegionalProfit.value = highestProfit === -Infinity ? 0 : highestProfit
    topRegion.value = bestRegion

  } catch (error) {
    console.error('Analytics Fetch Error:', error)
  } finally {
    isLoading.value = false
  }
}

onMounted(() => fetchData())
</script>
<template>
  <div class="space-y-8">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-on-dark text-[28px] md:text-[40px] font-bold tracking-tight leading-tight uppercase">Analytics</h1>
        <p class="text-muted text-[16px] mt-2">Business intelligence and computational metrics.</p>
      </div>
      <div class="flex gap-4 w-full md:w-auto">
        <button @click="exportCSV" :disabled="isLoading || topCustomers.length === 0" class="flex-1 md:flex-none bg-surface-elevated text-on-dark border border-hairline h-[52px] px-7 rounded-md font-bold text-[15px] hover:border-primary transition-colors disabled:opacity-50">
          Export CSV
        </button>
        <button @click="fetchData" :disabled="isLoading" class="flex-1 md:flex-none bg-primary text-on-primary h-[52px] px-7 rounded-md font-bold text-[15px] hover:bg-primary-active transition-colors disabled:opacity-50 flex items-center justify-center gap-2">
          <span v-if="isLoading" class="animate-spin h-4 w-4 border-2 border-background border-t-transparent rounded-full"></span>
          {{ isLoading ? 'Calculating...' : 'Refresh Data' }}
        </button>
      </div>
    </div>

    <div class="bg-surface-elevated p-6 rounded-lg shadow-soft border border-hairline flex flex-wrap gap-4 items-end">
      <div class="flex-1 min-w-[200px]">
        <label class="block text-muted text-xs font-bold uppercase tracking-wider mb-2">Region</label>
        <select v-model="filters.region" class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none">
          <option value="">All Regions</option>
          <option v-for="r in availableRegions" :key="r" :value="r">{{ r }}</option>
        </select>
      </div>
      <div class="flex-1 min-w-[200px]">
        <label class="block text-muted text-xs font-bold uppercase tracking-wider mb-2">Start Date</label>
        <input type="date" v-model="filters.startDate" class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none text-sm">
      </div>
      <div class="flex-1 min-w-[200px]">
        <label class="block text-muted text-xs font-bold uppercase tracking-wider mb-2">End Date</label>
        <input type="date" v-model="filters.endDate" class="w-full bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none text-sm">
      </div>
      <div class="flex gap-3 w-full sm:w-auto">
        <button
          @click="applyFilters"
          :disabled="isLoading"
          class="flex-1 sm:flex-none h-[48px] px-6 bg-primary text-on-primary rounded-md font-black text-xs uppercase tracking-widest hover:bg-primary-active transition-colors disabled:opacity-50"
        >
          Apply Filter
        </button>
        <button
          @click="removeFilters"
          :disabled="isLoading || !hasActiveFilters"
          class="flex-1 sm:flex-none h-[48px] px-6 bg-surface-dark text-on-dark border border-hairline rounded-md font-black text-xs uppercase tracking-widest hover:border-error hover:text-error transition-colors disabled:opacity-40"
        >
          Remove Filter
        </button>
      </div>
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
          <h3 class="text-on-dark text-[18px] font-semibold mb-2">Max Regional Profit</h3>
          <p class="text-primary text-[40px] font-extrabold tracking-tight">${{ maxRegionalProfit.toLocaleString() }}</p>
          <p v-if="!filters.region" class="text-[12px] text-muted mt-1 uppercase">{{ topRegion }} Region</p>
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
                  <th class="py-4 font-semibold text-right">Total Spent</th>
                </tr>
              </thead>
              <tbody class="text-on-dark text-[14px]">
                <tr v-for="customer in topCustomers" :key="customer.customerId" @click="goToCustomer(customer.customerId)" @keyup.enter="goToCustomer(customer.customerId)" role="button" tabindex="0" class="border-b border-hairline/50 hover:bg-surface-soft/30 transition-colors cursor-pointer">
                  <td class="py-4 font-mono text-primary">{{ customer.customerId }}</td>
                  <td class="py-4">{{ customer.orderCount }}</td>
                  <td class="py-4 font-bold text-right">${{ customer.totalSpent.toLocaleString() }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div class="bg-surface-elevated p-8 rounded-lg shadow-soft border border-hairline flex flex-col">
          <h3 class="text-on-dark text-[18px] font-semibold mb-6 uppercase tracking-wide">CLV Lookup</h3>
          <div class="flex flex-col gap-4 flex-1">
            <input v-model="clvQuery" type="text" placeholder="Customer ID (e.g. C12345)" class="bg-surface-dark border border-hairline rounded-md h-[48px] px-4 text-on-dark focus:border-primary outline-none">
            <button @click="fetchClv" :disabled="isClvLoading || !clvQuery" class="bg-primary/10 text-primary border border-primary/20 h-[48px] rounded-md font-bold uppercase tracking-widest hover:bg-primary/20 transition-colors disabled:opacity-50">
              {{ isClvLoading ? 'Searching...' : 'Calculate' }}
            </button>
            <div v-if="clvError" class="text-error text-sm font-bold mt-2">{{ clvError }}</div>
            <div v-if="clvResult" class="mt-6 space-y-4">
              <div class="flex justify-between items-center border-b border-hairline pb-2">
                <span class="text-muted text-xs uppercase">Predicted CLV</span>
                <span class="text-on-dark font-bold">${{ clvResult.predictedClv.toLocaleString() }}</span>
              </div>
              <div class="flex justify-between items-center border-b border-hairline pb-2">
                <span class="text-muted text-xs uppercase">Avg Order Value</span>
                <span class="text-on-dark font-bold">${{ clvResult.averageOrderValue.toLocaleString() }}</span>
              </div>
              <div class="flex justify-between items-center border-b border-hairline pb-2">
                <span class="text-muted text-xs uppercase">Order Count</span>
                <span class="text-on-dark font-bold">{{ clvResult.orderCount }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()
const isLoading = ref(true)
const availableRegions = ref([])
const filters = ref({
  region: '',
  startDate: '',
  endDate: ''
})

const deliveryLatency = ref(0)
const riskScore = ref(0)
const maxRegionalProfit = ref(0)
const topRegion = ref('')
const topCustomers = ref([])

const clvQuery = ref('')
const clvResult = ref(null)
const isClvLoading = ref(false)
const clvError = ref('')

const trendSeries = ref([{ name: 'EMA Revenue', data: [] }])
const trendOptions = ref({
  chart: { toolbar: { show: false }, background: 'transparent', foreColor: '#8c96a0' },
  colors: ['#b8ff2c'],
  stroke: { curve: 'smooth', width: 3 },
  dataLabels: {
    enabled: true,
    style: { fontSize: '12px', fontFamily: 'Inter, sans-serif', fontWeight: 700, colors: ['#b8ff2c'] },
    background: { enabled: true, foreColor: '#0b0d0f', padding: 6, borderRadius: 4, borderWidth: 1, borderColor: '#2d343c', opacity: 1, dropShadow: { enabled: true, top: 1, left: 1, blur: 1, color: '#000', opacity: 0.45 } },
    offsetY: -10
  },
  markers: { size: 4, colors: ['#0b0d0f'], strokeColors: '#b8ff2c', strokeWidth: 2, hover: { size: 6 } },
  fill: { type: 'gradient', gradient: { shadeIntensity: 1, opacityFrom: 0.45, opacityTo: 0.05, stops: [20, 100] } },
  grid: { borderColor: '#2d343c', strokeDashArray: 4 },
  xaxis: { categories: [], axisBorder: { show: false }, axisTicks: { show: false } },
  yaxis: { labels: { formatter: (val) => `$${val}` } },
  tooltip: { theme: 'dark' }
})

const categorySeries = ref([{ name: 'Revenue Loss', data: [] }])
const categoryOptions = ref({
  chart: { toolbar: { show: false }, background: 'transparent', foreColor: '#8c96a0' },
  dataLabels: { enabled: true, style: { colors: ['#d8dee4'], fontWeight: 'bold', fontSize: '12px' } },
  colors: ['#f59e0b'],
  grid: { borderColor: '#2d343c' },
  plotOptions: { bar: { borderRadius: 4, horizontal: true } },
  xaxis: { categories: [] },
  tooltip: { theme: 'dark' }
})

const hasActiveFilters = computed(() =>
  !!filters.value.region || !!filters.value.startDate || !!filters.value.endDate
)

const applyFilters = () => {
  fetchData()
}

const removeFilters = () => {
  filters.value.region = ''
  filters.value.startDate = ''
  filters.value.endDate = ''
  fetchData()
}

const fetchRegions = async () => {
  try {
    const res = await api.get('/analytics/regions')
    availableRegions.value = res.data.items || []
  } catch (err) {
  }
}

const buildQueryString = () => {
  const params = new URLSearchParams()
  if (filters.value.region) params.append('region', filters.value.region)
  if (filters.value.startDate) params.append('startDate', filters.value.startDate)
  if (filters.value.endDate) params.append('endDate', filters.value.endDate)
  const qs = params.toString()
  return qs ? `?${qs}` : ''
}

const fetchData = async () => {
  isLoading.value = true
  try {
    const qs = buildQueryString()
    
    const [riskRes, latRes, trendsRes, catRes, topCustRes] = await Promise.all([
      api.get(`/analytics/risk-assessment${qs}`),
      api.get(`/analytics/delivery-report${qs}`),
      api.get(`/analytics/seasonal-trends${qs}`),
      api.get(`/analytics/category-performance${qs}`),
      api.get(`/analytics/top-customers${qs}`)
    ])

    const risks = riskRes.data.items || []
    riskScore.value = risks.length > 0 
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

    let profitQs = qs
    if (!filters.value.region) {
      let highestProfit = -Infinity
      let bestRegion = 'N/A'
      
      const regionsToTest = availableRegions.value.length > 0 ? availableRegions.value : ['North', 'South', 'East', 'West', 'Central']
      const validRegions = regionsToTest.filter(r => r && r.trim() !== '')
      const regionPromises = validRegions.map(r => {
        const p = new URLSearchParams()
        if (filters.value.startDate) p.append('startDate', filters.value.startDate)
        if (filters.value.endDate) p.append('endDate', filters.value.endDate)
        return api.get(`/analytics/profit/${r}?${p.toString()}`)
      })
      
      const regionResults = await Promise.all(regionPromises)
      regionResults.forEach(res => {
        if (res.data.content && res.data.content.netProfitability > highestProfit) {
          highestProfit = res.data.content.netProfitability
          bestRegion = res.data.content.region
        }
      })
      maxRegionalProfit.value = highestProfit === -Infinity ? 0 : highestProfit
      topRegion.value = bestRegion
    } else {
      const profitRes = await api.get(`/analytics/profit/${filters.value.region}${qs}`)
      maxRegionalProfit.value = profitRes.data.content?.netProfitability || 0
      topRegion.value = filters.value.region
    }

  } catch (error) {
  } finally {
    isLoading.value = false
  }
}

const fetchClv = async () => {
  isClvLoading.value = true
  clvError.value = ''
  clvResult.value = null
  try {
    const res = await api.get(`/analytics/clv/${clvQuery.value}`)
    clvResult.value = res.data.content
  } catch (err) {
    clvError.value = 'Customer not found or has no orders.'
  } finally {
    isClvLoading.value = false
  }
}

const goToCustomer = (id) => {
  router.push(`/customers/${id}`)
}

const exportCSV = () => {
  if (!topCustomers.value.length) return
  const headers = ['Customer ID', 'Tier', 'Order Count', 'Total Spent']
  const rows = topCustomers.value.map(c => [c.customerId, c.tier, c.orderCount, c.totalSpent])
  const csvContent = [headers.join(','), ...rows.map(e => e.join(','))].join('\n')
  
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)
  link.setAttribute('href', url)
  link.setAttribute('download', 'top_customers.csv')
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

onMounted(async () => {
  await fetchRegions()
  fetchData()
})
</script>
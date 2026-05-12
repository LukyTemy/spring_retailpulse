import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from './views/DashboardView.vue'
import AnalyticsView from './views/AnalyticsView.vue'
import ProductsView from './views/ProductsView.vue'
import ProductDetailView from './views/ProductDetailView.vue'
import OrdersView from './views/OrdersView.vue'
import OrderDetailView from './views/OrderDetailView.vue'
import CustomersView from './views/CustomersView.vue'
import CustomerDetailView from './views/CustomerDetailView.vue'

const routes = [
  {
    path: '/',
    name: 'Dashboard',
    component: DashboardView
  },
  {
    path: '/analytics',
    name: 'Analytics',
    component: AnalyticsView
  },
  {
    path: '/products',
    name: 'Products',
    component: ProductsView
  },
  {
    path: '/products/:id',
    name: 'ProductDetail',
    component: ProductDetailView
  },
  {
    path: '/orders',
    name: 'Orders',
    component: OrdersView
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: OrderDetailView
  },
  {
    path: '/customers',
    name: 'Customers',
    component: CustomersView
  },
  {
    path: '/customers/:id',
    name: 'CustomerDetail',
    component: CustomerDetailView
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import FleetView from '../views/FleetView.vue'
import PTNetworkView from '../views/PTNetworkView.vue'
import TicketingView from '../views/TicketingView.vue'
import OccupancyView from '../views/OccupancyView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: DashboardView
    },
    {
      path: '/fleet',
      name: 'fleet',
      component: FleetView
    },
    {
      path: '/network',
      name: 'network',
      component: PTNetworkView
    },
    {
      path: '/ticketing',
      name: 'ticketing',
      component: TicketingView
    },
    {
      path: '/occupancy',
      name: 'occupancy',
      component: OccupancyView
    }
  ]
})

export default router

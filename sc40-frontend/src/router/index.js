import { createRouter, createWebHistory } from 'vue-router'
import Projects from '../views/Projects.vue'
import Suppliers from '../views/Suppliers.vue'
import Tenders from '../views/Tenders.vue'
import Deposits from '../views/Deposits.vue'
import Evaluations from '../views/Evaluations.vue'
import Contracts from '../views/Contracts.vue'

const routes = [
  {
    path: '/',
    redirect: '/projects'
  },
  {
    path: '/projects',
    name: 'Projects',
    component: Projects
  },
  {
    path: '/suppliers',
    name: 'Suppliers',
    component: Suppliers
  },
  {
    path: '/tenders',
    name: 'Tenders',
    component: Tenders
  },
  {
    path: '/deposits',
    name: 'Deposits',
    component: Deposits
  },
  {
    path: '/evaluations',
    name: 'Evaluations',
    component: Evaluations
  },
  {
    path: '/contracts',
    name: 'Contracts',
    component: Contracts
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
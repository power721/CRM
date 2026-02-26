import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from './views/Dashboard.vue'
import Customers from './views/Customers.vue'
import CustomerForm from './views/CustomerForm.vue'
import Contacts from './views/Contacts.vue'
import ContactForm from './views/ContactForm.vue'
import Deals from './views/Deals.vue'
import DealForm from './views/DealForm.vue'
import Activities from './views/Activities.vue'
import ActivityForm from './views/ActivityForm.vue'

const routes = [
  { path: '/', name: 'Dashboard', component: Dashboard },
  { path: '/customers', name: 'Customers', component: Customers },
  { path: '/customers/new', name: 'NewCustomer', component: CustomerForm },
  { path: '/customers/:id/edit', name: 'EditCustomer', component: CustomerForm },
  { path: '/contacts', name: 'Contacts', component: Contacts },
  { path: '/contacts/new', name: 'NewContact', component: ContactForm },
  { path: '/contacts/:id/edit', name: 'EditContact', component: ContactForm },
  { path: '/deals', name: 'Deals', component: Deals },
  { path: '/deals/new', name: 'NewDeal', component: DealForm },
  { path: '/deals/:id/edit', name: 'EditDeal', component: DealForm },
  { path: '/activities', name: 'Activities', component: Activities },
  { path: '/activities/new', name: 'NewActivity', component: ActivityForm },
  { path: '/activities/:id/edit', name: 'EditActivity', component: ActivityForm },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router

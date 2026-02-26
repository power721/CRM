import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

export default {
  // Dashboard
  getDashboard() { return api.get('/dashboard') },

  // Customers
  getCustomers(params) { return api.get('/customers', { params }) },
  getCustomer(id) { return api.get(`/customers/${id}`) },
  createCustomer(data) { return api.post('/customers', data) },
  updateCustomer(id, data) { return api.put(`/customers/${id}`, data) },
  deleteCustomer(id) { return api.delete(`/customers/${id}`) },

  // Contacts
  getContacts(params) { return api.get('/contacts', { params }) },
  getContact(id) { return api.get(`/contacts/${id}`) },
  createContact(data) { return api.post('/contacts', data) },
  updateContact(id, data) { return api.put(`/contacts/${id}`, data) },
  deleteContact(id) { return api.delete(`/contacts/${id}`) },

  // Deals
  getDeals(params) { return api.get('/deals', { params }) },
  getDeal(id) { return api.get(`/deals/${id}`) },
  createDeal(data) { return api.post('/deals', data) },
  updateDeal(id, data) { return api.put(`/deals/${id}`, data) },
  deleteDeal(id) { return api.delete(`/deals/${id}`) },

  // Activities
  getActivities(params) { return api.get('/activities', { params }) },
  getActivity(id) { return api.get(`/activities/${id}`) },
  createActivity(data) { return api.post('/activities', data) },
  updateActivity(id, data) { return api.put(`/activities/${id}`, data) },
  deleteActivity(id) { return api.delete(`/activities/${id}`) },
}

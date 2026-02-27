import axios from 'axios'
import auth from './auth.js'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use(config => {
  const token = auth.state.token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      auth.logout()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default {
  // Auth
  login(data) { return api.post('/auth/login', data) },
  register(data) { return api.post('/auth/register', data) },
  getMe() { return api.get('/auth/me') },

  // Dashboard
  getDashboard() { return api.get('/dashboard') },

  // Global Search
  globalSearch(q) { return api.get('/search', { params: { q } }) },

  // Customers
  getCustomers(params) { return api.get('/customers', { params }) },
  getCustomer(id) { return api.get(`/customers/${id}`) },
  createCustomer(data) { return api.post('/customers', data) },
  updateCustomer(id, data) { return api.put(`/customers/${id}`, data) },
  deleteCustomer(id) { return api.delete(`/customers/${id}`) },
  getCustomerPool(params) { return api.get('/customers/pool', { params }) },
  getPoolCount() { return api.get('/customers/pool/count') },
  assignCustomer(id, userId) { return api.put(`/customers/${id}/assign`, { userId }) },
  transferCustomer(id, toUserId) { return api.put(`/customers/${id}/transfer`, { toUserId }) },
  releaseCustomer(id) { return api.put(`/customers/${id}/release`) },
  claimCustomer(id, userId) { return api.put(`/customers/${id}/claim`, { userId }) },
  autoAssignCustomer(id) { return api.put(`/customers/${id}/auto-assign`) },

  // Contracts
  getContracts(params) { return api.get('/contracts', { params }) },
  getContract(id) { return api.get(`/contracts/${id}`) },
  createContract(data) { return api.post('/contracts', data) },
  updateContract(id, data) { return api.put(`/contracts/${id}`, data) },
  deleteContract(id) { return api.delete(`/contracts/${id}`) },
  submitContract(id) { return api.put(`/contracts/${id}/submit`) },
  approveContract(id) { return api.put(`/contracts/${id}/approve`) },
  rejectContract(id, reason) { return api.put(`/contracts/${id}/reject`, { reason }) },
  activateContract(id) { return api.put(`/contracts/${id}/activate`) },
  terminateContract(id) { return api.put(`/contracts/${id}/terminate`) },

  // Payments
  getPayments(params) { return api.get('/payments', { params }) },
  getPayment(id) { return api.get(`/payments/${id}`) },
  createPayment(data) { return api.post('/payments', data) },
  updatePayment(id, data) { return api.put(`/payments/${id}`, data) },
  deletePayment(id) { return api.delete(`/payments/${id}`) },
  markPaymentPaid(id, data) { return api.put(`/payments/${id}/mark-paid`, data) },
  getPaymentSummary(params) { return api.get('/payments/summary', { params }) },

  // Tags
  getTags() { return api.get('/tags') },
  getTag(id) { return api.get(`/tags/${id}`) },
  createTag(data) { return api.post('/tags', data) },
  updateTag(id, data) { return api.put(`/tags/${id}`, data) },
  deleteTag(id) { return api.delete(`/tags/${id}`) },
  addTagToCustomer(tagId, customerId) { return api.post(`/tags/${tagId}/customers/${customerId}`) },
  removeTagFromCustomer(tagId, customerId) { return api.delete(`/tags/${tagId}/customers/${customerId}`) },

  // Comments
  getComments(entityType, entityId) { return api.get('/comments', { params: { entityType, entityId } }) },
  createComment(data) { return api.post('/comments', data) },
  updateComment(id, data) { return api.put(`/comments/${id}`, data) },
  deleteComment(id) { return api.delete(`/comments/${id}`) },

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
  updateDealStage(id, stage) { return api.patch(`/deals/${id}/stage`, { stage }) },
  deleteDeal(id) { return api.delete(`/deals/${id}`) },

  // Activities
  getActivities(params) { return api.get('/activities', { params }) },
  getActivity(id) { return api.get(`/activities/${id}`) },
  createActivity(data) { return api.post('/activities', data) },
  updateActivity(id, data) { return api.put(`/activities/${id}`, data) },
  getCalendarActivities(start, end) { return api.get('/activities/calendar', { params: { start, end } }) },
  deleteActivity(id) { return api.delete(`/activities/${id}`) },

  // Users (admin)
  getUsers() { return api.get('/users') },
  getUser(id) { return api.get(`/users/${id}`) },
  createUser(data) { return api.post('/users', data) },
  updateUser(id, data) { return api.put(`/users/${id}`, data) },
  deleteUser(id) { return api.delete(`/users/${id}`) },
  getRoles() { return api.get('/users/roles') },

  // Roles & Permissions (RBAC)
  getRolesDetailed() { return api.get('/roles') },
  getRole(id) { return api.get(`/roles/${id}`) },
  updateRole(id, data) { return api.put(`/roles/${id}`, data) },
  getPermissions() { return api.get('/roles/permissions') },
  createPermission(data) { return api.post('/roles/permissions', data) },
  deletePermission(id) { return api.delete(`/roles/permissions/${id}`) },
  initPermissions() { return api.post('/roles/permissions/init') },

  // Approval Flows
  getApprovalFlows(params) { return api.get('/approval-flows', { params }) },
  getApprovalFlow(id) { return api.get(`/approval-flows/${id}`) },
  createApprovalFlow(data) { return api.post('/approval-flows', data) },
  approveFlow(id, data) { return api.put(`/approval-flows/${id}/approve`, data) },
  rejectFlow(id, data) { return api.put(`/approval-flows/${id}/reject`, data) },
  cancelFlow(id) { return api.put(`/approval-flows/${id}/cancel`) },
  deleteApprovalFlow(id) { return api.delete(`/approval-flows/${id}`) },
  getApprovalStats() { return api.get('/approval-flows/stats') },

  // Products
  getProducts(params) { return api.get('/products', { params }) },
  getProduct(id) { return api.get(`/products/${id}`) },
  createProduct(data) { return api.post('/products', data) },
  updateProduct(id, data) { return api.put(`/products/${id}`, data) },
  deleteProduct(id) { return api.delete(`/products/${id}`) },

  // Quotes
  getQuotes(params) { return api.get('/quotes', { params }) },
  getQuote(id) { return api.get(`/quotes/${id}`) },
  createQuote(data) { return api.post('/quotes', data) },
  updateQuote(id, data) { return api.put(`/quotes/${id}`, data) },
  updateQuoteStatus(id, data) { return api.put(`/quotes/${id}/status`, data) },
  deleteQuote(id) { return api.delete(`/quotes/${id}`) },

  // Attachments
  getAttachments(entityType, entityId) { return api.get('/attachments', { params: { entityType, entityId } }) },
  uploadAttachment(file, entityType, entityId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('entityType', entityType)
    formData.append('entityId', entityId)
    return api.post('/attachments', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  downloadAttachment(id) { return api.get(`/attachments/${id}/download`, { responseType: 'blob' }) },
  deleteAttachment(id) { return api.delete(`/attachments/${id}`) },

  // Workflows
  getWorkflowRules() { return api.get('/workflows') },
  getWorkflowRule(id) { return api.get(`/workflows/${id}`) },
  createWorkflowRule(data) { return api.post('/workflows', data) },
  updateWorkflowRule(id, data) { return api.put(`/workflows/${id}`, data) },
  toggleWorkflowRule(id) { return api.put(`/workflows/${id}/toggle`) },
  deleteWorkflowRule(id) { return api.delete(`/workflows/${id}`) },

  // Emails
  sendEmail(data) { return api.post('/emails/send', data) },
  sendWithTemplate(data) { return api.post('/emails/send-with-template', data) },
  previewTemplate(data) { return api.post('/emails/preview-template', data) },
  getEmailTemplates() { return api.get('/emails/templates') },
  getActiveEmailTemplates() { return api.get('/emails/templates/active') },
  getEmailTemplate(id) { return api.get(`/emails/templates/${id}`) },
  createEmailTemplate(data) { return api.post('/emails/templates', data) },
  updateEmailTemplate(id, data) { return api.put(`/emails/templates/${id}`, data) },
  deleteEmailTemplate(id) { return api.delete(`/emails/templates/${id}`) },
  getEmailLogs() { return api.get('/emails/logs') },
  getEmailLogsByEntity(entityType, entityId) { return api.get('/emails/logs/entity', { params: { entityType, entityId } }) },

  // Leads
  getLeads(params) { return api.get('/leads', { params }) },
  getLead(id) { return api.get(`/leads/${id}`) },
  createLead(data) { return api.post('/leads', data) },
  updateLead(id, data) { return api.put(`/leads/${id}`, data) },
  deleteLead(id) { return api.delete(`/leads/${id}`) },
  checkLeadDuplicate(id) { return api.post(`/leads/${id}/check-duplicate`) },
  convertLead(id, data) { return api.post(`/leads/${id}/convert`, data) },
  updateLeadScore(id, score) { return api.put(`/leads/${id}/score`, { score }) },

  // Follow-up Records
  getFollowUpRecords(params) { return api.get('/follow-up-records', { params }) },
  getFollowUpRecordsByCustomer(customerId) { return api.get(`/follow-up-records/customer/${customerId}`) },
  getFollowUpRecord(id) { return api.get(`/follow-up-records/${id}`) },
  createFollowUpRecord(data) { return api.post('/follow-up-records', data) },
  updateFollowUpRecord(id, data) { return api.put(`/follow-up-records/${id}`, data) },
  deleteFollowUpRecord(id) { return api.delete(`/follow-up-records/${id}`) },

  // Follow-up Plans
  getFollowUpPlans(params) { return api.get('/follow-up-plans', { params }) },
  getFollowUpPlansByCustomer(customerId) { return api.get(`/follow-up-plans/customer/${customerId}`) },
  getFollowUpPlan(id) { return api.get(`/follow-up-plans/${id}`) },
  createFollowUpPlan(data) { return api.post('/follow-up-plans', data) },
  updateFollowUpPlan(id, data) { return api.put(`/follow-up-plans/${id}`, data) },
  completeFollowUpPlan(id, data) { return api.put(`/follow-up-plans/${id}/complete`, data) },
  cancelFollowUpPlan(id) { return api.put(`/follow-up-plans/${id}/cancel`) },
  deleteFollowUpPlan(id) { return api.delete(`/follow-up-plans/${id}`) },

  // Campaigns
  getCampaigns(params) { return api.get('/campaigns', { params }) },
  getCampaign(id) { return api.get(`/campaigns/${id}`) },
  createCampaign(data) { return api.post('/campaigns', data) },
  updateCampaign(id, data) { return api.put(`/campaigns/${id}`, data) },
  startCampaign(id) { return api.put(`/campaigns/${id}/start`) },
  pauseCampaign(id) { return api.put(`/campaigns/${id}/pause`) },
  completeCampaign(id) { return api.put(`/campaigns/${id}/complete`) },
  cancelCampaign(id) { return api.put(`/campaigns/${id}/cancel`) },
  deleteCampaign(id) { return api.delete(`/campaigns/${id}`) },

  // SMS
  getSmsMessages(params) { return api.get('/sms', { params }) },
  getSmsMessage(id) { return api.get(`/sms/${id}`) },
  sendSmsBulk(data) { return api.post('/sms/send', data) },
  getSmsStats() { return api.get('/sms/stats') },
  deleteSmsMessage(id) { return api.delete(`/sms/${id}`) },

  // Marketing Forms
  getMarketingForms(params) { return api.get('/marketing-forms', { params }) },
  getMarketingForm(id) { return api.get(`/marketing-forms/${id}`) },
  getActiveMarketingForms() { return api.get('/marketing-forms/active') },
  createMarketingForm(data) { return api.post('/marketing-forms', data) },
  updateMarketingForm(id, data) { return api.put(`/marketing-forms/${id}`, data) },
  submitMarketingForm(id, data) { return api.post(`/marketing-forms/${id}/submit`, data) },
  deleteMarketingForm(id) { return api.delete(`/marketing-forms/${id}`) },

  // Tickets
  getTickets(params) { return api.get('/tickets', { params }) },
  getTicket(id) { return api.get(`/tickets/${id}`) },
  getTicketStats() { return api.get('/tickets/stats') },
  createTicket(data) { return api.post('/tickets', data) },
  updateTicket(id, data) { return api.put(`/tickets/${id}`, data) },
  assignTicket(id, assigneeId) { return api.put(`/tickets/${id}/assign`, { assigneeId }) },
  resolveTicket(id, resolution) { return api.put(`/tickets/${id}/resolve`, { resolution }) },
  closeTicket(id) { return api.put(`/tickets/${id}/close`) },
  deleteTicket(id) { return api.delete(`/tickets/${id}`) },

  // Complaints
  getComplaints(params) { return api.get('/complaints', { params }) },
  getComplaint(id) { return api.get(`/complaints/${id}`) },
  createComplaint(data) { return api.post('/complaints', data) },
  updateComplaint(id, data) { return api.put(`/complaints/${id}`, data) },
  investigateComplaint(id) { return api.put(`/complaints/${id}/investigate`) },
  resolveComplaint(id, data) { return api.put(`/complaints/${id}/resolve`, data) },
  closeComplaint(id) { return api.put(`/complaints/${id}/close`) },
  deleteComplaint(id) { return api.delete(`/complaints/${id}`) },

  // SLA Policies
  getSlaPolicies() { return api.get('/sla-policies') },
  getActiveSlaPolicies() { return api.get('/sla-policies/active') },
  getSlaPolicy(id) { return api.get(`/sla-policies/${id}`) },
  createSlaPolicy(data) { return api.post('/sla-policies', data) },
  updateSlaPolicy(id, data) { return api.put(`/sla-policies/${id}`, data) },
  deleteSlaPolicy(id) { return api.delete(`/sla-policies/${id}`) },

  // Knowledge Base
  getArticles(params) { return api.get('/knowledge', { params }) },
  getArticle(id) { return api.get(`/knowledge/${id}`) },
  createArticle(data) { return api.post('/knowledge', data) },
  updateArticle(id, data) { return api.put(`/knowledge/${id}`, data) },
  publishArticle(id) { return api.put(`/knowledge/${id}/publish`) },
  archiveArticle(id) { return api.put(`/knowledge/${id}/archive`) },
  markArticleHelpful(id) { return api.put(`/knowledge/${id}/helpful`) },
  deleteArticle(id) { return api.delete(`/knowledge/${id}`) },

  // Satisfaction Surveys
  getSurveys(params) { return api.get('/surveys', { params }) },
  getSurvey(id) { return api.get(`/surveys/${id}`) },
  getSurveyStats() { return api.get('/surveys/stats') },
  createSurvey(data) { return api.post('/surveys', data) },
  deleteSurvey(id) { return api.delete(`/surveys/${id}`) },

  // Audit Logs
  getAuditLogs(params) { return api.get('/audit-logs', { params }) },

  // Reports
  getSalesTrends(months = 12) { return api.get('/reports/sales-trends', { params: { months } }) },
  getPerformanceReport() { return api.get('/reports/performance') },
  getConversionAnalysis() { return api.get('/reports/conversion') },
  getSalesForecast() { return api.get('/reports/forecast') },
  getChannelAnalytics() { return api.get('/reports/channel-analytics') },
  getSalesFunnel() { return api.get('/reports/sales-funnel') },
  getSalesRanking() { return api.get('/reports/sales-ranking') },
  getRfmAnalysis() { return api.get('/reports/rfm') },
  getDashboardSummary() { return api.get('/reports/dashboard-summary') },
  getPredictiveAnalytics() { return api.get('/reports/predictive') },

  // Workflow Automation
  getWorkflowTemplates(params) { return api.get('/workflow-automation/templates', { params }) },
  getWorkflowTemplate(id) { return api.get(`/workflow-automation/templates/${id}`) },
  createWorkflowTemplate(data) { return api.post('/workflow-automation/templates', data) },
  updateWorkflowTemplate(id, data) { return api.put(`/workflow-automation/templates/${id}`, data) },
  toggleWorkflowTemplate(id) { return api.put(`/workflow-automation/templates/${id}/toggle`) },
  deleteWorkflowTemplate(id) { return api.delete(`/workflow-automation/templates/${id}`) },
  getWorkflowInstances(params) { return api.get('/workflow-automation/instances', { params }) },
  runWorkflow(templateId, data) { return api.post(`/workflow-automation/instances/${templateId}/run`, data) },
  cancelWorkflowInstance(id) { return api.put(`/workflow-automation/instances/${id}/cancel`) },
  getWorkflowStats() { return api.get('/workflow-automation/stats') },

  // Organizations
  getOrganizations() { return api.get('/organizations') },
  getOrgTree() { return api.get('/organizations/tree') },
  getOrganization(id) { return api.get(`/organizations/${id}`) },
  createOrganization(data) { return api.post('/organizations', data) },
  updateOrganization(id, data) { return api.put(`/organizations/${id}`, data) },
  deleteOrganization(id) { return api.delete(`/organizations/${id}`) },

  // Currencies
  getCurrencies() { return api.get('/currencies') },
  getAllCurrencies() { return api.get('/currencies/all') },
  createCurrency(data) { return api.post('/currencies', data) },
  updateCurrency(id, data) { return api.put(`/currencies/${id}`, data) },
  deleteCurrency(id) { return api.delete(`/currencies/${id}`) },
  initCurrencies() { return api.post('/currencies/init') },
  convertCurrency(from, to, amount) { return api.get('/currencies/convert', { params: { from, to, amount } }) },

  // Custom Reports
  getCustomReports(params) { return api.get('/custom-reports', { params }) },
  getCustomReport(id) { return api.get(`/custom-reports/${id}`) },
  createCustomReport(data) { return api.post('/custom-reports', data) },
  updateCustomReport(id, data) { return api.put(`/custom-reports/${id}`, data) },
  deleteCustomReport(id) { return api.delete(`/custom-reports/${id}`) },

  // Import/Export
  exportCsv(entity) { return api.get(`/import-export/export/${entity}/csv`, { responseType: 'blob' }) },
  exportExcel(entity) { return api.get(`/import-export/export/${entity}/excel`, { responseType: 'blob' }) },
  importData(entity, file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post(`/import-export/import/${entity}`, formData, { headers: { 'Content-Type': 'multipart/form-data' } })
  },

  // Notifications
  getNotifications(unreadOnly = false) { return api.get('/notifications', { params: { unreadOnly } }) },
  getUnreadCount() { return api.get('/notifications/count') },
  markNotificationRead(id) { return api.put(`/notifications/${id}/read`) },
  markAllNotificationsRead() { return api.put('/notifications/read-all') },
  deleteNotification(id) { return api.delete(`/notifications/${id}`) },
}

import { createRouter, createWebHistory } from 'vue-router'
import auth from './auth.js'
import Login from './views/Login.vue'
import Dashboard from './views/Dashboard.vue'
import Customers from './views/Customers.vue'
import CustomerForm from './views/CustomerForm.vue'
import Contacts from './views/Contacts.vue'
import ContactForm from './views/ContactForm.vue'
import Deals from './views/Deals.vue'
import DealForm from './views/DealForm.vue'
import Activities from './views/Activities.vue'
import ActivityForm from './views/ActivityForm.vue'
import Users from './views/Users.vue'
import Notifications from './views/Notifications.vue'
import Products from './views/Products.vue'
import ProductForm from './views/ProductForm.vue'
import Quotes from './views/Quotes.vue'
import QuoteForm from './views/QuoteForm.vue'
import WorkflowRules from './views/WorkflowRules.vue'
import WorkflowRuleForm from './views/WorkflowRuleForm.vue'
import SalesPipeline from './views/SalesPipeline.vue'
import Reports from './views/Reports.vue'
import Emails from './views/Emails.vue'
import CalendarView from './views/CalendarView.vue'
import EmailTemplateForm from './views/EmailTemplateForm.vue'
import AuditLogs from './views/AuditLogs.vue'
import Tags from './views/Tags.vue'
import SeaPool from './views/SeaPool.vue'
import CustomerDetail from './views/CustomerDetail.vue'
import FollowUps from './views/FollowUps.vue'
import Leads from './views/Leads.vue'
import LeadForm from './views/LeadForm.vue'
import SalesForecast from './views/SalesForecast.vue'
import Campaigns from './views/Campaigns.vue'
import CampaignForm from './views/CampaignForm.vue'
import SmsMessages from './views/SmsMessages.vue'
import MarketingForms from './views/MarketingForms.vue'
import ChannelAnalytics from './views/ChannelAnalytics.vue'
import Tickets from './views/Tickets.vue'
import TicketForm from './views/TicketForm.vue'
import Complaints from './views/Complaints.vue'
import SlaPolicies from './views/SlaPolicies.vue'
import KnowledgeBase from './views/KnowledgeBase.vue'
import ArticleForm from './views/ArticleForm.vue'
import Surveys from './views/Surveys.vue'
import SalesFunnel from './views/SalesFunnel.vue'
import SalesRanking from './views/SalesRanking.vue'
import RfmAnalysis from './views/RfmAnalysis.vue'
import CustomReports from './views/CustomReports.vue'
import RoleManagement from './views/RoleManagement.vue'
import ApprovalFlows from './views/ApprovalFlows.vue'
import OperationLogs from './views/OperationLogs.vue'
import ApiDocs from './views/ApiDocs.vue'
import DataImportExport from './views/DataImportExport.vue'
import WorkflowDesigner from './views/WorkflowDesigner.vue'
import PredictiveAnalytics from './views/PredictiveAnalytics.vue'
import Organizations from './views/Organizations.vue'
import CurrencySettings from './views/CurrencySettings.vue'
import Contracts from './views/Contracts.vue'
import ContractForm from './views/ContractForm.vue'
import Payments from './views/Payments.vue'
import PaymentForm from './views/PaymentForm.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login, meta: { public: true } },
  { path: '/', name: 'Dashboard', component: Dashboard },
  { path: '/customers', name: 'Customers', component: Customers },
  { path: '/customers/new', name: 'NewCustomer', component: CustomerForm },
  { path: '/customers/:id/edit', name: 'EditCustomer', component: CustomerForm },
  { path: '/customers/:id/detail', name: 'CustomerDetail', component: CustomerDetail },
  { path: '/follow-ups', name: 'FollowUps', component: FollowUps },
  { path: '/leads', name: 'Leads', component: Leads },
  { path: '/leads/new', name: 'NewLead', component: LeadForm },
  { path: '/leads/:id/edit', name: 'EditLead', component: LeadForm },
  { path: '/forecast', name: 'SalesForecast', component: SalesForecast },
  { path: '/campaigns', name: 'Campaigns', component: Campaigns },
  { path: '/campaigns/new', name: 'NewCampaign', component: CampaignForm },
  { path: '/campaigns/:id/edit', name: 'EditCampaign', component: CampaignForm },
  { path: '/sms', name: 'SmsMessages', component: SmsMessages },
  { path: '/marketing-forms', name: 'MarketingForms', component: MarketingForms },
  { path: '/channel-analytics', name: 'ChannelAnalytics', component: ChannelAnalytics },
  { path: '/tickets', name: 'Tickets', component: Tickets },
  { path: '/tickets/new', name: 'NewTicket', component: TicketForm },
  { path: '/tickets/:id/edit', name: 'EditTicket', component: TicketForm },
  { path: '/complaints', name: 'Complaints', component: Complaints },
  { path: '/sla-policies', name: 'SlaPolicies', component: SlaPolicies },
  { path: '/knowledge', name: 'KnowledgeBase', component: KnowledgeBase },
  { path: '/knowledge/new', name: 'NewArticle', component: ArticleForm },
  { path: '/knowledge/:id/edit', name: 'EditArticle', component: ArticleForm },
  { path: '/surveys', name: 'Surveys', component: Surveys },
  { path: '/sales-funnel', name: 'SalesFunnel', component: SalesFunnel },
  { path: '/sales-ranking', name: 'SalesRanking', component: SalesRanking },
  { path: '/rfm', name: 'RfmAnalysis', component: RfmAnalysis },
  { path: '/custom-reports', name: 'CustomReports', component: CustomReports },
  { path: '/role-management', name: 'RoleManagement', component: RoleManagement },
  { path: '/approval-flows', name: 'ApprovalFlows', component: ApprovalFlows },
  { path: '/operation-logs', name: 'OperationLogs', component: OperationLogs },
  { path: '/api-docs', name: 'ApiDocs', component: ApiDocs },
  { path: '/data-import-export', name: 'DataImportExport', component: DataImportExport },
  { path: '/workflow-designer', name: 'WorkflowDesigner', component: WorkflowDesigner },
  { path: '/predictive', name: 'PredictiveAnalytics', component: PredictiveAnalytics },
  { path: '/organizations', name: 'Organizations', component: Organizations },
  { path: '/currencies', name: 'CurrencySettings', component: CurrencySettings },
  { path: '/tags', name: 'Tags', component: Tags },
  { path: '/pool', name: 'SeaPool', component: SeaPool },
  { path: '/contacts', name: 'Contacts', component: Contacts },
  { path: '/contacts/new', name: 'NewContact', component: ContactForm },
  { path: '/contacts/:id/edit', name: 'EditContact', component: ContactForm },
  { path: '/contracts', name: 'Contracts', component: Contracts },
  { path: '/contracts/new', name: 'NewContract', component: ContractForm },
  { path: '/contracts/:id/edit', name: 'EditContract', component: ContractForm },
  { path: '/payments', name: 'Payments', component: Payments },
  { path: '/payments/new', name: 'NewPayment', component: PaymentForm },
  { path: '/payments/:id/edit', name: 'EditPayment', component: PaymentForm },
  { path: '/pipeline', name: 'SalesPipeline', component: SalesPipeline },
  { path: '/reports', name: 'Reports', component: Reports },
  { path: '/deals', name: 'Deals', component: Deals },
  { path: '/deals/new', name: 'NewDeal', component: DealForm },
  { path: '/deals/:id/edit', name: 'EditDeal', component: DealForm },
  { path: '/calendar', name: 'CalendarView', component: CalendarView },
  { path: '/activities', name: 'Activities', component: Activities },
  { path: '/activities/new', name: 'NewActivity', component: ActivityForm },
  { path: '/activities/:id/edit', name: 'EditActivity', component: ActivityForm },
  { path: '/products', name: 'Products', component: Products },
  { path: '/products/new', name: 'NewProduct', component: ProductForm },
  { path: '/products/:id/edit', name: 'EditProduct', component: ProductForm },
  { path: '/quotes', name: 'Quotes', component: Quotes },
  { path: '/quotes/new', name: 'NewQuote', component: QuoteForm },
  { path: '/quotes/:id/edit', name: 'EditQuote', component: QuoteForm },
  { path: '/emails', name: 'Emails', component: Emails },
  { path: '/emails/templates/new', name: 'NewEmailTemplate', component: EmailTemplateForm, meta: { requiresAdmin: true } },
  { path: '/emails/templates/:id/edit', name: 'EditEmailTemplate', component: EmailTemplateForm, meta: { requiresAdmin: true } },
  { path: '/audit-logs', name: 'AuditLogs', component: AuditLogs },
  { path: '/workflows', name: 'WorkflowRules', component: WorkflowRules },
  { path: '/workflows/new', name: 'NewWorkflowRule', component: WorkflowRuleForm, meta: { requiresAdmin: true } },
  { path: '/workflows/:id/edit', name: 'EditWorkflowRule', component: WorkflowRuleForm, meta: { requiresAdmin: true } },
  { path: '/notifications', name: 'Notifications', component: Notifications },
  { path: '/users', name: 'Users', component: Users, meta: { requiresAdmin: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  if (to.meta.public) {
    if (auth.isLoggedIn && to.name === 'Login') return next('/')
    return next()
  }
  if (!auth.isLoggedIn) return next('/login')
  if (to.meta.requiresAdmin && !auth.isAdmin()) return next('/')
  next()
})

export default router

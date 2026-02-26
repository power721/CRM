package cn.har01d.crm.config;

import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final ContactRepository contactRepository;
    private final DealRepository dealRepository;
    private final ActivityRepository activityRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProductRepository productRepository;
    private final WorkflowRuleRepository workflowRuleRepository;
    private final EmailTemplateRepository emailTemplateRepository;
    private final ContractRepository contractRepository;
    private final PaymentRepository paymentRepository;

    public DataInitializer(CustomerRepository customerRepository,
                           ContactRepository contactRepository,
                           DealRepository dealRepository,
                           ActivityRepository activityRepository,
                           RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           ProductRepository productRepository,
                           WorkflowRuleRepository workflowRuleRepository,
                           EmailTemplateRepository emailTemplateRepository,
                           ContractRepository contractRepository,
                           PaymentRepository paymentRepository) {
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
        this.dealRepository = dealRepository;
        this.activityRepository = activityRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.productRepository = productRepository;
        this.workflowRuleRepository = workflowRuleRepository;
        this.emailTemplateRepository = emailTemplateRepository;
        this.contractRepository = contractRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public void run(String... args) {
        initRolesAndUsers();
        initProducts();
        initWorkflowRules();
        initEmailTemplates();
        if (customerRepository.count() > 0) return;

        User admin = userRepository.findByUsername("admin").orElse(null);
        User manager = userRepository.findByUsername("manager").orElse(null);

        Customer c1 = new Customer();
        c1.setName("Acme Corp");
        c1.setEmail("info@acme.com");
        c1.setPhone("555-0101");
        c1.setCompany("Acme Corp");
        c1.setStatus(Customer.CustomerStatus.CUSTOMER);
        c1.setSource(Customer.CustomerSource.WEBSITE);
        c1.setOwner(admin);
        c1.setIndustry("Technology");
        c1.setAddress("123 Main St, San Francisco, CA");
        c1 = customerRepository.save(c1);

        Customer c2 = new Customer();
        c2.setName("Globex Inc");
        c2.setEmail("contact@globex.com");
        c2.setPhone("555-0202");
        c2.setCompany("Globex Inc");
        c2.setStatus(Customer.CustomerStatus.PROSPECT);
        c2.setSource(Customer.CustomerSource.REFERRAL);
        c2.setOwner(manager);
        c2.setIndustry("Finance");
        c2.setAddress("456 Oak Ave, New York, NY");
        c2 = customerRepository.save(c2);

        Customer c3 = new Customer();
        c3.setName("Initech LLC");
        c3.setEmail("hello@initech.com");
        c3.setPhone("555-0303");
        c3.setCompany("Initech LLC");
        c3.setStatus(Customer.CustomerStatus.LEAD);
        c3.setSource(Customer.CustomerSource.ADVERTISING);
        c3.setIndustry("Healthcare");
        c3.setAddress("789 Pine Rd, Chicago, IL");
        c3 = customerRepository.save(c3);

        Customer c4 = new Customer();
        c4.setName("Umbrella Corp");
        c4.setEmail("sales@umbrella.com");
        c4.setPhone("555-0404");
        c4.setCompany("Umbrella Corp");
        c4.setStatus(Customer.CustomerStatus.CUSTOMER);
        c4.setSource(Customer.CustomerSource.EXHIBITION);
        c4.setOwner(admin);
        c4.setIndustry("Pharmaceutical");
        c4.setAddress("321 Elm St, Boston, MA");
        c4 = customerRepository.save(c4);

        Customer c5 = new Customer();
        c5.setName("Wayne Enterprises");
        c5.setEmail("info@wayne.com");
        c5.setPhone("555-0505");
        c5.setCompany("Wayne Enterprises");
        c5.setStatus(Customer.CustomerStatus.LEAD);
        c5.setSource(Customer.CustomerSource.COLD_CALL);
        c5.setInPool(true);
        c5.setPoolReleasedAt(LocalDateTime.now().minusDays(3));
        c5.setIndustry("Manufacturing");
        c5.setAddress("1 Wayne Tower, Gotham City");
        customerRepository.save(c5);

        Customer c6 = new Customer();
        c6.setName("Stark Industries");
        c6.setEmail("info@stark.com");
        c6.setPhone("555-0606");
        c6.setCompany("Stark Industries");
        c6.setStatus(Customer.CustomerStatus.PROSPECT);
        c6.setSource(Customer.CustomerSource.SOCIAL_MEDIA);
        c6.setInPool(true);
        c6.setPoolReleasedAt(LocalDateTime.now().minusDays(1));
        c6.setIndustry("Defense");
        c6.setAddress("200 Park Ave, Malibu, CA");
        customerRepository.save(c6);

        Contact co1 = new Contact();
        co1.setName("John Smith");
        co1.setEmail("john@acme.com");
        co1.setPhone("555-1001");
        co1.setPosition("CTO");
        co1.setCustomer(c1);
        contactRepository.save(co1);

        Contact co2 = new Contact();
        co2.setName("Jane Doe");
        co2.setEmail("jane@globex.com");
        co2.setPhone("555-1002");
        co2.setPosition("VP Sales");
        co2.setCustomer(c2);
        contactRepository.save(co2);

        Contact co3 = new Contact();
        co3.setName("Bob Wilson");
        co3.setEmail("bob@initech.com");
        co3.setPhone("555-1003");
        co3.setPosition("CEO");
        co3.setCustomer(c3);
        contactRepository.save(co3);

        Deal d1 = new Deal();
        d1.setTitle("Enterprise License - Acme");
        d1.setAmount(new BigDecimal("50000"));
        d1.setStage(Deal.DealStage.CLOSED_WON);
        d1.setCustomer(c1);
        d1.setExpectedCloseDate(LocalDate.now().minusDays(10));
        d1.setDescription("Annual enterprise license deal");
        dealRepository.save(d1);

        Deal d2 = new Deal();
        d2.setTitle("Consulting Package - Globex");
        d2.setAmount(new BigDecimal("25000"));
        d2.setStage(Deal.DealStage.PROPOSAL);
        d2.setCustomer(c2);
        d2.setExpectedCloseDate(LocalDate.now().plusDays(30));
        d2.setDescription("6-month consulting engagement");
        dealRepository.save(d2);

        Deal d3 = new Deal();
        d3.setTitle("Platform Migration - Initech");
        d3.setAmount(new BigDecimal("75000"));
        d3.setStage(Deal.DealStage.QUALIFICATION);
        d3.setCustomer(c3);
        d3.setExpectedCloseDate(LocalDate.now().plusDays(60));
        d3.setDescription("Full platform migration project");
        dealRepository.save(d3);

        Deal d4 = new Deal();
        d4.setTitle("Support Contract - Umbrella");
        d4.setAmount(new BigDecimal("15000"));
        d4.setStage(Deal.DealStage.NEGOTIATION);
        d4.setCustomer(c4);
        d4.setExpectedCloseDate(LocalDate.now().plusDays(15));
        d4.setDescription("Annual support and maintenance contract");
        dealRepository.save(d4);

        Activity a1 = new Activity();
        a1.setSubject("Follow up call with Acme");
        a1.setType(Activity.ActivityType.CALL);
        a1.setCustomer(c1);
        a1.setDescription("Discuss renewal terms");
        a1.setDueDate(LocalDateTime.now().plusDays(2));
        a1.setCompleted(false);
        activityRepository.save(a1);

        Activity a2 = new Activity();
        a2.setSubject("Send proposal to Globex");
        a2.setType(Activity.ActivityType.EMAIL);
        a2.setCustomer(c2);
        a2.setDescription("Send updated consulting proposal");
        a2.setDueDate(LocalDateTime.now().plusDays(1));
        a2.setCompleted(false);
        activityRepository.save(a2);

        Activity a3 = new Activity();
        a3.setSubject("Meeting with Initech team");
        a3.setType(Activity.ActivityType.MEETING);
        a3.setCustomer(c3);
        a3.setDescription("Initial discovery meeting");
        a3.setDueDate(LocalDateTime.now().plusDays(5));
        a3.setCompleted(false);
        activityRepository.save(a3);

        Activity a4 = new Activity();
        a4.setSubject("Contract review - Umbrella");
        a4.setType(Activity.ActivityType.TASK);
        a4.setCustomer(c4);
        a4.setDescription("Review and finalize support contract");
        a4.setDueDate(LocalDateTime.now().plusDays(3));
        a4.setCompleted(false);
        activityRepository.save(a4);

        Activity a5 = new Activity();
        a5.setSubject("Onboarding call completed");
        a5.setType(Activity.ActivityType.CALL);
        a5.setCustomer(c1);
        a5.setDescription("Completed onboarding for new platform");
        a5.setCompleted(true);
        activityRepository.save(a5);

        Contract ct1 = new Contract();
        ct1.setContractNumber("CTR-00001");
        ct1.setTitle("Acme Enterprise License Agreement");
        ct1.setCustomer(c1);
        ct1.setDeal(d1);
        ct1.setAmount(new BigDecimal("50000"));
        ct1.setStatus(Contract.ContractStatus.ACTIVE);
        ct1.setStartDate(LocalDate.now().minusMonths(6));
        ct1.setEndDate(LocalDate.now().plusMonths(6));
        ct1.setTerms("12-month enterprise license with premium support.");
        ct1.setApprovedBy(admin);
        ct1.setApprovedAt(LocalDateTime.now().minusMonths(6));
        ct1 = contractRepository.save(ct1);

        Contract ct2 = new Contract();
        ct2.setContractNumber("CTR-00002");
        ct2.setTitle("Umbrella Support Contract");
        ct2.setCustomer(c4);
        ct2.setDeal(d4);
        ct2.setAmount(new BigDecimal("15000"));
        ct2.setStatus(Contract.ContractStatus.PENDING_APPROVAL);
        ct2.setStartDate(LocalDate.now());
        ct2.setEndDate(LocalDate.now().plusMonths(12));
        ct2.setTerms("Annual support and maintenance.");
        ct2 = contractRepository.save(ct2);

        Contract ct3 = new Contract();
        ct3.setContractNumber("CTR-00003");
        ct3.setTitle("Globex Consulting Agreement");
        ct3.setCustomer(c2);
        ct3.setDeal(d2);
        ct3.setAmount(new BigDecimal("25000"));
        ct3.setStatus(Contract.ContractStatus.DRAFT);
        ct3.setStartDate(LocalDate.now().plusDays(15));
        ct3.setEndDate(LocalDate.now().plusMonths(6).plusDays(15));
        ct3 = contractRepository.save(ct3);

        Payment pm1 = new Payment();
        pm1.setContract(ct1);
        pm1.setAmount(new BigDecimal("25000"));
        pm1.setDueDate(LocalDate.now().minusMonths(3));
        pm1.setPaymentDate(LocalDate.now().minusMonths(3).plusDays(2));
        pm1.setStatus(Payment.PaymentStatus.PAID);
        pm1.setMethod(Payment.PaymentMethod.BANK_TRANSFER);
        pm1.setReference("TXN-2024-001");
        paymentRepository.save(pm1);

        Payment pm2 = new Payment();
        pm2.setContract(ct1);
        pm2.setAmount(new BigDecimal("25000"));
        pm2.setDueDate(LocalDate.now().plusMonths(3));
        pm2.setStatus(Payment.PaymentStatus.PENDING);
        paymentRepository.save(pm2);

        Payment pm3 = new Payment();
        pm3.setContract(ct2);
        pm3.setAmount(new BigDecimal("7500"));
        pm3.setDueDate(LocalDate.now().minusDays(5));
        pm3.setStatus(Payment.PaymentStatus.OVERDUE);
        paymentRepository.save(pm3);
    }

    private void initProducts() {
        if (productRepository.count() > 0) return;

        Product p1 = new Product();
        p1.setName("CRM Enterprise License");
        p1.setDescription("Annual enterprise CRM license for unlimited users");
        p1.setPrice(new BigDecimal("9999.00"));
        p1.setCategory("Software");
        p1.setSku("CRM-ENT-001");
        productRepository.save(p1);

        Product p2 = new Product();
        p2.setName("CRM Professional License");
        p2.setDescription("Annual professional CRM license for up to 50 users");
        p2.setPrice(new BigDecimal("4999.00"));
        p2.setCategory("Software");
        p2.setSku("CRM-PRO-001");
        productRepository.save(p2);

        Product p3 = new Product();
        p3.setName("Implementation Service");
        p3.setDescription("Full CRM implementation and data migration service");
        p3.setPrice(new BigDecimal("15000.00"));
        p3.setCategory("Service");
        p3.setSku("SVC-IMP-001");
        productRepository.save(p3);

        Product p4 = new Product();
        p4.setName("Training Package");
        p4.setDescription("On-site training for up to 20 users (3 days)");
        p4.setPrice(new BigDecimal("3000.00"));
        p4.setCategory("Service");
        p4.setSku("SVC-TRN-001");
        productRepository.save(p4);

        Product p5 = new Product();
        p5.setName("Annual Support Plan");
        p5.setDescription("24/7 premium support with dedicated account manager");
        p5.setPrice(new BigDecimal("2400.00"));
        p5.setCategory("Support");
        p5.setSku("SUP-PRM-001");
        productRepository.save(p5);
    }

    private void initRolesAndUsers() {
        Role adminRole = roleRepository.findByName(Role.RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(Role.RoleName.ROLE_ADMIN)));
        Role managerRole = roleRepository.findByName(Role.RoleName.ROLE_MANAGER)
                .orElseGet(() -> roleRepository.save(new Role(Role.RoleName.ROLE_MANAGER)));
        Role userRole = roleRepository.findByName(Role.RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(new Role(Role.RoleName.ROLE_USER)));

        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setDisplayName("Administrator");
            admin.setEmail("admin@crm.com");
            admin.setRoles(new HashSet<>(Set.of(adminRole, managerRole, userRole)));
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("manager")) {
            User manager = new User();
            manager.setUsername("manager");
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setDisplayName("Manager");
            manager.setEmail("manager@crm.com");
            manager.setRoles(new HashSet<>(Set.of(managerRole, userRole)));
            userRepository.save(manager);
        }

        if (!userRepository.existsByUsername("user")) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setDisplayName("User");
            user.setEmail("user@crm.com");
            user.setRoles(new HashSet<>(Set.of(userRole)));
            userRepository.save(user);
        }
    }

    private void initWorkflowRules() {
        if (workflowRuleRepository.count() > 0) return;

        WorkflowRule r1 = new WorkflowRule();
        r1.setName("New Customer Follow-up");
        r1.setDescription("Auto-create a follow-up task when a new customer is created");
        r1.setTriggerType(WorkflowRule.TriggerType.CUSTOMER_CREATED);
        r1.setActionType(WorkflowRule.ActionType.CREATE_ACTIVITY);
        r1.setActionConfig("{\"subject\":\"Follow up with ${entityName}\",\"type\":\"TASK\",\"description\":\"Initial follow-up with new customer ${entityName}\",\"dueDays\":\"3\"}");
        r1.setEnabled(true);
        workflowRuleRepository.save(r1);

        WorkflowRule r2 = new WorkflowRule();
        r2.setName("Deal Won Notification");
        r2.setDescription("Notify all managers when a deal is won");
        r2.setTriggerType(WorkflowRule.TriggerType.DEAL_STAGE_CHANGED);
        r2.setConditionConfig("{\"field\":\"newStage\",\"operator\":\"equals\",\"value\":\"CLOSED_WON\"}");
        r2.setActionType(WorkflowRule.ActionType.SEND_NOTIFICATION);
        r2.setActionConfig("{\"title\":\"Deal Won: ${entityName}\",\"message\":\"Congratulations! Deal ${entityName} has been closed won.\",\"target\":\"all_managers\",\"link\":\"/deals\"}");
        r2.setEnabled(true);
        workflowRuleRepository.save(r2);

        WorkflowRule r3 = new WorkflowRule();
        r3.setName("Customer Upgraded to CUSTOMER");
        r3.setDescription("Auto-create onboarding task when a lead/prospect becomes a customer");
        r3.setTriggerType(WorkflowRule.TriggerType.CUSTOMER_STATUS_CHANGED);
        r3.setConditionConfig("{\"field\":\"newStatus\",\"operator\":\"equals\",\"value\":\"CUSTOMER\"}");
        r3.setActionType(WorkflowRule.ActionType.CREATE_ACTIVITY);
        r3.setActionConfig("{\"subject\":\"Onboarding: ${entityName}\",\"type\":\"TASK\",\"description\":\"Start onboarding process for ${entityName}\",\"dueDays\":\"1\"}");
        r3.setEnabled(true);
        workflowRuleRepository.save(r3);

        WorkflowRule r4 = new WorkflowRule();
        r4.setName("Overdue Activity Reminder");
        r4.setDescription("Send notification when activities are overdue");
        r4.setTriggerType(WorkflowRule.TriggerType.ACTIVITY_OVERDUE);
        r4.setActionType(WorkflowRule.ActionType.SEND_NOTIFICATION);
        r4.setActionConfig("{\"title\":\"Overdue: ${entityName}\",\"message\":\"Activity ${entityName} is overdue. Please complete it ASAP.\",\"target\":\"all_managers\",\"link\":\"/activities\"}");
        r4.setEnabled(true);
        workflowRuleRepository.save(r4);

        WorkflowRule r5 = new WorkflowRule();
        r5.setName("Quote Expired Notification");
        r5.setDescription("Notify managers when a quote expires");
        r5.setTriggerType(WorkflowRule.TriggerType.QUOTE_EXPIRED);
        r5.setActionType(WorkflowRule.ActionType.SEND_NOTIFICATION);
        r5.setActionConfig("{\"title\":\"Quote Expired: ${entityName}\",\"message\":\"Quote ${entityName} has expired.\",\"target\":\"all_managers\",\"link\":\"/quotes\"}");
        r5.setEnabled(true);
        workflowRuleRepository.save(r5);
    }

    private void initEmailTemplates() {
        if (emailTemplateRepository.count() > 0) return;

        EmailTemplate t1 = new EmailTemplate();
        t1.setName("Welcome Email");
        t1.setSubject("Welcome to ${companyName}!");
        t1.setBody("Dear ${customerName},\n\nThank you for choosing ${companyName}. We are excited to have you on board!\n\nYour dedicated account manager will reach out to you shortly to discuss how we can best serve your needs.\n\nBest regards,\n${senderName}\n${companyName}");
        t1.setCategory(EmailTemplate.TemplateCategory.WELCOME);
        emailTemplateRepository.save(t1);

        EmailTemplate t2 = new EmailTemplate();
        t2.setName("Follow-up Email");
        t2.setSubject("Following up on our conversation");
        t2.setBody("Hi ${customerName},\n\nI wanted to follow up on our recent conversation regarding ${topic}.\n\nPlease let me know if you have any questions or if there's anything else I can help with.\n\nBest regards,\n${senderName}");
        t2.setCategory(EmailTemplate.TemplateCategory.FOLLOW_UP);
        emailTemplateRepository.save(t2);

        EmailTemplate t3 = new EmailTemplate();
        t3.setName("Quote Sent");
        t3.setSubject("Your Quote #${quoteId} from ${companyName}");
        t3.setBody("Dear ${customerName},\n\nPlease find attached your requested quote #${quoteId}.\n\nQuote Details:\n- Total Amount: ${amount}\n- Valid Until: ${validUntil}\n\nPlease don't hesitate to reach out if you have any questions.\n\nBest regards,\n${senderName}\n${companyName}");
        t3.setCategory(EmailTemplate.TemplateCategory.QUOTE);
        emailTemplateRepository.save(t3);

        EmailTemplate t4 = new EmailTemplate();
        t4.setName("Deal Won Congratulations");
        t4.setSubject("Thank you for your business!");
        t4.setBody("Dear ${customerName},\n\nWe are thrilled to confirm our partnership on ${dealTitle}!\n\nOur team will begin the onboarding process shortly. You can expect to hear from us within the next 24 hours.\n\nThank you for choosing ${companyName}.\n\nBest regards,\n${senderName}");
        t4.setCategory(EmailTemplate.TemplateCategory.DEAL);
        emailTemplateRepository.save(t4);

        EmailTemplate t5 = new EmailTemplate();
        t5.setName("Meeting Reminder");
        t5.setSubject("Reminder: Upcoming meeting on ${meetingDate}");
        t5.setBody("Hi ${customerName},\n\nThis is a friendly reminder about our upcoming meeting scheduled for ${meetingDate}.\n\nAgenda: ${agenda}\n\nPlease let me know if you need to reschedule.\n\nBest regards,\n${senderName}");
        t5.setCategory(EmailTemplate.TemplateCategory.NOTIFICATION);
        emailTemplateRepository.save(t5);
    }
}

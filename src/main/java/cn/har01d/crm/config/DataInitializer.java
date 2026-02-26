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

    public DataInitializer(CustomerRepository customerRepository,
                           ContactRepository contactRepository,
                           DealRepository dealRepository,
                           ActivityRepository activityRepository,
                           RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
        this.dealRepository = dealRepository;
        this.activityRepository = activityRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initRolesAndUsers();
        if (customerRepository.count() > 0) return;

        Customer c1 = new Customer();
        c1.setName("Acme Corp");
        c1.setEmail("info@acme.com");
        c1.setPhone("555-0101");
        c1.setCompany("Acme Corp");
        c1.setStatus(Customer.CustomerStatus.CUSTOMER);
        c1.setIndustry("Technology");
        c1.setAddress("123 Main St, San Francisco, CA");
        c1 = customerRepository.save(c1);

        Customer c2 = new Customer();
        c2.setName("Globex Inc");
        c2.setEmail("contact@globex.com");
        c2.setPhone("555-0202");
        c2.setCompany("Globex Inc");
        c2.setStatus(Customer.CustomerStatus.PROSPECT);
        c2.setIndustry("Finance");
        c2.setAddress("456 Oak Ave, New York, NY");
        c2 = customerRepository.save(c2);

        Customer c3 = new Customer();
        c3.setName("Initech LLC");
        c3.setEmail("hello@initech.com");
        c3.setPhone("555-0303");
        c3.setCompany("Initech LLC");
        c3.setStatus(Customer.CustomerStatus.LEAD);
        c3.setIndustry("Healthcare");
        c3.setAddress("789 Pine Rd, Chicago, IL");
        c3 = customerRepository.save(c3);

        Customer c4 = new Customer();
        c4.setName("Umbrella Corp");
        c4.setEmail("sales@umbrella.com");
        c4.setPhone("555-0404");
        c4.setCompany("Umbrella Corp");
        c4.setStatus(Customer.CustomerStatus.CUSTOMER);
        c4.setIndustry("Pharmaceutical");
        c4.setAddress("321 Elm St, Boston, MA");
        c4 = customerRepository.save(c4);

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
}

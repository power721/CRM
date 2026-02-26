package cn.har01d.crm.service;

import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.entity.User;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerAssignmentService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CustomerAssignmentService(CustomerRepository customerRepository,
                                     UserRepository userRepository,
                                     NotificationService notificationService) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Customer assignToUser(Long customerId, Long userId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        customer.setOwner(user);
        customer.setInPool(false);
        customer.setPoolReleasedAt(null);
        Customer saved = customerRepository.save(customer);

        notificationService.notifyUser(user.getId(), Notification.NotificationType.CUSTOMER_CREATED,
                "Customer Assigned: " + saved.getName(),
                "Customer '" + saved.getName() + "' has been assigned to you.",
                "/customers");
        return saved;
    }

    @Transactional
    public Customer transferToUser(Long customerId, Long fromUserId, Long toUserId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        User toUser = userRepository.findById(toUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + toUserId));

        User previousOwner = customer.getOwner();
        customer.setOwner(toUser);
        customer.setInPool(false);
        customer.setPoolReleasedAt(null);
        Customer saved = customerRepository.save(customer);

        notificationService.notifyUser(toUser.getId(), Notification.NotificationType.CUSTOMER_CREATED,
                "Customer Transferred: " + saved.getName(),
                "Customer '" + saved.getName() + "' has been transferred to you.",
                "/customers");

        if (previousOwner != null) {
            notificationService.notifyUser(previousOwner.getId(), Notification.NotificationType.CUSTOMER_STATUS_CHANGED,
                    "Customer Transferred: " + saved.getName(),
                    "Customer '" + saved.getName() + "' has been transferred to " + toUser.getDisplayName() + ".",
                    "/customers");
        }
        return saved;
    }

    @Transactional
    public Customer releaseToPool(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        customer.setOwner(null);
        customer.setInPool(true);
        customer.setPoolReleasedAt(LocalDateTime.now());
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer claimFromPool(Long customerId, Long userId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        if (!customer.isInPool()) {
            throw new IllegalStateException("Customer is not in the pool");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        customer.setOwner(user);
        customer.setInPool(false);
        customer.setPoolReleasedAt(null);
        return customerRepository.save(customer);
    }

    @Transactional
    public void autoAssign(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));

        List<User> allUsers = userRepository.findAll().stream()
                .filter(User::isEnabled)
                .toList();

        if (allUsers.isEmpty()) return;

        long minCount = Long.MAX_VALUE;
        User bestUser = null;
        for (User user : allUsers) {
            long count = customerRepository.countByOwnerId(user.getId());
            if (count < minCount) {
                minCount = count;
                bestUser = user;
            }
        }

        if (bestUser != null) {
            customer.setOwner(bestUser);
            customer.setInPool(false);
            customer.setPoolReleasedAt(null);
            customerRepository.save(customer);

            notificationService.notifyUser(bestUser.getId(), Notification.NotificationType.CUSTOMER_CREATED,
                    "Customer Auto-Assigned: " + customer.getName(),
                    "Customer '" + customer.getName() + "' has been automatically assigned to you.",
                    "/customers");
        }
    }
}

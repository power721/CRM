package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameContainingIgnoreCase(String name);
    List<Customer> findByStatus(Customer.CustomerStatus status);
    long countByStatus(Customer.CustomerStatus status);
}

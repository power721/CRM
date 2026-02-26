package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameContainingIgnoreCase(String name);
    List<Customer> findByStatus(Customer.CustomerStatus status);
    long countByStatus(Customer.CustomerStatus status);

    @Query("SELECT DISTINCT c FROM Customer c JOIN c.tags t WHERE t.id = :tagId")
    List<Customer> findByTagId(@Param("tagId") Long tagId);
}

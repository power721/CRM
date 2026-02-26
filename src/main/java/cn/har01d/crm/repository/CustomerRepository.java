package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameContainingIgnoreCase(String name);
    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<Customer> findByStatus(Customer.CustomerStatus status);
    Page<Customer> findByStatus(Customer.CustomerStatus status, Pageable pageable);
    long countByStatus(Customer.CustomerStatus status);

    @Query("SELECT DISTINCT c FROM Customer c JOIN c.tags t WHERE t.id = :tagId")
    List<Customer> findByTagId(@Param("tagId") Long tagId);

    @Query("SELECT DISTINCT c FROM Customer c JOIN c.tags t WHERE t.id = :tagId")
    Page<Customer> findByTagId(@Param("tagId") Long tagId, Pageable pageable);

    Page<Customer> findByInPoolTrue(Pageable pageable);
    Page<Customer> findByInPoolTrueAndNameContainingIgnoreCase(String name, Pageable pageable);
    long countByInPoolTrue();

    Page<Customer> findByOwnerId(Long ownerId, Pageable pageable);
    long countByOwnerId(Long ownerId);

    Page<Customer> findBySource(Customer.CustomerSource source, Pageable pageable);
}

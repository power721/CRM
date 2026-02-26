package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByCustomerId(Long customerId);
    Page<Contact> findByCustomerId(Long customerId, Pageable pageable);
    List<Contact> findByNameContainingIgnoreCase(String name);
    Page<Contact> findByNameContainingIgnoreCase(String name, Pageable pageable);
}

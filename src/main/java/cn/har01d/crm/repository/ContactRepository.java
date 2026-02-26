package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByCustomerId(Long customerId);
    List<Contact> findByNameContainingIgnoreCase(String name);
}

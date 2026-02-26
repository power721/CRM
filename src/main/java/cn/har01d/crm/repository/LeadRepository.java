package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Lead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    Page<Lead> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Lead> findByStatus(Lead.LeadStatus status, Pageable pageable);
    Page<Lead> findBySource(Lead.LeadSource source, Pageable pageable);
    Page<Lead> findByOwnerId(Long ownerId, Pageable pageable);
    List<Lead> findByNameContainingIgnoreCase(String name);
    List<Lead> findByEmailIgnoreCase(String email);
    List<Lead> findByPhone(String phone);
    long countByStatus(Lead.LeadStatus status);
}

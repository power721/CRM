package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    Page<Complaint> findByStatus(Complaint.ComplaintStatus status, Pageable pageable);
    Page<Complaint> findBySeverity(Complaint.ComplaintSeverity severity, Pageable pageable);
    Page<Complaint> findByCustomerId(Long customerId, Pageable pageable);
    Page<Complaint> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    long countByStatus(Complaint.ComplaintStatus status);
}

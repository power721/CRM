package cn.har01d.crm.repository;

import cn.har01d.crm.entity.FollowUpRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FollowUpRecordRepository extends JpaRepository<FollowUpRecord, Long> {
    List<FollowUpRecord> findByCustomerIdOrderByFollowUpTimeDesc(Long customerId);
    Page<FollowUpRecord> findByCustomerId(Long customerId, Pageable pageable);
    Page<FollowUpRecord> findByUserId(Long userId, Pageable pageable);
    List<FollowUpRecord> findByCustomerIdAndType(Long customerId, FollowUpRecord.FollowUpType type);
}

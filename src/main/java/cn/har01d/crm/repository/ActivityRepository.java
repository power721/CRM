package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByCustomerId(Long customerId);
    Page<Activity> findByCustomerId(Long customerId, Pageable pageable);
    List<Activity> findByCompletedFalseOrderByDueDateAsc();
    List<Activity> findTop10ByOrderByCreatedAtDesc();
    List<Activity> findByDueDateBetween(LocalDateTime start, LocalDateTime end);
    List<Activity> findBySubjectContainingIgnoreCase(String subject);
}

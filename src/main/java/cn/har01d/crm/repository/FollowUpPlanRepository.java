package cn.har01d.crm.repository;

import cn.har01d.crm.entity.FollowUpPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FollowUpPlanRepository extends JpaRepository<FollowUpPlan, Long> {
    List<FollowUpPlan> findByCustomerIdOrderByPlannedTimeAsc(Long customerId);
    Page<FollowUpPlan> findByCustomerId(Long customerId, Pageable pageable);
    Page<FollowUpPlan> findByUserId(Long userId, Pageable pageable);
    List<FollowUpPlan> findByStatusAndPlannedTimeBefore(FollowUpPlan.PlanStatus status, LocalDateTime time);
    List<FollowUpPlan> findByRemindedFalseAndReminderTimeBefore(LocalDateTime time);
    Page<FollowUpPlan> findByStatus(FollowUpPlan.PlanStatus status, Pageable pageable);
}

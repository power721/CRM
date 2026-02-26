package cn.har01d.crm.repository;

import cn.har01d.crm.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    List<EmailLog> findAllByOrderBySentAtDesc();
    List<EmailLog> findByRelatedEntityTypeAndRelatedEntityIdOrderBySentAtDesc(String entityType, Long entityId);
}

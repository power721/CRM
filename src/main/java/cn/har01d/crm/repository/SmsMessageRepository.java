package cn.har01d.crm.repository;

import cn.har01d.crm.entity.SmsMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsMessageRepository extends JpaRepository<SmsMessage, Long> {
    Page<SmsMessage> findByCampaignId(Long campaignId, Pageable pageable);
    Page<SmsMessage> findByStatus(SmsMessage.SmsStatus status, Pageable pageable);
    Page<SmsMessage> findByCustomerId(Long customerId, Pageable pageable);
    long countByStatus(SmsMessage.SmsStatus status);
    long countByCampaignId(Long campaignId);
}

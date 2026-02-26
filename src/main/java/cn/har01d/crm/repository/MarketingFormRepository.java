package cn.har01d.crm.repository;

import cn.har01d.crm.entity.MarketingForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarketingFormRepository extends JpaRepository<MarketingForm, Long> {
    Page<MarketingForm> findByActiveTrue(Pageable pageable);
    Page<MarketingForm> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<MarketingForm> findByActiveTrue();
    List<MarketingForm> findByCampaignId(Long campaignId);
}

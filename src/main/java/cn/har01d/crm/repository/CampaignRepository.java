package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Campaign;
import cn.har01d.crm.entity.Lead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    Page<Campaign> findByStatus(Campaign.CampaignStatus status, Pageable pageable);
    Page<Campaign> findByType(Campaign.CampaignType type, Pageable pageable);
    Page<Campaign> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<Campaign> findByChannel(Lead.LeadSource channel);
    long countByStatus(Campaign.CampaignStatus status);
}

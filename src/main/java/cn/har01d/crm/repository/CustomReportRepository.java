package cn.har01d.crm.repository;

import cn.har01d.crm.entity.CustomReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomReportRepository extends JpaRepository<CustomReport, Long> {
    List<CustomReport> findByOwnerId(Long ownerId);
    List<CustomReport> findBySharedTrue();
    List<CustomReport> findByOwnerIdOrSharedTrue(Long ownerId);
}

package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    List<Organization> findByParentIdOrderBySortOrder(Long parentId);
    List<Organization> findByParentIsNullOrderBySortOrder();
    List<Organization> findByType(Organization.OrgType type);
    List<Organization> findByEnabledOrderBySortOrder(boolean enabled);
}

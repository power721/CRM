package cn.har01d.crm.repository;

import cn.har01d.crm.entity.WorkflowInstance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {
    Page<WorkflowInstance> findByStatus(WorkflowInstance.InstanceStatus status, Pageable pageable);
    Page<WorkflowInstance> findByTemplateId(Long templateId, Pageable pageable);
    long countByStatus(WorkflowInstance.InstanceStatus status);
}

package cn.har01d.crm.repository;

import cn.har01d.crm.entity.ApprovalFlow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalFlowRepository extends JpaRepository<ApprovalFlow, Long> {
    Page<ApprovalFlow> findByStatus(ApprovalFlow.FlowStatus status, Pageable pageable);
    Page<ApprovalFlow> findByRequesterId(Long requesterId, Pageable pageable);
    Page<ApprovalFlow> findByCurrentApproverId(Long approverId, Pageable pageable);
    Page<ApprovalFlow> findByType(ApprovalFlow.FlowType type, Pageable pageable);
    long countByStatus(ApprovalFlow.FlowStatus status);
}

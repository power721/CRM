package cn.har01d.crm.controller;

import cn.har01d.crm.dto.ApprovalFlowDTO;
import cn.har01d.crm.entity.ApprovalFlow;
import cn.har01d.crm.repository.ApprovalFlowRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.ApprovalFlowVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/approval-flows")
public class ApprovalFlowController {

    private final ApprovalFlowRepository repository;
    private final UserRepository userRepository;

    public ApprovalFlowController(ApprovalFlowRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<ApprovalFlowVO> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long requesterId,
            @RequestParam(required = false) Long approverId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        String[] parts = sort.split(",");
        PageRequest pr = PageRequest.of(page, size, Sort.by(parts.length > 1 && parts[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, parts[0]));

        Page<ApprovalFlow> result;
        if (status != null && !status.isEmpty()) {
            result = repository.findByStatus(ApprovalFlow.FlowStatus.valueOf(status), pr);
        } else if (requesterId != null) {
            result = repository.findByRequesterId(requesterId, pr);
        } else if (approverId != null) {
            result = repository.findByCurrentApproverId(approverId, pr);
        } else if (type != null && !type.isEmpty()) {
            result = repository.findByType(ApprovalFlow.FlowType.valueOf(type), pr);
        } else {
            result = repository.findAll(pr);
        }
        return result.map(ApprovalFlowVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApprovalFlowVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(f -> ResponseEntity.ok(ApprovalFlowVO.from(f)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ApprovalFlowVO create(@Valid @RequestBody ApprovalFlowDTO dto) {
        ApprovalFlow f = new ApprovalFlow();
        f.setTitle(dto.title());
        f.setType(dto.type() != null ? dto.type() : ApprovalFlow.FlowType.OTHER);
        f.setDescription(dto.description());
        f.setEntityType(dto.entityType());
        f.setEntityId(dto.entityId());
        f.setApprovalChain(dto.approvalChain());
        f.setTotalSteps(dto.totalSteps() > 0 ? dto.totalSteps() : 1);
        f.setCurrentStep(1);
        f.setStatus(ApprovalFlow.FlowStatus.PENDING);
        if (dto.requesterId() != null) userRepository.findById(dto.requesterId()).ifPresent(f::setRequester);
        if (dto.approverId() != null) {
            userRepository.findById(dto.approverId()).ifPresent(u -> { f.setApprover(u); f.setCurrentApprover(u); });
        }
        return ApprovalFlowVO.from(repository.save(f));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApprovalFlowVO> approve(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        return repository.findById(id).map(f -> {
            String comment = body != null ? body.get("comment") : null;
            if (comment != null) f.setComment(comment);
            if (f.getCurrentStep() >= f.getTotalSteps()) {
                f.setStatus(ApprovalFlow.FlowStatus.APPROVED);
                f.setApprovedAt(LocalDateTime.now());
            } else {
                f.setCurrentStep(f.getCurrentStep() + 1);
                f.setStatus(ApprovalFlow.FlowStatus.IN_PROGRESS);
            }
            return ResponseEntity.ok(ApprovalFlowVO.from(repository.save(f)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApprovalFlowVO> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        return repository.findById(id).map(f -> {
            String comment = body != null ? body.get("comment") : null;
            if (comment != null) f.setComment(comment);
            f.setStatus(ApprovalFlow.FlowStatus.REJECTED);
            f.setRejectedAt(LocalDateTime.now());
            return ResponseEntity.ok(ApprovalFlowVO.from(repository.save(f)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApprovalFlowVO> cancel(@PathVariable Long id) {
        return repository.findById(id).map(f -> {
            f.setStatus(ApprovalFlow.FlowStatus.CANCELLED);
            return ResponseEntity.ok(ApprovalFlowVO.from(repository.save(f)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
                "pending", repository.countByStatus(ApprovalFlow.FlowStatus.PENDING),
                "inProgress", repository.countByStatus(ApprovalFlow.FlowStatus.IN_PROGRESS),
                "approved", repository.countByStatus(ApprovalFlow.FlowStatus.APPROVED),
                "rejected", repository.countByStatus(ApprovalFlow.FlowStatus.REJECTED)
        );
    }
}

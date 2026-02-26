package cn.har01d.crm.controller;

import cn.har01d.crm.dto.CampaignDTO;
import cn.har01d.crm.entity.Campaign;
import cn.har01d.crm.repository.CampaignRepository;
import cn.har01d.crm.repository.EmailTemplateRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.CampaignVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignRepository repository;
    private final EmailTemplateRepository templateRepository;
    private final UserRepository userRepository;

    public CampaignController(CampaignRepository repository,
                              EmailTemplateRepository templateRepository,
                              UserRepository userRepository) {
        this.repository = repository;
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<CampaignVO> list(@RequestParam(required = false) String search,
                                  @RequestParam(required = false) Campaign.CampaignStatus status,
                                  @RequestParam(required = false) Campaign.CampaignType type,
                                  Pageable pageable) {
        Page<Campaign> campaigns;
        if (search != null && !search.isBlank()) {
            campaigns = repository.findByNameContainingIgnoreCase(search, pageable);
        } else if (status != null) {
            campaigns = repository.findByStatus(status, pageable);
        } else if (type != null) {
            campaigns = repository.findByType(type, pageable);
        } else {
            campaigns = repository.findAll(pageable);
        }
        return campaigns.map(CampaignVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(c -> ResponseEntity.ok(CampaignVO.from(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CampaignVO create(@Valid @RequestBody CampaignDTO dto) {
        Campaign c = new Campaign();
        applyDto(c, dto);
        return CampaignVO.from(repository.save(c));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CampaignVO> update(@PathVariable Long id, @Valid @RequestBody CampaignDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(CampaignVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CampaignVO> start(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Campaign.CampaignStatus.RUNNING);
            return ResponseEntity.ok(CampaignVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/pause")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CampaignVO> pause(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Campaign.CampaignStatus.PAUSED);
            return ResponseEntity.ok(CampaignVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CampaignVO> complete(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Campaign.CampaignStatus.COMPLETED);
            return ResponseEntity.ok(CampaignVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CampaignVO> cancel(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Campaign.CampaignStatus.CANCELLED);
            return ResponseEntity.ok(CampaignVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private void applyDto(Campaign c, CampaignDTO dto) {
        c.setName(dto.name());
        c.setType(dto.type() != null ? dto.type() : Campaign.CampaignType.EMAIL);
        if (dto.status() != null) c.setStatus(dto.status());
        c.setDescription(dto.description());
        c.setStartDate(dto.startDate());
        c.setEndDate(dto.endDate());
        c.setBudget(dto.budget());
        c.setActualCost(dto.actualCost());
        c.setSmsContent(dto.smsContent());
        c.setChannel(dto.channel());
        if (dto.templateId() != null) {
            templateRepository.findById(dto.templateId()).ifPresent(c::setEmailTemplate);
        } else {
            c.setEmailTemplate(null);
        }
        if (dto.ownerId() != null) {
            userRepository.findById(dto.ownerId()).ifPresent(c::setOwner);
        }
    }
}

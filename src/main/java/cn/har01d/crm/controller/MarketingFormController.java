package cn.har01d.crm.controller;

import cn.har01d.crm.dto.MarketingFormDTO;
import cn.har01d.crm.entity.Lead;
import cn.har01d.crm.entity.MarketingForm;
import cn.har01d.crm.repository.CampaignRepository;
import cn.har01d.crm.repository.LeadRepository;
import cn.har01d.crm.repository.MarketingFormRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.MarketingFormVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/marketing-forms")
public class MarketingFormController {

    private final MarketingFormRepository repository;
    private final LeadRepository leadRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;

    public MarketingFormController(MarketingFormRepository repository, LeadRepository leadRepository,
                                   UserRepository userRepository, CampaignRepository campaignRepository) {
        this.repository = repository;
        this.leadRepository = leadRepository;
        this.userRepository = userRepository;
        this.campaignRepository = campaignRepository;
    }

    @GetMapping
    public Page<MarketingFormVO> list(@RequestParam(required = false) String search,
                                      @RequestParam(required = false) Boolean active,
                                      Pageable pageable) {
        Page<MarketingForm> forms;
        if (search != null && !search.isBlank()) {
            forms = repository.findByNameContainingIgnoreCase(search, pageable);
        } else if (Boolean.TRUE.equals(active)) {
            forms = repository.findByActiveTrue(pageable);
        } else {
            forms = repository.findAll(pageable);
        }
        return forms.map(MarketingFormVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MarketingFormVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(f -> ResponseEntity.ok(MarketingFormVO.from(f)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public List<MarketingFormVO> listActive() {
        return repository.findByActiveTrue().stream().map(MarketingFormVO::from).toList();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public MarketingFormVO create(@Valid @RequestBody MarketingFormDTO dto) {
        MarketingForm f = new MarketingForm();
        applyDto(f, dto);
        return MarketingFormVO.from(repository.save(f));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<MarketingFormVO> update(@PathVariable Long id, @Valid @RequestBody MarketingFormDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(MarketingFormVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Map<String, Object>> submitForm(@PathVariable Long id, @RequestBody Map<String, String> data) {
        return repository.findById(id).map(form -> {
            if (!form.isActive()) {
                return ResponseEntity.badRequest().<Map<String, Object>>body(Map.of("error", "Form is not active"));
            }

            Lead lead = new Lead();
            lead.setName(data.getOrDefault("name", "Unknown"));
            lead.setEmail(data.get("email"));
            lead.setPhone(data.get("phone"));
            lead.setCompany(data.get("company"));
            lead.setPosition(data.get("position"));
            lead.setDescription(data.get("message"));
            lead.setSource(form.getChannel() != null ? form.getChannel() : Lead.LeadSource.FORM);
            lead.setStatus(Lead.LeadStatus.NEW);
            lead.setOwner(form.getOwner());
            leadRepository.save(lead);

            form.setSubmissionCount(form.getSubmissionCount() + 1);
            repository.save(form);

            String redirect = form.getRedirectUrl();
            return ResponseEntity.ok(Map.<String, Object>of(
                    "success", true,
                    "leadId", lead.getId(),
                    "redirect", redirect != null ? redirect : ""
            ));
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

    private void applyDto(MarketingForm f, MarketingFormDTO dto) {
        f.setName(dto.name());
        f.setDescription(dto.description());
        f.setFieldsJson(dto.fieldsJson());
        f.setActive(dto.active());
        f.setRedirectUrl(dto.redirectUrl());
        f.setChannel(dto.channel() != null ? dto.channel() : Lead.LeadSource.FORM);
        if (dto.ownerId() != null) {
            userRepository.findById(dto.ownerId()).ifPresent(f::setOwner);
        }
        if (dto.campaignId() != null) {
            campaignRepository.findById(dto.campaignId()).ifPresent(f::setCampaign);
        } else {
            f.setCampaign(null);
        }
    }
}

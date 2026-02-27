package cn.har01d.crm.controller;

import cn.har01d.crm.dto.CustomReportDTO;
import cn.har01d.crm.entity.CustomReport;
import cn.har01d.crm.repository.CustomReportRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.CustomReportVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/custom-reports")
public class CustomReportController {

    private final CustomReportRepository repository;
    private final UserRepository userRepository;

    public CustomReportController(CustomReportRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<CustomReportVO> list(@RequestParam(required = false) Long ownerId) {
        List<CustomReport> reports;
        if (ownerId != null) {
            reports = repository.findByOwnerIdOrSharedTrue(ownerId);
        } else {
            reports = repository.findAll();
        }
        return reports.stream().map(CustomReportVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomReportVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(r -> ResponseEntity.ok(CustomReportVO.from(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CustomReportVO create(@Valid @RequestBody CustomReportDTO dto) {
        CustomReport r = new CustomReport();
        applyDto(r, dto);
        return CustomReportVO.from(repository.save(r));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomReportVO> update(@PathVariable Long id, @Valid @RequestBody CustomReportDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(CustomReportVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    private void applyDto(CustomReport r, CustomReportDTO dto) {
        r.setName(dto.name());
        r.setDescription(dto.description());
        r.setType(dto.type() != null ? dto.type() : CustomReport.ReportType.TABLE);
        r.setConfig(dto.config());
        r.setShared(dto.shared());
        if (dto.ownerId() != null) userRepository.findById(dto.ownerId()).ifPresent(r::setOwner);
    }
}

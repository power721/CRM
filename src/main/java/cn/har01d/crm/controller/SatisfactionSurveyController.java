package cn.har01d.crm.controller;

import cn.har01d.crm.dto.SatisfactionSurveyDTO;
import cn.har01d.crm.entity.SatisfactionSurvey;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.SatisfactionSurveyRepository;
import cn.har01d.crm.repository.TicketRepository;
import cn.har01d.crm.vo.SatisfactionSurveyVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/surveys")
public class SatisfactionSurveyController {

    private final SatisfactionSurveyRepository repository;
    private final CustomerRepository customerRepository;
    private final TicketRepository ticketRepository;

    public SatisfactionSurveyController(SatisfactionSurveyRepository repository,
                                         CustomerRepository customerRepository,
                                         TicketRepository ticketRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public Page<SatisfactionSurveyVO> list(@RequestParam(required = false) Long customerId,
                                            @RequestParam(required = false) Long ticketId,
                                            @RequestParam(required = false) Integer rating,
                                            Pageable pageable) {
        Page<SatisfactionSurvey> surveys;
        if (customerId != null) {
            surveys = repository.findByCustomerId(customerId, pageable);
        } else if (ticketId != null) {
            surveys = repository.findByTicketId(ticketId, pageable);
        } else if (rating != null) {
            surveys = repository.findByRating(rating, pageable);
        } else {
            surveys = repository.findAll(pageable);
        }
        return surveys.map(SatisfactionSurveyVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SatisfactionSurveyVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(s -> ResponseEntity.ok(SatisfactionSurveyVO.from(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        long total = repository.count();
        Double avg = repository.getAverageRating();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("averageRating", avg != null ? Math.round(avg * 10.0) / 10.0 : 0);
        for (int i = 1; i <= 5; i++) {
            result.put("rating" + i, repository.countByRating(i));
        }
        return result;
    }

    @PostMapping
    public SatisfactionSurveyVO create(@RequestBody SatisfactionSurveyDTO dto) {
        SatisfactionSurvey s = new SatisfactionSurvey();
        s.setRating(Math.max(1, Math.min(5, dto.rating())));
        s.setFeedback(dto.feedback());
        s.setChannel(dto.channel() != null ? dto.channel() : SatisfactionSurvey.SurveyChannel.SYSTEM);
        s.setAnonymous(dto.anonymous());
        if (dto.customerId() != null) customerRepository.findById(dto.customerId()).ifPresent(s::setCustomer);
        if (dto.ticketId() != null) ticketRepository.findById(dto.ticketId()).ifPresent(s::setTicket);
        return SatisfactionSurveyVO.from(repository.save(s));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }
}

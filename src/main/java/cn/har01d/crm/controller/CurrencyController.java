package cn.har01d.crm.controller;

import cn.har01d.crm.entity.CurrencyRate;
import cn.har01d.crm.repository.CurrencyRateRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/currencies")
public class CurrencyController {

    private final CurrencyRateRepository repository;

    public CurrencyController(CurrencyRateRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<CurrencyRate> list() {
        return repository.findByEnabledOrderBySortOrder(true);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CurrencyRate> listAll() {
        return repository.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public CurrencyRate create(@Valid @RequestBody CurrencyRate rate) {
        return repository.save(rate);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CurrencyRate> update(@PathVariable Long id, @RequestBody CurrencyRate updated) {
        return repository.findById(id).map(r -> {
            r.setName(updated.getName());
            r.setSymbol(updated.getSymbol());
            r.setRateToBase(updated.getRateToBase());
            r.setEnabled(updated.isEnabled());
            r.setSortOrder(updated.getSortOrder());
            if (updated.isBaseCurrency() && !r.isBaseCurrency()) {
                repository.findByBaseCurrencyTrue().ifPresent(old -> { old.setBaseCurrency(false); repository.save(old); });
                r.setBaseCurrency(true);
            }
            return ResponseEntity.ok(repository.save(r));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/init")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CurrencyRate> init() {
        List<String[]> defaults = List.of(
                new String[]{"USD", "US Dollar", "$", "1", "true"},
                new String[]{"EUR", "Euro", "€", "0.92", "false"},
                new String[]{"GBP", "British Pound", "£", "0.79", "false"},
                new String[]{"CNY", "Chinese Yuan", "¥", "7.24", "false"},
                new String[]{"JPY", "Japanese Yen", "¥", "149.5", "false"},
                new String[]{"KRW", "Korean Won", "₩", "1320", "false"},
                new String[]{"TWD", "Taiwan Dollar", "NT$", "31.5", "false"},
                new String[]{"HKD", "Hong Kong Dollar", "HK$", "7.82", "false"},
                new String[]{"SGD", "Singapore Dollar", "S$", "1.34", "false"},
                new String[]{"AUD", "Australian Dollar", "A$", "1.53", "false"}
        );
        List<CurrencyRate> created = new ArrayList<>();
        int order = 0;
        for (String[] d : defaults) {
            if (!repository.existsByCode(d[0])) {
                CurrencyRate r = new CurrencyRate();
                r.setCode(d[0]); r.setName(d[1]); r.setSymbol(d[2]);
                r.setRateToBase(new BigDecimal(d[3])); r.setBaseCurrency(Boolean.parseBoolean(d[4]));
                r.setSortOrder(order++);
                created.add(repository.save(r));
            }
        }
        return created;
    }

    @GetMapping("/convert")
    public Map<String, Object> convert(@RequestParam String from, @RequestParam String to, @RequestParam BigDecimal amount) {
        CurrencyRate fromRate = repository.findByCode(from).orElse(null);
        CurrencyRate toRate = repository.findByCode(to).orElse(null);
        if (fromRate == null || toRate == null) return Map.of("error", "Currency not found");
        BigDecimal baseAmount = amount.divide(fromRate.getRateToBase(), 6, java.math.RoundingMode.HALF_UP);
        BigDecimal converted = baseAmount.multiply(toRate.getRateToBase());
        return Map.of("from", from, "to", to, "amount", amount, "converted", converted.setScale(2, java.math.RoundingMode.HALF_UP), "rate", toRate.getRateToBase().divide(fromRate.getRateToBase(), 6, java.math.RoundingMode.HALF_UP));
    }
}

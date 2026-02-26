package cn.har01d.crm.controller;

import cn.har01d.crm.dto.QuoteDTO;
import cn.har01d.crm.entity.Product;
import cn.har01d.crm.entity.Quote;
import cn.har01d.crm.entity.QuoteItem;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.ProductRepository;
import cn.har01d.crm.repository.QuoteRepository;
import cn.har01d.crm.vo.QuoteVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteRepository quoteRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public QuoteController(QuoteRepository quoteRepository, CustomerRepository customerRepository, ProductRepository productRepository) {
        this.quoteRepository = quoteRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public Page<QuoteVO> list(@RequestParam(required = false) Long customerId,
                              @RequestParam(required = false) Quote.QuoteStatus status,
                              Pageable pageable) {
        Page<Quote> quotes;
        if (customerId != null) {
            quotes = quoteRepository.findByCustomerId(customerId, pageable);
        } else if (status != null) {
            quotes = quoteRepository.findByStatus(status, pageable);
        } else {
            quotes = quoteRepository.findAll(pageable);
        }
        return quotes.map(QuoteVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuoteVO> get(@PathVariable Long id) {
        return quoteRepository.findById(id)
                .map(q -> ResponseEntity.ok(QuoteVO.from(q)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public QuoteVO create(@RequestBody QuoteDTO dto) {
        Quote quote = new Quote();
        quote.setQuoteNumber(generateQuoteNumber());
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(quote::setCustomer);
        }
        quote.setStatus(dto.status() != null ? dto.status() : Quote.QuoteStatus.DRAFT);
        quote.setNotes(dto.notes());
        quote.setValidUntil(dto.validUntil());
        quote.setDiscountPercent(dto.discountPercent() != null ? dto.discountPercent() : BigDecimal.ZERO);
        populateItems(quote, dto.items());
        quote.recalculate();
        return QuoteVO.from(quoteRepository.save(quote));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<QuoteVO> update(@PathVariable Long id, @RequestBody QuoteDTO dto) {
        return quoteRepository.findById(id).map(quote -> {
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(quote::setCustomer);
            } else {
                quote.setCustomer(null);
            }
            if (dto.status() != null) quote.setStatus(dto.status());
            quote.setNotes(dto.notes());
            quote.setValidUntil(dto.validUntil());
            quote.setDiscountPercent(dto.discountPercent() != null ? dto.discountPercent() : quote.getDiscountPercent());
            quote.getItems().clear();
            populateItems(quote, dto.items());
            quote.recalculate();
            return ResponseEntity.ok(QuoteVO.from(quoteRepository.save(quote)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<QuoteVO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return quoteRepository.findById(id).map(quote -> {
            quote.setStatus(Quote.QuoteStatus.valueOf(body.get("status")));
            return ResponseEntity.ok(QuoteVO.from(quoteRepository.save(quote)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (quoteRepository.existsById(id)) {
            quoteRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private void populateItems(Quote quote, List<QuoteDTO.QuoteItemDTO> itemDTOs) {
        if (itemDTOs == null) return;
        for (QuoteDTO.QuoteItemDTO itemDto : itemDTOs) {
            QuoteItem item = new QuoteItem();
            item.setQuote(quote);
            if (itemDto.productId() != null) {
                Product product = productRepository.findById(itemDto.productId()).orElse(null);
                if (product != null) {
                    item.setProduct(product);
                    item.setProductName(product.getName());
                    item.setUnitPrice(itemDto.unitPrice() != null ? itemDto.unitPrice() : product.getPrice());
                }
            } else {
                item.setProductName(itemDto.productName());
                item.setUnitPrice(itemDto.unitPrice() != null ? itemDto.unitPrice() : BigDecimal.ZERO);
            }
            item.setQuantity(itemDto.quantity() > 0 ? itemDto.quantity() : 1);
            item.calculate();
            quote.getItems().add(item);
        }
    }

    private String generateQuoteNumber() {
        String prefix = "Q-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long count = quoteRepository.countByQuoteNumberStartingWith(prefix);
        return prefix + String.format("%03d", count + 1);
    }
}

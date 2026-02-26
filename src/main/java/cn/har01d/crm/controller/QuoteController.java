package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Product;
import cn.har01d.crm.entity.Quote;
import cn.har01d.crm.entity.QuoteItem;
import cn.har01d.crm.repository.ProductRepository;
import cn.har01d.crm.repository.QuoteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteRepository quoteRepository;
    private final ProductRepository productRepository;

    public QuoteController(QuoteRepository quoteRepository, ProductRepository productRepository) {
        this.quoteRepository = quoteRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Quote> list(@RequestParam(required = false) Long customerId,
                            @RequestParam(required = false) Quote.QuoteStatus status) {
        if (customerId != null) {
            return quoteRepository.findByCustomerId(customerId);
        }
        if (status != null) {
            return quoteRepository.findByStatus(status);
        }
        return quoteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Quote> get(@PathVariable Long id) {
        return quoteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Quote create(@RequestBody QuoteRequest request) {
        Quote quote = new Quote();
        quote.setQuoteNumber(generateQuoteNumber());
        quote.setCustomer(request.customer != null ? request.customer : null);
        quote.setStatus(request.status != null ? request.status : Quote.QuoteStatus.DRAFT);
        quote.setNotes(request.notes);
        quote.setValidUntil(request.validUntil);
        quote.setDiscountPercent(request.discountPercent != null ? request.discountPercent : BigDecimal.ZERO);

        if (request.items != null) {
            for (QuoteItemRequest itemReq : request.items) {
                QuoteItem item = new QuoteItem();
                item.setQuote(quote);
                if (itemReq.productId != null) {
                    Product product = productRepository.findById(itemReq.productId).orElse(null);
                    if (product != null) {
                        item.setProduct(product);
                        item.setProductName(product.getName());
                        item.setUnitPrice(itemReq.unitPrice != null ? itemReq.unitPrice : product.getPrice());
                    }
                } else {
                    item.setProductName(itemReq.productName);
                    item.setUnitPrice(itemReq.unitPrice != null ? itemReq.unitPrice : BigDecimal.ZERO);
                }
                item.setQuantity(itemReq.quantity > 0 ? itemReq.quantity : 1);
                item.calculate();
                quote.getItems().add(item);
            }
        }

        quote.recalculate();
        return quoteRepository.save(quote);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Quote> update(@PathVariable Long id, @RequestBody QuoteRequest request) {
        return quoteRepository.findById(id).map(quote -> {
            if (request.customer != null) quote.setCustomer(request.customer);
            if (request.status != null) quote.setStatus(request.status);
            quote.setNotes(request.notes);
            quote.setValidUntil(request.validUntil);
            quote.setDiscountPercent(request.discountPercent != null ? request.discountPercent : quote.getDiscountPercent());

            quote.getItems().clear();
            if (request.items != null) {
                for (QuoteItemRequest itemReq : request.items) {
                    QuoteItem item = new QuoteItem();
                    item.setQuote(quote);
                    if (itemReq.productId != null) {
                        Product product = productRepository.findById(itemReq.productId).orElse(null);
                        if (product != null) {
                            item.setProduct(product);
                            item.setProductName(product.getName());
                            item.setUnitPrice(itemReq.unitPrice != null ? itemReq.unitPrice : product.getPrice());
                        }
                    } else {
                        item.setProductName(itemReq.productName);
                        item.setUnitPrice(itemReq.unitPrice != null ? itemReq.unitPrice : BigDecimal.ZERO);
                    }
                    item.setQuantity(itemReq.quantity > 0 ? itemReq.quantity : 1);
                    item.calculate();
                    quote.getItems().add(item);
                }
            }

            quote.recalculate();
            return ResponseEntity.ok(quoteRepository.save(quote));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Quote> updateStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return quoteRepository.findById(id).map(quote -> {
            quote.setStatus(request.status);
            return ResponseEntity.ok(quoteRepository.save(quote));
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

    private String generateQuoteNumber() {
        String prefix = "Q-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long count = quoteRepository.countByQuoteNumberStartingWith(prefix);
        return prefix + String.format("%03d", count + 1);
    }

    public static class QuoteRequest {
        public cn.har01d.crm.entity.Customer customer;
        public Quote.QuoteStatus status;
        public String notes;
        public LocalDate validUntil;
        public BigDecimal discountPercent;
        public List<QuoteItemRequest> items;
    }

    public static class QuoteItemRequest {
        public Long productId;
        public String productName;
        public BigDecimal unitPrice;
        public int quantity;
    }

    public static class StatusRequest {
        public Quote.QuoteStatus status;
    }
}

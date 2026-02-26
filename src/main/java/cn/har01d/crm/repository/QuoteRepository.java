package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Quote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuoteRepository extends JpaRepository<Quote, Long> {
    List<Quote> findByCustomerId(Long customerId);
    Page<Quote> findByCustomerId(Long customerId, Pageable pageable);
    List<Quote> findByStatus(Quote.QuoteStatus status);
    Page<Quote> findByStatus(Quote.QuoteStatus status, Pageable pageable);
    long countByQuoteNumberStartingWith(String prefix);
}

package cn.har01d.crm.repository;

import cn.har01d.crm.entity.CurrencyRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {
    Optional<CurrencyRate> findByCode(String code);
    List<CurrencyRate> findByEnabledOrderBySortOrder(boolean enabled);
    Optional<CurrencyRate> findByBaseCurrencyTrue();
    boolean existsByCode(String code);
}

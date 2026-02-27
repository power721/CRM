package cn.har01d.crm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "currency_rates")
public class CurrencyRate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(length = 3)
    private String code; // ISO 4217: USD, EUR, CNY, JPY, KRW, GBP...

    private String name; // display name

    private String symbol; // $, €, ¥, ₩, £

    private BigDecimal rateToBase = BigDecimal.ONE; // exchange rate to base currency

    private boolean baseCurrency = false; // only one should be true

    private boolean enabled = true;

    private int sortOrder;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { updatedAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public BigDecimal getRateToBase() { return rateToBase; }
    public void setRateToBase(BigDecimal rateToBase) { this.rateToBase = rateToBase; }
    public boolean isBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(boolean baseCurrency) { this.baseCurrency = baseCurrency; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Deal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface DealRepository extends JpaRepository<Deal, Long> {
    List<Deal> findByCustomerId(Long customerId);
    Page<Deal> findByCustomerId(Long customerId, Pageable pageable);
    List<Deal> findByStage(Deal.DealStage stage);
    Page<Deal> findByStage(Deal.DealStage stage, Pageable pageable);
    List<Deal> findByTitleContainingIgnoreCase(String title);
    long countByStage(Deal.DealStage stage);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Deal d WHERE d.stage = 'CLOSED_WON'")
    BigDecimal totalWonAmount();

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Deal d WHERE d.stage NOT IN ('CLOSED_WON', 'CLOSED_LOST')")
    BigDecimal totalPipelineAmount();
}

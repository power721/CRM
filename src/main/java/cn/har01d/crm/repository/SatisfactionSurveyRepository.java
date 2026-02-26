package cn.har01d.crm.repository;

import cn.har01d.crm.entity.SatisfactionSurvey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SatisfactionSurveyRepository extends JpaRepository<SatisfactionSurvey, Long> {
    Page<SatisfactionSurvey> findByCustomerId(Long customerId, Pageable pageable);
    Page<SatisfactionSurvey> findByTicketId(Long ticketId, Pageable pageable);
    Page<SatisfactionSurvey> findByRating(int rating, Pageable pageable);
    long countByRating(int rating);
    @Query("SELECT AVG(s.rating) FROM SatisfactionSurvey s")
    Double getAverageRating();
}

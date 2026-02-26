package cn.har01d.crm.repository;

import cn.har01d.crm.entity.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {
    List<EmailTemplate> findByActiveTrue();
    List<EmailTemplate> findByCategory(EmailTemplate.TemplateCategory category);
}

package cn.har01d.crm.repository;

import cn.har01d.crm.entity.KnowledgeArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {
    Page<KnowledgeArticle> findByStatus(KnowledgeArticle.ArticleStatus status, Pageable pageable);
    Page<KnowledgeArticle> findByCategory(KnowledgeArticle.ArticleCategory category, Pageable pageable);
    Page<KnowledgeArticle> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<KnowledgeArticle> findByStatusAndTitleContainingIgnoreCase(KnowledgeArticle.ArticleStatus status, String title, Pageable pageable);
    List<KnowledgeArticle> findByStatusOrderByViewCountDesc(KnowledgeArticle.ArticleStatus status);
}

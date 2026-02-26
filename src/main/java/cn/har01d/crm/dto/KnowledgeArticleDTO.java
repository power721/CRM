package cn.har01d.crm.dto;

import cn.har01d.crm.entity.KnowledgeArticle;
import jakarta.validation.constraints.NotBlank;

public record KnowledgeArticleDTO(
        @NotBlank String title,
        String content,
        KnowledgeArticle.ArticleCategory category,
        String tags,
        Long authorId
) {}

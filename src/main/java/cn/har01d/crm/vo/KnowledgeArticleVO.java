package cn.har01d.crm.vo;

import cn.har01d.crm.entity.KnowledgeArticle;

import java.time.LocalDateTime;

public record KnowledgeArticleVO(
        Long id,
        String title,
        String content,
        KnowledgeArticle.ArticleCategory category,
        KnowledgeArticle.ArticleStatus status,
        String tags,
        int viewCount,
        int helpfulCount,
        AuthorRef author,
        LocalDateTime publishedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record AuthorRef(Long id, String displayName) {}

    public static KnowledgeArticleVO from(KnowledgeArticle a) {
        AuthorRef aRef = a.getAuthor() != null
                ? new AuthorRef(a.getAuthor().getId(), a.getAuthor().getDisplayName()) : null;
        return new KnowledgeArticleVO(a.getId(), a.getTitle(), a.getContent(), a.getCategory(),
                a.getStatus(), a.getTags(), a.getViewCount(), a.getHelpfulCount(),
                aRef, a.getPublishedAt(), a.getCreatedAt(), a.getUpdatedAt());
    }
}

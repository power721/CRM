package cn.har01d.crm.controller;

import cn.har01d.crm.dto.KnowledgeArticleDTO;
import cn.har01d.crm.entity.KnowledgeArticle;
import cn.har01d.crm.repository.KnowledgeArticleRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.KnowledgeArticleVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeArticleController {

    private final KnowledgeArticleRepository repository;
    private final UserRepository userRepository;

    public KnowledgeArticleController(KnowledgeArticleRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<KnowledgeArticleVO> list(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) KnowledgeArticle.ArticleStatus status,
                                          @RequestParam(required = false) KnowledgeArticle.ArticleCategory category,
                                          Pageable pageable) {
        Page<KnowledgeArticle> articles;
        if (search != null && !search.isBlank() && status != null) {
            articles = repository.findByStatusAndTitleContainingIgnoreCase(status, search, pageable);
        } else if (search != null && !search.isBlank()) {
            articles = repository.findByTitleContainingIgnoreCase(search, pageable);
        } else if (status != null) {
            articles = repository.findByStatus(status, pageable);
        } else if (category != null) {
            articles = repository.findByCategory(category, pageable);
        } else {
            articles = repository.findAll(pageable);
        }
        return articles.map(KnowledgeArticleVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<KnowledgeArticleVO> get(@PathVariable Long id) {
        return repository.findById(id).map(a -> {
            a.setViewCount(a.getViewCount() + 1);
            repository.save(a);
            return ResponseEntity.ok(KnowledgeArticleVO.from(a));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public KnowledgeArticleVO create(@Valid @RequestBody KnowledgeArticleDTO dto) {
        KnowledgeArticle a = new KnowledgeArticle();
        applyDto(a, dto);
        return KnowledgeArticleVO.from(repository.save(a));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<KnowledgeArticleVO> update(@PathVariable Long id, @Valid @RequestBody KnowledgeArticleDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(KnowledgeArticleVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<KnowledgeArticleVO> publish(@PathVariable Long id) {
        return repository.findById(id).map(a -> {
            a.setStatus(KnowledgeArticle.ArticleStatus.PUBLISHED);
            a.setPublishedAt(LocalDateTime.now());
            return ResponseEntity.ok(KnowledgeArticleVO.from(repository.save(a)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<KnowledgeArticleVO> archive(@PathVariable Long id) {
        return repository.findById(id).map(a -> {
            a.setStatus(KnowledgeArticle.ArticleStatus.ARCHIVED);
            return ResponseEntity.ok(KnowledgeArticleVO.from(repository.save(a)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/helpful")
    public ResponseEntity<KnowledgeArticleVO> markHelpful(@PathVariable Long id) {
        return repository.findById(id).map(a -> {
            a.setHelpfulCount(a.getHelpfulCount() + 1);
            return ResponseEntity.ok(KnowledgeArticleVO.from(repository.save(a)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    private void applyDto(KnowledgeArticle a, KnowledgeArticleDTO dto) {
        a.setTitle(dto.title());
        a.setContent(dto.content());
        a.setCategory(dto.category() != null ? dto.category() : KnowledgeArticle.ArticleCategory.GENERAL);
        a.setTags(dto.tags());
        if (dto.authorId() != null) userRepository.findById(dto.authorId()).ifPresent(a::setAuthor);
    }
}

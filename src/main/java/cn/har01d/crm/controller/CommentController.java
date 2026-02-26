package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Comment;
import cn.har01d.crm.repository.CommentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentRepository repository;

    public CommentController(CommentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Comment> list(@RequestParam String entityType, @RequestParam Long entityId) {
        return repository.findByEntityTypeAndEntityIdOrderByCreatedAtDesc(entityType, entityId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    public Comment create(@Valid @RequestBody CreateCommentRequest req) {
        Comment comment = new Comment();
        comment.setContent(req.content());
        comment.setEntityType(req.entityType());
        comment.setEntityId(req.entityId());
        comment.setAuthor(getCurrentUsername());
        return repository.save(comment);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Comment> update(@PathVariable Long id, @RequestBody UpdateCommentRequest req) {
        return repository.findById(id).map(existing -> {
            existing.setContent(req.content());
            return ResponseEntity.ok(repository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails ud) {
            return ud.getUsername();
        }
        return "unknown";
    }

    record CreateCommentRequest(@NotBlank String content, @NotBlank String entityType, Long entityId) {}
    record UpdateCommentRequest(@NotBlank String content) {}
}

package cn.har01d.crm.controller;

import cn.har01d.crm.entity.User;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.vo.NotificationVO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<NotificationVO> list(@RequestParam(defaultValue = "false") boolean unreadOnly) {
        User user = getCurrentUser();
        return (unreadOnly
                ? notificationService.getUnreadForUser(user)
                : notificationService.getForUser(user)
        ).stream().map(NotificationVO::from).toList();
    }

    @GetMapping("/count")
    public Map<String, Long> unreadCount() {
        User user = getCurrentUser();
        return Map.of("count", notificationService.countUnread(user));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markRead(@PathVariable Long id) {
        notificationService.markRead(id, getCurrentUser());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllRead() {
        notificationService.markAllRead(getCurrentUser());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.delete(id, getCurrentUser());
        return ResponseEntity.noContent().build();
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = ((UserDetails) auth.getPrincipal()).getUsername();
        return userRepository.findByUsername(username).orElseThrow();
    }
}

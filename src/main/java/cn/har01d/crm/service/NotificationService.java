package cn.har01d.crm.service;

import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.entity.User;
import cn.har01d.crm.repository.NotificationRepository;
import cn.har01d.crm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:noreply@crm.com}")
    private String mailFrom;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    public Notification create(Notification.NotificationType type, String title, String message, String link, User recipient) {
        Notification n = new Notification();
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setLink(link);
        n.setRecipient(recipient);
        notificationRepository.save(n);

        if (mailEnabled && recipient.getEmail() != null && !recipient.getEmail().isBlank()) {
            sendEmail(recipient.getEmail(), title, message);
            n.setEmailSent(true);
            notificationRepository.save(n);
        }

        return n;
    }

    public Notification createNotification(User recipient, Notification.NotificationType type, String title, String message, String link) {
        return create(type, title, message, link, recipient);
    }

    public void notifyUser(Long userId, Notification.NotificationType type, String title, String message, String link) {
        userRepository.findById(userId).ifPresent(u -> create(type, title, message, link, u));
    }

    public void notifyAllManagers(Notification.NotificationType type, String title, String message, String link) {
        userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r ->
                        r.getName().name().equals("ROLE_ADMIN") || r.getName().name().equals("ROLE_MANAGER")))
                .forEach(u -> create(type, title, message, link, u));
    }

    public void notifyAll(Notification.NotificationType type, String title, String message, String link) {
        userRepository.findAll().forEach(u -> create(type, title, message, link, u));
    }

    public List<Notification> getForUser(User user) {
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(user);
    }

    public List<Notification> getUnreadForUser(User user) {
        return notificationRepository.findByRecipientAndReadFalseOrderByCreatedAtDesc(user);
    }

    public long countUnread(User user) {
        return notificationRepository.countByRecipientAndReadFalse(user);
    }

    public void markRead(Long id, User user) {
        notificationRepository.findById(id).ifPresent(n -> {
            if (n.getRecipient().getId().equals(user.getId())) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        });
    }

    public void markAllRead(User user) {
        notificationRepository.findByRecipientAndReadFalseOrderByCreatedAtDesc(user)
                .forEach(n -> {
                    n.setRead(true);
                    notificationRepository.save(n);
                });
    }

    public void delete(Long id, User user) {
        notificationRepository.findById(id).ifPresent(n -> {
            if (n.getRecipient().getId().equals(user.getId())) {
                notificationRepository.delete(n);
            }
        });
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(to);
            msg.setSubject("[CRM] " + subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            // Log but don't fail - email is best-effort
            System.err.println("Failed to send email notification: " + e.getMessage());
        }
    }
}

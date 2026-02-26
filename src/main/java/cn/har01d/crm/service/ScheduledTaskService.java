package cn.har01d.crm.service;

import cn.har01d.crm.entity.Activity;
import cn.har01d.crm.entity.Quote;
import cn.har01d.crm.entity.WorkflowRule;
import cn.har01d.crm.repository.ActivityRepository;
import cn.har01d.crm.repository.QuoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);

    private final ActivityRepository activityRepository;
    private final QuoteRepository quoteRepository;
    private final WorkflowService workflowService;

    public ScheduledTaskService(ActivityRepository activityRepository,
                                QuoteRepository quoteRepository,
                                WorkflowService workflowService) {
        this.activityRepository = activityRepository;
        this.quoteRepository = quoteRepository;
        this.workflowService = workflowService;
    }

    @Scheduled(fixedRate = 3600000)
    public void checkOverdueActivities() {
        List<Activity> overdue = activityRepository.findByCompletedFalseOrderByDueDateAsc()
                .stream()
                .filter(a -> a.getDueDate() != null && a.getDueDate().isBefore(LocalDateTime.now()))
                .toList();

        for (Activity activity : overdue) {
            Map<String, Object> ctx = new HashMap<>();
            ctx.put("entityType", "activity");
            ctx.put("entityId", activity.getId());
            ctx.put("entityName", activity.getSubject());
            ctx.put("activityType", activity.getType().name());
            if (activity.getCustomer() != null) {
                ctx.put("customerId", activity.getCustomer().getId());
            }
            workflowService.fireTrigger(WorkflowRule.TriggerType.ACTIVITY_OVERDUE, ctx);
        }

        if (!overdue.isEmpty()) {
            log.info("Checked {} overdue activities", overdue.size());
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void checkExpiringQuotes() {
        List<Quote> expiring = quoteRepository.findByStatus(Quote.QuoteStatus.SENT)
                .stream()
                .filter(q -> q.getValidUntil() != null && !q.getValidUntil().isAfter(LocalDate.now()))
                .toList();

        for (Quote quote : expiring) {
            quote.setStatus(Quote.QuoteStatus.EXPIRED);
            quoteRepository.save(quote);

            Map<String, Object> ctx = new HashMap<>();
            ctx.put("entityType", "quote");
            ctx.put("entityId", quote.getId());
            ctx.put("entityName", quote.getQuoteNumber());
            if (quote.getCustomer() != null) {
                ctx.put("customerId", quote.getCustomer().getId());
            }
            workflowService.fireTrigger(WorkflowRule.TriggerType.QUOTE_EXPIRED, ctx);
        }

        if (!expiring.isEmpty()) {
            log.info("Expired {} quotes", expiring.size());
        }
    }
}

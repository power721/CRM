package cn.har01d.crm.service;

import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.ActivityRepository;
import cn.har01d.crm.repository.ContractRepository;
import cn.har01d.crm.repository.FollowUpPlanRepository;
import cn.har01d.crm.repository.PaymentRepository;
import cn.har01d.crm.repository.QuoteRepository;
import cn.har01d.crm.service.NotificationService;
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
    private final ContractRepository contractRepository;
    private final PaymentRepository paymentRepository;
    private final FollowUpPlanRepository followUpPlanRepository;
    private final WorkflowService workflowService;
    private final NotificationService notificationService;

    public ScheduledTaskService(ActivityRepository activityRepository,
                                QuoteRepository quoteRepository,
                                ContractRepository contractRepository,
                                PaymentRepository paymentRepository,
                                FollowUpPlanRepository followUpPlanRepository,
                                WorkflowService workflowService,
                                NotificationService notificationService) {
        this.activityRepository = activityRepository;
        this.quoteRepository = quoteRepository;
        this.contractRepository = contractRepository;
        this.paymentRepository = paymentRepository;
        this.followUpPlanRepository = followUpPlanRepository;
        this.workflowService = workflowService;
        this.notificationService = notificationService;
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

    @Scheduled(fixedRate = 3600000)
    public void checkExpiredContracts() {
        List<Contract> expired = contractRepository.findByStatusAndEndDateBefore(
                Contract.ContractStatus.ACTIVE, LocalDate.now());
        for (Contract contract : expired) {
            contract.setStatus(Contract.ContractStatus.EXPIRED);
            contractRepository.save(contract);
            notificationService.notifyAllManagers(Notification.NotificationType.GENERAL,
                    "Contract Expired: " + contract.getContractNumber(),
                    "Contract '" + contract.getTitle() + "' has expired.",
                    "/contracts");
        }
        if (!expired.isEmpty()) {
            log.info("Expired {} contracts", expired.size());
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void checkExpiringContracts() {
        List<Contract> expiringSoon = contractRepository.findByStatusAndEndDateBetween(
                Contract.ContractStatus.ACTIVE, LocalDate.now(), LocalDate.now().plusDays(7));
        for (Contract contract : expiringSoon) {
            notificationService.notifyAllManagers(Notification.NotificationType.GENERAL,
                    "Contract Expiring Soon: " + contract.getContractNumber(),
                    "Contract '" + contract.getTitle() + "' expires on " + contract.getEndDate() + ".",
                    "/contracts");
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void checkOverduePayments() {
        List<Payment> overdue = paymentRepository.findByStatusAndDueDateBefore(
                Payment.PaymentStatus.PENDING, LocalDate.now());
        for (Payment payment : overdue) {
            payment.setStatus(Payment.PaymentStatus.OVERDUE);
            paymentRepository.save(payment);
            String contractNum = payment.getContract() != null ? payment.getContract().getContractNumber() : "N/A";
            notificationService.notifyAllManagers(Notification.NotificationType.GENERAL,
                    "Payment Overdue: " + contractNum,
                    "Payment of " + payment.getAmount() + " for contract " + contractNum + " is overdue.",
                    "/payments");
        }
        if (!overdue.isEmpty()) {
            log.info("Marked {} payments as overdue", overdue.size());
        }
    }

    @Scheduled(fixedRate = 600000)
    public void checkFollowUpPlanReminders() {
        List<FollowUpPlan> toRemind = followUpPlanRepository
                .findByRemindedFalseAndReminderTimeBefore(LocalDateTime.now());
        for (FollowUpPlan plan : toRemind) {
            plan.setReminded(true);
            followUpPlanRepository.save(plan);
            if (plan.getUser() != null) {
                String customerName = plan.getCustomer() != null ? plan.getCustomer().getName() : "";
                notificationService.notifyUser(plan.getUser().getId(),
                        Notification.NotificationType.GENERAL,
                        "Follow-up Reminder: " + plan.getSubject(),
                        "Reminder: Follow up with customer '" + customerName + "' - " + plan.getSubject(),
                        "/customers/" + (plan.getCustomer() != null ? plan.getCustomer().getId() : "") + "/detail");
            }
        }
        if (!toRemind.isEmpty()) {
            log.info("Sent {} follow-up plan reminders", toRemind.size());
        }
    }

    @Scheduled(fixedRate = 3600000)
    public void checkOverdueFollowUpPlans() {
        List<FollowUpPlan> overduePlans = followUpPlanRepository
                .findByStatusAndPlannedTimeBefore(FollowUpPlan.PlanStatus.PENDING, LocalDateTime.now());
        for (FollowUpPlan plan : overduePlans) {
            plan.setStatus(FollowUpPlan.PlanStatus.OVERDUE);
            followUpPlanRepository.save(plan);
        }
        if (!overduePlans.isEmpty()) {
            log.info("Marked {} follow-up plans as overdue", overduePlans.size());
        }
    }
}

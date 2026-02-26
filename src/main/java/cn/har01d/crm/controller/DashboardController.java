package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Deal;
import cn.har01d.crm.repository.ActivityRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.ContactRepository;
import cn.har01d.crm.repository.DealRepository;
import cn.har01d.crm.vo.ActivityVO;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final CustomerRepository customerRepository;
    private final ContactRepository contactRepository;
    private final DealRepository dealRepository;
    private final ActivityRepository activityRepository;

    public DashboardController(CustomerRepository customerRepository,
                               ContactRepository contactRepository,
                               DealRepository dealRepository,
                               ActivityRepository activityRepository) {
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
        this.dealRepository = dealRepository;
        this.activityRepository = activityRepository;
    }

    @GetMapping
    public Map<String, Object> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalCustomers", customerRepository.count());
        data.put("totalContacts", contactRepository.count());
        data.put("totalDeals", dealRepository.count());
        data.put("openDeals", dealRepository.countByStage(Deal.DealStage.QUALIFICATION)
                + dealRepository.countByStage(Deal.DealStage.PROPOSAL)
                + dealRepository.countByStage(Deal.DealStage.NEGOTIATION));
        data.put("wonDeals", dealRepository.countByStage(Deal.DealStage.CLOSED_WON));
        data.put("totalRevenue", dealRepository.totalWonAmount());
        data.put("pipelineValue", dealRepository.totalPipelineAmount());
        data.put("recentActivities", activityRepository.findTop10ByOrderByCreatedAtDesc().stream().map(ActivityVO::from).toList());
        data.put("pendingActivities", activityRepository.findByCompletedFalseOrderByDueDateAsc().size());
        data.put("customersByStatus", Map.of(
                "LEAD", customerRepository.countByStatus(Customer.CustomerStatus.LEAD),
                "PROSPECT", customerRepository.countByStatus(Customer.CustomerStatus.PROSPECT),
                "CUSTOMER", customerRepository.countByStatus(Customer.CustomerStatus.CUSTOMER),
                "INACTIVE", customerRepository.countByStatus(Customer.CustomerStatus.INACTIVE)
        ));
        data.put("dealsByStage", Map.of(
                "QUALIFICATION", dealRepository.countByStage(Deal.DealStage.QUALIFICATION),
                "PROPOSAL", dealRepository.countByStage(Deal.DealStage.PROPOSAL),
                "NEGOTIATION", dealRepository.countByStage(Deal.DealStage.NEGOTIATION),
                "CLOSED_WON", dealRepository.countByStage(Deal.DealStage.CLOSED_WON),
                "CLOSED_LOST", dealRepository.countByStage(Deal.DealStage.CLOSED_LOST)
        ));
        return data;
    }
}

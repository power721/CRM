package cn.har01d.crm.service;

import cn.har01d.crm.entity.Campaign;
import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Deal;
import cn.har01d.crm.entity.Lead;
import cn.har01d.crm.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final DealRepository dealRepository;
    private final CustomerRepository customerRepository;
    private final ActivityRepository activityRepository;
    private final LeadRepository leadRepository;
    private final CampaignRepository campaignRepository;

    public ReportService(DealRepository dealRepository,
                         CustomerRepository customerRepository,
                         ActivityRepository activityRepository,
                         LeadRepository leadRepository,
                         CampaignRepository campaignRepository) {
        this.dealRepository = dealRepository;
        this.customerRepository = customerRepository;
        this.activityRepository = activityRepository;
        this.leadRepository = leadRepository;
        this.campaignRepository = campaignRepository;
    }

    public Map<String, Object> getSalesTrends(int months) {
        List<Deal> allDeals = dealRepository.findAll();
        LocalDate now = LocalDate.now();

        List<String> labels = new ArrayList<>();
        List<BigDecimal> wonAmounts = new ArrayList<>();
        List<Long> wonCounts = new ArrayList<>();
        List<BigDecimal> createdAmounts = new ArrayList<>();
        List<Long> createdCounts = new ArrayList<>();

        for (int i = months - 1; i >= 0; i--) {
            YearMonth ym = YearMonth.from(now.minusMonths(i));
            labels.add(ym.toString());

            BigDecimal wonAmt = BigDecimal.ZERO;
            long wonCnt = 0;
            BigDecimal createdAmt = BigDecimal.ZERO;
            long createdCnt = 0;

            for (Deal d : allDeals) {
                if (d.getCreatedAt() != null) {
                    YearMonth dealMonth = YearMonth.from(d.getCreatedAt());
                    if (dealMonth.equals(ym)) {
                        createdCnt++;
                        createdAmt = createdAmt.add(d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO);
                    }
                }
                if (d.getStage() == Deal.DealStage.CLOSED_WON && d.getUpdatedAt() != null) {
                    YearMonth wonMonth = YearMonth.from(d.getUpdatedAt());
                    if (wonMonth.equals(ym)) {
                        wonCnt++;
                        wonAmt = wonAmt.add(d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO);
                    }
                }
            }

            wonAmounts.add(wonAmt);
            wonCounts.add(wonCnt);
            createdAmounts.add(createdAmt);
            createdCounts.add(createdCnt);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("labels", labels);
        result.put("wonAmounts", wonAmounts);
        result.put("wonCounts", wonCounts);
        result.put("createdAmounts", createdAmounts);
        result.put("createdCounts", createdCounts);
        return result;
    }

    public Map<String, Object> getPerformanceReport() {
        List<Deal> allDeals = dealRepository.findAll();
        long totalDeals = allDeals.size();
        long wonDeals = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON).count();
        long lostDeals = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_LOST).count();
        long openDeals = totalDeals - wonDeals - lostDeals;

        BigDecimal totalWon = allDeals.stream()
                .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON)
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPipeline = allDeals.stream()
                .filter(d -> d.getStage() != Deal.DealStage.CLOSED_WON && d.getStage() != Deal.DealStage.CLOSED_LOST)
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgDealSize = wonDeals > 0 ? totalWon.divide(BigDecimal.valueOf(wonDeals), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        Map<String, Long> stageDistribution = new LinkedHashMap<>();
        for (Deal.DealStage stage : Deal.DealStage.values()) {
            stageDistribution.put(stage.name(), allDeals.stream().filter(d -> d.getStage() == stage).count());
        }

        Map<String, BigDecimal> stageValues = new LinkedHashMap<>();
        for (Deal.DealStage stage : Deal.DealStage.values()) {
            BigDecimal stageTotal = allDeals.stream()
                    .filter(d -> d.getStage() == stage)
                    .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stageValues.put(stage.name(), stageTotal);
        }

        long totalCustomers = customerRepository.count();
        Map<String, Long> customerStatusDist = new LinkedHashMap<>();
        for (Customer.CustomerStatus status : Customer.CustomerStatus.values()) {
            customerStatusDist.put(status.name(), customerRepository.countByStatus(status));
        }

        long totalActivities = activityRepository.count();
        long completedActivities = activityRepository.findAll().stream().filter(a -> a.isCompleted()).count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalDeals", totalDeals);
        result.put("wonDeals", wonDeals);
        result.put("lostDeals", lostDeals);
        result.put("openDeals", openDeals);
        result.put("totalWonAmount", totalWon);
        result.put("totalPipelineAmount", totalPipeline);
        result.put("avgDealSize", avgDealSize);
        result.put("stageDistribution", stageDistribution);
        result.put("stageValues", stageValues);
        result.put("totalCustomers", totalCustomers);
        result.put("customerStatusDistribution", customerStatusDist);
        result.put("totalActivities", totalActivities);
        result.put("completedActivities", completedActivities);
        return result;
    }

    public Map<String, Object> getConversionAnalysis() {
        List<Deal> allDeals = dealRepository.findAll();
        long total = allDeals.size();
        if (total == 0) {
            Map<String, Object> empty = new LinkedHashMap<>();
            empty.put("totalDeals", 0);
            empty.put("stages", List.of());
            empty.put("overallWinRate", 0);
            empty.put("overallLossRate", 0);
            return empty;
        }

        long qualification = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.QUALIFICATION).count();
        long proposal = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.PROPOSAL).count();
        long negotiation = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.NEGOTIATION).count();
        long won = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON).count();
        long lost = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_LOST).count();

        long reachedProposal = proposal + negotiation + won + lost;
        long reachedNegotiation = negotiation + won + lost;
        long reachedClosed = won + lost;

        List<Map<String, Object>> stages = new ArrayList<>();
        stages.add(stageData("QUALIFICATION", total, total));
        stages.add(stageData("PROPOSAL", reachedProposal, total));
        stages.add(stageData("NEGOTIATION", reachedNegotiation, total));
        stages.add(stageData("CLOSED_WON", won, total));
        stages.add(stageData("CLOSED_LOST", lost, total));

        double winRate = reachedClosed > 0 ? (double) won / reachedClosed * 100 : 0;
        double overallWinRate = total > 0 ? (double) won / total * 100 : 0;
        double lossRate = reachedClosed > 0 ? (double) lost / reachedClosed * 100 : 0;

        List<Map<String, Object>> stageConversions = new ArrayList<>();
        stageConversions.add(Map.of("from", "QUALIFICATION", "to", "PROPOSAL",
                "rate", total > 0 ? round((double) reachedProposal / total * 100) : 0));
        stageConversions.add(Map.of("from", "PROPOSAL", "to", "NEGOTIATION",
                "rate", reachedProposal > 0 ? round((double) reachedNegotiation / reachedProposal * 100) : 0));
        stageConversions.add(Map.of("from", "NEGOTIATION", "to", "CLOSED",
                "rate", reachedNegotiation > 0 ? round((double) reachedClosed / reachedNegotiation * 100) : 0));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalDeals", total);
        result.put("stages", stages);
        result.put("stageConversions", stageConversions);
        result.put("winRate", round(winRate));
        result.put("overallWinRate", round(overallWinRate));
        result.put("lossRate", round(lossRate));
        return result;
    }

    private Map<String, Object> stageData(String name, long count, long total) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("stage", name);
        m.put("count", count);
        m.put("percentage", total > 0 ? round((double) count / total * 100) : 0);
        return m;
    }

    public Map<String, Object> getSalesForecast() {
        List<Deal> allDeals = dealRepository.findAll();
        List<Deal> openDeals = allDeals.stream()
                .filter(d -> d.getStage() != Deal.DealStage.CLOSED_WON && d.getStage() != Deal.DealStage.CLOSED_LOST)
                .toList();

        BigDecimal totalPipeline = BigDecimal.ZERO;
        BigDecimal weightedPipeline = BigDecimal.ZERO;

        Map<String, BigDecimal> forecastByStage = new LinkedHashMap<>();
        Map<String, BigDecimal> weightedByStage = new LinkedHashMap<>();
        Map<String, Long> countByStage = new LinkedHashMap<>();

        for (Deal.DealStage stage : List.of(Deal.DealStage.QUALIFICATION, Deal.DealStage.PROPOSAL, Deal.DealStage.NEGOTIATION)) {
            forecastByStage.put(stage.name(), BigDecimal.ZERO);
            weightedByStage.put(stage.name(), BigDecimal.ZERO);
            countByStage.put(stage.name(), 0L);
        }

        // Monthly forecast
        Map<String, BigDecimal> monthlyForecast = new LinkedHashMap<>();
        Map<String, BigDecimal> monthlyWeighted = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = YearMonth.from(now.plusMonths(i));
            monthlyForecast.put(ym.toString(), BigDecimal.ZERO);
            monthlyWeighted.put(ym.toString(), BigDecimal.ZERO);
        }

        for (Deal deal : openDeals) {
            BigDecimal amt = deal.getAmount() != null ? deal.getAmount() : BigDecimal.ZERO;
            totalPipeline = totalPipeline.add(amt);

            int prob = deal.getProbability() != null ? deal.getProbability() : getDefaultProbability(deal.getStage());
            BigDecimal weighted = amt.multiply(BigDecimal.valueOf(prob)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            weightedPipeline = weightedPipeline.add(weighted);

            String stageName = deal.getStage().name();
            forecastByStage.merge(stageName, amt, BigDecimal::add);
            weightedByStage.merge(stageName, weighted, BigDecimal::add);
            countByStage.merge(stageName, 1L, Long::sum);

            if (deal.getExpectedCloseDate() != null) {
                YearMonth closeMonth = YearMonth.from(deal.getExpectedCloseDate());
                String key = closeMonth.toString();
                if (monthlyForecast.containsKey(key)) {
                    monthlyForecast.merge(key, amt, BigDecimal::add);
                    monthlyWeighted.merge(key, weighted, BigDecimal::add);
                }
            }
        }

        // Win rate for conversion estimation
        long totalClosed = allDeals.stream()
                .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON || d.getStage() == Deal.DealStage.CLOSED_LOST)
                .count();
        long wonCount = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON).count();
        double historicalWinRate = totalClosed > 0 ? (double) wonCount / totalClosed * 100 : 0;

        BigDecimal totalWon = allDeals.stream()
                .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON)
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalPipeline", totalPipeline);
        result.put("weightedPipeline", weightedPipeline);
        result.put("openDeals", openDeals.size());
        result.put("forecastByStage", forecastByStage);
        result.put("weightedByStage", weightedByStage);
        result.put("countByStage", countByStage);
        result.put("monthlyForecast", monthlyForecast);
        result.put("monthlyWeighted", monthlyWeighted);
        result.put("historicalWinRate", round(historicalWinRate));
        result.put("totalWon", totalWon);
        result.put("wonCount", wonCount);
        return result;
    }

    public Map<String, Object> getChannelAnalytics() {
        List<Lead> allLeads = leadRepository.findAll();
        List<Customer> allCustomers = customerRepository.findAll();
        List<Campaign> allCampaigns = campaignRepository.findAll();

        // Leads by source channel
        Map<String, Long> leadsByChannel = new LinkedHashMap<>();
        Map<String, Long> convertedByChannel = new LinkedHashMap<>();
        for (Lead.LeadSource src : Lead.LeadSource.values()) {
            long count = allLeads.stream().filter(l -> l.getSource() == src).count();
            long converted = allLeads.stream().filter(l -> l.getSource() == src && l.getStatus() == Lead.LeadStatus.CONVERTED).count();
            if (count > 0) {
                leadsByChannel.put(src.name(), count);
                convertedByChannel.put(src.name(), converted);
            }
        }

        // Customers by source
        Map<String, Long> customersBySource = new LinkedHashMap<>();
        for (Customer.CustomerSource src : Customer.CustomerSource.values()) {
            long count = allCustomers.stream().filter(c -> c.getSource() == src).count();
            if (count > 0) customersBySource.put(src.name(), count);
        }

        // Campaign stats
        long totalCampaigns = allCampaigns.size();
        long activeCampaigns = allCampaigns.stream().filter(c -> c.getStatus() == Campaign.CampaignStatus.RUNNING).count();
        int totalSent = allCampaigns.stream().mapToInt(Campaign::getSentCount).sum();
        int totalOpens = allCampaigns.stream().mapToInt(Campaign::getOpenCount).sum();
        int totalClicks = allCampaigns.stream().mapToInt(Campaign::getClickCount).sum();
        int totalConverts = allCampaigns.stream().mapToInt(Campaign::getConvertCount).sum();
        BigDecimal totalBudget = allCampaigns.stream()
                .map(c -> c.getBudget() != null ? c.getBudget() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCost = allCampaigns.stream()
                .map(c -> c.getActualCost() != null ? c.getActualCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Campaign by type
        Map<String, Long> campaignsByType = new LinkedHashMap<>();
        for (Campaign.CampaignType t : Campaign.CampaignType.values()) {
            long count = allCampaigns.stream().filter(c -> c.getType() == t).count();
            if (count > 0) campaignsByType.put(t.name(), count);
        }

        // Conversion rates
        double openRate = totalSent > 0 ? round((double) totalOpens / totalSent * 100) : 0;
        double clickRate = totalOpens > 0 ? round((double) totalClicks / totalOpens * 100) : 0;
        double convertRate = totalClicks > 0 ? round((double) totalConverts / totalClicks * 100) : 0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("leadsByChannel", leadsByChannel);
        result.put("convertedByChannel", convertedByChannel);
        result.put("customersBySource", customersBySource);
        result.put("totalCampaigns", totalCampaigns);
        result.put("activeCampaigns", activeCampaigns);
        result.put("totalSent", totalSent);
        result.put("totalOpens", totalOpens);
        result.put("totalClicks", totalClicks);
        result.put("totalConverts", totalConverts);
        result.put("totalBudget", totalBudget);
        result.put("totalCost", totalCost);
        result.put("campaignsByType", campaignsByType);
        result.put("openRate", openRate);
        result.put("clickRate", clickRate);
        result.put("convertRate", convertRate);
        result.put("totalLeads", allLeads.size());
        result.put("totalCustomers", allCustomers.size());
        return result;
    }

    private int getDefaultProbability(Deal.DealStage stage) {
        return switch (stage) {
            case QUALIFICATION -> 20;
            case PROPOSAL -> 50;
            case NEGOTIATION -> 75;
            case CLOSED_WON -> 100;
            case CLOSED_LOST -> 0;
        };
    }

    private double round(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}

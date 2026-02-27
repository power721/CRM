package cn.har01d.crm.service;

import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final DealRepository dealRepository;
    private final CustomerRepository customerRepository;
    private final ActivityRepository activityRepository;
    private final LeadRepository leadRepository;
    private final CampaignRepository campaignRepository;
    private final PaymentRepository paymentRepository;
    private final TicketRepository ticketRepository;
    private final SatisfactionSurveyRepository surveyRepository;

    public ReportService(DealRepository dealRepository,
                         CustomerRepository customerRepository,
                         ActivityRepository activityRepository,
                         LeadRepository leadRepository,
                         CampaignRepository campaignRepository,
                         PaymentRepository paymentRepository,
                         TicketRepository ticketRepository,
                         SatisfactionSurveyRepository surveyRepository) {
        this.dealRepository = dealRepository;
        this.customerRepository = customerRepository;
        this.activityRepository = activityRepository;
        this.leadRepository = leadRepository;
        this.campaignRepository = campaignRepository;
        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
        this.surveyRepository = surveyRepository;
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

    public Map<String, Object> getSalesFunnel() {
        List<Deal> allDeals = dealRepository.findAll();
        long total = allDeals.size();
        if (total == 0) {
            return Map.of("stages", List.of(), "totalDeals", 0, "totalValue", BigDecimal.ZERO);
        }

        long qualification = allDeals.stream().filter(d -> d.getStage().ordinal() >= Deal.DealStage.QUALIFICATION.ordinal()).count();
        long proposal = allDeals.stream().filter(d -> d.getStage().ordinal() >= Deal.DealStage.PROPOSAL.ordinal()).count();
        long negotiation = allDeals.stream().filter(d -> d.getStage().ordinal() >= Deal.DealStage.NEGOTIATION.ordinal()).count();
        long won = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON).count();
        long lost = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_LOST).count();
        long closed = won + lost;

        List<Map<String, Object>> stages = new ArrayList<>();
        stages.add(funnelStage("QUALIFICATION", qualification, total, sumAmount(allDeals, d -> true)));
        stages.add(funnelStage("PROPOSAL", proposal, total, sumAmount(allDeals, d -> d.getStage().ordinal() >= Deal.DealStage.PROPOSAL.ordinal())));
        stages.add(funnelStage("NEGOTIATION", negotiation, total, sumAmount(allDeals, d -> d.getStage().ordinal() >= Deal.DealStage.NEGOTIATION.ordinal())));
        stages.add(funnelStage("CLOSED_WON", won, total, sumAmount(allDeals, d -> d.getStage() == Deal.DealStage.CLOSED_WON)));

        // Stage-to-stage conversion rates
        List<Map<String, Object>> conversions = new ArrayList<>();
        conversions.add(Map.of("from", "QUALIFICATION", "to", "PROPOSAL", "rate", total > 0 ? round((double) proposal / total * 100) : 0));
        conversions.add(Map.of("from", "PROPOSAL", "to", "NEGOTIATION", "rate", proposal > 0 ? round((double) negotiation / proposal * 100) : 0));
        conversions.add(Map.of("from", "NEGOTIATION", "to", "CLOSED_WON", "rate", negotiation > 0 ? round((double) won / negotiation * 100) : 0));

        // Average time in each stage (days)
        Map<String, Object> avgCycleDays = new LinkedHashMap<>();
        for (Deal.DealStage stage : List.of(Deal.DealStage.QUALIFICATION, Deal.DealStage.PROPOSAL, Deal.DealStage.NEGOTIATION)) {
            List<Deal> stageDeals = allDeals.stream().filter(d -> d.getStage() == stage).toList();
            if (!stageDeals.isEmpty()) {
                double avg = stageDeals.stream()
                        .mapToLong(d -> ChronoUnit.DAYS.between(d.getCreatedAt().toLocalDate(), LocalDate.now()))
                        .average().orElse(0);
                avgCycleDays.put(stage.name(), Math.round(avg));
            }
        }
        // Won deals cycle time
        List<Deal> wonDeals = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON).toList();
        if (!wonDeals.isEmpty()) {
            double avgWonCycle = wonDeals.stream()
                    .mapToLong(d -> ChronoUnit.DAYS.between(d.getCreatedAt().toLocalDate(), d.getUpdatedAt().toLocalDate()))
                    .average().orElse(0);
            avgCycleDays.put("CLOSED_WON", Math.round(avgWonCycle));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stages", stages);
        result.put("conversions", conversions);
        result.put("avgCycleDays", avgCycleDays);
        result.put("totalDeals", total);
        result.put("totalWon", won);
        result.put("totalLost", lost);
        result.put("winRate", closed > 0 ? round((double) won / closed * 100) : 0);
        return result;
    }

    private Map<String, Object> funnelStage(String name, long count, long total, BigDecimal value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("stage", name);
        m.put("count", count);
        m.put("percentage", total > 0 ? round((double) count / total * 100) : 0);
        m.put("value", value);
        return m;
    }

    private BigDecimal sumAmount(List<Deal> deals, java.util.function.Predicate<Deal> filter) {
        return deals.stream().filter(filter)
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, Object> getSalesRanking() {
        List<Deal> wonDeals = dealRepository.findByStage(Deal.DealStage.CLOSED_WON);
        List<Deal> allDeals = dealRepository.findAll();

        // Group won deals by owner (through customer.owner)
        Map<Long, List<Deal>> byOwner = new LinkedHashMap<>();
        Map<Long, String> ownerNames = new LinkedHashMap<>();
        for (Deal d : wonDeals) {
            if (d.getCustomer() != null && d.getCustomer().getOwner() != null) {
                Long ownerId = d.getCustomer().getOwner().getId();
                byOwner.computeIfAbsent(ownerId, k -> new ArrayList<>()).add(d);
                ownerNames.put(ownerId, d.getCustomer().getOwner().getDisplayName());
            }
        }

        // All deals by owner for win rate calculation
        Map<Long, Long> totalDealsByOwner = new LinkedHashMap<>();
        for (Deal d : allDeals) {
            if (d.getCustomer() != null && d.getCustomer().getOwner() != null) {
                Long ownerId = d.getCustomer().getOwner().getId();
                totalDealsByOwner.merge(ownerId, 1L, Long::sum);
            }
        }

        List<Map<String, Object>> rankings = new ArrayList<>();
        for (var entry : byOwner.entrySet()) {
            Long ownerId = entry.getKey();
            List<Deal> deals = entry.getValue();
            BigDecimal totalAmount = deals.stream()
                    .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long wonCount = deals.size();
            long totalCount = totalDealsByOwner.getOrDefault(ownerId, wonCount);
            double winRate = totalCount > 0 ? round((double) wonCount / totalCount * 100) : 0;
            BigDecimal avgDeal = wonCount > 0 ? totalAmount.divide(BigDecimal.valueOf(wonCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            Map<String, Object> rank = new LinkedHashMap<>();
            rank.put("ownerId", ownerId);
            rank.put("ownerName", ownerNames.get(ownerId));
            rank.put("totalAmount", totalAmount);
            rank.put("dealCount", wonCount);
            rank.put("avgDealSize", avgDeal);
            rank.put("winRate", winRate);
            rankings.add(rank);
        }

        rankings.sort((a, b) -> ((BigDecimal) b.get("totalAmount")).compareTo((BigDecimal) a.get("totalAmount")));

        // Add rank number
        for (int i = 0; i < rankings.size(); i++) {
            rankings.get(i).put("rank", i + 1);
        }

        // Monthly rankings (last 6 months)
        List<Map<String, Object>> monthlyRankings = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(now.minusMonths(i));
            BigDecimal monthTotal = wonDeals.stream()
                    .filter(d -> d.getUpdatedAt() != null && YearMonth.from(d.getUpdatedAt()).equals(ym))
                    .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long monthCount = wonDeals.stream()
                    .filter(d -> d.getUpdatedAt() != null && YearMonth.from(d.getUpdatedAt()).equals(ym))
                    .count();
            monthlyRankings.add(Map.of("month", ym.toString(), "amount", monthTotal, "count", monthCount));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rankings", rankings);
        result.put("monthlyTotals", monthlyRankings);
        result.put("totalWonAmount", wonDeals.stream()
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.put("totalWonDeals", wonDeals.size());
        return result;
    }

    public Map<String, Object> getRfmAnalysis() {
        List<Customer> allCustomers = customerRepository.findAll();
        List<Deal> wonDeals = dealRepository.findByStage(Deal.DealStage.CLOSED_WON);
        LocalDate now = LocalDate.now();

        // Build per-customer RFM data
        Map<Long, LocalDate> lastDealDate = new LinkedHashMap<>();
        Map<Long, Integer> frequency = new LinkedHashMap<>();
        Map<Long, BigDecimal> monetary = new LinkedHashMap<>();

        for (Deal d : wonDeals) {
            if (d.getCustomer() == null) continue;
            Long cid = d.getCustomer().getId();
            LocalDate dealDate = d.getUpdatedAt() != null ? d.getUpdatedAt().toLocalDate() : d.getCreatedAt().toLocalDate();
            lastDealDate.merge(cid, dealDate, (a, b) -> a.isAfter(b) ? a : b);
            frequency.merge(cid, 1, Integer::sum);
            monetary.merge(cid, d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO, BigDecimal::add);
        }

        List<Map<String, Object>> rfmList = new ArrayList<>();
        for (Customer c : allCustomers) {
            Long cid = c.getId();
            if (!frequency.containsKey(cid)) continue; // skip customers with no won deals

            long recencyDays = ChronoUnit.DAYS.between(lastDealDate.get(cid), now);
            int freq = frequency.getOrDefault(cid, 0);
            BigDecimal money = monetary.getOrDefault(cid, BigDecimal.ZERO);

            Map<String, Object> rfm = new LinkedHashMap<>();
            rfm.put("customerId", cid);
            rfm.put("customerName", c.getName());
            rfm.put("company", c.getCompany());
            rfm.put("recencyDays", recencyDays);
            rfm.put("frequency", freq);
            rfm.put("monetary", money);
            rfmList.add(rfm);
        }

        // Score RFM (1-5 quintiles)
        if (!rfmList.isEmpty()) {
            scoreRfm(rfmList, "recencyDays", "rScore", true); // lower recency = higher score
            scoreRfm(rfmList, "frequency", "fScore", false);
            scoreRfm(rfmList, "monetary", "mScore", false);

            for (Map<String, Object> rfm : rfmList) {
                int r = (int) rfm.get("rScore");
                int f = (int) rfm.get("fScore");
                int m = (int) rfm.get("mScore");
                rfm.put("totalScore", r + f + m);
                rfm.put("segment", classifyRfm(r, f, m));
            }
        }

        // Sort by total score descending
        rfmList.sort((a, b) -> Integer.compare((int) b.get("totalScore"), (int) a.get("totalScore")));

        // Segment summary
        Map<String, Long> segmentCounts = new LinkedHashMap<>();
        for (Map<String, Object> rfm : rfmList) {
            segmentCounts.merge((String) rfm.get("segment"), 1L, Long::sum);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("customers", rfmList);
        result.put("segments", segmentCounts);
        result.put("totalAnalyzed", rfmList.size());
        return result;
    }

    private void scoreRfm(List<Map<String, Object>> list, String field, String scoreField, boolean reverse) {
        list.sort((a, b) -> {
            Comparable va = (Comparable) a.get(field);
            Comparable vb = (Comparable) b.get(field);
            return reverse ? vb.compareTo(va) : va.compareTo(vb);
        });
        int size = list.size();
        for (int i = 0; i < size; i++) {
            int score = Math.min(5, (i * 5 / size) + 1);
            list.get(i).put(scoreField, score);
        }
    }

    private String classifyRfm(int r, int f, int m) {
        if (r >= 4 && f >= 4 && m >= 4) return "CHAMPION";
        if (r >= 3 && f >= 3 && m >= 3) return "LOYAL";
        if (r >= 4 && f <= 2) return "NEW_CUSTOMER";
        if (r <= 2 && f >= 3 && m >= 3) return "AT_RISK";
        if (r <= 2 && f <= 2) return "LOST";
        if (f >= 3) return "POTENTIAL_LOYALIST";
        return "NEED_ATTENTION";
    }

    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> result = new LinkedHashMap<>();

        // Core stats
        long totalCustomers = customerRepository.count();
        List<Deal> allDeals = dealRepository.findAll();
        long wonDeals = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON).count();
        long openDeals = allDeals.stream().filter(d -> d.getStage() != Deal.DealStage.CLOSED_WON && d.getStage() != Deal.DealStage.CLOSED_LOST).count();
        BigDecimal totalRevenue = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON)
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pipelineValue = allDeals.stream().filter(d -> d.getStage() != Deal.DealStage.CLOSED_WON && d.getStage() != Deal.DealStage.CLOSED_LOST)
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);

        result.put("totalCustomers", totalCustomers);
        result.put("totalDeals", allDeals.size());
        result.put("wonDeals", wonDeals);
        result.put("openDeals", openDeals);
        result.put("totalRevenue", totalRevenue);
        result.put("pipelineValue", pipelineValue);

        // Win rate
        long closedDeals = allDeals.stream().filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON || d.getStage() == Deal.DealStage.CLOSED_LOST).count();
        result.put("winRate", closedDeals > 0 ? round((double) wonDeals / closedDeals * 100) : 0);

        // This month revenue
        YearMonth thisMonth = YearMonth.now();
        BigDecimal monthRevenue = allDeals.stream()
                .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON && d.getUpdatedAt() != null && YearMonth.from(d.getUpdatedAt()).equals(thisMonth))
                .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("monthRevenue", monthRevenue);

        // Leads
        long totalLeads = leadRepository.count();
        result.put("totalLeads", totalLeads);

        // Tickets
        long openTickets = ticketRepository.countByStatus(Ticket.TicketStatus.OPEN) + ticketRepository.countByStatus(Ticket.TicketStatus.IN_PROGRESS);
        result.put("openTickets", openTickets);

        // Satisfaction
        Double avgRating = surveyRepository.getAverageRating();
        result.put("avgSatisfaction", avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0);

        // Revenue trend (last 6 months)
        List<Map<String, Object>> revenueTrend = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(now.minusMonths(i));
            BigDecimal monthAmt = allDeals.stream()
                    .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON && d.getUpdatedAt() != null && YearMonth.from(d.getUpdatedAt()).equals(ym))
                    .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
            long monthCount = allDeals.stream()
                    .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON && d.getUpdatedAt() != null && YearMonth.from(d.getUpdatedAt()).equals(ym))
                    .count();
            revenueTrend.add(Map.of("month", ym.toString(), "amount", monthAmt, "count", monthCount));
        }
        result.put("revenueTrend", revenueTrend);

        // Deal stage distribution
        Map<String, Long> stageDistribution = new LinkedHashMap<>();
        for (Deal.DealStage stage : Deal.DealStage.values()) {
            stageDistribution.put(stage.name(), allDeals.stream().filter(d -> d.getStage() == stage).count());
        }
        result.put("stageDistribution", stageDistribution);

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

    // ==================== Predictive Analytics ====================

    public Map<String, Object> getPredictiveAnalytics() {
        List<Deal> allDeals = dealRepository.findAll();
        List<Customer> allCustomers = customerRepository.findAll();
        LocalDate now = LocalDate.now();
        Map<String, Object> result = new LinkedHashMap<>();

        // 1. Deal Win Probability predictions for open deals
        List<Map<String, Object>> dealPredictions = new ArrayList<>();
        for (Deal d : allDeals) {
            if (d.getStage() == Deal.DealStage.CLOSED_WON || d.getStage() == Deal.DealStage.CLOSED_LOST) continue;
            Map<String, Object> dp = new LinkedHashMap<>();
            dp.put("dealId", d.getId());
            dp.put("title", d.getTitle());
            dp.put("amount", d.getAmount());
            dp.put("stage", d.getStage());
            dp.put("customer", d.getCustomer() != null ? d.getCustomer().getName() : null);

            int baseProbability = getDefaultProbability(d.getStage());
            int ageFactor = 0;
            if (d.getCreatedAt() != null) {
                long daysOpen = ChronoUnit.DAYS.between(d.getCreatedAt().toLocalDate(), now);
                if (daysOpen > 90) ageFactor = -15;
                else if (daysOpen > 60) ageFactor = -10;
                else if (daysOpen > 30) ageFactor = -5;
                else if (daysOpen < 7) ageFactor = 5;
            }
            int closeFactor = 0;
            if (d.getExpectedCloseDate() != null) {
                long daysToClose = ChronoUnit.DAYS.between(now, d.getExpectedCloseDate());
                if (daysToClose < 0) closeFactor = -20;
                else if (daysToClose < 7) closeFactor = 5;
            }
            int predicted = Math.max(0, Math.min(100, baseProbability + ageFactor + closeFactor));
            dp.put("winProbability", predicted);
            dp.put("riskLevel", predicted >= 60 ? "LOW" : predicted >= 30 ? "MEDIUM" : "HIGH");
            dealPredictions.add(dp);
        }
        dealPredictions.sort((a, b) -> (int) b.get("winProbability") - (int) a.get("winProbability"));
        result.put("dealPredictions", dealPredictions);

        // 2. Customer Churn Risk
        List<Map<String, Object>> churnRisks = new ArrayList<>();
        for (Customer c : allCustomers) {
            if (c.getStatus() == Customer.CustomerStatus.INACTIVE) continue;
            long daysSinceUpdate = c.getUpdatedAt() != null ? ChronoUnit.DAYS.between(c.getUpdatedAt().toLocalDate(), now) : 999;
            List<Deal> custDeals = allDeals.stream().filter(d -> d.getCustomer() != null && d.getCustomer().getId().equals(c.getId())).toList();
            long recentDeals = custDeals.stream().filter(d -> d.getCreatedAt() != null && ChronoUnit.DAYS.between(d.getCreatedAt().toLocalDate(), now) < 90).count();
            int churnScore = 0;
            if (daysSinceUpdate > 180) churnScore += 40;
            else if (daysSinceUpdate > 90) churnScore += 25;
            else if (daysSinceUpdate > 60) churnScore += 15;
            if (recentDeals == 0) churnScore += 30;
            if (custDeals.isEmpty()) churnScore += 20;
            if (churnScore >= 30) {
                Map<String, Object> cr = new LinkedHashMap<>();
                cr.put("customerId", c.getId()); cr.put("name", c.getName()); cr.put("company", c.getCompany());
                cr.put("status", c.getStatus()); cr.put("churnScore", Math.min(100, churnScore));
                cr.put("riskLevel", churnScore >= 60 ? "HIGH" : "MEDIUM");
                cr.put("daysSinceActivity", daysSinceUpdate);
                cr.put("recentDeals", recentDeals);
                churnRisks.add(cr);
            }
        }
        churnRisks.sort((a, b) -> (int) b.get("churnScore") - (int) a.get("churnScore"));
        result.put("churnRisks", churnRisks);

        // 3. Revenue Forecast (next 6 months)
        List<Map<String, Object>> revenueForecast = new ArrayList<>();
        BigDecimal avgMonthlyRevenue = BigDecimal.ZERO;
        int revenueMonths = 0;
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.from(now.minusMonths(i));
            BigDecimal monthRev = allDeals.stream()
                    .filter(d -> d.getStage() == Deal.DealStage.CLOSED_WON && d.getUpdatedAt() != null && YearMonth.from(d.getUpdatedAt()).equals(ym))
                    .map(d -> d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (monthRev.compareTo(BigDecimal.ZERO) > 0) { avgMonthlyRevenue = avgMonthlyRevenue.add(monthRev); revenueMonths++; }
        }
        if (revenueMonths > 0) avgMonthlyRevenue = avgMonthlyRevenue.divide(BigDecimal.valueOf(revenueMonths), 2, java.math.RoundingMode.HALF_UP);

        BigDecimal pipelineValue = allDeals.stream()
                .filter(d -> d.getStage() != Deal.DealStage.CLOSED_WON && d.getStage() != Deal.DealStage.CLOSED_LOST)
                .map(d -> {
                    BigDecimal amt = d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO;
                    int prob = d.getProbability() != null ? d.getProbability() : getDefaultProbability(d.getStage());
                    return amt.multiply(BigDecimal.valueOf(prob)).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                }).reduce(BigDecimal.ZERO, BigDecimal::add);

        for (int i = 1; i <= 6; i++) {
            YearMonth ym = YearMonth.from(now.plusMonths(i));
            BigDecimal forecast = avgMonthlyRevenue;
            if (i <= 2) forecast = forecast.add(pipelineValue.divide(BigDecimal.valueOf(3), 2, java.math.RoundingMode.HALF_UP));
            Map<String, Object> fm = new LinkedHashMap<>();
            fm.put("month", ym.toString()); fm.put("forecast", forecast);
            fm.put("optimistic", forecast.multiply(BigDecimal.valueOf(1.2)).setScale(2, java.math.RoundingMode.HALF_UP));
            fm.put("pessimistic", forecast.multiply(BigDecimal.valueOf(0.8)).setScale(2, java.math.RoundingMode.HALF_UP));
            revenueForecast.add(fm);
        }
        result.put("revenueForecast", revenueForecast);

        // 4. Summary metrics
        result.put("avgMonthlyRevenue", avgMonthlyRevenue);
        result.put("weightedPipelineValue", pipelineValue);
        result.put("openDeals", dealPredictions.size());
        result.put("highRiskDeals", dealPredictions.stream().filter(d -> "HIGH".equals(d.get("riskLevel"))).count());
        result.put("churnRiskCustomers", churnRisks.size());

        return result;
    }
}

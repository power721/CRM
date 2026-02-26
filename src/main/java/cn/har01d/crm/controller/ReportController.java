package cn.har01d.crm.controller;

import cn.har01d.crm.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales-trends")
    public Map<String, Object> salesTrends(@RequestParam(defaultValue = "12") int months) {
        return reportService.getSalesTrends(months);
    }

    @GetMapping("/performance")
    public Map<String, Object> performance() {
        return reportService.getPerformanceReport();
    }

    @GetMapping("/conversion")
    public Map<String, Object> conversion() {
        return reportService.getConversionAnalysis();
    }

    @GetMapping("/forecast")
    public Map<String, Object> forecast() {
        return reportService.getSalesForecast();
    }

    @GetMapping("/channel-analytics")
    public Map<String, Object> channelAnalytics() {
        return reportService.getChannelAnalytics();
    }
}

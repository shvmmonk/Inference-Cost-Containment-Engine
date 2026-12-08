package Inference.Cost.Containment.Engine.demo.controller;

import Inference.Cost.Containment.Engine.demo.dto.UsageSummaryResponse;

import Inference.Cost.Containment.Engine.demo.dto.UsageRecordResponse;

import Inference.Cost.Containment.Engine.demo.service.UsageTrackingService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usage")
public class UsageController {

    private final UsageTrackingService usageTrackingService;

    public UsageController(
            UsageTrackingService usageTrackingService) {

        this.usageTrackingService = usageTrackingService;
    }

    @GetMapping("/summary")
    public UsageSummaryResponse getSummary() {

        return usageTrackingService.getUsageSummary();
    }

    @GetMapping("/records")
    public List<UsageRecordResponse> getRecords(

            @RequestParam(
                    name = "limit",
                    defaultValue = "20"
            )
            int limit) {

        return usageTrackingService
                .getRecentRecords(limit);
    }
}
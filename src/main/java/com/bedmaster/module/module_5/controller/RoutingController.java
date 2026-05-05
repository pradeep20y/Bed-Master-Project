package com.bedmaster.module.module_5.controller;

import com.bedmaster.module.module_5.dto.BedMatchResponse;
import com.bedmaster.module.module_5.dto.RoutingRequestDTO;
import com.bedmaster.module.module_5.entities.RoutingRule;
import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.IsolationFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import com.bedmaster.module.module_5.enums.RoomPolicy;
import com.bedmaster.module.module_5.enums.UnitType;
import com.bedmaster.module.module_5.service.RoutingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/routing")
public class RoutingController {

    @Autowired
    private RoutingService routingService;

    @GetMapping("/rules")
    public List<RoutingRule> getActiveRules() {
        return routingService.getAllActiveRules();
    }

    // GET /api/v1/routing/check-safety
    // example: ?bedId=1&isolation=AIRBORNE&device=NONE&lama=NONE&age=35
    //          &attributes=NegativePressure&gender=Male&roomPolicy=ANY
    //          &speciality=ICU&bedUnit=ICU
    @GetMapping("/check-safety")
    public BedMatchResponse checkSafety(
            @RequestParam Long bedId,
            @RequestParam IsolationFlag isolation,
            @RequestParam(required = false, defaultValue = "NONE") DeviceFlag device,
            @RequestParam(required = false, defaultValue = "NONE") LamaFlag lama,
            @RequestParam(required = false) Integer age,
            @RequestParam List<String> attributes,
            @RequestParam String gender,
            @RequestParam RoomPolicy roomPolicy,
            @RequestParam(required = false) String speciality,
            @RequestParam UnitType bedUnit) {

        List<RoutingRule> activeRules = routingService.getAllActiveRules();
        return routingService.validateBedAssignment(
                activeRules, bedId, isolation, device,
                lama, age, attributes, gender,
                roomPolicy.name(), speciality, bedUnit);
    }

    @PostMapping("/find-safe-beds")
    public Map<String, Object> findSafeBeds(@RequestBody RoutingRequestDTO request) {
        return routingService.findSafeBeds(request);
    }
}
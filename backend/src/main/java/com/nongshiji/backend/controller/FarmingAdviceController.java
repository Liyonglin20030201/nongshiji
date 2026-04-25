package com.nongshiji.backend.controller;

import com.nongshiji.backend.dto.LocationRequest;
import com.nongshiji.backend.entity.FarmingAdvice;
import com.nongshiji.backend.entity.SolarTerm;
import com.nongshiji.backend.entity.User;
import com.nongshiji.backend.service.AuthService;
import com.nongshiji.backend.service.FarmingAdviceService;
import com.nongshiji.backend.service.LocationService;
import com.nongshiji.backend.service.SolarTermService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farming-advice")
public class FarmingAdviceController {

    @Autowired
    private FarmingAdviceService farmingAdviceService;

    @Autowired
    private SolarTermService solarTermService;

    @Autowired
    private LocationService locationService;

    @Autowired
    private AuthService authService;

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentAdvice(
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude) {

        User user = authService.getCurrentUser();
        List<FarmingAdvice> adviceList;

        if (latitude != null && longitude != null) {
            adviceList = farmingAdviceService.getCurrentAdviceByLocation(latitude, longitude);
        } else if (user != null) {
            adviceList = farmingAdviceService.getCurrentAdviceByUser(user);
        } else {
            SolarTerm currentTerm = solarTermService.getCurrentSolarTerm();
            if (currentTerm != null) {
                adviceList = farmingAdviceService.getAdviceByLocationAndSolarTerm(null, null, currentTerm.getName());
            } else {
                adviceList = List.of();
            }
        }

        SolarTerm currentTerm = solarTermService.getCurrentSolarTerm();

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("currentSolarTerm", currentTerm != null ? currentTerm.getName() : null);
        result.put("currentSolarTermDate", currentTerm != null ? currentTerm.getDate() : null);
        result.put("currentSolarTermDesc", currentTerm != null ? currentTerm.getDescription() : null);
        result.put("advice", adviceList);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/by-location")
    public ResponseEntity<?> getAdviceByLocation(@RequestBody LocationRequest request) {
        if (request.getLatitude() == null || request.getLongitude() == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "经纬度不能为空");
            return ResponseEntity.badRequest().body(error);
        }

        List<FarmingAdvice> adviceList = farmingAdviceService.getCurrentAdviceByLocation(
                request.getLatitude(), request.getLongitude()
        );

        Map<String, String> address = locationService.convertToAddress(
                request.getLatitude(), request.getLongitude()
        );

        SolarTerm currentTerm = solarTermService.getCurrentSolarTerm();

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("province", address.get("province"));
        result.put("city", address.get("city"));
        result.put("district", address.get("district"));
        result.put("currentSolarTerm", currentTerm != null ? currentTerm.getName() : null);
        result.put("advice", adviceList);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-term")
    public ResponseEntity<?> getAdviceBySolarTerm(
            @RequestParam String solarTerm,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city) {

        List<FarmingAdvice> adviceList = farmingAdviceService.getAdviceByLocationAndSolarTerm(
                province, city, solarTerm
        );

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("solarTerm", solarTerm);
        result.put("province", province);
        result.put("city", city);
        result.put("advice", adviceList);

        return ResponseEntity.ok(result);
    }
}

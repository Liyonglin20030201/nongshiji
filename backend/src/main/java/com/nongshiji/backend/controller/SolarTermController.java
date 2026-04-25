package com.nongshiji.backend.controller;

import com.nongshiji.backend.entity.SolarTerm;
import com.nongshiji.backend.service.SolarTermService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/solar-terms")
public class SolarTermController {

    @Autowired
    private SolarTermService solarTermService;

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentSolarTerm() {
        SolarTerm current = solarTermService.getCurrentSolarTerm();
        if (current == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "无法获取当前节气");
            return ResponseEntity.badRequest().body(error);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", toMap(current));
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<?> getAllSolarTerms(@RequestParam(required = false) Integer year) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        List<SolarTerm> terms = solarTermService.getAllSolarTerms(year);
        return ResponseEntity.ok(terms);
    }

    @GetMapping("/names")
    public ResponseEntity<?> getSolarTermNames() {
        List<String> names = solarTermService.getSolarTermNames();
        return ResponseEntity.ok(names);
    }

    private Map<String, Object> toMap(SolarTerm term) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", term.getId());
        map.put("name", term.getName());
        map.put("year", term.getYear());
        map.put("date", term.getDate());
        map.put("sequence", term.getSequence());
        map.put("description", term.getDescription());
        return map;
    }
}

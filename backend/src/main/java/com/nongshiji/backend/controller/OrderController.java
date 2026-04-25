package com.nongshiji.backend.controller;

import com.nongshiji.backend.dto.OrderRequest;
import com.nongshiji.backend.entity.Order;
import com.nongshiji.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    @PreAuthorize("hasRole('CONSUMER') or hasRole('FARMER')")
    public ResponseEntity<?> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders;

        if (status != null && !status.trim().isEmpty()) {
            orders = orderService.getMyOrdersByStatus(status, pageable);
        } else {
            orders = orderService.getMyOrders(pageable);
        }

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/farmer")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> getFarmerOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders;

        if (status != null && !status.trim().isEmpty()) {
            orders = orderService.getFarmerOrdersByStatus(status, pageable);
        } else {
            orders = orderService.getFarmerOrders(pageable);
        }

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CONSUMER') or hasRole('FARMER')")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "订单不存在");
            return ResponseEntity.badRequest().body(error);
        }
        return ResponseEntity.ok(order);
    }

    @PostMapping
    @PreAuthorize("hasRole('CONSUMER') or hasRole('FARMER')")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            Order order = orderService.createOrder(request);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('CONSUMER') or hasRole('FARMER')")
    public ResponseEntity<?> payOrder(@PathVariable Long id, @RequestParam String paymentMethod) {
        try {
            Order order = orderService.payOrder(id, paymentMethod);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/ship")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> shipOrder(@PathVariable Long id) {
        try {
            Order order = orderService.shipOrder(id);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('CONSUMER') or hasRole('FARMER')")
    public ResponseEntity<?> confirmDelivery(@PathVariable Long id) {
        try {
            Order order = orderService.confirmDelivery(id);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

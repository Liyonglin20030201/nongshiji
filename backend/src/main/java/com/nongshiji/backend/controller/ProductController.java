package com.nongshiji.backend.controller;

import com.nongshiji.backend.dto.ProductRequest;
import com.nongshiji.backend.entity.Product;
import com.nongshiji.backend.entity.User;
import com.nongshiji.backend.service.AuthService;
import com.nongshiji.backend.service.ProductService;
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
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private AuthService authService;

    @GetMapping("/public/list")
    public ResponseEntity<?> getPublicProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products;

        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productService.searchProducts(keyword, pageable);
        } else {
            products = productService.getAvailableProducts(pageable);
        }

        return ResponseEntity.ok(products);
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<?> getPublicProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "商品不存在");
            return ResponseEntity.badRequest().body(error);
        }
        return ResponseEntity.ok(product);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> getMyProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getFarmerProducts(pageable);
        return ResponseEntity.ok(products);
    }

    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request) {
        try {
            Product product = productService.createProduct(request);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
        try {
            Product product = productService.updateProduct(id, request);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> toggleProductStatus(@PathVariable Long id) {
        try {
            Product product = productService.toggleStatus(id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", product);
            result.put("message", "状态更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/on-shelf")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> onShelfProduct(@PathVariable Long id) {
        try {
            Product product = productService.onShelf(id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", product);
            result.put("message", "上架成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/off-shelf")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<?> offShelfProduct(@PathVariable Long id) {
        try {
            Product product = productService.offShelf(id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", product);
            result.put("message", "下架成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

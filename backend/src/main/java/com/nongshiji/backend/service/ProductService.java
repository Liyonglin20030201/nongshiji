package com.nongshiji.backend.service;

import com.nongshiji.backend.dto.ProductRequest;
import com.nongshiji.backend.entity.Product;
import com.nongshiji.backend.entity.User;
import com.nongshiji.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuthService authService;

    public Page<Product> getAvailableProducts(Pageable pageable) {
        return productRepository.findByStatusOrderByCreatedAtDesc("AVAILABLE", pageable);
    }

    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAvailableProducts(pageable);
        }
        return productRepository.searchByKeyword("AVAILABLE", keyword, pageable);
    }

    public Page<Product> getFarmerProducts(Pageable pageable) {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            return Page.empty();
        }
        return productRepository.findByFarmerIdOrderByCreatedAtDesc(farmer.getId(), pageable);
    }

    public List<Product> getFarmerProductsList() {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            return List.of();
        }
        return productRepository.findByFarmerIdOrderByCreatedAtDesc(farmer.getId());
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        User farmer = authService.getCurrentUser();
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            throw new RuntimeException("只有农户可以发布商品");
        }

        Product product = new Product();
        product.setFarmer(farmer);
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setUnit(request.getUnit() != null ? request.getUnit() : "斤");
        product.setDescription(request.getDescription());
        product.setExpectedShipDate(request.getExpectedShipDate());
        product.setOriginProvince(request.getOriginProvince() != null ? request.getOriginProvince() : farmer.getProvince());
        product.setOriginCity(request.getOriginCity() != null ? request.getOriginCity() : farmer.getCity());
        product.setOriginDistrict(request.getOriginDistrict() != null ? request.getOriginDistrict() : farmer.getDistrict());
        product.setImageUrl(request.getImageUrl());
        product.setStatus("AVAILABLE");

        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, ProductRequest request) {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            throw new RuntimeException("用户未登录");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("无权修改该商品");
        }

        if (request.getName() != null) product.setName(request.getName());
        if (request.getPrice() != null) product.setPrice(request.getPrice());
        if (request.getStock() != null) product.setStock(request.getStock());
        if (request.getUnit() != null) product.setUnit(request.getUnit());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getExpectedShipDate() != null) product.setExpectedShipDate(request.getExpectedShipDate());
        if (request.getOriginProvince() != null) product.setOriginProvince(request.getOriginProvince());
        if (request.getOriginCity() != null) product.setOriginCity(request.getOriginCity());
        if (request.getOriginDistrict() != null) product.setOriginDistrict(request.getOriginDistrict());
        if (request.getImageUrl() != null) product.setImageUrl(request.getImageUrl());

        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            throw new RuntimeException("用户未登录");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("无权删除该商品");
        }

        product.setStatus("DELETED");
        productRepository.save(product);
    }

    @Transactional
    public boolean decreaseStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null || product.getStock() < quantity) {
            return false;
        }
        product.setStock(product.getStock() - quantity);
        if (product.getStock() <= 0) {
            product.setStatus("SOLD_OUT");
        }
        productRepository.save(product);
        return true;
    }

    @Transactional
    public Product toggleStatus(Long id) {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            throw new RuntimeException("用户未登录");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("无权操作该商品");
        }

        String currentStatus = product.getStatus();
        if ("AVAILABLE".equals(currentStatus)) {
            product.setStatus("OFF_SHELF");
        } else if ("OFF_SHELF".equals(currentStatus) || "SOLD_OUT".equals(currentStatus)) {
            if (product.getStock() <= 0 && "SOLD_OUT".equals(currentStatus)) {
                throw new RuntimeException("库存为0，无法上架");
            }
            product.setStatus("AVAILABLE");
        } else if ("DELETED".equals(currentStatus)) {
            throw new RuntimeException("已删除的商品无法上架");
        }

        return productRepository.save(product);
    }

    @Transactional
    public Product offShelf(Long id) {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            throw new RuntimeException("用户未登录");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("无权操作该商品");
        }

        product.setStatus("OFF_SHELF");
        return productRepository.save(product);
    }

    @Transactional
    public Product onShelf(Long id) {
        User farmer = authService.getCurrentUser();
        if (farmer == null) {
            throw new RuntimeException("用户未登录");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new RuntimeException("无权操作该商品");
        }

        if (product.getStock() <= 0) {
            throw new RuntimeException("库存为0，无法上架");
        }

        product.setStatus("AVAILABLE");
        return productRepository.save(product);
    }
}

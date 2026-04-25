package com.nongshiji.backend.service;

import com.nongshiji.backend.entity.CartItem;
import com.nongshiji.backend.entity.Product;
import com.nongshiji.backend.entity.User;
import com.nongshiji.backend.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private ProductService productService;

    public List<CartItem> getMyCart() {
        User user = authService.getCurrentUser();
        if (user == null) {
            return List.of();
        }
        return cartItemRepository.findByConsumerIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public CartItem addToCart(Long productId, Integer quantity) {
        User user = authService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        Product product = productService.getProductById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (!"AVAILABLE".equals(product.getStatus())) {
            throw new RuntimeException("商品不可用");
        }

        Optional<CartItem> existing = cartItemRepository.findByConsumerIdAndProductId(user.getId(), productId);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQuantity = item.getQuantity() + quantity;
            if (newQuantity > product.getStock()) {
                throw new RuntimeException("库存不足");
            }
            item.setQuantity(newQuantity);
            return cartItemRepository.save(item);
        } else {
            if (quantity > product.getStock()) {
                throw new RuntimeException("库存不足");
            }
            CartItem item = new CartItem();
            item.setConsumer(user);
            item.setProduct(product);
            item.setQuantity(quantity);
            return cartItemRepository.save(item);
        }
    }

    @Transactional
    public CartItem updateCartItem(Long cartItemId, Integer quantity) {
        User user = authService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));

        if (!item.getConsumer().getId().equals(user.getId())) {
            throw new RuntimeException("无权修改该购物车项");
        }

        Product product = item.getProduct();
        if (quantity > product.getStock()) {
            throw new RuntimeException("库存不足");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return null;
        }

        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }

    @Transactional
    public void removeFromCart(Long cartItemId) {
        User user = authService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("购物车项不存在"));

        if (!item.getConsumer().getId().equals(user.getId())) {
            throw new RuntimeException("无权删除该购物车项");
        }

        cartItemRepository.delete(item);
    }

    public void clearCart(Long userId) {
        cartItemRepository.deleteByConsumerId(userId);
    }

    public CartItem getCartItemById(Long id) {
        return cartItemRepository.findById(id).orElse(null);
    }
}

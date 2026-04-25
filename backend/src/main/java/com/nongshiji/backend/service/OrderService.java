package com.nongshiji.backend.service;

import com.nongshiji.backend.dto.OrderRequest;
import com.nongshiji.backend.entity.*;
import com.nongshiji.backend.repository.CartItemRepository;
import com.nongshiji.backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentService paymentService;

    private final DateTimeFormatter orderNoFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final Random random = new Random();

    public Page<Order> getMyOrders(Pageable pageable) {
        User user = authService.getCurrentUser();
        if (user == null) {
            return Page.empty();
        }
        return orderRepository.findByConsumerIdOrderByCreatedAtDesc(user.getId(), pageable);
    }

    public Page<Order> getMyOrdersByStatus(String status, Pageable pageable) {
        User user = authService.getCurrentUser();
        if (user == null) {
            return Page.empty();
        }
        return orderRepository.findByConsumerIdAndStatusOrderByCreatedAtDesc(user.getId(), status, pageable);
    }

    public Page<Order> getFarmerOrders(Pageable pageable) {
        User farmer = authService.getCurrentUser();
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            return Page.empty();
        }
        return orderRepository.findByFarmerIdOrderByCreatedAtDesc(farmer.getId(), pageable);
    }

    public Page<Order> getFarmerOrdersByStatus(String status, Pageable pageable) {
        User farmer = authService.getCurrentUser();
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            return Page.empty();
        }
        return orderRepository.findByFarmerIdAndStatusOrderByCreatedAtDesc(farmer.getId(), status, pageable);
    }

    public Order getOrderById(Long id) {
        User user = authService.getCurrentUser();
        if (user == null) {
            return null;
        }

        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return null;
        }

        if (!order.getConsumer().getId().equals(user.getId()) && !"FARMER".equals(user.getRole())) {
            return null;
        }

        return order;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {
        User user = authService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        List<CartItem> cartItems = new ArrayList<>();
        List<Long> productIdsToRemove = new ArrayList<>();

        for (Long cartItemId : request.getCartItemIds()) {
            CartItem item = cartItemRepository.findById(cartItemId).orElse(null);
            if (item == null) {
                continue;
            }
            if (!item.getConsumer().getId().equals(user.getId())) {
                throw new RuntimeException("无权操作该购物车项");
            }
            cartItems.add(item);
            productIdsToRemove.add(item.getProduct().getId());
        }

        if (cartItems.isEmpty()) {
            throw new RuntimeException("购物车为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (!"AVAILABLE".equals(product.getStatus())) {
                throw new RuntimeException("商品 " + product.getName() + " 已下架");
            }
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("商品 " + product.getName() + " 库存不足");
            }
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setConsumer(user);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(item.getProduct());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getProduct().getPrice());
            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);

        if (request.getPaymentMethod() != null) {
            Map<String, Object> paymentResult = paymentService.simulatePayment(
                    order.getOrderNo(), totalAmount, request.getPaymentMethod()
            );

            if ((Boolean) paymentResult.get("success")) {
                for (CartItem item : cartItems) {
                    productService.decreaseStock(item.getProduct().getId(), item.getQuantity());
                }

                order.setStatus("PAID");
                order.setPaidAt((LocalDateTime) paymentResult.get("paidAt"));
                order.setPaymentMethod(request.getPaymentMethod());

                cartItemRepository.deleteByConsumerIdAndProductIdIn(user.getId(), productIdsToRemove);
            } else {
                throw new RuntimeException("支付失败: " + paymentResult.get("message"));
            }
        }

        return orderRepository.save(order);
    }

    @Transactional
    public Order payOrder(Long orderId, String paymentMethod) {
        User user = authService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getConsumer().getId().equals(user.getId())) {
            throw new RuntimeException("无权支付该订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }

        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("商品 " + product.getName() + " 库存不足");
            }
        }

        Map<String, Object> paymentResult = paymentService.simulatePayment(
                order.getOrderNo(), order.getTotalAmount(), paymentMethod
        );

        if ((Boolean) paymentResult.get("success")) {
            for (OrderItem item : order.getOrderItems()) {
                productService.decreaseStock(item.getProduct().getId(), item.getQuantity());
            }

            order.setStatus("PAID");
            order.setPaidAt((LocalDateTime) paymentResult.get("paidAt"));
            order.setPaymentMethod(paymentMethod);

            return orderRepository.save(order);
        } else {
            throw new RuntimeException("支付失败: " + paymentResult.get("message"));
        }
    }

    @Transactional
    public Order shipOrder(Long orderId) {
        User farmer = authService.getCurrentUser();
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            throw new RuntimeException("只有农户可以发货");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        boolean hasFarmerProduct = false;
        for (OrderItem item : order.getOrderItems()) {
            if (item.getProduct().getFarmer().getId().equals(farmer.getId())) {
                hasFarmerProduct = true;
                break;
            }
        }

        if (!hasFarmerProduct) {
            throw new RuntimeException("无权操作该订单");
        }

        if (!"PAID".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法发货");
        }

        order.setStatus("SHIPPED");
        order.setShippedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    @Transactional
    public Order confirmDelivery(Long orderId) {
        User user = authService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!order.getConsumer().getId().equals(user.getId())) {
            throw new RuntimeException("无权操作该订单");
        }

        if (!"SHIPPED".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，无法确认收货");
        }

        order.setStatus("DELIVERED");
        order.setDeliveredAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(orderNoFormatter);
        String randomNum = String.format("%04d", random.nextInt(10000));
        return "NSJ" + timestamp + randomNum;
    }
}

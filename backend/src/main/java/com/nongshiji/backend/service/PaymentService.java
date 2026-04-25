package com.nongshiji.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private final Random random = new Random();

    public Map<String, Object> simulatePayment(String orderNo, BigDecimal amount, String paymentMethod) {
        Map<String, Object> result = new HashMap<>();

        logger.info("开始模拟支付 - 订单号: {}, 金额: {}, 支付方式: {}", orderNo, amount, paymentMethod);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        boolean success = random.nextDouble() > 0.01;

        if (success) {
            result.put("success", true);
            result.put("code", "200");
            result.put("message", "支付成功");
            result.put("orderNo", orderNo);
            result.put("amount", amount);
            result.put("paymentMethod", paymentMethod);
            result.put("paidAt", LocalDateTime.now());
            result.put("transactionId", generateTransactionId());

            logger.info("模拟支付成功 - 订单号: {}, 交易号: {}", orderNo, result.get("transactionId"));
        } else {
            result.put("success", false);
            result.put("code", "500");
            result.put("message", "支付失败，请重试");
            result.put("orderNo", orderNo);

            logger.info("模拟支付失败 - 订单号: {}", orderNo);
        }

        return result;
    }

    private String generateTransactionId() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String randomNum = String.format("%06d", random.nextInt(1000000));
        return "TXN" + timestamp + randomNum;
    }
}

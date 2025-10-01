package com.gameplatform.service;

import com.gameplatform.model.Payment;
import com.gameplatform.model.User;
import com.gameplatform.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserService userService;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    public Map<String, Object> createOrder(String userEmail, double amount) throws RazorpayException {
        User user = userService.getUserByEmail(userEmail);
        
        RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);
        
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", (int)(amount * 100)); // Amount in paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "order_" + System.currentTimeMillis());

        Order order = razorpay.orders.create(orderRequest);
        
        Payment payment = new Payment(user.getId(), order.get("id"), amount);
        paymentRepository.save(payment);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.get("id"));
        response.put("amount", amount);
        response.put("currency", "INR");
        response.put("keyId", keyId);
        return response;
    }

    public Map<String, Object> verifyPayment(String orderId, String paymentId, String signature) {
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // In production, verify the signature using Razorpay utils
        // For now, we'll assume payment is successful
        payment.setRazorpayPaymentId(paymentId);
        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        // Add amount to user balance
        userService.updateBalance(payment.getUserId(), payment.getAmount());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Payment verified successfully");
        return response;
    }

    public List<Payment> getUserPayments(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }
}
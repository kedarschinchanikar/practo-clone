package com.practo.appointmentsystem.service;

import com.practo.appointmentsystem.dto.PaymentDto.*;
import com.practo.appointmentsystem.entity.Appointment;
import com.practo.appointmentsystem.entity.Appointment.PaymentStatus;
import com.practo.appointmentsystem.entity.Payment;
import com.practo.appointmentsystem.entity.Payment.PaymentEntityStatus;
import com.practo.appointmentsystem.exception.*;
import com.practo.appointmentsystem.repository.AppointmentRepository;
import com.practo.appointmentsystem.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret:}")
    private String razorpayKeySecret;

    /**
     * Create a payment order.
     * In production, this would call Razorpay Order API.
     * Skeleton implementation generates a mock order ID.
     */
    @Transactional
    public OrderResponse createOrder(String email, CreateOrderRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getPatient().getEmail().equals(email)) {
            throw new BadRequestException("You can only pay for your own appointments");
        }

        BigDecimal amount = appointment.getDoctor().getConsultationFee();

        // In production: call Razorpay API to create order
        // RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);
        // JSONObject options = new JSONObject();
        // options.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue());
        // options.put("currency", "INR");
        // Order order = razorpay.orders.create(options);

        String orderId = "order_" + UUID.randomUUID().toString().substring(0, 16);

        Payment payment = Payment.builder()
                .appointment(appointment)
                .razorpayOrderId(orderId)
                .amount(amount)
                .currency("INR")
                .status(PaymentEntityStatus.CREATED)
                .build();

        paymentRepository.save(payment);

        return OrderResponse.builder()
                .orderId(orderId)
                .amount(amount)
                .currency("INR")
                .keyId(razorpayKeyId)
                .build();
    }

    /**
     * Verify Razorpay payment signature and update status.
     */
    @Transactional
    public void verifyPayment(VerifyPaymentRequest request) {
        Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        // Verify signature: HMAC-SHA256(orderId + "|" + paymentId, secret)
        String payload = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
        String expectedSignature = hmacSha256(payload, razorpayKeySecret);

        if (!expectedSignature.equals(request.getRazorpaySignature())) {
            payment.setStatus(PaymentEntityStatus.FAILED);
            paymentRepository.save(payment);

            Appointment appointment = payment.getAppointment();
            appointment.setPaymentStatus(PaymentStatus.FAILED);
            appointmentRepository.save(appointment);

            throw new BadRequestException("Payment verification failed");
        }

        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setStatus(PaymentEntityStatus.CAPTURED);
        paymentRepository.save(payment);

        Appointment appointment = payment.getAppointment();
        appointment.setPaymentId(request.getRazorpayPaymentId());
        appointment.setPaymentStatus(PaymentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        log.info("Payment verified for appointment {}", appointment.getId());
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Error computing HMAC", e);
        }
    }
}

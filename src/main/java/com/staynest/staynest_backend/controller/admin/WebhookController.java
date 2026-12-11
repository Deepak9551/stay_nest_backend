package com.staynest.staynest_backend.controller.admin;

import com.staynest.staynest_backend.services.BookingService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhook")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {
    
    @Value("${webhook.secret}")
    private String webhookSecret;

    private final BookingService bookingService;

    @PostMapping("/payment")
    public ResponseEntity<Void> capturePayments(@RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader){
        try{
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
            log.info("Received Stripe event: {}", event.getType());
            bookingService.capture_payment(event);
            return  ResponseEntity.noContent().build();
        }
        catch(SignatureVerificationException ex){
            log.error("Invalid Stripe signature", ex);
            return ResponseEntity.badRequest().build();
        }



    }
    @GetMapping("/payment/success")
    public ResponseEntity<?> paymentSuccess(
            @RequestParam("session_id") String sessionId)  {

        try {
            // Retrieve Checkout Session from Stripe
            Session session = Session.retrieve(sessionId);
            // Verify payment_status == "paid"
            String paymentStatus = session.getPaymentStatus();

            // Find booking using paymentSessionId
            bookingService.get_booking_by_payment_session_id(sessionId);

            // Return booking/payment status
            if ("paid".equals(paymentStatus)) {
                log.info("Payment successfully verified. Session: {}",
                        sessionId);

                return ResponseEntity.ok(
                        Map.of("status", "SUCCESS")
                );
            } else if ("unpaid".equals(paymentStatus)) {
                log.info("Payment Pending . Session: {}",
                        sessionId);

                return ResponseEntity.ok(
                        Map.of(
                                "status", "PENDING",
                                "message", "Payment is being processed")
                );
            }
        }
        catch (StripeException ex) {

            log.error("Stripe payment verification failed", ex);

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(
                            Map.of(
                                    "status", "ERROR",
                                    "message", "Unable to verify payment"
                            )
                    );
        }



        return ResponseEntity.ok(
                Map.of(
                        "status", "ERROR",
                            "message","Unable to verify payment")
        );
    }
}

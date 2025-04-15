package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.CreateOrderRequest;
import com.infinitynet.Infinitynetbackend.dto.PaymentVerificationRequest;
import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import com.infinitynet.Infinitynetbackend.service.PaymentService;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity<Map<String,Object>> createOrder(@RequestBody CreateOrderRequest request)throws RazorpayException {
        return ResponseEntity.ok(paymentService.createOrder(request));
    }
    @PostMapping("/verify-payment")
    public ResponseEntity<Map<String,Object>> verifyPayment(@RequestBody PaymentVerificationRequest request){
        return ResponseEntity.ok(paymentService.verifyPayment(request));
    }

    @GetMapping("/connection/{connectionId}")
    public ResponseEntity<NetworkConnection> getConnectionDetails(@PathVariable String connectionId){
        NetworkConnection connection=paymentService.getConnectionDetails(connectionId);
        if(connection==null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(connection);
    }

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<Map<String,Object>> getInvoiceDetails(@PathVariable String invoiceId){
        Map<String,Object> details=paymentService.getInvoiceDetails(invoiceId);
        if(details==null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(details);
    }

    //##### upgrade Plan
    @PostMapping("/create-upgrade-order/{existingConnectionId}")
    public ResponseEntity<Map<String,Object>> createUpgradeOrder(@RequestBody CreateOrderRequest request,@PathVariable String existingConnectionId) throws RazorpayException {
        return ResponseEntity.ok(paymentService.createUpgradeOrder(request,existingConnectionId));
    }
    @PostMapping("/verify-upgrade-payment")
    public ResponseEntity<Map<String,Object>> verifyUpgradePayment(@RequestBody PaymentVerificationRequest request){
        return ResponseEntity.ok(paymentService.verifyUpgradePayment(request));
    }
}

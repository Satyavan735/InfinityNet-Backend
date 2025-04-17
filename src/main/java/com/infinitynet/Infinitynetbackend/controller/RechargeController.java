package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.PaymentVerificationRequest;
import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.Recharge;
import com.infinitynet.Infinitynetbackend.repository.BillingDetailRepository;
import com.infinitynet.Infinitynetbackend.repository.InternetRechargeRepository;
import com.infinitynet.Infinitynetbackend.service.RechargeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recharge")
@CrossOrigin(origins = "*")
public class RechargeController {
    @Autowired
    private InternetRechargeRepository internetRechargeRepository;
    @Autowired
    private RechargeService rechargeService;
    @PostMapping("/verify-payment")
    public ResponseEntity<Map<String,Object>> verifyPayment(@RequestBody PaymentVerificationRequest request){
        return ResponseEntity.ok(rechargeService.verifyPayment(request));
    }
    //Get all Recharge
    //Get invoice by user_ID
    @GetMapping("/user/{user_id}")
    public ResponseEntity<List<Recharge>> getInvoiceByUserId(@PathVariable String user_id){
        return internetRechargeRepository.findByUserId(user_id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //Get all Recharge
    @GetMapping
    public ResponseEntity<List<Recharge>> getAllRecharge(){
        return ResponseEntity.ok(internetRechargeRepository.findAll());
    }
}

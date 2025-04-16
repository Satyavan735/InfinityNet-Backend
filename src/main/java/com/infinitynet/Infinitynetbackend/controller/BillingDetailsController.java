package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.WifiPackage;
import com.infinitynet.Infinitynetbackend.repository.BillingDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing-details")
@CrossOrigin(origins = "*")
public class BillingDetailsController {
    @Autowired
    private BillingDetailRepository billingDetailRepository;

    //Get all Invoice
    @GetMapping
    public ResponseEntity<List<BillingDetail>> getAllBillingDetails(){
        return ResponseEntity.ok(billingDetailRepository.findAll());
    }
    //Get invoice by ID
    @GetMapping("/{id}")
    public ResponseEntity<BillingDetail> getInvoiceById(@PathVariable String id){
        return billingDetailRepository.findByInvoiceId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Get invoice by user_ID
    @GetMapping("/user/{user_id}")
    public ResponseEntity<List<BillingDetail>> getInvoiceByUserId(@PathVariable String user_id){
        return billingDetailRepository.findByUserId(user_id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Delete invoice
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable String id){
        billingDetailRepository.deleteByInvoiceId(id);
        return ResponseEntity.noContent().build();
    }
}

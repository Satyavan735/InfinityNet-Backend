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

    //Get all packages
    @GetMapping
    public ResponseEntity<List<BillingDetail>> getAllPackages(){
        return ResponseEntity.ok(billingDetailRepository.findAll());
    }
    //Get package by ID
    @GetMapping("/{id}")
    public ResponseEntity<BillingDetail> getPackageById(@PathVariable String id){
        return billingDetailRepository.findByInvoiceId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Delete package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable String id){
        billingDetailRepository.deleteByInvoiceId(id);
        return ResponseEntity.noContent().build();
    }
}

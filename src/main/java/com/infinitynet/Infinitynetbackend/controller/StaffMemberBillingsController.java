package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.dto.StaffMemberBillingsRequest;
import com.infinitynet.Infinitynetbackend.model.StaffMemberBillings;
import com.infinitynet.Infinitynetbackend.model.StaffMemberBillings;

import com.infinitynet.Infinitynetbackend.repository.StaffMemberBillingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff-invoice")
public class StaffMemberBillingsController {
    @Autowired
    private StaffMemberBillingsRepository staffMemberBillingsRepository;
    //Create Package
    @PostMapping
    public ResponseEntity<StaffMemberBillings> createStaffInvoice(@RequestBody StaffMemberBillingsRequest request){
        String invoiceId="INV"+ UUID.randomUUID().toString().substring(0,8);
        StaffMemberBillings newIncome= StaffMemberBillings.builder()

                .staffname(request.getStaffname())
                .invoiceId(invoiceId)
                .amount(request.getAmount())
                .date(request.getDate())
                .paymentStatus(request.getPaymentStatus())
                .build();
        return ResponseEntity.ok(staffMemberBillingsRepository.save(newIncome));

    }
    //Get all packages
    @GetMapping
    public ResponseEntity<List<StaffMemberBillings>> getAllStaffInvoice(){
        return ResponseEntity.ok(staffMemberBillingsRepository.findAll());
    }
    //Get Invoice by ID
    @GetMapping("/{id}")
    public ResponseEntity<StaffMemberBillings> getStaffInvoiceById(@PathVariable String id){
        return staffMemberBillingsRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update Invoice
    @PutMapping("/{id}")
    public ResponseEntity<StaffMemberBillings> updateStaffInvoice(@PathVariable String id, @RequestBody StaffMemberBillingsRequest request){
        return staffMemberBillingsRepository.findById(id)
                .map(existing->{
                    existing.setAmount(request.getAmount());
                    existing.setDate(request.getDate());
                    existing.setPaymentStatus(request.getPaymentStatus());
                    return ResponseEntity.ok(staffMemberBillingsRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete Invoice
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable String id){
        staffMemberBillingsRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}

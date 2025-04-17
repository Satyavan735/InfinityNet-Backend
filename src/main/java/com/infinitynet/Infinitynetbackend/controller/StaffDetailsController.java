package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.dto.StaffDetailsRequest;
import com.infinitynet.Infinitynetbackend.model.StaffDetails;
import com.infinitynet.Infinitynetbackend.model.StaffDetails;

import com.infinitynet.Infinitynetbackend.repository.StaffDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff-details")
public class StaffDetailsController {
    @Autowired
    private StaffDetailsRepository staffDetailsRepository;
    //Create Staff
    @PostMapping
    public ResponseEntity<StaffDetails> createStaff(@RequestBody StaffDetailsRequest request){
        StaffDetails newstaff= StaffDetails.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .username(request.getUsername())
                .build();
        return ResponseEntity.ok(staffDetailsRepository.save(newstaff));

    }
    //Get all staff
    @GetMapping
    public ResponseEntity<List<StaffDetails>> getAllStaff(){
        return ResponseEntity.ok(staffDetailsRepository.findAll());
    }
    //Get staff by ID
    @GetMapping("/{id}")
    public ResponseEntity<StaffDetails> getStaffById(@PathVariable String id){
        return staffDetailsRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update Staff
    @PutMapping("/{id}")
    public ResponseEntity<StaffDetails> updateIncome(@PathVariable String id, @RequestBody StaffDetailsRequest request){
        return staffDetailsRepository.findById(id)
                .map(existing->{
                    existing.setName(request.getName());
                    existing.setEmail(request.getEmail());
                    existing.setPhone(request.getPhone());
                    existing.setUsername(request.getUsername());
                    return ResponseEntity.ok(staffDetailsRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete staff
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaff(@PathVariable String id){
        staffDetailsRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}

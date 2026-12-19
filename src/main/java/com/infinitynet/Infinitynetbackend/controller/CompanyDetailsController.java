package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.CompanyDetailsRequest;
import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.model.CompanyDetails;
import com.infinitynet.Infinitynetbackend.model.CompanyDetails;
import com.infinitynet.Infinitynetbackend.repository.CompanyDetailsRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/company-details")
public class CompanyDetailsController {
    @Autowired
    private CompanyDetailsRepository companyDetailsRepository;
    //Create company
    @PostMapping
    public ResponseEntity<CompanyDetails> createCompany(@RequestBody CompanyDetailsRequest request){
        CompanyDetails newCompany= CompanyDetails.builder()
                .name(request.getName())
                .email(request.getEmail())
                .location(request.getLocation())
                .type(request.getType())
                .build();
        return ResponseEntity.ok(companyDetailsRepository.save(newCompany));

    }
    //Get all Company
    @GetMapping
    public ResponseEntity<List<CompanyDetails>> getAllIncomes(){
        return ResponseEntity.ok(companyDetailsRepository.findAll());
    }

    //Update Company
    @PutMapping("/{id}")
    public ResponseEntity<CompanyDetails> updateCompany(@PathVariable String id, @RequestBody CompanyDetailsRequest request){
        return companyDetailsRepository.findById(id)
                .map(existing->{
                    existing.setName(request.getName());
                    existing.setEmail(request.getEmail());
                    existing.setType(request.getType());
                    existing.setLocation(request.getLocation());
                    return ResponseEntity.ok(companyDetailsRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete company
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable String id){
        companyDetailsRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}

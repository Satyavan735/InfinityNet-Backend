package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.model.IncomeDetails;
import com.infinitynet.Infinitynetbackend.model.WifiPackage;
import com.infinitynet.Infinitynetbackend.repository.IncomeRepository;
import com.infinitynet.Infinitynetbackend.repository.WifiPackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/income")
public class IncomeController {
    @Autowired
    private IncomeRepository incomeRepository;
    //Create Package
    @PostMapping
    public ResponseEntity<IncomeDetails> createIncome(@RequestBody IncomeRequest request){
        IncomeDetails newIncome= IncomeDetails.builder()
                .amount(request.getAmount())
                .type_of_income(request.getType_of_income())
                .date(request.getDate())
                .created_by(request.getCreated_by())
                .build();
        return ResponseEntity.ok(incomeRepository.save(newIncome));

    }
    //Get all packages
    @GetMapping
    public ResponseEntity<List<IncomeDetails>> getAllIncomes(){
        return ResponseEntity.ok(incomeRepository.findAll());
    }
    //Get package by ID
    @GetMapping("/{id}")
    public ResponseEntity<IncomeDetails> getIncomeById(@PathVariable String id){
        return incomeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update package
    @PutMapping("/{id}")
    public ResponseEntity<IncomeDetails> updateIncome(@PathVariable String id, @RequestBody IncomeRequest request){
        return incomeRepository.findById(id)
                .map(existing->{
                    existing.setAmount(request.getAmount());
                    existing.setType_of_income(request.getType_of_income());
                    existing.setCreated_by(request.getCreated_by());
                    existing.setDate(request.getDate());
                    return ResponseEntity.ok(incomeRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(@PathVariable String id){
        incomeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}

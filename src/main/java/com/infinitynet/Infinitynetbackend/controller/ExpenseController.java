package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.ExpenseRequest;
import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.model.ExpenseDetails;
import com.infinitynet.Infinitynetbackend.model.IncomeDetails;
import com.infinitynet.Infinitynetbackend.model.WifiPackage;
import com.infinitynet.Infinitynetbackend.repository.ExpenseRepository;
import com.infinitynet.Infinitynetbackend.repository.IncomeRepository;
import com.infinitynet.Infinitynetbackend.repository.WifiPackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expense")
public class ExpenseController {
    @Autowired
    private ExpenseRepository expenseRepository;
    //Create Package
    @PostMapping
    public ResponseEntity<ExpenseDetails> createExpense(@RequestBody ExpenseRequest request){
        ExpenseDetails newExpense= ExpenseDetails.builder()
                .amount(request.getAmount())
                .type_of_expense(request.getType_of_expense())
                .date(request.getDate())
                .created_by(request.getCreated_by())
                .build();
        return ResponseEntity.ok(expenseRepository.save(newExpense));

    }
    //Get all packages
    @GetMapping
    public ResponseEntity<List<ExpenseDetails>> getAllExpenses(){
        return ResponseEntity.ok(expenseRepository.findAll());
    }
    //Get package by ID
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDetails> getExpenseById(@PathVariable String id){
        return expenseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update package
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDetails> updateExpense(@PathVariable String id, @RequestBody ExpenseRequest request){
        return expenseRepository.findById(id)
                .map(existing->{
                    existing.setAmount(request.getAmount());
                    existing.setType_of_expense(request.getType_of_expense());
                    existing.setCreated_by(request.getCreated_by());
                    existing.setDate(request.getDate());
                    return ResponseEntity.ok(expenseRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable String id){
        expenseRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}

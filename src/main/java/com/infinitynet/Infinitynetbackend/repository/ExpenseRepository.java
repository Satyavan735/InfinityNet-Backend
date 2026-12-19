package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.ExpenseDetails;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ExpenseRepository extends MongoRepository<ExpenseDetails,String> {
    @Override
    Optional<ExpenseDetails> findById(String id);
}

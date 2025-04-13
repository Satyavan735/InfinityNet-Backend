package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.IncomeDetails;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IncomeRepository extends MongoRepository<IncomeDetails,String> {
    @Override
    Optional<IncomeDetails> findById(String id);
}

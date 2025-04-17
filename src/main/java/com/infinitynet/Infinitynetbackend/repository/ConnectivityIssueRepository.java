package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.ConnectionIssue;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ConnectivityIssueRepository extends MongoRepository<ConnectionIssue,String> {
    Optional<List<ConnectionIssue>> findByUserId(String userId);
}

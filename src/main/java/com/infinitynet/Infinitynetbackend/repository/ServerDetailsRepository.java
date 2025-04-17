package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.ServerDetails;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ServerDetailsRepository extends MongoRepository<ServerDetails,String> {
}

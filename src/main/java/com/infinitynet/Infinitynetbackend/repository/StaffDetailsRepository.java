package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.StaffDetails;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StaffDetailsRepository extends MongoRepository<StaffDetails,String> {
}

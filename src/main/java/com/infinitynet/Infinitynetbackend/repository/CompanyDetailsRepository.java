package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.CompanyDetails;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CompanyDetailsRepository extends MongoRepository<CompanyDetails,String> {
}

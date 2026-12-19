package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.StaffMemberBillings;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StaffMemberBillingsRepository extends MongoRepository<StaffMemberBillings,String> {
}

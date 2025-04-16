package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.Recharge;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InternetRechargeRepository extends MongoRepository<Recharge,String> {
    Optional<Recharge> findByInvoiceId(String invoiceId);
    Optional<Recharge> findByConnectionId(String connectionId);
    Optional<Recharge> findByUserId(String userId);
}

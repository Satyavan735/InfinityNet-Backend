package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BillingDetailRepository extends MongoRepository<BillingDetail,String> {
    Optional<List<BillingDetail>> findByUserId(String userId);
    Optional<BillingDetail> findByRazorpayOrderId(String razorpayOrderId);
    Optional<BillingDetail> deleteByInvoiceId(String invoiceId);
    Optional<BillingDetail> findByInvoiceId(String invoiceId);
}

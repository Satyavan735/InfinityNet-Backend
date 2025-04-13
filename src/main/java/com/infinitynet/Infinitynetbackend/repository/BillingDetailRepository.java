package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BillingDetailRepository extends MongoRepository<BillingDetail,String> {
    Optional<BillingDetail> findByInvoiceId(String invoiceId);
    Optional<BillingDetail> findByRazorpayOrderId(String razorpayOrderId);
    Optional<BillingDetail> deleteByInvoiceId(String invoiceId);
}

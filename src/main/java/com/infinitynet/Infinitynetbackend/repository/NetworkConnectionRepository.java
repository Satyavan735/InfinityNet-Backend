package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface NetworkConnectionRepository extends MongoRepository<NetworkConnection, String> {
    Optional<NetworkConnection> findByInvoiceId(String invoiceId);
    Optional<NetworkConnection> findByConnectionId(String connectionId);
    Optional<NetworkConnection> deleteByConnectionId(String connectionId);
    Optional<List<NetworkConnection>> findByUserId(String user_id);
}

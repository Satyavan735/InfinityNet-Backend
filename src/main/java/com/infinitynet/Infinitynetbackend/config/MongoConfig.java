package com.infinitynet.Infinitynetbackend.config;


import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;


@Configuration
public class MongoConfig {

    private final MongoTemplate mongoTemplate;

    public MongoConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @PostConstruct
    public void initIndexes() {
        // For NetworkConnection
        mongoTemplate.indexOps(NetworkConnection.class).ensureIndex(
                new Index().on("invoiceId", Sort.Direction.ASC).unique()
        );
        mongoTemplate.indexOps(NetworkConnection.class).ensureIndex(
                new Index().on("connectionId", Sort.Direction.ASC).unique()
        );

        // For BillingDetail
        mongoTemplate.indexOps(BillingDetail.class).ensureIndex(
                new Index().on("invoiceId", Sort.Direction.ASC).unique()
        );
        mongoTemplate.indexOps(BillingDetail.class).ensureIndex(
                new Index().on("razorpayOrderId", Sort.Direction.ASC).unique()
        );
    }
}
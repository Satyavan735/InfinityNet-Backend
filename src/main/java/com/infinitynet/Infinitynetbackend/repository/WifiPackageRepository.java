package com.infinitynet.Infinitynetbackend.repository;

import com.infinitynet.Infinitynetbackend.model.WifiPackage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface WifiPackageRepository extends MongoRepository<WifiPackage ,String> {
    List<WifiPackage> findByTitleContainingIgnoreCase(String title);
}

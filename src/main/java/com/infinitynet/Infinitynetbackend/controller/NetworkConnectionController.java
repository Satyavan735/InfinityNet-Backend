package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.dto.NetworkConnectionRequest;
import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.IncomeDetails;
import com.infinitynet.Infinitynetbackend.model.NetworkConnection;
import com.infinitynet.Infinitynetbackend.repository.NetworkConnectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/network-connections")
@CrossOrigin(origins = "*")
public class NetworkConnectionController {
    @Autowired
    private NetworkConnectionRepository networkConnectionRepository;

    //Get all connections
    @GetMapping
    public ResponseEntity<List<NetworkConnection>> getAllConnections(){
        return ResponseEntity.ok(networkConnectionRepository.findAll());
    }

    //Get connection by ID
    @GetMapping("/{connection_id}")
    public ResponseEntity<NetworkConnection> getConnectionById(@PathVariable String connection_id){
        return networkConnectionRepository.findByConnectionId(connection_id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Get connection by User ID
    @GetMapping("/user/{user_id}")
    public ResponseEntity<List<NetworkConnection>> getConnectionByUserId(@PathVariable String user_id){
        return networkConnectionRepository.findByUserId(user_id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update package
    @PutMapping("/{connection_id}")
    public ResponseEntity<NetworkConnection> updateConnection(@PathVariable String connection_id, @RequestBody NetworkConnectionRequest request){
        return networkConnectionRepository.findByConnectionId(connection_id)
                .map(existing->{
                    existing.setStatus(request.getStatus());
                    existing.setAlias(request.getAlias());
                    return ResponseEntity.ok(networkConnectionRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete package
    @DeleteMapping("/{connection_id}")
    public ResponseEntity<Void> deletePackage(@PathVariable String connection_id){
        networkConnectionRepository.deleteByConnectionId(connection_id);
        return ResponseEntity.noContent().build();
    }
}

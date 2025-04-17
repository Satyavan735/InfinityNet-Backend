package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.dto.ServerDetailsRequest;
import com.infinitynet.Infinitynetbackend.model.ServerDetails;
import com.infinitynet.Infinitynetbackend.model.ServerDetails;

import com.infinitynet.Infinitynetbackend.repository.ServerDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/server-details")
public class ServerDetailsController {
    @Autowired
    private ServerDetailsRepository serverDetailsRepository;
    //Create Server
    @PostMapping
    public ResponseEntity<ServerDetails> createServer(@RequestBody ServerDetailsRequest request){
        ServerDetails newServer= ServerDetails.builder()
                .ipaddress(request.getIpaddress())
                .hostname(request.getHostname())
                .alias(request.getAlias())
                .status(request.getStatus())
                .serverType(request.getServerType())
                .service(request.getService())
                .mac(request.getMac())
                .uptime(request.getUptime())
                .username(request.getUsername())
                .password(request.getPassword())
                .build();
        return ResponseEntity.ok(serverDetailsRepository.save(newServer));

    }
    //Get all  server
    @GetMapping
    public ResponseEntity<List<ServerDetails>> getAllServer(){
        return ResponseEntity.ok(serverDetailsRepository.findAll());
    }
    //Get server by ID
    @GetMapping("/{id}")
    public ResponseEntity<ServerDetails> getServerById(@PathVariable String id){
        return serverDetailsRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update Server
    @PutMapping("/{id}")
    public ResponseEntity<ServerDetails> updateServer(@PathVariable String id, @RequestBody ServerDetailsRequest request){
        return serverDetailsRepository.findById(id)
                .map(existing->{
                    existing.setIpaddress(request.getIpaddress());
                    existing.setHostname(request.getHostname());
                    existing.setAlias(request.getAlias());
                    existing.setStatus(request.getStatus());
                    existing.setServerType(request.getServerType());
                    existing.setService(request.getService());
                    existing.setMac(request.getMac());
                    existing.setUptime(request.getUptime());
                    existing.setUsername(request.getUsername());
                    existing.setPassword(request.getPassword());
                    return ResponseEntity.ok(serverDetailsRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete server
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServer(@PathVariable String id){
        serverDetailsRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}

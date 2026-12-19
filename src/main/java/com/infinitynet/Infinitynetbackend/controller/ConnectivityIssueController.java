package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.dto.IssueRequest;
import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.ConnectionIssue;
import com.infinitynet.Infinitynetbackend.model.IncomeDetails;
import com.infinitynet.Infinitynetbackend.repository.BillingDetailRepository;
import com.infinitynet.Infinitynetbackend.repository.ConnectivityIssueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/connectivity_issue")
@CrossOrigin(origins = "*")
public class ConnectivityIssueController {
    @Autowired
    private ConnectivityIssueRepository connectivityIssueRepository;
    //Create Issue
    @PostMapping
    public ResponseEntity<ConnectionIssue> createIssue(@RequestBody IssueRequest request){
        ConnectionIssue newIssue=  ConnectionIssue.builder()
                .connectionId(request.getConnectionId())
                .userId(request.getUserId())
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .issue(request.getIssue())
                .status("Pending")
                .date(new Date())
                .staff("Not Assigned")
                .build();
        return ResponseEntity.ok(connectivityIssueRepository.save(newIssue));

    }
    //Get all Isuue
    @GetMapping
    public ResponseEntity<List<ConnectionIssue>> getAllIssue(){
        return ResponseEntity.ok(connectivityIssueRepository.findAll());
    }
    //Get issue by ID
    @GetMapping("/{id}")
    public ResponseEntity<ConnectionIssue> getIssueById(@PathVariable String id){
        return connectivityIssueRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Get issue by user_ID
    @GetMapping("/user/{user_id}")
    public ResponseEntity<List<ConnectionIssue>> getIssueByUserId(@PathVariable String user_id){
        return connectivityIssueRepository.findByUserId(user_id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update Status And Stafff
    @PutMapping("/{id}")
    public ResponseEntity<ConnectionIssue> updateIssue(@PathVariable String id, @RequestBody IssueRequest request){
        return connectivityIssueRepository.findById(id)
                .map(existing->{
                    existing.setStatus(request.getStatus());
                    existing.setStaff(request.getStaff());
                    return ResponseEntity.ok(connectivityIssueRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete issue
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIssue(@PathVariable String id){
        connectivityIssueRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

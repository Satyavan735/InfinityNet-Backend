package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.model.WifiPackage;
import com.infinitynet.Infinitynetbackend.repository.WifiPackageRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
@CrossOrigin(origins = "*")
public class PackageController {
    @Autowired
    private WifiPackageRepository packageRepository;
    //Create Package
    @PostMapping
    public ResponseEntity<WifiPackage> createPackage(@RequestBody WifiPackageRequest request){
        WifiPackage newPackage= WifiPackage.builder()
                .title(request.getTitle())
                .price(request.getPrice())
                .description(request.getDescription())
                .build();
        return ResponseEntity.ok(packageRepository.save(newPackage));

    }
    //Get all packages
    @GetMapping
    public ResponseEntity<List<WifiPackage>> getAllPackages(){
        return ResponseEntity.ok(packageRepository.findAll());
    }
    //Get package by ID
    @GetMapping("/{id}")
    public ResponseEntity<WifiPackage> getPackageById(@PathVariable String id){
        return packageRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update package
    @PutMapping("/{id}")
    public ResponseEntity<WifiPackage> updatePackage(@PathVariable String id, @RequestBody WifiPackageRequest request){
        return packageRepository.findById(id)
                .map(existing->{
                    existing.setTitle(request.getTitle());
                    existing.setPrice(request.getPrice());
                    existing.setDescription(request.getDescription());
                    return ResponseEntity.ok(packageRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete package
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable String id){
        packageRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    //Search packages by title
    @GetMapping("/search")
    ResponseEntity<List<WifiPackage>> searchPackages(@RequestParam String title){
        return ResponseEntity.ok(packageRepository.findByTitleContainingIgnoreCase(title));
    }

}

//DTO for request
@Data
@AllArgsConstructor
@NoArgsConstructor
class WifiPackageRequest{
    private String title;
    private String price;
    private List<String> description;

}

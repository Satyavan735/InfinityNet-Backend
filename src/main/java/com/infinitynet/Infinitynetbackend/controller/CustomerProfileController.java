package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.model.CustomerProfileDetails;
import com.infinitynet.Infinitynetbackend.model.User;
import com.infinitynet.Infinitynetbackend.repository.CustomerProfileRepository;
import com.infinitynet.Infinitynetbackend.repository.UserRepository;
import com.infinitynet.Infinitynetbackend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "*")
public class CustomerProfileController {

    @Autowired
    private CustomerProfileRepository customerProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/{id}/upload")
    public ResponseEntity<?> uploadProfileImage(    @PathVariable String id,
                                                    @RequestParam(value = "file", required = false) MultipartFile file,
                                                    @RequestParam("name") String name,
                                                    @RequestParam("email") String email,
                                                    @RequestParam("phone") String phone,
                                                    @RequestParam("alternate_number") String alternateNumber,
                                                    @RequestParam("district") String district,
                                                    @RequestParam("tal") String tal,
                                                    @RequestParam("area") String area,
                                                    @RequestParam("house_no") String houseNo,
                                                    @RequestParam("floor") String floor,
                                                    @RequestParam("extra") String extra
    ) throws IOException {

            // Check if customer exists
            Optional<CustomerProfileDetails> optionalCustomer = customerProfileRepository.findById(id);
            CustomerProfileDetails customer;

            if (optionalCustomer.isPresent()) {
                customer = optionalCustomer.get(); // Update existing customer details
            } else {
                // Fetch details from User collection if customer profile doesn't exist
                Optional<User> optionalUser = userRepository.findById(id);
                if (optionalUser.isEmpty()) {
                    return ResponseEntity.badRequest().body("User not found!");
                }

                User user = optionalUser.get();
                customer = new CustomerProfileDetails();
                customer.setId(user.getId());
            }

            // Update profile details
            customer.setName(name);
            customer.setEmail(email);
            customer.setPhone(phone);
            customer.setAlternateNumber(alternateNumber);
            customer.setDistrict(district);
            customer.setTal(tal);
            customer.setArea(area);
            customer.setHouseNo(houseNo);
            customer.setFloor(floor);
            customer.setExtra(extra);

        // If a new file is uploaded, delete the old file and save the new one
            if (file != null && !file.isEmpty()) {
                if (customer.getProfileImagePath() != null) {
                    fileStorageService.deleteFile(customer.getProfileImagePath()); // Delete old image
                }
                // Save new image
                String filePath = fileStorageService.saveFile(file, id);
                customer.setProfileImagePath(filePath);
            }

            // Save customer profile in database
            customerProfileRepository.save(customer);
        // Also update the User collection's name and email
        Optional<User> optionalUser = userRepository.findById(customer.getId());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setName(customer.getName());
            user.setEmail(customer.getEmail());
            userRepository.save(user);
        }

            return ResponseEntity.ok("Profile updated successfully!");

    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<?> getCustomerProfile(@PathVariable String id) {
        Optional<CustomerProfileDetails> optionalCustomer = customerProfileRepository.findById(id);

        if (optionalCustomer.isEmpty()) {
            return ResponseEntity.badRequest().body("Customer not found!");
        }
        CustomerProfileDetails customer = optionalCustomer.get();
        // Modify image path to URL format
        if (customer.getProfileImagePath() != null) {
            String filename = Paths.get(customer.getProfileImagePath()).getFileName().toString();
            String imageUrl = "http://localhost:8080/profile_image/" + filename;
            customer.setProfileImagePath(imageUrl);
        }

        return ResponseEntity.ok(customer);
    }
    @GetMapping("/all-profiles")
    public ResponseEntity<List<CustomerProfileDetails>> getAllCustomerProfiles() {
        List<CustomerProfileDetails> customers = customerProfileRepository.findAll();

        if (customers.isEmpty()) {
            return ResponseEntity.badRequest().body(null);
        }
        // Convert each customer's image path to a URL
        for (CustomerProfileDetails customer : customers) {
            if (customer.getProfileImagePath() != null) {
                String filename = Paths.get(customer.getProfileImagePath()).getFileName().toString();
                String imageUrl = "http://localhost:8080/profile_image/" + filename;
                customer.setProfileImagePath(imageUrl);
            }
        }

        return ResponseEntity.ok(customers);
    }


}

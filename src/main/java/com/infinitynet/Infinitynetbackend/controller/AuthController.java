package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.dto.IncomeRequest;
import com.infinitynet.Infinitynetbackend.model.BillingDetail;
import com.infinitynet.Infinitynetbackend.model.User;
import com.infinitynet.Infinitynetbackend.model.User;
import com.infinitynet.Infinitynetbackend.repository.UserRepository;
import com.infinitynet.Infinitynetbackend.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private UserService userService;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    @Autowired
    private TokenBlackListService tokenBlackListService;
    @Autowired
    private JwtUtil jwtUtil;
    public AuthController(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;

    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody AuthRequest request){
        return userService.registerUser(request,"USER");
    }
    @PostMapping("/register-admin")
    public AuthResponse registerAdmin(@RequestBody AuthRequest request){
        return userService.registerUser(request,"ADMIN");
    }
    //Get Admin Details by ID
    @GetMapping("/admin-details")
    public ResponseEntity<List<User>> getAdminByRole(){
        return userRepository.findByRole("ADMIN")
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //Update package
    @PutMapping("/admin-details/{id}")
    public ResponseEntity<User> updateAdmin(@PathVariable String id, @RequestBody AuthRequest request){
        return userRepository.findById(id)
                .map(existing->{
                    existing.setEmail(request.getEmail());
                    existing.setName(request.getName());
                    existing.setPassword(passwordEncoder.encode(request.getPassword()));
                    return ResponseEntity.ok(userRepository.save(existing));
                }).orElse(ResponseEntity.notFound().build());
    }
    //Delete Admin
    @DeleteMapping("/admin-details/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable String id){
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request){
        return userService.loginUser(request);
    }
    @PostMapping("/logout")
    public AuthResponse logout(@RequestHeader("Authorization") String authHeader){
        if(authHeader !=null && authHeader.startsWith("Bearer ")){
            String token=authHeader.substring(7);
            tokenBlackListService.blacklistToken(token);
        }
        return new AuthResponse("Logged out successfully",null,null,null);
    }
    @GetMapping("/validate-token")
    public ResponseEntity<?> validateJwtToken(@RequestHeader("Authorization") String token){
        try{
            //Extract actual token by removing "Bearer"
            String jwt =token.replace("Bearer ","");
            //Validate token (JwtUtil should verify expiration and blacklist)
            boolean isValid=jwtUtil.validateTokenClientSide(jwt);
            return ResponseEntity.ok(Map.of("valid",isValid));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid",false,"message","Invalid token"));
        }
    }
}

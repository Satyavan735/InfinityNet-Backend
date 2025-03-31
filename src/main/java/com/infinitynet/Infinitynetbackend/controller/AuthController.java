package com.infinitynet.Infinitynetbackend.controller;

import com.infinitynet.Infinitynetbackend.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private UserService userService;
    @Autowired
    private TokenBlackListService tokenBlackListService;
    @Autowired
    private JwtUtil jwtUtil;
    @PostMapping("/register")
    public AuthResponse register(@RequestBody AuthRequest request){
        return userService.registerUser(request,"USER");
    }
    @PostMapping("/register-admin")
    public AuthResponse registerAdmin(@RequestBody AuthRequest request){
        return userService.registerUser(request,"ADMIN");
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

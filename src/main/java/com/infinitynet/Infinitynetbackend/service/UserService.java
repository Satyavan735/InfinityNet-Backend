package com.infinitynet.Infinitynetbackend.service;

import com.infinitynet.Infinitynetbackend.model.User;
import com.infinitynet.Infinitynetbackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    public AuthResponse registerUser(AuthRequest request,String role){
        Optional<User> existingUser=userRepository.findByEmail(request.getEmail());
        if(existingUser.isPresent()){
//            return new AuthResponse("User already exists",null);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User already exists");
        }
        User user=new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        userRepository.save(user);
        return new AuthResponse("User registered successfully", null,null,null);
    }
    public AuthResponse loginUser(AuthRequest request) {
        Optional<User> user=userRepository.findByEmail(request.getEmail());
        if(user.isPresent() && passwordEncoder.matches(request.getPassword(),user.get().getPassword())){
            String token=jwtUtil.generateToken(request.getEmail());
            // Create UserDTO from user data
            UserDTO user_data = new UserDTO(user.get().getId(), user.get().getEmail(), user.get().getRole(), user.get().getName());
            System.out.println("token"+token);
            return new AuthResponse("Login successful",token,user.get().getRole(),user_data);
        }
       // return new AuthResponse("Invalid credentials", null);
        throw new BadCredentialsException("Invalid credentials");
    }
}

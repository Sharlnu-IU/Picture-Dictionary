package com.picdict.adminservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
   
   @Autowired
   private AdminRepository adminRepository;
   
   @PostMapping("/login")
   public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
      Optional<Admin> admin = adminRepository.findByUsername(request.getUsername());
      
      if (admin.isEmpty()) {
         return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new LoginResponse(false, "Invalid username or password", null));
      }
      
      Admin foundAdmin = admin.get();
      if (!foundAdmin.checkPassword(request.getPassword())) {
         return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(new LoginResponse(false, "Invalid username or password", null));
      }
      
      return ResponseEntity.ok(new LoginResponse(true, "Login successful", foundAdmin.getId()));
   }
   
   @PostMapping("/logout")
   public ResponseEntity<LoginResponse> logout() {
      return ResponseEntity.ok(new LoginResponse(true, "Logout successful", null));
   }
}

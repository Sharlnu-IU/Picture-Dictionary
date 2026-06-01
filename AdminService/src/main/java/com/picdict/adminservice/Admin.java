package com.picdict.adminservice;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Entity
@Table(name = "admins")
@Data
public class Admin {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   
   @Column(unique = true, nullable = false)
   private String username;
   
   @Column(nullable = false)
   private String password;
   
   private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
   
   public void setPassword(String rawPassword) {
      this.password = passwordEncoder.encode(rawPassword);
   }
   
   public boolean checkPassword(String rawPassword) {
      return passwordEncoder.matches(rawPassword, this.password);
   }
}

package com.picdict.adminservice;

import lombok.Data;

@Data
public class LoginRequest {
   private String username;
   private String password;
}

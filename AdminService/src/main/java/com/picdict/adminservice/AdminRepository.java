package com.picdict.adminservice;

import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface AdminRepository extends CrudRepository<Admin, Long> {
   Optional<Admin> findByUsername(String username);
}


package com.smartparking.parking.repository;

import com.smartparking.parking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    // FIND USER BY USERNAME
    User findByUsername(String username);

}

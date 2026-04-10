package com.example.stakeholders_service.Repository;

import com.example.stakeholders_service.Model.Role;
import com.example.stakeholders_service.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByRoleNot(Role role);
}

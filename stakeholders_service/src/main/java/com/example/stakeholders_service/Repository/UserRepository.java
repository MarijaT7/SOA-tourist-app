package com.example.stakeholders_service.Repository;

import com.example.stakeholders_service.Model.Role;
import com.example.stakeholders_service.Model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, Long> {
    Optional<User> findByUserId(Long userId);
    List<User> findByRoleNot(Role role);
    boolean existsByUsername(String username);
    boolean existsByUserId(Long userId);
    List<User> findByRole(Role role);
    Optional<User> findByUsername(String username);
    Long findUserIdByUsername(String username);
}

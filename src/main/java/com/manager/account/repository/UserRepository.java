package com.manager.account.repository;

import com.manager.account.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    boolean existsByEmployeeId(String employeeId);

    boolean existsByEmployeeIdAndServer(String employeeId, String server);

    Optional<User> findByEmployeeIdAndServer(String employeeId, String server);

    List<User> findByServer(String server);

    long countByServer(String server);
}

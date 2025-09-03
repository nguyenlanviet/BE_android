package com.manager.account.repository;

import com.manager.account.model.Food;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FoodRepository extends MongoRepository<Food, String> {

    Optional<Food> findByIdAndServer(String id, String server);

    List<Food> findByServer(String server);
}

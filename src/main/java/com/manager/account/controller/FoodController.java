package com.manager.account.controller;

import com.manager.account.data.request.FoodRequest;
import com.manager.account.data.request.UpdateFoodRequest;
import com.manager.account.model.Food;
import com.manager.account.repository.FoodRepository;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/foods")
public class FoodController {

    @Autowired
    private FoodRepository foodRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createFood(HttpServletRequest request, @Valid @RequestBody FoodRequest foodRequest) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String employeeId = claims.getSubject();
        String server = claims.get("server", String.class);

        foodRequest.setCreatedBy(employeeId);
        foodRequest.setServer(server);
        foodRequest.setCreatedAt(LocalDateTime.now());

        Food food = new Food(
                foodRequest.getFoodName(),
                foodRequest.getImage(),
                foodRequest.getPrice(),
                foodRequest.getUnit(),
                foodRequest.getCategory(),
                foodRequest.getDescription(),
                foodRequest.getCreatedBy(),
                foodRequest.getCreatedAt(),
                foodRequest.getServer()
        );

        foodRepository.save(food);

        response.put("code", 0);
        response.put("message", "Resource created successfully");
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFood(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody UpdateFoodRequest updateRequest
    ) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String server = claims.get("server", String.class);

        Optional<Food> optionalFood = foodRepository.findByIdAndServer(id, server);

        if (optionalFood.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 404, "message", "Food not found"));
        }
        Food food = optionalFood.get();
        food.setFoodName(updateRequest.getFoodName());
        food.setPrice(updateRequest.getPrice());
        food.setUnit(updateRequest.getUnit());
        food.setDescription(updateRequest.getDescription());
        food.setImage(updateRequest.getImage());
        food.setCategory(updateRequest.getCategory());

        foodRepository.save(food);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Food updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFood(
            HttpServletRequest request,
            @PathVariable String id
    ) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String server = claims.get("server", String.class);

        Optional<Food> optionalFood = foodRepository.findByIdAndServer(id, server);
        if (optionalFood.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 404, "message", "Food not found"));
        }

        Food food = optionalFood.get();

        foodRepository.delete(food);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Food deleted successfully"));
    }

    @GetMapping("/list")
    public ResponseEntity<?> getFoodsByServer(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String server = claims.get("server", String.class);
        List<Food> foods = foodRepository.findByServer(server);

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", foods
        ));
    }
}

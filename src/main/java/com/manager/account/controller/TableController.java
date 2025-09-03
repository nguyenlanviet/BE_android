package com.manager.account.controller;

import com.manager.account.data.request.CopyItemsRequest;
import com.manager.account.data.request.TableRequest;
import com.manager.account.model.Order;
import com.manager.account.model.OrderItem;
import com.manager.account.model.OrderStatus;
import com.manager.account.model.Table;
import com.manager.account.repository.OrderRepository;
import com.manager.account.repository.TableRepository;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tables")
public class TableController {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createTable(
            HttpServletRequest request,
            @Valid @RequestBody TableRequest tableRequest
    ) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String employeeId = claims.getSubject();
        String server = claims.get("server", String.class);

        tableRequest.setCreatedBy(employeeId);
        tableRequest.setServer(server);
        tableRequest.setCreatedAt(LocalDateTime.now());

        Table food = new Table(
                tableRequest.getTableName(),
                tableRequest.getCreatedBy(),
                tableRequest.getCreatedAt(),
                tableRequest.getServer(),
                null
        );

        tableRepository.save(food);

        response.put("code", 0);
        response.put("message", "Resource created successfully");
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTable(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody TableRequest updateRequest
    ) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String server = claims.get("server", String.class);

        Optional<Table> optionalTable = tableRepository.findByIdAndServer(id, server);

        if (optionalTable.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 404, "message", "Table not found"));
        }
        Table table = optionalTable.get();
        table.setTableName(updateRequest.getTableName());

        tableRepository.save(table);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Table updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTable(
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

        Optional<Table> optionalTable = tableRepository.findByIdAndServer(id, server);
        if (optionalTable.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 404, "message", "Table not found"));
        }

        Table food = optionalTable.get();

        tableRepository.delete(food);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Table deleted successfully"));
    }

    @GetMapping("/list")
    public ResponseEntity<?> getTablesByServer(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String server = claims.get("server", String.class);
        List<Table> tables = tableRepository.findByServer(server);

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", tables
        ));
    }

    @GetMapping("/list-free")
    public ResponseEntity<?> getTablesFreeByServer(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }
        String server = claims.get("server", String.class);
        List<Table> tables = tableRepository.findByServerAndCurrentOrderIdIsNull(server);

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", tables
        ));
    }

    @GetMapping("/{tableId}")
    public ResponseEntity<?> getTableById(
            HttpServletRequest request,
            @PathVariable String tableId
    ) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }

        String server = claims.get("server", String.class);

        // Tìm bàn theo tableId và server
        Optional<Table> optionalTable = tableRepository.findByIdAndServer(tableId, server);

        if (optionalTable.isEmpty()) {
            response.put("code", 1);
            response.put("message", "Table not found");
            return ResponseEntity.status(404).body(response);
        }

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", optionalTable.get()
        ));
    }

    @GetMapping("/{tableId}/current-order/creator")
    public ResponseEntity<?> getCurrentOrderCreator(
            HttpServletRequest request,
            @PathVariable String tableId
    ) {
        Map<String, Object> response = new HashMap<>();

        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }

        String server = claims.get("server", String.class);

        // Tìm bàn theo tableId và server
        Optional<Table> optionalTable = tableRepository.findByIdAndServer(tableId, server);
        if (optionalTable.isEmpty()) {
            response.put("code", 1);
            response.put("message", "Table not found");
            return ResponseEntity.status(404).body(response);
        }

        Table table = optionalTable.get();
        String currentOrderId = table.getCurrentOrderId();

        if (currentOrderId == null) {
            response.put("code", 1);
            response.put("message", "No active order on this table");
            return ResponseEntity.status(404).body(response);
        }

        // Lấy order từ orderId
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(currentOrderId, server);
        if (optionalOrder.isEmpty()) {
            response.put("code", 1);
            response.put("message", "Order not found");
            return ResponseEntity.status(404).body(response);
        }

        Order order = optionalOrder.get();

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "createdBy", order.getCreatedBy()
        ));
    }

    @PostMapping("/copy-items")
    public ResponseEntity<?> copyItemsBetweenTables(
            HttpServletRequest request,
            @Valid @RequestBody CopyItemsRequest dto) {

        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", 1, "message", "Invalid token"));
        }

        String server = claims.get("server", String.class);
        String employeeId = claims.get("employeeId", String.class);

        // 1. Bàn A
        Table sourceTable = tableRepository
                .findByIdAndServer(dto.getSourceTableId(), server)
                .orElse(null);

        if (sourceTable == null || sourceTable.getCurrentOrderId() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 1, "message", "Source table/order not found"));
        }

        Order sourceOrder = orderRepository
                .findByIdAndServer(sourceTable.getCurrentOrderId(), server)
                .orElse(null);

        if (sourceOrder == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 1, "message", "Source order not found"));
        }

        // 2. Bàn B
        Table targetTable = tableRepository
                .findByIdAndServer(dto.getTargetTableId(), server)
                .orElse(null);

        if (targetTable == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("code", 1, "message", "Target table not found"));
        }

        Order targetOrder;
        if (targetTable.getCurrentOrderId() == null) {
            // 3a. Bàn B chưa có order → tạo mới
            targetOrder = new Order();
            targetOrder.setTableId(targetTable.getId());
            targetOrder.setServer(server);
            targetOrder.setCreatedAt(LocalDateTime.now());
            targetOrder.setCreatedBy(employeeId);
            targetOrder.setStatus(OrderStatus.ORDERING);

            // deep‑copy danh sách món
            List<OrderItem> copied = sourceOrder.getItems().stream()
                    .map(OrderItem::clone)
                    .collect(Collectors.toList());

            targetOrder.setItems(copied);
        } else {
            // 3b. Bàn B đã có order → gộp
            targetOrder = orderRepository
                    .findByIdAndServer(targetTable.getCurrentOrderId(), server)
                    .orElseThrow(() -> new IllegalStateException("Order id not found"));

            for (OrderItem src : sourceOrder.getItems()) {
                Optional<OrderItem> exist = targetOrder.getItems().stream()
                        .filter(i -> i.getFoodId().equals(src.getFoodId()))
                        .findFirst();

                if (exist.isPresent()) {
                    exist.get().setQuantity(
                            exist.get().getQuantity() + src.getQuantity()
                    );
                } else {
                    targetOrder.getItems().add(src.clone());
                }
            }
        }

        // 4. Re‑calculate total
        double total = targetOrder.getItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
        targetOrder.setTotalAmount(total);

        // 5. Lưu order và update table B
        orderRepository.save(targetOrder);

        targetTable.setCurrentOrderId(targetOrder.getId());
//        targetTable.setStatus(TableStatus.OCCUPIED);
//        targetTable.setLastUpdated(LocalDateTime.now());
        tableRepository.save(targetTable);

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Items copied successfully",
                "targetOrderId", targetOrder.getId()
        ));
    }
}

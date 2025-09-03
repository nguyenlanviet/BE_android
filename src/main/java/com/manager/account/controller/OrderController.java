package com.manager.account.controller;

import com.manager.account.data.request.AddOrderItemRequest;
import com.manager.account.data.request.OrderRequest;
import com.manager.account.data.request.UpdateOrderItemRequest;
import com.manager.account.entity.OrderWithCreatorDTO;
import com.manager.account.model.*;
import com.manager.account.repository.OrderRepository;
import com.manager.account.repository.TableRepository;
import com.manager.account.repository.UserRepository;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/list")
    public ResponseEntity<?> getOrdersByServerAndTime(
            @RequestParam String server,
            @RequestParam String time
    ) {
        YearMonth yearMonth = YearMonth.parse(time, DateTimeFormatter.ofPattern("MM-yyyy"));
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByServerAndCreatedAtBetween(server, start, end);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Orders", "data", orders));
    }

    @GetMapping("/revenue-by-week")
    public ResponseEntity<?> getRevenueByWeek(
            @RequestParam String server,
            @RequestParam String time
    ) {
        YearMonth yearMonth = YearMonth.parse(time, DateTimeFormatter.ofPattern("MM-yyyy"));
        LocalDate monthStart = yearMonth.atDay(1);
        LocalDate monthEnd = yearMonth.atEndOfMonth();

        // Khởi tạo danh sách tuần
        List<Map<String, Object>> weeklyRevenue = new ArrayList<>();
        int weekIndex = 1;
        LocalDate current = monthStart;

        while (!current.isAfter(monthEnd)) {
            LocalDate weekStart = current;
            LocalDate weekEnd = current.plusDays(6).isAfter(monthEnd) ? monthEnd : current.plusDays(6);

            // Chuyển sang LocalDateTime để truy vấn
            LocalDateTime startDateTime = weekStart.atStartOfDay();
            LocalDateTime endDateTime = weekEnd.atTime(23, 59, 59);

            // Truy vấn hoá đơn đã hoàn thành trong tuần
            List<Order> orders = orderRepository.findByServerAndStatusAndCreatedAtBetween(
                    server, OrderStatus.COMPLETED, startDateTime, endDateTime);

            // Tính tổng tiền
            double total = orders.stream().mapToDouble(Order::getTotalAmount).sum();

            weeklyRevenue.add(Map.of(
                    "week", weekIndex,
                    "total", total
            ));

            current = current.plusDays(7);
            weekIndex++;
        }

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Weekly revenue",
                "data", weeklyRevenue
        ));
    }

    @GetMapping("/most-favorite-food")
    public ResponseEntity<?> getMostFavoriteFood(
            @RequestParam String server,
            @RequestParam String time
    ) {
        YearMonth yearMonth = YearMonth.parse(time, DateTimeFormatter.ofPattern("MM-yyyy"));
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByServerAndCreatedAtBetween(server, start, end)
                .stream().filter(order -> order.getStatus() == OrderStatus.COMPLETED).collect(Collectors.toList());
        if (orders.isEmpty()) {
            return ResponseEntity.ok(Map.of("code", 0, "message", "Orders"));
        }
        OrderItem result = getMostFrequentOrderItem(orders);
        return ResponseEntity.ok(Map.of("code", 0, "message", "Orders", "data", Objects.requireNonNullElse(result, null)));
    }

    private OrderItem getMostFrequentOrderItem(List<Order> orders) {
        Map<String, Integer> frequencyMap = new HashMap<>();
        Map<String, Integer> quantityMap = new HashMap<>();
        Map<String, OrderItem> foodItemSample = new HashMap<>();

        for (Order order : orders) {
            Set<String> foodIdsInOrder = new HashSet<>();

            for (OrderItem item : order.getItems()) {
                String foodId = item.getFoodId();

                // Đếm quantity (có thể xuất hiện nhiều lần)
                quantityMap.put(foodId, quantityMap.getOrDefault(foodId, 0) + item.getQuantity());

                // Lưu mẫu item nếu chưa có
                foodItemSample.putIfAbsent(foodId, item);

                // Dùng để đếm tần suất xuất hiện (mỗi order chỉ tính 1 lần)
                foodIdsInOrder.add(foodId);
            }

            // Sau khi gom foodId trong hóa đơn, cập nhật frequency
            for (String foodId : foodIdsInOrder) {
                frequencyMap.put(foodId, frequencyMap.getOrDefault(foodId, 0) + 1);
            }
        }

        // Tìm max frequency
        int maxFreq = frequencyMap.values().stream().max(Integer::compareTo).orElse(0);

        // Tìm tất cả foodId có tần suất cao nhất
        List<String> candidates = frequencyMap.entrySet().stream()
                .filter(e -> e.getValue() == maxFreq)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Trong các candidate, tìm foodId có tổng quantity lớn nhất
        String selectedFoodId = null;
        int maxQuantity = -1;
        for (String foodId : candidates) {
            int qty = quantityMap.getOrDefault(foodId, 0);
            if (qty > maxQuantity) {
                selectedFoodId = foodId;
                maxQuantity = qty;
            }
        }

        return selectedFoodId != null ? foodItemSample.get(selectedFoodId) : null;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(
            HttpServletRequest request,
            @Valid @RequestBody OrderRequest orderRequest
    ) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }

        Table table = tableRepository.findById(orderRequest.getTableId()).orElse(null);
        if (table == null) {
            response.put("code", 1);
            response.put("message", "Table not found");
            return ResponseEntity.ok().body(response);
        }

        String employeeId = claims.getSubject();
        String server = claims.get("server", String.class);

        Order order = new Order();
        order.setTableId(orderRequest.getTableId());
        order.setServer(server);
        order.setCreatedAt(LocalDateTime.now());
        order.setCreatedBy(employeeId);
        order.setStatus(OrderStatus.ORDERING);

        order.setTotalAmount(0);

        orderRepository.save(order);

        // cập nhật bàn
        table.setCurrentOrderId(order.getId());
        tableRepository.save(table);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Order created", "orderId", order.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelOrder(
            HttpServletRequest request,
            @PathVariable String id
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        Map<String, Object> response = new HashMap<>();

        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Invalid or missing token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        String server = claims.get("server", String.class);
        String employeeId = claims.get("employeeId", String.class);  // createdBy field
        String role = claims.get("role", String.class);

        // Tìm order
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(id, server);
        if (optionalOrder.isEmpty()) {
            response.put("code", 1);
            response.put("message", "Order not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Order order = optionalOrder.get();

        // Kiểm tra quyền
        if (!order.getCreatedBy().equals(employeeId) && !role.equals("ADMIN")) {
            response.put("code", 1);
            response.put("message", "You do not have permission to cancel this order");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Xoá order
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        // Cập nhật trạng thái bàn về AVAILABLE nếu order đang là currentOrder của bàn
        Table table = tableRepository.findByIdAndServer(order.getTableId(), server).orElse(null);
        if (table != null && id.equals(table.getCurrentOrderId())) {
            table.setCurrentOrderId(null);
            tableRepository.save(table);
        }

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Order cancelled successfully"
        ));
    }

    @PutMapping("/{id}/add-item")
    public ResponseEntity<?> addItemToOrder(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody AddOrderItemRequest newItem
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String server = claims.get("server", String.class);
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(id, server);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(404).body("Order not found");
        }

        Order order = optionalOrder.get();
        List<OrderItem> items = order.getItems();

        boolean itemExists = false;
        for (OrderItem item : items) {
            if (item.getFoodId().equals(newItem.getFoodId())) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                itemExists = true;
                break;
            }
        }

        if (!itemExists) {
            OrderItem item = new OrderItem();
            item.setFoodId(newItem.getFoodId());
            item.setFoodName(newItem.getFoodName());
            item.setFoodImage(newItem.getFoodImage());
            item.setPrice(newItem.getPrice());
            item.setQuantity(newItem.getQuantity());
            item.setNote(newItem.getNote());
            item.setUnit(newItem.getUnit());
            items.add(item);
        }

        // Recalculate total
        double total = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        order.setTotalAmount(total);
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Item added successfully"));
    }

    @PutMapping("/{id}/update-item")
    public ResponseEntity<?> updateOrderItem(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody UpdateOrderItemRequest update
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String server = claims.get("server", String.class);
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(id, server);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(404).body("Order not found");
        }

        Order order = optionalOrder.get();
        boolean updated = false;

        for (OrderItem item : order.getItems()) {
            if (item.getFoodId().equals(update.getFoodId())) {
                item.setQuantity(update.getQuantity());
                item.setNote(update.getNote());
                updated = true;
                break;
            }
        }

        if (!updated) {
            return ResponseEntity.status(404).body("Item not found in order");
        }

        // Recalculate total
        double total = order.getItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        order.setTotalAmount(total);
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of("code", 0, "message", "Item updated successfully"));
    }

    @DeleteMapping("/{id}/remove-item/{foodId}")
    public ResponseEntity<?> removeItemFromOrder(
            HttpServletRequest request,
            @PathVariable String id,
            @PathVariable String foodId
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String server = claims.get("server", String.class);
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(id, server);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(404).body("Order not found");
        }

        Order order = optionalOrder.get();
        List<OrderItem> items = order.getItems();

        boolean removed = items.removeIf(item -> item.getFoodId().equals(foodId));

        if (!removed) {
            return ResponseEntity.status(404).body(Map.of(
                    "code", 1,
                    "message", "Item not found in order"
            ));
        }

        // Tính lại tổng
        double total = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        order.setTotalAmount(total);
        orderRepository.save(order);

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Item removed successfully"
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(
            HttpServletRequest request,
            @PathVariable String id
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "code", 1,
                    "message", "Token invalid or missing"
            ));
        }

        String server = claims.get("server", String.class);
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(id, server);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of(
                    "code", 1,
                    "message", "Order not found"
            ));
        }

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", optionalOrder.get()
        ));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeOrder(
            HttpServletRequest request,
            @PathVariable String id
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "code", 1,
                    "message", "Invalid or missing token"
            ));
        }

        String server = claims.get("server", String.class);
        Optional<Order> optionalOrder = orderRepository.findByIdAndServer(id, server);

        if (optionalOrder.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of(
                    "code", 1,
                    "message", "Order not found"
            ));
        }

        Order order = optionalOrder.get();

        if (order.getStatus() != OrderStatus.ORDERING) {
            return ResponseEntity.status(400).body(Map.of(
                    "code", 1,
                    "message", "Order is not in ORDERING status"
            ));
        }

        // Cập nhật trạng thái
        order.setStatus(OrderStatus.COMPLETED);
        // order.setCompletedAt(LocalDateTime.now()); // optional: nếu bạn có field này
        orderRepository.save(order);

        // Reset trạng thái bàn
        Table table = tableRepository.findByIdAndServer(order.getTableId(), server).orElse(null);
        if (table != null && id.equals(table.getCurrentOrderId())) {
            // table.setStatus(TableStatus.AVAILABLE);
            table.setCurrentOrderId(null);
            // table.setLastUpdated(LocalDateTime.now());
            tableRepository.save(table);
        }

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Order completed successfully"
        ));
    }

    @GetMapping
    public ResponseEntity<?> listOrders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "code", 1,
                    "message", "Token invalid or missing"));
        }

        String server = claims.get("server", String.class);
        String employeeId = claims.get("employeeId", String.class);
        String role = claims.get("role", String.class);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        List<Order> orders;
        List<OrderWithCreatorDTO> orderWithCreatorDTOS = new ArrayList<>();

        if ("ADMIN".equals(role)) {
            orders = orderRepository.findAllByServer(server, pageable);
        } else {
            orders = orderRepository.findAllByServerAndCreatedBy(server, employeeId, pageable);
        }

        for (Order order : orders) {
            Optional<User> userOpt = userRepository.findByEmployeeIdAndServer(order.getCreatedBy(), server);
            OrderWithCreatorDTO dto = order.convert();

            userOpt.ifPresent(user -> dto.setEmployeeName(user.getDisplayName()));
            tableRepository.findByIdAndServer(order.getTableId(), server).ifPresent(table -> dto.setTableName(table.getTableName()));

            orderWithCreatorDTOS.add(dto);
        }

        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", orderWithCreatorDTOS
        ));
    }
}

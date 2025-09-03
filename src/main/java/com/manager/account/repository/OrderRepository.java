package com.manager.account.repository;

import com.manager.account.model.Order;
import com.manager.account.model.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends MongoRepository<Order, String> {

    Optional<Order> findByIdAndServer(String id, String server);

    // Admin: lấy toàn bộ đơn của một server
    List<Order> findAllByServer(String server, Pageable pageable);

    // Waiter: lấy đơn của server + người tạo
    List<Order> findAllByServerAndCreatedBy(String server,
                                            String createdBy,
                                            Pageable pageable);

    List<Order> findByServerAndCreatedAtBetween(String server, LocalDateTime start, LocalDateTime end);

    List<Order> findByServerAndStatusAndCreatedAtBetween(
            String server,
            OrderStatus status,
            LocalDateTime start,
            LocalDateTime end
    );
}

package com.manager.account.repository;

import com.manager.account.model.Table;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TableRepository extends MongoRepository<Table, String> {

    Optional<Table> findByIdAndServer(String id, String server);

    List<Table> findByServer(String server);

    List<Table> findByServerAndCurrentOrderIdIsNull(String server);
}

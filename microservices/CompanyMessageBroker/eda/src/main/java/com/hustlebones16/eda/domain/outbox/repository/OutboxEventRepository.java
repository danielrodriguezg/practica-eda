package com.hustlebones16.eda.domain.outbox.repository;

import com.hustlebones16.eda.domain.outbox.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findTop100ByOrderById();
}

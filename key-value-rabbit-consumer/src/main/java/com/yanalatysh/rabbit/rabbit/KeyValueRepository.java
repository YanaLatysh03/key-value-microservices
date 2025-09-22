package com.yanalatysh.rabbit.rabbit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KeyValueRepository extends JpaRepository<KeyValueEntity, String> {
    Optional<KeyValueEntity> findByKey(String key);
}

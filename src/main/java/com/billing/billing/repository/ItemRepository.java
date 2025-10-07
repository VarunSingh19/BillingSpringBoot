package com.billing.billing.repository;

import com.billing.billing.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Optional<Item> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
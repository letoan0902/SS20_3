package org.example.ss20_3.repository;

import org.example.ss20_3.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @EntityGraph(attributePaths = {"items", "items.product"})
    List<PurchaseOrder> findByUserId(Long userId);

    long countByUserId(Long userId);
}

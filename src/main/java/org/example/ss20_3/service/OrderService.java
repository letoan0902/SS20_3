package org.example.ss20_3.service;

import lombok.RequiredArgsConstructor;
import org.example.ss20_3.dto.OrderSummaryResponse;
import org.example.ss20_3.entity.AppUser;
import org.example.ss20_3.entity.OrderItem;
import org.example.ss20_3.entity.OrderStatus;
import org.example.ss20_3.entity.Product;
import org.example.ss20_3.repository.PurchaseOrderRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    @Transactional(readOnly = true)
    public OrderSummaryResponse getMySummary() {
        AppUser currentUser = (AppUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<org.example.ss20_3.entity.PurchaseOrder> completedOrders = purchaseOrderRepository.findByUserId(currentUser.getId())
                .stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .toList();
        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();
        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getProduct)
                .filter(Objects::nonNull)
                .map(Product::getName)
                .distinct()
                .toList();
        return new OrderSummaryResponse(totalSpent, purchasedItems);
    }
}

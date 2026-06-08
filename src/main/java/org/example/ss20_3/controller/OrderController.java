package org.example.ss20_3.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss20_3.dto.OrderSummaryResponse;
import org.example.ss20_3.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryResponse> getMySummary() {
        return ResponseEntity.ok(orderService.getMySummary());
    }
}

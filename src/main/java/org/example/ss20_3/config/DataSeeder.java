package org.example.ss20_3.config;

import org.example.ss20_3.entity.AppUser;
import org.example.ss20_3.entity.OrderItem;
import org.example.ss20_3.entity.OrderStatus;
import org.example.ss20_3.entity.Product;
import org.example.ss20_3.entity.PurchaseOrder;
import org.example.ss20_3.repository.AppUserRepository;
import org.example.ss20_3.repository.ProductRepository;
import org.example.ss20_3.repository.PurchaseOrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedInventoryData(
            AppUserRepository appUserRepository,
            ProductRepository productRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            AppUser user = appUserRepository.findByUsername("demo")
                    .orElseGet(() -> appUserRepository.save(AppUser.builder()
                            .username("demo")
                            .password(passwordEncoder.encode("123456"))
                            .email("demo@example.com")
                            .build()));

            if (purchaseOrderRepository.countByUserId(user.getId()) == 0) {
                Product keyboard = productRepository.save(Product.builder()
                        .name("Mechanical Keyboard")
                        .price(500000.0)
                        .build());
                Product mouse = productRepository.save(Product.builder()
                        .name("Wireless Mouse")
                        .price(250000.0)
                        .build());
                Product cable = productRepository.save(Product.builder()
                        .name("USB-C Cable")
                        .price(120000.0)
                        .build());

                PurchaseOrder completedOrder = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now().minusDays(3))
                        .status(OrderStatus.COMPLETED)
                        .user(user)
                        .build();
                completedOrder.setItems(new ArrayList<>(List.of(
                        OrderItem.builder()
                                .order(completedOrder)
                                .product(keyboard)
                                .quantity(1)
                                .unitPrice(500000.0)
                                .build(),
                        OrderItem.builder()
                                .order(completedOrder)
                                .product(mouse)
                                .quantity(2)
                                .unitPrice(250000.0)
                                .build()
                )));

                PurchaseOrder secondCompletedOrder = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now().minusDays(1))
                        .status(OrderStatus.COMPLETED)
                        .user(user)
                        .build();
                secondCompletedOrder.setItems(new ArrayList<>(List.of(
                        OrderItem.builder()
                                .order(secondCompletedOrder)
                                .product(cable)
                                .quantity(3)
                                .unitPrice(120000.0)
                                .build()
                )));

                PurchaseOrder canceledOrder = PurchaseOrder.builder()
                        .orderDate(LocalDateTime.now().minusDays(2))
                        .status(OrderStatus.CANCELED)
                        .user(user)
                        .build();
                canceledOrder.setItems(new ArrayList<>(List.of(
                        OrderItem.builder()
                                .order(canceledOrder)
                                .product(keyboard)
                                .quantity(4)
                                .unitPrice(500000.0)
                                .build()
                )));

                purchaseOrderRepository.saveAll(List.of(completedOrder, secondCompletedOrder, canceledOrder));
            }
        };
    }
}

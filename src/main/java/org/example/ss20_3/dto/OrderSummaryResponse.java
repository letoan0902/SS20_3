package org.example.ss20_3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record OrderSummaryResponse(
        @JsonProperty("total_spent")
        double totalSpent,
        @JsonProperty("purchased_items")
        List<String> purchasedItems
) {
}

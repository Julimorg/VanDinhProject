package com.example.user.repository.projection;

import java.math.BigDecimal;

public interface UserOrderStatsProjection {
    String getUserId();
    int getOrderCount();
    BigDecimal getTotalSpent();
}

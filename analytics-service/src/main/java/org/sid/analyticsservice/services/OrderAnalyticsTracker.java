package org.sid.analyticsservice.services;

import org.sid.analyticsservice.models.OrderAnalyticsResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
public class OrderAnalyticsTracker {

    private final AtomicReference<OrderAnalyticsResult> latestResult = new AtomicReference<>(
            new OrderAnalyticsResult(0, 0.0, System.currentTimeMillis(), System.currentTimeMillis() + 5000)
    );

    public void update(OrderAnalyticsResult result) {
        this.latestResult.set(result);
    }

    public OrderAnalyticsResult getLatest() {
        return this.latestResult.get();
    }
}

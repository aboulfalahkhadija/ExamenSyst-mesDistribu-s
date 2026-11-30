package org.sid.analyticsservice.controllers;

import org.sid.analyticsservice.models.OrderAnalyticsResult;
import org.sid.analyticsservice.services.OrderAnalyticsTracker;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/analytics")
@CrossOrigin("*")
public class AnalyticsRestController {

    private final OrderAnalyticsTracker analyticsTracker;

    public AnalyticsRestController(OrderAnalyticsTracker analyticsTracker) {
        this.analyticsTracker = analyticsTracker;
    }

    @GetMapping("/realtime")
    public OrderAnalyticsResult getRealtimeAnalytics() {
        return analyticsTracker.getLatest();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAnalytics() {
        SseEmitter emitter = new SseEmitter(600000L); // 10 minutes timeout
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

        executor.scheduleAtFixedRate(() -> {
            try {
                emitter.send(analyticsTracker.getLatest());
            } catch (IOException e) {
                emitter.completeWithError(e);
                executor.shutdown();
            }
        }, 0, 1, TimeUnit.SECONDS);

        emitter.onCompletion(executor::shutdown);
        emitter.onTimeout(executor::shutdown);

        return emitter;
    }
}

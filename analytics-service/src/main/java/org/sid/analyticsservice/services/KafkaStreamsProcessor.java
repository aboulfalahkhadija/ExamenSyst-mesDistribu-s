package org.sid.analyticsservice.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.sid.analyticsservice.models.OrderAnalyticsResult;
import org.sid.analyticsservice.models.OrderKafkaDTO;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;

@Configuration
@EnableKafkaStreams
@Slf4j
public class KafkaStreamsProcessor {

    public static final String ORDERS_INPUT_TOPIC = "orders-topic";
    public static final String ORDERS_ANALYTICS_TOPIC = "orders-analytics-topic";

    private final OrderAnalyticsTracker analyticsTracker;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public KafkaStreamsProcessor(OrderAnalyticsTracker analyticsTracker) {
        this.analyticsTracker = analyticsTracker;
    }

    @Bean
    public KStream<String, OrderKafkaDTO> kStream(StreamsBuilder builder) {
        JsonSerde<OrderKafkaDTO> orderSerde = new JsonSerde<>(OrderKafkaDTO.class);
        JsonSerde<OrderAnalyticsResult> analyticsSerde = new JsonSerde<>(OrderAnalyticsResult.class);

        KStream<String, OrderKafkaDTO> inputStream = builder.stream(
                ORDERS_INPUT_TOPIC,
                Consumed.with(Serdes.String(), orderSerde)
        );

        // Fenêtre temporelle de 5 secondes (Tumbling Window)
        TimeWindows timeWindows = TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5));

        KTable<Windowed<String>, OrderAnalyticsResult> aggregatedTable = inputStream
                .map((key, order) -> new KeyValue<>("ALL_ORDERS", order))
                .groupByKey(Grouped.with(Serdes.String(), orderSerde))
                .windowedBy(timeWindows)
                .aggregate(
                        () -> new OrderAnalyticsResult(0, 0.0, 0, 0),
                        (key, order, aggregate) -> {
                            aggregate.setOrderCount(aggregate.getOrderCount() + 1);
                            aggregate.setTotalAmount(aggregate.getTotalAmount() + order.getTotalAmount());
                            return aggregate;
                        },
                        Materialized.with(Serdes.String(), analyticsSerde)
                );

        KStream<String, OrderAnalyticsResult> resultStream = aggregatedTable
                .toStream()
                .map((windowedKey, aggregate) -> {
                    aggregate.setWindowStart(windowedKey.window().start());
                    aggregate.setWindowEnd(windowedKey.window().end());

                    log.info("Analytics Window [{} - {}]: Count = {}, Total = {} DH",
                            windowedKey.window().startTime(),
                            windowedKey.window().endTime(),
                            aggregate.getOrderCount(),
                            aggregate.getTotalAmount());

                    // Mise à jour de l'état consultable en temps réel
                    analyticsTracker.update(aggregate);

                    return new KeyValue<>(windowedKey.key(), aggregate);
                });

        resultStream.to(ORDERS_ANALYTICS_TOPIC, Produced.with(Serdes.String(), analyticsSerde));

        return inputStream;
    }
}

package ru.netology.monitoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class DemoControllerTest {

    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
    private final DemoController controller = new DemoController(meterRegistry);

    @Test
    void okEndpointReturns200() {
        assertEquals(HttpStatus.OK, controller.ok().getStatusCode());
    }

    @Test
    void notFoundEndpointReturns404() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, controller::notFound);

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void errorEndpointReturns500() {
        assertThrows(IllegalStateException.class, controller::error);
    }

    @Test
    void customMetricEndpointIncrementsCounter() {
        controller.customMetric();

        assertEquals(1.0, meterRegistry.get("demo.controller.custom.calls").counter().count());
    }
}


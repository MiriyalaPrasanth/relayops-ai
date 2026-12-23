package com.relayops.events;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventServiceTest {
    @Test
    void reportsIngestionUnavailableUntilDurabilityIsImplemented() {
        EventService service = new EventService();

        assertEquals(IngestionAvailability.UNAVAILABLE, service.ingestionAvailability());
    }
}

package com.relayops.events;

import org.springframework.stereotype.Service;

@Service
public class EventService {
    public IngestionAvailability ingestionAvailability() {
        return IngestionAvailability.UNAVAILABLE;
    }
}

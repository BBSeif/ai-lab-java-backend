package aiproject.message;

import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(UUID eventId, Long orderId, String customerEmail, Instant occurredAt) {}
package com.gestetner.servvista.Events;

import java.time.LocalDateTime;

public record BreakdownCreatedEvent(
        String breakdownNumber,
        String machineReferenceNumber,
        String technicianName,
        LocalDateTime expectedCompletionAt,
        String contactPersonName,
        String contactMobileNumber
) {
}

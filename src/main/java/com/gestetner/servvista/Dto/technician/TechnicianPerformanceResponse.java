package com.gestetner.servvista.Dto.technician;

import java.time.LocalDate;

public record TechnicianPerformanceResponse(
        Long technicianId,
        LocalDate fromDate,
        LocalDate toDate,
        PerformanceMetricResponse serviceVisits,
        PerformanceMetricResponse breakdowns
) {
}

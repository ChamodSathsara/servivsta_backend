package com.gestetner.servvista.Dto.reports;

import com.gestetner.servvista.Models.Enums.Organization.Company;

import java.util.List;

public record ServiceScheduleReportResponse(
        String technicianCode,
        String technicianName,
        Company company,
        String month,
        int totalVisits,
        List<ServiceScheduleReportRow> visits) {
}

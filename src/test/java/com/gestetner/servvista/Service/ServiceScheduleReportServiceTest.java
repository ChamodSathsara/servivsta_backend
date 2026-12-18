package com.gestetner.servvista.Service;

import com.gestetner.servvista.Dto.reports.ServiceScheduleReportResponse;
import com.gestetner.servvista.Dto.reports.ServiceScheduleReportRow;
import com.gestetner.servvista.Models.Enums.Agreements.AgreementType;
import com.gestetner.servvista.Models.Enums.Organization.Company;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceScheduleReportServiceTest {
    @Test
    void createsPrintablePdf() throws Exception {
        ServiceScheduleReportService service = new ServiceScheduleReportService(null, null);
        ServiceScheduleReportRow row = new ServiceScheduleReportRow(1L, AgreementType.MA, Company.GESTETNER,
                "C0001", "SAMPLE CUSTOMER PLC", "No. 10", "Main Street", "Colombo 03", "0112345678",
                "MP 2014D", "SERIAL-001", "Q00001", LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 15), 4);
        byte[] pdf = service.pdf(new ServiceScheduleReportResponse(
                "8033", "KAVINDU KALHARA", Company.GESTETNER, "2026-12", 1, List.of(row)));
        assertThat(pdf).startsWith("%PDF".getBytes()).hasSizeGreaterThan(1000);
        Files.createDirectories(Path.of("target", "test-output"));
        Files.write(Path.of("target", "test-output", "service-schedule-sample.pdf"), pdf);
    }
}

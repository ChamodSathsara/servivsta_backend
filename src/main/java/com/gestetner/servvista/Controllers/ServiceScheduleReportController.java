package com.gestetner.servvista.Controllers;

import com.gestetner.servvista.Dto.reports.ServiceScheduleReportResponse;
import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Service.ServiceScheduleReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/reports/service-schedules")
@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
public class ServiceScheduleReportController {
    private final ServiceScheduleReportService service;
    public ServiceScheduleReportController(ServiceScheduleReportService service) { this.service = service; }

    @GetMapping
    public ServiceScheduleReportResponse report(@RequestParam String techCode, @RequestParam Company company,
                                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return service.report(techCode, company, month);
    }

    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@RequestParam String techCode, @RequestParam Company company,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        ServiceScheduleReportResponse report = service.report(techCode, company, month);
        byte[] data = service.pdf(report);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).contentLength(data.length)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("service-schedule-" + report.technicianCode() + "-" + month + ".pdf").build().toString())
                .body(data);
    }
}

package com.gestetner.servvista.Service;

import com.gestetner.servvista.Dto.technician.PerformanceMetricResponse;
import com.gestetner.servvista.Dto.technician.TechnicianPerformanceResponse;
import com.gestetner.servvista.Repositories.breakdowns.BreakdownTechnicianAssignmentRepository;
import com.gestetner.servvista.Repositories.identity.TechnicianRepository;
import com.gestetner.servvista.Repositories.services.ServiceScheduleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class TechnicianPerformanceService {
    private final TechnicianRepository technicianRepository;
    private final ServiceScheduleRepository serviceScheduleRepository;
    private final BreakdownTechnicianAssignmentRepository breakdownAssignmentRepository;

    public TechnicianPerformanceService(
            TechnicianRepository technicianRepository,
            ServiceScheduleRepository serviceScheduleRepository,
            BreakdownTechnicianAssignmentRepository breakdownAssignmentRepository) {
        this.technicianRepository = technicianRepository;
        this.serviceScheduleRepository = serviceScheduleRepository;
        this.breakdownAssignmentRepository = breakdownAssignmentRepository;
    }

    public TechnicianPerformanceResponse get(Long technicianId, LocalDate fromDate, LocalDate toDate) {
        if (!technicianRepository.existsById(technicianId)) {
            throw new EntityNotFoundException("Technician " + technicianId + " was not found");
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("fromDate cannot be after toDate");
        }

        Object[] service = firstRow(serviceScheduleRepository.technicianPerformance(
                technicianId, fromDate, toDate));
        LocalDateTime fromDateTime = fromDate == null ? null : fromDate.atStartOfDay();
        LocalDateTime toDateTime = toDate == null ? null : toDate.plusDays(1).atStartOfDay();
        Object[] breakdown = firstRow(breakdownAssignmentRepository.technicianPerformance(
                technicianId, fromDateTime, toDateTime));

        return new TechnicianPerformanceResponse(
                technicianId, fromDate, toDate, metric(service), metric(breakdown));
    }

    private PerformanceMetricResponse metric(Object[] values) {
        long allocated = number(values[0]);
        long completed = number(values[1]);
        long cancelled = number(values[2]);
        long eligible = Math.max(0, allocated - cancelled);
        double percentage = eligible == 0 ? 0 : Math.round(completed * 10000.0 / eligible) / 100.0;
        return new PerformanceMetricResponse(allocated, cancelled, eligible, completed, percentage);
    }

    private Object[] firstRow(java.util.List<Object[]> rows) {
        return rows.isEmpty() ? new Object[] {0L, 0L, 0L} : rows.getFirst();
    }

    private long number(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }
}

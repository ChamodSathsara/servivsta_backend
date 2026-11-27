package com.gestetner.servvista.Service;

import com.gestetner.servvista.Dto.dashboard.DashboardSummaryResponse;
import com.gestetner.servvista.Models.Enums.Breakdowns.BreakdownStatus;
import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Models.Enums.Services.ServiceScheduleStatus;
import com.gestetner.servvista.Repositories.dashboard.DashboardQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
public class DashboardService {
    private final DashboardQueryRepository queries;

    public DashboardService(DashboardQueryRepository queries) {
        this.queries = queries;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse summary(Company company) {
        LocalDate today = LocalDate.now();
        LocalDate yearStart = today.withDayOfYear(1);
        LocalDateTime yearStartTime = yearStart.atStartOfDay();
        LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();

        Map<String, Long> breakdownCounts = statusCounts(
                queries.breakdownStatusCounts(yearStartTime, tomorrowStart));
        Map<String, Long> visitCounts = statusCounts(
                queries.serviceVisitStatusCounts(yearStart, today));

        LocalDate dailyStart = today.minusDays(10);
        Map<LocalDate, Map<String, Long>> dailyCounts = new HashMap<>();
        mergeDaily(dailyCounts, queries.dailyBreakdownCounts(dailyStart.atStartOfDay(), tomorrowStart));
        mergeDaily(dailyCounts, queries.dailyServiceVisitCounts(dailyStart, today));

        List<DashboardSummaryResponse.DailyJobSummary> daily = new ArrayList<>();
        for (int offset = 10; offset >= 0; offset--) {
            LocalDate date = today.minusDays(offset);
            Map<String, Long> counts = dailyCounts.getOrDefault(date, Map.of());
            long completed = counts.getOrDefault("COMPLETED", 0L);
            long started = counts.getOrDefault("STARTED", 0L);
            long cancelled = counts.getOrDefault("CANCELLED", 0L);
            long total = counts.values().stream().mapToLong(Long::longValue).sum();
            daily.add(new DashboardSummaryResponse.DailyJobSummary(date, total - completed - started - cancelled, completed, started, cancelled, total));
        }

        List<DashboardSummaryResponse.TechnicianPerformance> top = queries
                .topTechnicians(yearStartTime, tomorrowStart, yearStart, today).stream()
                .map(x -> new DashboardSummaryResponse.TechnicianPerformance(
                        x.getTechnicianId(), x.getTechCode(), x.getTechnicianName(),
                        x.getTotalJobs(), x.getCompletedJobs(), percentage(x.getCompletedJobs(), x.getTotalJobs())))
                .toList();

        List<DashboardSummaryResponse.OverdueBreakdown> overdueBreakdowns = queries.overdueBreakdowns().stream()
                .map(x -> new DashboardSummaryResponse.OverdueBreakdown(
                        x.getBreakdownId(), x.getBreakdownNumber(), x.getMachineReferenceNumber(),
                        x.getSiteName(), x.getExpectedCompletionAt(), x.getOverdueDays()))
                .toList();
        List<DashboardSummaryResponse.OverdueServiceVisit> overdueVisits = queries.overdueServiceVisits().stream()
                .map(x -> new DashboardSummaryResponse.OverdueServiceVisit(
                        x.getServiceScheduleId(), x.getAgreementNumber(), x.getMachineReferenceNumber(),
                        x.getSiteName(), x.getExpectedVisitDate(), x.getOverdueDays()))
                .toList();

        String companyName = company == null ? null : company.name();
        DashboardQueryRepository.WarrantySummaryView warrantyCounts =
                queries.warrantySummary(yearStart, today, today.plusDays(30), companyName);
        DashboardSummaryResponse.WarrantySummary warranty = new DashboardSummaryResponse.WarrantySummary(
                company, warrantyCounts.getTotal(), warrantyCounts.getActive(), warrantyCounts.getExpiring(),
                warrantyCounts.getExpired(), warrantyCounts.getVoided());

        long totalBreakdowns = breakdownCounts.values().stream().mapToLong(Long::longValue).sum();
        long totalVisits = visitCounts.values().stream().mapToLong(Long::longValue).sum();
        return new DashboardSummaryResponse(
                today.getYear(), totalBreakdowns,
                breakdownCounts.getOrDefault(BreakdownStatus.COMPLETED.name(), 0L),
                totalVisits, visitCounts.getOrDefault(ServiceScheduleStatus.COMPLETED.name(), 0L),
                daily, top, overdueBreakdowns, overdueVisits, warranty);
    }

    private Map<String, Long> statusCounts(List<DashboardQueryRepository.StatusCountView> rows) {
        Map<String, Long> result = new HashMap<>();
        rows.forEach(row -> result.put(row.getStatus(), row.getTotal()));
        return result;
    }

    private void mergeDaily(Map<LocalDate, Map<String, Long>> target,
            List<DashboardQueryRepository.DailyStatusCountView> rows) {
        rows.forEach(row -> target.computeIfAbsent(row.getJobDate(), ignored -> new HashMap<>())
                .merge(row.getStatus(), row.getTotal(), Long::sum));
    }

    private double percentage(long completed, long total) {
        return total == 0 ? 0 : Math.round(completed * 1000.0 / total) / 10.0;
    }
}

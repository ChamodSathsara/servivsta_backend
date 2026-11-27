package com.gestetner.servvista.Repositories.dashboard;

import com.gestetner.servvista.Models.entity.breakdowns.Breakdown;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface DashboardQueryRepository extends Repository<Breakdown, Long> {

    interface StatusCountView {
        String getStatus();
        long getTotal();
    }

    interface DailyStatusCountView {
        LocalDate getJobDate();
        String getStatus();
        long getTotal();
    }

    interface TechnicianPerformanceView {
        Long getTechnicianId();
        String getTechCode();
        String getTechnicianName();
        long getTotalJobs();
        long getCompletedJobs();
    }

    interface OverdueBreakdownView {
        Long getBreakdownId();
        String getBreakdownNumber();
        String getMachineReferenceNumber();
        String getSiteName();
        LocalDateTime getExpectedCompletionAt();
        long getOverdueDays();
    }

    interface OverdueServiceVisitView {
        Long getServiceScheduleId();
        String getAgreementNumber();
        String getMachineReferenceNumber();
        String getSiteName();
        LocalDate getExpectedVisitDate();
        long getOverdueDays();
    }

    interface WarrantySummaryView {
        long getTotal();
        long getActive();
        long getExpiring();
        long getExpired();
        long getVoided();
    }

    @Query(value = """
            select b.status as status, count(*) as total
            from breakdown b
            where b.created_at >= :start and b.created_at < :end
            group by b.status
            """, nativeQuery = true)
    List<StatusCountView> breakdownStatusCounts(LocalDateTime start, LocalDateTime end);

    @Query(value = """
            select s.status as status, count(*) as total
            from service_schedule s
            where s.expected_visit_date between :start and :end
            group by s.status
            """, nativeQuery = true)
    List<StatusCountView> serviceVisitStatusCounts(LocalDate start, LocalDate end);

    @Query(value = """
            select date(b.created_at) as jobDate, b.status as status, count(*) as total
            from breakdown b
            where b.created_at >= :start and b.created_at < :end
            group by date(b.created_at), b.status
            """, nativeQuery = true)
    List<DailyStatusCountView> dailyBreakdownCounts(LocalDateTime start, LocalDateTime end);

    @Query(value = """
            select s.expected_visit_date as jobDate, s.status as status, count(*) as total
            from service_schedule s
            where s.expected_visit_date between :start and :end
            group by s.expected_visit_date, s.status
            """, nativeQuery = true)
    List<DailyStatusCountView> dailyServiceVisitCounts(LocalDate start, LocalDate end);

    @Query(value = """
            select t.technician_id as technicianId,
                   t.tech_code as techCode,
                   u.user_name as technicianName,
                   count(*) as totalJobs,
                   sum(j.completed) as completedJobs
            from (
                select a.technician_id,
                       case when b.status = 'COMPLETED' then 1 else 0 end as completed
                from breakdown_technician_assignment a
                join breakdown b on b.breakdown_id = a.breakdown_id
                where a.assignment_status = 'CURRENT'
                  and b.created_at >= :startTime and b.created_at < :endTime
                union all
                select s.assigned_technician_id,
                       case when s.status = 'COMPLETED' then 1 else 0 end as completed
                from service_schedule s
                where s.assigned_technician_id is not null
                  and s.expected_visit_date between :startDate and :endDate
            ) j
            join technician t on t.technician_id = j.technician_id
            join users u on u.user_id = t.user_id
            group by t.technician_id, t.tech_code, u.user_name
            order by (sum(j.completed) * 1.0 / count(*)) desc, sum(j.completed) desc
            limit 5
            """, nativeQuery = true)
    List<TechnicianPerformanceView> topTechnicians(
            LocalDateTime startTime, LocalDateTime endTime, LocalDate startDate, LocalDate endDate);

    @Query(value = """
            select b.breakdown_id as breakdownId,
                   b.breakdown_number as breakdownNumber,
                   m.machine_reference_number as machineReferenceNumber,
                   s.site_name as siteName,
                   b.expected_completion_at as expectedCompletionAt,
                   datediff(current_date, date(b.expected_completion_at)) as overdueDays
            from breakdown b
            join machine m on m.machine_id = b.machine_id
            join customer_site s on s.customer_site_id = b.customer_site_id
            where b.expected_completion_at < current_timestamp
              and b.status not in ('COMPLETED', 'CANCELLED')
            order by b.expected_completion_at
            limit 5
            """, nativeQuery = true)
    List<OverdueBreakdownView> overdueBreakdowns();

    @Query(value = """
            select s.service_schedule_id as serviceScheduleId,
                   a.agreement_number as agreementNumber,
                   m.machine_reference_number as machineReferenceNumber,
                   cs.site_name as siteName,
                   s.expected_visit_date as expectedVisitDate,
                   datediff(current_date, s.expected_visit_date) as overdueDays
            from service_schedule s
            join machine_agreement a on a.agreement_id = s.agreement_id
            join machine m on m.machine_id = s.machine_id
            left join customer_site cs on cs.customer_site_id = m.current_customer_site_id
            where s.expected_visit_date < current_date
              and s.status not in ('COMPLETED', 'CANCELLED')
            order by s.expected_visit_date
            limit 5
            """, nativeQuery = true)
    List<OverdueServiceVisitView> overdueServiceVisits();

    @Query(value = """
            select count(*) as total,
                   coalesce(sum(case when w.status = 'ACTIVE' and w.end_date >= :today then 1 else 0 end), 0) as active,
                   coalesce(sum(case when w.status = 'ACTIVE' and w.end_date between :today and :expiringEnd then 1 else 0 end), 0) as expiring,
                   coalesce(sum(case when w.status = 'EXPIRED' or w.end_date < :today then 1 else 0 end), 0) as expired,
                   coalesce(sum(case when w.status = 'VOID' then 1 else 0 end), 0) as voided
            from machine_warranty w
            join machine m on m.machine_id = w.machine_id
            where w.end_date >= :yearStart
              and w.start_date <= :today
              and (:company is null or m.company = :company)
            """, nativeQuery = true)
    WarrantySummaryView warrantySummary(
            LocalDate yearStart, LocalDate today, LocalDate expiringEnd, String company);
}

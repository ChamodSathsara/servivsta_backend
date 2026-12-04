package com.gestetner.servvista.Repositories.breakdowns;

import com.gestetner.servvista.Models.entity.breakdowns.BreakdownTechnicianAssignment;
import com.gestetner.servvista.Models.Enums.Breakdowns.BreakdownAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;

/**
 * Spring Data JPA repository for {@link BreakdownTechnicianAssignment}.
 */
@Repository
public interface BreakdownTechnicianAssignmentRepository extends JpaRepository<BreakdownTechnicianAssignment, Long> {

    @Query("""
            select count(distinct breakdown.breakdownId),
                   count(distinct case when breakdown.status = com.gestetner.servvista.Models.Enums.Breakdowns.BreakdownStatus.COMPLETED then breakdown.breakdownId else null end),
                   count(distinct case when breakdown.status = com.gestetner.servvista.Models.Enums.Breakdowns.BreakdownStatus.CANCELLED then breakdown.breakdownId else null end)
            from BreakdownTechnicianAssignment assignment
            join Breakdown breakdown on breakdown.breakdownId = assignment.breakdownId
            where assignment.technicianId = :technicianId
              and (:fromDateTime is null or breakdown.createdAt >= :fromDateTime)
              and (:toDateTime is null or breakdown.createdAt < :toDateTime)
            """)
    List<Object[]> technicianPerformance(Long technicianId, LocalDateTime fromDateTime, LocalDateTime toDateTime);

    List<BreakdownTechnicianAssignment> findAllByBreakdownIdOrderByAssignedAtDesc(Long breakdownId);

    boolean existsByBreakdownIdAndTechnicianIdAndAssignmentStatus(
            Long breakdownId, Long technicianId, BreakdownAssignmentStatus assignmentStatus);

    void deleteAllByBreakdownId(Long breakdownId);
}

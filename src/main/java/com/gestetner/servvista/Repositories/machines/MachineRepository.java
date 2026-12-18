package com.gestetner.servvista.Repositories.machines;


import com.gestetner.servvista.Models.entity.machines.Machine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Collection;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Machine}.
 */
@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {
    boolean existsByMachineReferenceNumberIgnoreCase(String machineReferenceNumber);

    boolean existsBySerialNumberIgnoreCase(String serialNumber);

    boolean existsBySerialNumberIgnoreCaseAndMachineIdNot(String serialNumber, Long machineId);

    Optional<Machine> findByMachineReferenceNumberIgnoreCase(String machineReferenceNumber);

    @Query(value = "select coalesce(max(cast(substring(machine_reference_number, 2) as unsigned)), 0) " +
            "from machine where machine_reference_number regexp '^Q[0-9]+$'", nativeQuery = true)
    long findMaximumReferenceSequence();

    @Query("""
            select machine from Machine machine
            left join fetch machine.model
            left join fetch machine.machineInvoice
            left join fetch machine.currentCustomerSite
            order by machine.machineId
            """)
    List<Machine> findAllWithDetails();

    @Query(value = """
            select machine from Machine machine
            left join fetch machine.model
            left join fetch machine.machineInvoice
            left join fetch machine.currentCustomerSite
            where (:query is null
                   or lower(machine.machineReferenceNumber) like lower(concat('%', :query, '%'))
                   or lower(machine.serialNumber) like lower(concat('%', :query, '%')))
              and (:company is null or machine.company = :company)
              and (:division is null or machine.division = :division)
              and (:status is null or machine.currentStatus = :status)
              and (:modelId is null or machine.modelId = :modelId)
            """, countQuery = """
            select count(machine) from Machine machine
            where (:query is null
                   or lower(machine.machineReferenceNumber) like lower(concat('%', :query, '%'))
                   or lower(machine.serialNumber) like lower(concat('%', :query, '%')))
              and (:company is null or machine.company = :company)
              and (:division is null or machine.division = :division)
              and (:status is null or machine.currentStatus = :status)
              and (:modelId is null or machine.modelId = :modelId)
            """)
    Page<Machine> findPageWithDetails(String query,
                                      com.gestetner.servvista.Models.Enums.Organization.Company company,
                                      com.gestetner.servvista.Models.Enums.Organization.Division division,
                                      com.gestetner.servvista.Models.Enums.Machines.MachineStatus status,
                                      Long modelId,
                                      Pageable pageable);

    @Query("""
            select machine from Machine machine
            left join fetch machine.model
            left join fetch machine.machineInvoice
            join fetch machine.currentCustomerSite site
            where site.customerId = :customerId
            order by machine.machineReferenceNumber
            """)
    List<Machine> findAllByCustomerIdWithDetails(Long customerId);

    @Query("""
            select machine from Machine machine
            left join fetch machine.model
            left join fetch machine.machineInvoice
            left join fetch machine.currentCustomerSite
            where machine.currentMainTechnicianId = :technicianId
            order by machine.machineReferenceNumber
            """)
    List<Machine> findAllByMainTechnicianIdWithDetails(Long technicianId);

    @Query("""
            select new com.gestetner.servvista.Dto.machines.TechnicianMachineBaseResponse(
                machine.machineId, machine.machineReferenceNumber, machine.serialNumber,
                model.modelNumber, customer.customerId, customer.customerName, site.siteName,
                machine.company, machine.division,
                machine.currentMainTechnicianId, mainTechnician.techCode,
                machine.currentServiceTechnicianId)
            from Machine machine
            left join machine.model model
            left join machine.currentCustomerSite site
            left join site.customer customer
            left join machine.currentMainTechnician mainTechnician
            where machine.currentMainTechnicianId = :technicianId
            order by machine.machineReferenceNumber
            """)
    List<com.gestetner.servvista.Dto.machines.TechnicianMachineBaseResponse>
            findMainTechnicianMachineBase(Long technicianId);

    @Query("""
            select new com.gestetner.servvista.Dto.machines.TechnicianMachineBaseResponse(
                machine.machineId, machine.machineReferenceNumber, machine.serialNumber,
                model.modelNumber, customer.customerId, customer.customerName, site.siteName,
                machine.company, machine.division,
                machine.currentMainTechnicianId, mainTechnician.techCode,
                machine.currentServiceTechnicianId)
            from Machine machine
            left join machine.model model
            left join machine.currentCustomerSite site
            left join site.customer customer
            left join machine.currentMainTechnician mainTechnician
            where machine.currentServiceTechnicianId = :technicianId
            order by machine.machineReferenceNumber
            """)
    List<com.gestetner.servvista.Dto.machines.TechnicianMachineBaseResponse>
            findServiceTechnicianMachineBase(Long technicianId);

    long countByCurrentServiceTechnicianId(Long technicianId);

    @Query("""
            select site.customerId, count(machine)
            from Machine machine
            join machine.currentCustomerSite site
            where site.customerId in :customerIds
            group by site.customerId
            """)
    List<Object[]> countByCustomerIds(Collection<Long> customerIds);

    @Query("""
            select machine from Machine machine
            left join fetch machine.model
            left join fetch machine.machineInvoice
            left join fetch machine.currentCustomerSite
            where machine.machineId = :machineId
            """)
    Optional<Machine> findByIdWithDetails(Long machineId);

    @Query("""
            select distinct machine from Machine machine
            left join fetch machine.model model
            left join fetch machine.machineInvoice invoice
            left join fetch machine.currentCustomerSite site
            where lower(machine.machineReferenceNumber) like lower(concat('%', :query, '%'))
               or lower(machine.serialNumber) like lower(concat('%', :query, '%'))
               or lower(model.modelNumber) like lower(concat('%', :query, '%'))
               or lower(model.modelName) like lower(concat('%', :query, '%'))
               or lower(invoice.invoiceNumber) like lower(concat('%', :query, '%'))
               or lower(site.siteName) like lower(concat('%', :query, '%'))
               or exists (
                    select contact.siteContactId from SiteContact contact
                    where contact.customerSiteId = machine.currentCustomerSiteId
                      and (lower(contact.contactName) like lower(concat('%', :query, '%'))
                           or lower(contact.email) like lower(concat('%', :query, '%')))
               )
            order by machine.machineId
            """)
    List<Machine> search(String query);
}

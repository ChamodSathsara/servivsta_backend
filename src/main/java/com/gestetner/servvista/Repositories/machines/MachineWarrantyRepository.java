package com.gestetner.servvista.Repositories.machines;

import com.gestetner.servvista.Models.entity.machines.MachineWarranty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Spring Data JPA repository for {@link MachineWarranty}.
 */
@Repository
public interface MachineWarrantyRepository extends JpaRepository<MachineWarranty, Long> {
    @Query("select warranty from MachineWarranty warranty join fetch warranty.machine")
    List<MachineWarranty> findAllWithMachine();
}

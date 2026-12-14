package com.gestetner.servvista.Repositories.organization;

import com.gestetner.servvista.Models.entity.organization.UserCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;
import com.gestetner.servvista.Models.Enums.Organization.Company;

/**
 * Spring Data JPA repository for {@link UserCompany}.
 */
@Repository
public interface UserCompanyRepository extends JpaRepository<UserCompany, Long> {
    List<UserCompany> findAllByUserIdIn(Collection<Long> userIds);

    List<UserCompany> findAllByUserIdOrderByUserCompanyId(Long userId);

    List<UserCompany> findAllByCompany(Company company);

    void deleteAllByUserId(Long userId);
}

package gn.departement.sigep.businesscards.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface BusinessCardSettingsJpaRepository extends JpaRepository<BusinessCardSettingsJpaEntity, Long> {

    Optional<BusinessCardSettingsJpaEntity> findByEmployeeId(Long employeeId);
}

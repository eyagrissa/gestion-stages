package tn.gestionstages.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.enums.Role;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRoleAndEnabledTrue(Role role);
}

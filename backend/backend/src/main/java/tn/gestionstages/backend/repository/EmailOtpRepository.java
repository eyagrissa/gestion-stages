package tn.gestionstages.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;
import tn.gestionstages.backend.entity.EmailOtp;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailOtp> findByUserId(Long userId);
}

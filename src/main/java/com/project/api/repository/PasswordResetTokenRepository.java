package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.api.model.PasswordResetToken;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    void deleteByToken(String token);
}

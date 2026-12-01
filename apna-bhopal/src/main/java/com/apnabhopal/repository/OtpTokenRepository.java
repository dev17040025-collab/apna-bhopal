package com.apnabhopal.repository;

import com.apnabhopal.entity.OtpToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findTopByDestinationOrderByCreatedAtDesc(String destination);

    Optional<OtpToken> findTopByDestinationAndUsedFalseOrderByCreatedAtDesc(String destination);
}

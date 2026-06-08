package org.example.ss20_3.repository;

import org.example.ss20_3.entity.UserToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    @EntityGraph(attributePaths = "user")
    Optional<UserToken> findByRefreshToken(String refreshToken);

    @EntityGraph(attributePaths = "user")
    Optional<UserToken> findByIdAndRevokedFalseAndExpiredFalse(Long id);

    List<UserToken> findAllByUserIdAndRevokedFalseAndExpiredFalse(Long userId);
}

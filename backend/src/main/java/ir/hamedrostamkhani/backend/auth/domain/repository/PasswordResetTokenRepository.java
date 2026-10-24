package ir.hamedrostamkhani.backend.auth.domain.repository;

import ir.hamedrostamkhani.backend.auth.domain.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Query("""
        select pt
        from PasswordResetToken pt
        join fetch pt.user u
        join fetch u.account a
        where pt.tokenHash = :tokenHash
        """)
    Optional<PasswordResetToken> findAndFetchUserByTokenHash(@Param("tokenHash") String tokenHash);

    Optional<PasswordResetToken> findByUser_IdAndUsedAtIsNullAndExpiresAtIsNull(Long userId);

    @Modifying
    @Query("""
            delete from PasswordResetToken t
            where t.expiresAt < :now
               or t.usedAt is not null
            """)
    int deleteExpiredOrUsed(@Param("now") LocalDateTime now);

//    @Modifying
//    @Query("""
//            update PasswordResetToken t
//            set t.usedAt = :now
//            where t.user.id = :userId
//              and t.usedAt is null
//    """)
//    void invalidateActiveTokens(
//            Long userId,
//            LocalDateTime now
//    );
}
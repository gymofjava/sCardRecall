package ir.hamedrostamkhani.backend.auth.application;

import ir.hamedrostamkhani.backend.auth.domain.model.RefreshToken;
import ir.hamedrostamkhani.backend.auth.presentation.dto.response.RefreshTokenRotationResult;
import ir.hamedrostamkhani.backend.auth.exception.AuthenticationException;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.auth.domain.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    private final long accessTokenExpiration;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               TokenService tokenService,
                               @Value("${app.security.jwt.refresh-token-expiration}")
                               long accessTokenExpiration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    @Transactional
    public String generateAndSaveRefreshToken(User user) {

        String rawToken = tokenService.generateSecureToken();

        RefreshToken token = RefreshToken.builder()
                .tokenHash(
                        tokenService.hash(rawToken)
                )
                .expiresAt(
                        LocalDateTime.now()
                                .plusSeconds(accessTokenExpiration)
                )
                .user(user)
                .build();

        refreshTokenRepository.save(token);

        return rawToken;
    }

    @Transactional
    public Optional<RefreshToken> revokeByRawToken(String rawToken) {

        Optional<RefreshToken> token = findRefreshToken(rawToken);

        token.ifPresent(refreshToken ->
                refreshToken.setRevokedAt(LocalDateTime.now())
        );

        return token;
    }

    @Transactional
    public void revokeAllFor(Long userId) {
        refreshTokenRepository.revokeAllByUserId(
                userId,
                LocalDateTime.now()
        );
    }

    @Transactional
    public RefreshTokenRotationResult rotate(String oldToken) {

        // find old token
        RefreshToken storedToken =
                refreshTokenRepository
                        .findByTokenHashForUpdate(
                                tokenService.hash(oldToken)
                        )
                        .orElseThrow(
                                () -> new AuthenticationException(
                                        "Invalid refresh token"
                                )
                        );

        // validate account
        if (storedToken.getUser().getAccount().getStatus() != AccountStatus.ACTIVE)
            throw new AuthenticationException(
                    "Invalid refresh token"
            );

        // revoke the old token
        LocalDateTime now = LocalDateTime.now();

        if (storedToken.getRevokedAt() != null) {
            throw new AuthenticationException(
                    "Invalid refresh token"
            );
        }

        if (storedToken.getExpiresAt().isBefore(now)) {
            throw new AuthenticationException(
                    "Invalid refresh token"
            );
        }

        storedToken.setRevokedAt(now);


        // generate new token
        User user = storedToken.getUser();
        String newToken = generateAndSaveRefreshToken(user);

        return new RefreshTokenRotationResult(
                user,
                newToken
        );
    }

    private Optional<RefreshToken> findRefreshToken(String rawToken) {

        String hash = tokenService.hash(rawToken);

        return refreshTokenRepository
                .findByTokenHash(hash);
    }
}
package ir.hamedrostamkhani.backend.auth.application;

import ir.hamedrostamkhani.backend.auth.domain.model.PasswordResetToken;
import ir.hamedrostamkhani.backend.auth.presentation.dto.response.PasswordResetDTO;
import ir.hamedrostamkhani.backend.auth.exception.InvalidPasswordResetTokenException;
import ir.hamedrostamkhani.backend.auth.handlers.ResetPasswordTokenHandler;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.auth.domain.repository.PasswordResetTokenRepository;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final TokenService tokenService;
    private final long passwordResetExpiration;

    public PasswordResetTokenService(
            PasswordResetTokenRepository passwordResetTokenRepository,
            TokenService tokenService,
            @Value("${app.security.password-reset-expiration:900000}")
            long passwordResetExpiration
    ) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.tokenService = tokenService;
        this.passwordResetExpiration = passwordResetExpiration;
    }

    @Transactional
    public PasswordResetDTO saveOrGetPasswordResetToken(User user) {

        Optional<PasswordResetToken> passwordResetToken = passwordResetTokenRepository
                .findByUser_IdAndUsedAtIsNullAndExpiresAtIsNull(user.getId());

        if (passwordResetToken.isPresent())
            return new PasswordResetDTO(
                    null,
                    passwordResetToken.get().getId(),
                    passwordResetToken.get().getExpiresAt()
            );

        String rawToken = tokenService.generateSecureToken();

        PasswordResetToken resetToken =
                PasswordResetToken.builder()
                        .tokenHash(
                                tokenService.hash(
                                        rawToken
                                )
                        )
                        .expiresAt(
                                LocalDateTime.now()
                                        .plusSeconds(passwordResetExpiration)
                        )
                        .user(user)
                        .build();

        passwordResetTokenRepository
                .save(resetToken);

        return new PasswordResetDTO(
                rawToken,
                resetToken.getId(),
                resetToken.getExpiresAt()
        );
    }

    @Transactional
    public void resetAccountByPasswordToken(
            String resetToken,
            String encodedPassword,
            ResetPasswordTokenHandler resetPasswordTokenHandler
    ) {
        String hash = tokenService.hash(resetToken);

        Optional<PasswordResetToken> fetchUserByTokenHash = passwordResetTokenRepository
                .findAndFetchUserByTokenHash(hash);

        if (fetchUserByTokenHash.isPresent()) {
            PasswordResetToken passwordResetToken = fetchUserByTokenHash.get();
            User user = passwordResetToken.getUser();
            UserAccount account = user.getAccount();

            resetPasswordTokenHandler.validate(user);

            account.setFailedLoginAttempts(0);
            account.setStatus(AccountStatus.ACTIVE);
            account.setLockedAt(null);
            account.setPassword(encodedPassword);
            passwordResetToken.setUsedAt(LocalDateTime.now());

            resetPasswordTokenHandler.afterReset(user);

        } else {
            throw new InvalidPasswordResetTokenException();
        }
    }

    public void validateToken(String token) {
        String hash = tokenService.hash(token);

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenHash(hash)
                .orElseThrow(InvalidPasswordResetTokenException::new);

        if (resetToken.getUsedAt() != null) {
            throw new InvalidPasswordResetTokenException(
                    "Password reset token has already been used"
            );
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidPasswordResetTokenException(
                    "Password reset token has expired"
            );
        }
    }
}

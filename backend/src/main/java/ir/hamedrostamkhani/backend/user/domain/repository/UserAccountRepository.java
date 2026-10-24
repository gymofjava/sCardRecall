package ir.hamedrostamkhani.backend.user.domain.repository;

import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Repository for {@link UserAccount} persistence operations.
 */
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    /**
     * Checks whether an account already exists with the given email.
     *
     * @param email account email
     * @return {@code true} when the email is already registered
     */
    boolean existsByEmail(String email);

    /**
     * Finds an account by email when its associated user has not
     * been soft-deleted.
     *
     * @param email account email
     * @return non-deleted user's account
     */
    @Query("""
            select a
            from UserAccount a
            join fetch a.user u
            where a.email = :email
              and u.deletedAt is null
            """)
    Optional<UserAccount> findNotDeletedUserByEmail(
            @Param("email") String email
    );

    /**
     * Finds an account by email and account status when its associated user has not
     * been soft-deleted.
     *
     * @param email  account email
     * @param status account status
     * @return non-deleted user's account with specific account status
     */
    @Query("""
            select a
            from UserAccount a
            join fetch a.user u
            where a.email = :email
              and a.status = :status
              and u.deletedAt is null
            """)
    Optional<UserAccount> findNotDeletedUserByEmailAndStatus(
            @Param("email") String email,
            @Param("status") AccountStatus status
    );

    /**
     * Finds an account by ID only when its associated user has not
     * been soft-deleted.
     *
     * @param id account ID
     * @return active account record
     */
    @Query("""
            select a
            from UserAccount a
            join fetch a.user u
            where a.id = :id
              and u.deletedAt is null
            """)
    Optional<UserAccount> findByIdAndUserNotDeleted(
            @Param("id") Long id
    );

    /**
     * Counts non-deleted accounts with the specified role.
     *
     * <p>This will be useful for enforcing the invariant that the system
     * contains exactly one SUPER_ADMIN.</p>
     *
     * @param role account role
     * @return number of non-deleted accounts with the role
     */
    @Query("""
            select count(a)
            from UserAccount a
            join a.user u
            where a.role = :role
              and u.deletedAt is null
            """)
    long countByRole(@Param("role") Role role);

    /**
     * Finds an account by email when its associated user has not
     * been soft-deleted, and they are active.
     *
     * @param email account email
     * @return active and non-deleted account
     */
    default Optional<UserAccount> findActiveAndNotDeletedUserByEmail(String email) {
        return findNotDeletedUserByEmailAndStatus(
                email,
                AccountStatus.ACTIVE
        );
    }

    @Query("""
            select a
            from UserAccount a
            join fetch a.user
            where a.status = 'LOCKED'
                  and a.role = 'SUPER_ADMIN'
            """)
    Optional<UserAccount> findTheLockedSuperAdmin();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select a
            from UserAccount a
            join fetch a.user
            where a.id = :id
            """)
    Optional<UserAccount> findByIdForUpdate(@Param("id") Long id);
}
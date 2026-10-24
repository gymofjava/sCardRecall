package ir.hamedrostamkhani.backend.user.domain.repository;

import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/**
 * Repository for {@link User} persistence operations.
 *
 * <p>Soft-deleted users are excluded from normal user-management queries.
 * Explicit queries can be added later when SUPER_ADMIN needs to access
 * deleted records for restoration or permanent deletion.</p>
 */
public interface UserRepository extends JpaRepository<User, Long>,
        JpaSpecificationExecutor<User> {

    /**
     * Finds a non-deleted user by ID.
     *
     * @param id user ID
     * @return user when it exists and has not been soft-deleted
     */
    Optional<User> findByIdAndDeletedAtIsNull(Long id);


    boolean existsByIdAndAccount_RoleAndDeletedAtIsNull(Long id, Role role);
}
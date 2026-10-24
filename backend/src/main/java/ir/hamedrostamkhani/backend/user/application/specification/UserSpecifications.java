package ir.hamedrostamkhani.backend.user.application.specification;


import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.DeletionFilter;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import org.springframework.data.jpa.domain.Specification;
public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> hasStatus(AccountStatus status) {
        return (root, query, cb) -> {

            if (status == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("account").get("status"),
                    status
            );
        };
    }

    public static Specification<User> hasRole(Role role) {
        return (root, query, cb) -> {

            if (role == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("account").get("role"),
                    role
            );
        };
    }

    public static Specification<User> hasDeletionState(DeletionFilter deletionFilter) {
        return (root, query, cb) -> {

            if (deletionFilter == null) {
                return cb.conjunction();
            }

            return switch (deletionFilter) {

                case DELETED ->
                        cb.isNotNull(root.get("deletedAt"));

                case ACTIVE ->
                        cb.isNull(root.get("deletedAt"));

                case ALL ->
                        cb.conjunction();
            };
        };
    }
}

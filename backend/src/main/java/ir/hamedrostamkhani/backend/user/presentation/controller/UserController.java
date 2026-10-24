package ir.hamedrostamkhani.backend.user.presentation.controller;

import ir.hamedrostamkhani.backend.user.presentation.dto.request.CreateAdminRequest;
import ir.hamedrostamkhani.backend.user.presentation.dto.request.CreateUserRequest;
import ir.hamedrostamkhani.backend.user.presentation.dto.request.UpdateUserRequest;
import ir.hamedrostamkhani.backend.user.presentation.dto.response.UserResponse;
import ir.hamedrostamkhani.backend.user.presentation.dto.response.UserSummaryResponse;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.DeletionFilter;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import ir.hamedrostamkhani.backend.user.application.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    @PostMapping("/add-admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<UserResponse> createAdmin(
            @Valid @RequestBody CreateAdminRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createAdmin(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@userAuthorization.canGetInfo(authentication, #id)")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                userService.getUser(id)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Page<UserSummaryResponse>> getUsers(
            @RequestParam(required = false)
            AccountStatus status,

            @RequestParam(required = false)
            Role role,

            @RequestParam(defaultValue = "ACTIVE")
            DeletionFilter deletionFilter,

            Pageable pageable
    ) {
        return ResponseEntity.ok(
                userService.getUsers(
                        pageable,
                        status,
                        role,
                        deletionFilter
                )
        );
    }

    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Long> countUsers(
            @RequestParam(required = false)
            AccountStatus status,

            @RequestParam(required = false)
            Role role,

            @RequestParam(defaultValue = "ACTIVE")
            DeletionFilter deletionFilter
    ) {
        return ResponseEntity.ok(
                userService.countUsers(
                        status,
                        role,
                        deletionFilter
                )
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("@userAuthorization.canUpdate(authentication, #id)")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    // we use post because it changes user's state
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> approveUser(
            @PathVariable Long id
    ) {
        userService.approveUser(id);
        return ResponseEntity.noContent().build();
    }

    // we use post because it changes user's state
    @PostMapping("/{id}/enable")
    @PreAuthorize("@userAuthorization.canEnable(authentication, #id)")
    public ResponseEntity<Void> enable(@PathVariable Long id) {
        userService.enable(id);
        return ResponseEntity.noContent().build();
    }

    // we use post because it changes user's state
    @PostMapping("/{id}/disable")
    @PreAuthorize("@userAuthorization.canDisable(authentication, #id)")
    public ResponseEntity<Void> disable(@PathVariable Long id) {
        userService.disable(id);
        return ResponseEntity.noContent().build();
    }

    // we use post because it changes user's state
    @PostMapping("/{id}/promote")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> promoteToAdmin(
            @PathVariable Long id
    ) {
        userService.promoteToAdmin(id);
        return ResponseEntity.noContent().build();
    }

    // we use post because it changes user's state
    @PostMapping("/{id}/demote")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> demoteToUser(
            @PathVariable Long id
    ) {
        userService.demoteToUser(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> softDelete(
            @PathVariable Long id
    ) {
        userService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    // we use post because it changes user's state
    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> restore(
            @PathVariable Long id
    ) {
        userService.restore(id);
        return ResponseEntity.noContent().build();
    }
}
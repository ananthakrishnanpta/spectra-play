package com.qshop.ecommerce.admin;

import com.qshop.ecommerce.account.LoyaltyTiers;
import com.qshop.ecommerce.rbac.Permission;
import com.qshop.ecommerce.rbac.Role;
import com.qshop.ecommerce.rbac.RoleName;
import com.qshop.ecommerce.rbac.RoleRepository;
import com.qshop.ecommerce.security.CurrentUser;
import com.qshop.ecommerce.user.UserAccount;
import com.qshop.ecommerce.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CurrentUser currentUser;

    public UserAdminService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            CurrentUser currentUser) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<DirectoryEntry> list() {
        return userRepository.findAllByOrderByUsernameAsc().stream()
                .map(this::toEntry)
                .toList();
    }

    @Transactional
    public DirectoryEntry update(Long id, RoleUpdateRequest request) {
        UserAccount actor = currentUser.require();
        UserAccount target = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        if (actor.getId().equals(target.getId()) && !request.enabled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You can't disable your own account");
        }

        Set<Role> next = new HashSet<>();
        for (String raw : request.roles()) {
            String name = raw.trim().toUpperCase();
            try {
                RoleName.valueOf(name);
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown role " + raw);
            }
            next.add(roleRepository.findByName(name)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown role " + raw)));
        }

        boolean wasAdmin = hasRole(target, RoleName.ADMIN.name());
        boolean willBeAdmin = next.stream().anyMatch(role -> RoleName.ADMIN.name().equals(role.getName()));
        if (wasAdmin && !willBeAdmin && userRepository.countWithRole(RoleName.ADMIN.name()) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The shop needs at least one admin");
        }
        if (actor.getId().equals(target.getId()) && wasAdmin && !willBeAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ask another admin to change your role");
        }

        target.getRoles().clear();
        target.getRoles().addAll(next);
        target.setEnabled(request.enabled());
        return toEntry(target);
    }

    private boolean hasRole(UserAccount user, String role) {
        return user.getRoles().stream().anyMatch(item -> role.equals(item.getName()));
    }

    private DirectoryEntry toEntry(UserAccount user) {
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .sorted()
                .toList();
        int tierLevel = LoyaltyTiers.tierLevel(user.getLoyaltyPoints());
        return new DirectoryEntry(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEnabled(),
                user.getLoyaltyPoints(),
                tierLevel,
                LoyaltyTiers.tier(tierLevel),
                user.getCreatedAt(),
                roles,
                permissions
        );
    }
}

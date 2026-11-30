package com.qshop.ecommerce.admin;

import com.qshop.ecommerce.rbac.Has;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    @PreAuthorize(Has.USER_READ)
    public List<DirectoryEntry> list() {
        return userAdminService.list();
    }

    @PutMapping("/{id}")
    @PreAuthorize(Has.USER_MANAGE)
    public DirectoryEntry update(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) {
        return userAdminService.update(id, request);
    }
}

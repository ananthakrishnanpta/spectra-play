package com.qshop.ecommerce.security;

import com.qshop.ecommerce.rbac.Permission;
import com.qshop.ecommerce.rbac.Role;
import com.qshop.ecommerce.user.UserAccount;
import com.qshop.ecommerce.user.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class ShopUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public ShopUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        UserAccount user = userRepository.findWithAccessByEmailIgnoreCase(username)
                .or(() -> userRepository.findWithAccessByUsernameIgnoreCase(username))
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + username));
        return toDetails(user);
    }

    @Transactional(readOnly = true)
    public Optional<ShopUserDetails> loadById(Long id) {
        return userRepository.findWithAccessById(id).map(this::toDetails);
    }

    private ShopUserDetails toDetails(UserAccount user) {
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
            for (Permission permission : role.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(permission.getName()));
            }
        }
        return new ShopUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.isEnabled(),
                Set.copyOf(authorities)
        );
    }
}

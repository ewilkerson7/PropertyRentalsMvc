package com.example.PropertyRentalsMvc.security;

import java.util.Collections;

import com.example.PropertyRentalsMvc.model.StaffUser;
import com.example.PropertyRentalsMvc.repository.StaffUserRepository;
import org.apache.log4j.Logger;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = Logger.getLogger(CustomUserDetailsService.class);

    private final StaffUserRepository staffUserRepository;

    public CustomUserDetailsService(StaffUserRepository staffUserRepository) {
        this.staffUserRepository = staffUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        StaffUser staffUser = staffUserRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.warn("Login attempt failed - username not found: " + username);
                    return new UsernameNotFoundException("Staff user not found: " + username);
                });

        String role = staffUser.getRole().startsWith("ROLE_")
                ? staffUser.getRole()
                : "ROLE_" + staffUser.getRole();

        return new User(
                staffUser.getUsername(),
                staffUser.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );
    }
}

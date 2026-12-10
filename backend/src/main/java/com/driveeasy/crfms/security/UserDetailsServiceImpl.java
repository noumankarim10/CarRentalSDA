package com.driveeasy.crfms.security;

import com.driveeasy.crfms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository users;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return users.findByEmail(email.toLowerCase())
                .map(AppPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}

// src/main/java/com/example/datn_v2/security/CustomUserDetailsService.java
package com.example.datn_v2.security;

import com.example.datn_v2.entity.NhanSu;
import com.example.datn_v2.repository.NhanSuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final NhanSuRepository nhanSuRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // username = email
        NhanSu ns = nhanSuRepo.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));

        if (ns.getIsActive() != null && !ns.getIsActive()) {
            throw new UsernameNotFoundException("Tài khoản đã bị khóa / tạm nghỉ");
        }

        return new CustomUserDetails(ns);
    }
}

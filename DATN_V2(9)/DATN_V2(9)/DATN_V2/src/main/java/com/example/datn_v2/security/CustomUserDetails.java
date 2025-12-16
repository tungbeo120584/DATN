// src/main/java/com/example/datn_v2/security/CustomUserDetails.java
package com.example.datn_v2.security;

import com.example.datn_v2.entity.NhanSu;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final NhanSu nhanSu;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(NhanSu ns) {
        this.nhanSu = ns;

        // Map VaiTro trong DB -> ROLE_*
        String role = switch (ns.getVaiTro()) {
            case "Quản lý" -> "ROLE_ADMIN";
            case "Bác sĩ" -> "ROLE_DOCTOR";
            case "Lễ tân" -> "ROLE_RECEPTIONIST";
            case "Trợ thủ" -> "ROLE_ASSISTANT";
            default -> "ROLE_USER";
        };
        this.authorities = List.of(new SimpleGrantedAuthority(role));
    }

    public Integer getId() {
        return nhanSu.getId();
    }

    public String getHoTen() {
        return nhanSu.getHoTen();
    }

    public String getVaiTro() {
        return nhanSu.getVaiTro();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return nhanSu.getMatKhau();
    }

    @Override
    public String getUsername() {
        // đăng nhập bằng email
        return nhanSu.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return nhanSu.getIsActive() == null || nhanSu.getIsActive();
    }
}

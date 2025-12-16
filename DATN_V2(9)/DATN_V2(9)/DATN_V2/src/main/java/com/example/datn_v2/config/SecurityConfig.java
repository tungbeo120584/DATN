// src/main/java/com/example/datn_v2/config/SecurityConfig.java
package com.example.datn_v2.config;

import com.example.datn_v2.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    /** ⚠️ Demo cho nhanh: không mã hóa mật khẩu (DB đang lưu "123") */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )

                .userDetailsService(userDetailsService)

                .authorizeHttpRequests(auth -> auth
                        // Cho phép static + trang login
                        .requestMatchers("/login", "/error", "/403",
                                "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        .requestMatchers(
                                "/dat-lich/**",
                                "/dat-lich-1",
                                "/dat-lich-nhanh",
                                "/api/lich-hen/**"
                        ).permitAll()
                        // Home: chỉ cần đăng nhập
                        .requestMatchers("/home").authenticated()

                        // PHÂN QUYỀN THEO MÔ TẢ CỦA BẠN
                        // Hồ sơ bệnh nhân
                        .requestMatchers("/khach-hang/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")

                        // Khám & điều trị + đơn thuốc + lịch làm bác sĩ
                        .requestMatchers("/kham-dieu-tri/**", "/dieu-tri/**",
                                "/don-thuoc/**", "/lich-lam/**")
                        .hasAnyRole("ADMIN", "DOCTOR")

                        // Lịch hẹn (tất cả bác sĩ)
                        .requestMatchers("/lich-hen/**")
                        .hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "ASSISTANT")

                        // Thanh toán, hóa đơn
                        .requestMatchers("/thanh-toan/**", "/hoa-don/**")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        // Doanh thu, quản lý nhân sự, khuyến mãi, thủ thuật, vật tư
                        .requestMatchers("/doanh-thu/**", "/nhan-su/**",
                                "/khuyen-mai/**", "/dich-vu/**", "/vattu/**")
                        .hasRole("ADMIN")

                        // Mặc định: cần đăng nhập
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")   // POST form tới đây
                        .defaultSuccessUrl("/app", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                )

                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/403")
                );

        return http.build();
    }
}

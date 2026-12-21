package com.textrefiner.eurekaserver;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** Eureka 대시보드와 등록 API를 Basic 인증으로 보호한다. */
@Configuration
public class SecurityConfig {

    // yml의 ${EUREKA_PASSWORD}는 환경변수가 없으면 글자 그대로 비밀번호가 되므로, 여기서 확인해 기동을 막는다
    public SecurityConfig(@Value("${EUREKA_PASSWORD}") String password) {
        if (password.isBlank()) {
            throw new IllegalStateException("EUREKA_PASSWORD가 비어 있습니다.");
        }
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                // Eureka 클라이언트는 CSRF 토큰을 보내지 못한다
                .csrf(csrf -> csrf.ignoringRequestMatchers("/eureka/**"));
        return http.build();
    }
}

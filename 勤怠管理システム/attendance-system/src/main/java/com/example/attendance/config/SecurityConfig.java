package com.example.attendance.config;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import com.example.attendance.security.AppPrincipalFilter;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, UserDetailsService userDetailsService,
            @Value("${app.passkey.rp-id}") String rpId,
            @Value("${app.passkey.rp-name}") String rpName,
            @Value("${app.passkey.origin}") String origin) throws Exception {

        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/login/**", "/webauthn/authenticate/**",
                                 "/css/**", "/js/**", "/error", "/.well-known/**", "/favicon.ico").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/", false)
                .failureHandler(failureHandler()))
            .logout(l -> l
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"))
            .webAuthn(w -> w
                .rpName(rpName)
                .rpId(rpId)
                .allowedOrigins(Set.of(origin)))
            .headers(h -> h
                .contentSecurityPolicy(c -> c.policyDirectives(
                    "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; "
                    + "frame-ancestors 'none'; form-action 'self'"))
                .frameOptions(fo -> fo.deny()))
            .addFilterBefore(new AppPrincipalFilter(userDetailsService), AuthorizationFilter.class)
            .sessionManagement(s -> s.sessionFixation(sf -> sf.migrateSession()));
        return http.build();
    }

    /** 失敗理由によりメッセージを分ける(ID存在有無は区別しない)。 */
    private SimpleUrlAuthenticationFailureHandler failureHandler() {
        return new SimpleUrlAuthenticationFailureHandler() {
            @Override
            public void onAuthenticationFailure(jakarta.servlet.http.HttpServletRequest request,
                    jakarta.servlet.http.HttpServletResponse response,
                    org.springframework.security.core.AuthenticationException exception)
                    throws java.io.IOException {
                String code = "bad";
                if (exception instanceof LockedException) {
                    code = "locked";
                } else if (exception instanceof DisabledException) {
                    code = "bad";
                }
                response.sendRedirect(request.getContextPath() + "/login?error=" + code);
            }
        };
    }
}

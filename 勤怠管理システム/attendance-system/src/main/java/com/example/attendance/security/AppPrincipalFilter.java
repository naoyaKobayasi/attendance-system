package com.example.attendance.security;

import java.io.IOException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * パスキー認証後の Authentication は principal が AppUserDetails ではないため、
 * パスワード認証と同じ AppUserDetails を持つ認証情報に差し替える(コントローラーで統一して扱うため)。
 */
public class AppPrincipalFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final SecurityContextRepository repository = new HttpSessionSecurityContextRepository();

    public AppPrincipalFilter(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)
                && !(auth.getPrincipal() instanceof AppUserDetails)) {
            try {
                UserDetails d = userDetailsService.loadUserByUsername(auth.getName());
                if (!d.isAccountNonLocked()) {
                    throw new UsernameNotFoundException("locked");
                }
                SecurityContext ctx = SecurityContextHolder.createEmptyContext();
                ctx.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(d, null, d.getAuthorities()));
                SecurityContextHolder.setContext(ctx);
                repository.saveContext(ctx, request, response); // セッションにも反映
            } catch (UsernameNotFoundException e) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}

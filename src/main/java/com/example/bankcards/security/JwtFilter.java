package com.example.bankcards.security;

import com.example.bankcards.exception.TokenIsMissingOrInvalid;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            var url = request.getRequestURI();
            var method = request.getMethod();
            if(isSwaggerPath(url) || isStaticResource(url) || isPublicPath(url, method)){
                filterChain.doFilter(request,response);
                return;
            }
            var header = request.getHeader("Authorization");
            if(header != null && header.startsWith("Bearer ")){
                var token = header.substring(7);
                if(jwtUtil.validateToken(token)){
                    SecurityContextHolder.clearContext();
                    var userDTO = jwtUtil.extractUserDTOFromToken(token);
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            userDTO.getId().toString(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + userDTO.getUserType()))
                    );
                    auth.setDetails((new WebAuthenticationDetailsSource()).buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    filterChain.doFilter(request, response);
                    return;
                }
                else {
                    throw new TokenIsMissingOrInvalid("Токен невалиден или отсутствует");
                }
            }
            throw new TokenIsMissingOrInvalid("Токен невалиден или отсутствует");
        } catch (TokenIsMissingOrInvalid e){
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private boolean isStaticResource(String url) {
        return url.startsWith("/static/") ||
                url.startsWith("/resources/") ||
                url.startsWith("/webjars/") ||
                url.startsWith("/css/") ||
                url.startsWith("/js/") ||
                url.startsWith("/images/") ||
                url.endsWith(".css") ||
                url.endsWith(".js") ||
                url.endsWith(".png") ||
                url.endsWith(".jpg") ||
                url.endsWith(".ico") ||
                url.equals("/favicon.ico");
    }

    private boolean isSwaggerPath(String url) {
        return url.startsWith("/swagger") ||
                url.startsWith("/v3/api-docs") ||
                url.contains("api-docs") ||
                url.contains("swagger-resources");
    }

    private boolean isPublicPath(String url, String method) {
        if (method.equals("POST") && SecurityConfig.publicPostUrl.contains(url)) {
            return true;
        }
        return method.equals("GET") && SecurityConfig.publicGetUrl.contains(url);
    }
}

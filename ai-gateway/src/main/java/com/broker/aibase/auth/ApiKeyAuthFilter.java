package com.broker.aibase.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.broker.aibase.config.AiBaseProperties;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter implements Ordered {

    public static final String ATTR_API_KEY = "aiBaseApiKey";

    private final AiBaseProperties properties;

    public ApiKeyAuthFilter(AiBaseProperties properties) {
        this.properties = properties;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "/health".equals(path)
                || path.startsWith("/actuator")
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String presented = presentedKey(request);
        if (!matches(presented, properties.getApiKeys())) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"error\":{\"message\":\"invalid api key\",\"type\":\"auth_error\"}}");
            return;
        }
        request.setAttribute(ATTR_API_KEY, presented);
        filterChain.doFilter(request, response);
    }

    private static String presentedKey(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return header.substring(7).trim();
        }
        String apiKey = request.getHeader("X-API-Key");
        return apiKey == null ? "" : apiKey.trim();
    }

    static boolean matches(String presented, List<String> configured) {
        if (presented == null || presented.isBlank() || configured == null || configured.isEmpty()) {
            return false;
        }
        byte[] actual = presented.getBytes(StandardCharsets.UTF_8);
        for (String candidate : configured) {
            if (candidate == null || candidate.isBlank()) {
                continue;
            }
            byte[] expected = candidate.getBytes(StandardCharsets.UTF_8);
            if (actual.length == expected.length && MessageDigest.isEqual(actual, expected)) {
                return true;
            }
        }
        return false;
    }
}

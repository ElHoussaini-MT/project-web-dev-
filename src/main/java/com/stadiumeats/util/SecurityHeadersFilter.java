package com.stadiumeats.util;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * SecurityHeadersFilter — applies security headers to EVERY response
 * (HTML page, CSS, JS and API), not just {@code /api/*}.
 *
 * <p>This is intentionally mapped to {@code /*} so the protections cover the
 * actual served HTML document, which is what a browser evaluates for
 * clickjacking, MIME-sniffing and Content-Security-Policy.</p>
 *
 * <h3>Content-Security-Policy</h3>
 * The SPA relies on inline event handlers ({@code onclick=...}) and inline
 * style attributes, so {@code 'unsafe-inline'} is required for script-src and
 * style-src to keep the application functional. CSP here is therefore a
 * defense-in-depth layer; the primary XSS protection is systematic output
 * escaping on the client (see {@code escHtml} in app.js) combined with
 * {@code PreparedStatement} on the server.
 *
 * <ul>
 *   <li>{@code default-src 'self'} — only same-origin by default</li>
 *   <li>{@code img-src 'self' https: data:} — menu images use external HTTPS URLs</li>
 *   <li>{@code style-src} + {@code font-src} — allow Google Fonts</li>
 *   <li>{@code frame-ancestors 'none'} — blocks clickjacking (modern equivalent of X-Frame-Options)</li>
 *   <li>{@code object-src 'none'}, {@code base-uri 'self'}, {@code form-action 'self'}</li>
 * </ul>
 */
public class SecurityHeadersFilter implements Filter {

    private static final String CSP =
            "default-src 'self'; " +
            "script-src 'self' 'unsafe-inline'; " +
            "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; " +
            "font-src 'self' https://fonts.gstatic.com; " +
            "img-src 'self' https: data:; " +
            "connect-src 'self'; " +
            "object-src 'none'; " +
            "base-uri 'self'; " +
            "form-action 'self'; " +
            "frame-ancestors 'none'";

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse res = (HttpServletResponse) response;

        // MIME-sniffing protection
        res.setHeader("X-Content-Type-Options", "nosniff");
        // Clickjacking protection (legacy header + CSP frame-ancestors below)
        res.setHeader("X-Frame-Options", "DENY");
        // Limit referrer leakage
        res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        // Restrict powerful browser features
        res.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");
        // Content Security Policy (defense-in-depth against XSS / injection)
        res.setHeader("Content-Security-Policy", CSP);

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}

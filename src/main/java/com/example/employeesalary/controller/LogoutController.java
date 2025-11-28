package com.example.employeesalary.controller;

import com.example.employeesalary.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;

/**
 * Controller for handling logout functionality.
 *
 * Clears OAuth2-related cookies (id_token, refresh_token), removes tokens from
 * the server session, clears the Spring SecurityContext, and either redirects
 * the browser to the login page (HTML routes) or returns 200 for API routes.
 */
@Controller
public class LogoutController {

    private final TokenService tokenService;
    private final String postLogoutRedirectPath;

    public LogoutController(TokenService tokenService,
            @Value("${app.security.post-logout-redirect:/}") String postLogoutRedirectPath) {
        this.tokenService = tokenService;
        this.postLogoutRedirectPath = postLogoutRedirectPath;
    }

    /**
     * Handles logout request via POST.
     *
     * Behavior:
     * - Clears HttpOnly id_token cookie and refresh_token cookie
     * - Removes access_token and refresh_token from HttpSession
     * - Clears Spring SecurityContext
     * - Redirects to /login
     */
    @PostMapping("/signout")
    public RedirectView signout(HttpServletRequest request, HttpServletResponse response) {
        // Clear ID token cookie
        tokenService.clearIdTokenCookie(request, response);
        boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        jakarta.servlet.http.Cookie rtc = new jakarta.servlet.http.Cookie("refresh_token", "");
        rtc.setHttpOnly(true);
        rtc.setSecure(secure);
        rtc.setPath("/");
        rtc.setMaxAge(0);
        response.addCookie(rtc);

        String jsHdr = "JSESSIONID=; Path=/; HttpOnly; " + (secure ? "Secure; " : "") +
                "SameSite=Lax; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT";
        response.addHeader(HttpHeaders.SET_COOKIE, jsHdr);

        // Remove tokens from session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("access_token");
            session.removeAttribute("refresh_token");
            session.invalidate();
        }

        // clear security context
        SecurityContextHolder.clearContext();

        // Redirect to login page
        return new RedirectView("/login");
    }

    /**
     * GET endpoint for logout (for navigation).
     * Mirrors POST /signout but issues an HTTP 302 redirect manually.
     */
    @GetMapping("/signout")
    public void signoutGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Clear ID token cookie
        tokenService.clearIdTokenCookie(request, response);
        boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        jakarta.servlet.http.Cookie rtc = new jakarta.servlet.http.Cookie("refresh_token", "");
        rtc.setHttpOnly(true);
        rtc.setSecure(secure);
        rtc.setPath("/");
        rtc.setMaxAge(0);
        response.addCookie(rtc);

        String jsHdr = "JSESSIONID=; Path=/; HttpOnly; " + (secure ? "Secure; " : "") +
                "SameSite=Lax; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT";
        response.addHeader(HttpHeaders.SET_COOKIE, jsHdr);

        // Remove tokens from session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("access_token");
            session.removeAttribute("refresh_token");
            session.invalidate();
        }

        // clear security context
        SecurityContextHolder.clearContext();

        // redirect to login page
        response.setHeader(HttpHeaders.LOCATION, "/login");
        response.setStatus(302);
    }

    /**
     * API endpoint for logout (matches frontend /api/signout call).
     * Clears cookies/session and returns 200 OK without redirecting.
     */
    @GetMapping("/api/signout")
    @ResponseBody
    public void apiSignout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Clear ID token cookie
        tokenService.clearIdTokenCookie(request, response);
        boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        jakarta.servlet.http.Cookie rtc = new jakarta.servlet.http.Cookie("refresh_token", "");
        rtc.setHttpOnly(true);
        rtc.setSecure(secure);
        rtc.setPath("/");
        rtc.setMaxAge(0);
        response.addCookie(rtc);

        String jsHdr = "JSESSIONID=; Path=/; HttpOnly; " + (secure ? "Secure; " : "") +
                "SameSite=Lax; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT";
        response.addHeader(HttpHeaders.SET_COOKIE, jsHdr);

        // Remove tokens from session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("access_token");
            session.removeAttribute("refresh_token");
            session.invalidate();
        }

        // clear security context
        SecurityContextHolder.clearContext();

        // Return 200 OK for API call
        response.setStatus(HttpServletResponse.SC_OK);
    }
}

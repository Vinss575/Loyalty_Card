package Loyalty.account;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoginLockoutFilter extends OncePerRequestFilter {

    private final LoginAttemptService attempts;

    public LoginLockoutFilter(LoginAttemptService attempts) {
        this.attempts = attempts;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if ("POST".equalsIgnoreCase(request.getMethod())
                && ("/customer/login".equals(path) || "/login".equals(path))) {
            String user = request.getParameter("username");
            if (user == null) user = request.getParameter("phone");
            if (user != null && attempts.isLocked(LoginAttemptService.key(user))) {
                response.sendRedirect(path + "?locked");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
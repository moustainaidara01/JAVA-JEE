package sn.microbank.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sn.microbank.model.Role;
import sn.microbank.model.User;

import java.io.IOException;

/**
 * Protege toutes les pages de l'application sauf /login et les ressources statiques.
 * Redirige vers /login si aucun utilisateur n'est present dans la session.
 * Les pages reservees a l'administrateur (/users/*) exigent en plus le role ADMIN.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;

        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (path.startsWith("/users") && user.getRole() != Role.ADMIN) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Reserve a l'administrateur.");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublic(String path) {
        return path.equals("/login")
                || path.equals("/")
                || path.startsWith("/assets/")
                || path.startsWith("/WEB-INF/");
    }
}

package sn.microbank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.microbank.model.Role;
import sn.microbank.model.User;
import sn.microbank.service.UserService;
import sn.microbank.service.exception.BusinessException;

import java.io.IOException;
import java.util.List;

/** Gestion des utilisateurs (reserve a l'administrateur - voir AuthFilter). */
@WebServlet("/users/*")
public class UserServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            list(req, resp);
        } else if (pathInfo.equals("/new")) {
            req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            editForm(req, resp);
        } else if (pathInfo.equals("/toggle")) {
            toggle(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if ("/create".equals(pathInfo)) {
            create(req, resp);
        } else if ("/update".equals(pathInfo)) {
            update(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<User> users = userService.findAll();
        req.setAttribute("users", users);
        req.getRequestDispatcher("/WEB-INF/views/users/list.jsp").forward(req, resp);
    }

    private void editForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        User user = userService.findById(id);
        if (user == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("editedUser", user);
        req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
    }

    private void create(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = new User();
        user.setNom(req.getParameter("nom"));
        user.setPrenom(req.getParameter("prenom"));
        user.setLogin(req.getParameter("login"));
        user.setRole(Role.valueOf(req.getParameter("role")));
        String password = req.getParameter("password");

        try {
            userService.create(user, password);
            resp.sendRedirect(req.getContextPath() + "/users?success=Utilisateur cree avec succes");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("editedUser", user);
            req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        User user = new User();
        user.setId(id);
        user.setNom(req.getParameter("nom"));
        user.setPrenom(req.getParameter("prenom"));
        user.setRole(Role.valueOf(req.getParameter("role")));
        String password = req.getParameter("password");

        try {
            userService.update(user, password);
            resp.sendRedirect(req.getContextPath() + "/users?success=Utilisateur modifie avec succes");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("editedUser", user);
            req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, resp);
        }
    }

    private void toggle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        try {
            userService.toggleStatus(id);
            resp.sendRedirect(req.getContextPath() + "/users?success=Statut mis a jour");
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/users?error=" + e.getMessage());
        }
    }
}

package sn.microbank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.microbank.dao.PageResult;
import sn.microbank.model.Client;
import sn.microbank.model.ClientStatus;
import sn.microbank.service.AccountService;
import sn.microbank.service.ClientService;
import sn.microbank.service.exception.BusinessException;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Gestion des clients : liste (recherche + pagination), creation, modification,
 * suppression et consultation du detail.
 */
@WebServlet("/clients/*")
public class ClientServlet extends HttpServlet {

    private final ClientService clientService = new ClientService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            list(req, resp);
        } else if (pathInfo.equals("/new")) {
            req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
        } else if (pathInfo.equals("/edit")) {
            editForm(req, resp);
        } else if (pathInfo.equals("/details")) {
            details(req, resp);
        } else if (pathInfo.equals("/delete")) {
            delete(req, resp);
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
        String search = req.getParameter("search");
        int page = parseIntOrDefault(req.getParameter("page"), 0);
        int size = parseIntOrDefault(req.getParameter("size"), 10);

        PageResult<Client> result = clientService.search(search, page, size);

        req.setAttribute("pageResult", result);
        req.setAttribute("search", search);
        req.getRequestDispatcher("/WEB-INF/views/clients/list.jsp").forward(req, resp);
    }

    private void editForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        Client client = clientService.findById(id);
        if (client == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("client", client);
        req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
    }

    private void details(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        Client client = clientService.findById(id);
        if (client == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("client", client);
        req.setAttribute("comptes", accountService.findByClient(id));
        req.getRequestDispatcher("/WEB-INF/views/clients/details.jsp").forward(req, resp);
    }

    private void create(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Client client = bindFromRequest(req, new Client());
        try {
            clientService.create(client);
            resp.sendRedirect(req.getContextPath() + "/clients?success=Client cree avec succes");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("client", client);
            req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
        }
    }

    private void update(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        Client client = bindFromRequest(req, new Client());
        client.setId(id);
        try {
            clientService.update(client);
            resp.sendRedirect(req.getContextPath() + "/clients/details?id=" + id + "&success=Client modifie avec succes");
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("client", client);
            req.getRequestDispatcher("/WEB-INF/views/clients/form.jsp").forward(req, resp);
        }
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        try {
            clientService.delete(id);
            resp.sendRedirect(req.getContextPath() + "/clients?success=Client supprime");
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/clients?error=" + e.getMessage());
        }
    }

    private Client bindFromRequest(HttpServletRequest req, Client client) {
        client.setNom(req.getParameter("nom"));
        client.setPrenom(req.getParameter("prenom"));
        client.setTelephone(req.getParameter("telephone"));
        client.setEmail(req.getParameter("email"));
        client.setAdresse(req.getParameter("adresse"));
        client.setNumeroPiece(req.getParameter("numeroPiece"));

        String dateNaissance = req.getParameter("dateNaissance");
        if (dateNaissance != null && !dateNaissance.isBlank()) {
            client.setDateNaissance(LocalDate.parse(dateNaissance));
        }

        String statut = req.getParameter("statut");
        client.setStatut(statut != null ? ClientStatus.valueOf(statut) : ClientStatus.ACTIF);

        return client;
    }

    static int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(value);
            return parsed < 0 ? defaultValue : parsed;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}

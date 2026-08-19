package sn.microbank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sn.microbank.dao.PageResult;
import sn.microbank.model.*;
import sn.microbank.service.AccountService;
import sn.microbank.service.ClientService;
import sn.microbank.service.OperationService;
import sn.microbank.service.exception.BusinessException;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Gestion des comptes : liste (recherche + pagination), ouverture, consultation
 * du detail et changement de statut (ACTIF / BLOQUE / CLOTURE).
 */
@WebServlet("/accounts/*")
public class AccountServlet extends HttpServlet {

    private final AccountService accountService = new AccountService();
    private final ClientService clientService = new ClientService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            list(req, resp);
        } else if (pathInfo.equals("/new")) {
            newForm(req, resp);
        } else if (pathInfo.equals("/details")) {
            details(req, resp);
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
        } else if ("/status".equals(pathInfo)) {
            changeStatus(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String search = req.getParameter("search");
        int page = ClientServlet.parseIntOrDefault(req.getParameter("page"), 0);
        int size = ClientServlet.parseIntOrDefault(req.getParameter("size"), 10);

        PageResult<Account> result = accountService.search(search, page, size);

        req.setAttribute("pageResult", result);
        req.setAttribute("search", search);
        req.getRequestDispatcher("/WEB-INF/views/accounts/list.jsp").forward(req, resp);
    }

    private void newForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long clientId = Long.valueOf(req.getParameter("clientId"));
        Client client = clientService.findById(clientId);
        if (client == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("client", client);
        req.getRequestDispatcher("/WEB-INF/views/accounts/form.jsp").forward(req, resp);
    }

    private void details(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        Account account = accountService.findById(id);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("account", account);
        req.setAttribute("recentOperations",
                operationService.findByAccountFiltered(id, null, null, null, null, null, 0, 5).getContent());
        req.getRequestDispatcher("/WEB-INF/views/accounts/details.jsp").forward(req, resp);
    }

    private void create(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long clientId = Long.valueOf(req.getParameter("clientId"));
        AccountType type = AccountType.valueOf(req.getParameter("type"));
        String montantParam = req.getParameter("depotInitial");
        BigDecimal depotInitial = (montantParam == null || montantParam.isBlank())
                ? BigDecimal.ZERO : new BigDecimal(montantParam);

        User agent = currentUser(req);
        try {
            Account account = accountService.openAccount(clientId, type, depotInitial, agent);
            resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + account.getId()
                    + "&success=Compte ouvert avec succes");
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/accounts/new?clientId=" + clientId
                    + "&error=" + e.getMessage());
        }
    }

    private void changeStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = Long.valueOf(req.getParameter("id"));
        AccountStatus status = AccountStatus.valueOf(req.getParameter("statut"));
        try {
            accountService.updateStatus(id, status);
            resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + id + "&success=Statut mis a jour");
        } catch (BusinessException e) {
            resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + id + "&error=" + e.getMessage());
        }
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute("user") : null;
    }
}

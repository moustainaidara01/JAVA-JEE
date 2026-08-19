package sn.microbank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sn.microbank.dao.PageResult;
import sn.microbank.model.Account;
import sn.microbank.model.Operation;
import sn.microbank.model.OperationType;
import sn.microbank.model.User;
import sn.microbank.service.AccountService;
import sn.microbank.service.OperationService;
import sn.microbank.service.exception.BusinessException;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Historique des operations (filtres + pagination) et saisie des operations
 * bancaires : depot, retrait, virement.
 */
@WebServlet("/operations/*")
public class OperationServlet extends HttpServlet {

    private final OperationService operationService = new OperationService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            list(req, resp);
        } else if (pathInfo.equals("/deposit")) {
            showForm(req, resp, "/WEB-INF/views/operations/deposit.jsp");
        } else if (pathInfo.equals("/withdraw")) {
            showForm(req, resp, "/WEB-INF/views/operations/withdraw.jsp");
        } else if (pathInfo.equals("/transfer")) {
            showForm(req, resp, "/WEB-INF/views/operations/transfer.jsp");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        if ("/deposit".equals(pathInfo)) {
            deposit(req, resp);
        } else if ("/withdraw".equals(pathInfo)) {
            withdraw(req, resp);
        } else if ("/transfer".equals(pathInfo)) {
            transfer(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        int page = ClientServlet.parseIntOrDefault(req.getParameter("page"), 0);
        int size = ClientServlet.parseIntOrDefault(req.getParameter("size"), 10);

        OperationType type = parseType(req.getParameter("type"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));
        BigDecimal montantMin = parseAmount(req.getParameter("montantMin"));
        BigDecimal montantMax = parseAmount(req.getParameter("montantMax"));

        Account account = accountService.findById(accountId);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        PageResult<Operation> result = operationService.findByAccountFiltered(
                accountId, type, from, to, montantMin, montantMax, page, size);

        req.setAttribute("account", account);
        req.setAttribute("pageResult", result);
        req.setAttribute("type", req.getParameter("type"));
        req.setAttribute("from", req.getParameter("from"));
        req.setAttribute("to", req.getParameter("to"));
        req.setAttribute("montantMin", req.getParameter("montantMin"));
        req.setAttribute("montantMax", req.getParameter("montantMax"));

        req.getRequestDispatcher("/WEB-INF/views/operations/list.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        Account account = accountService.findById(accountId);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("account", account);
        req.getRequestDispatcher(view).forward(req, resp);
    }

    private void deposit(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        BigDecimal montant = parseAmount(req.getParameter("montant"));
        String description = req.getParameter("description");
        try {
            operationService.deposit(accountId, montant, description, currentUser(req));
            redirectToAccount(req, resp, accountId, "Depot effectue avec succes");
        } catch (BusinessException e) {
            handleError(req, resp, "/WEB-INF/views/operations/deposit.jsp", accountId, e);
        }
    }

    private void withdraw(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        BigDecimal montant = parseAmount(req.getParameter("montant"));
        String description = req.getParameter("description");
        try {
            operationService.withdraw(accountId, montant, description, currentUser(req));
            redirectToAccount(req, resp, accountId, "Retrait effectue avec succes");
        } catch (BusinessException e) {
            handleError(req, resp, "/WEB-INF/views/operations/withdraw.jsp", accountId, e);
        }
    }

    private void transfer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        String destinationNumero = req.getParameter("destinationNumero");
        BigDecimal montant = parseAmount(req.getParameter("montant"));
        String description = req.getParameter("description");
        try {
            Account destination = accountService.findByNumeroCompte(destinationNumero);
            if (destination == null) {
                throw new BusinessException("Compte destination introuvable : " + destinationNumero);
            }
            operationService.transfer(accountId, destination.getId(), montant, description, currentUser(req));
            redirectToAccount(req, resp, accountId, "Virement effectue avec succes");
        } catch (BusinessException e) {
            handleError(req, resp, "/WEB-INF/views/operations/transfer.jsp", accountId, e);
        }
    }

    private void handleError(HttpServletRequest req, HttpServletResponse resp, String view,
                              Long accountId, BusinessException e)
            throws ServletException, IOException {
        Account account = accountService.findById(accountId);
        req.setAttribute("account", account);
        req.setAttribute("error", e.getMessage());
        req.getRequestDispatcher(view).forward(req, resp);
    }

    private void redirectToAccount(HttpServletRequest req, HttpServletResponse resp, Long accountId,
                                    String message) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/accounts/details?id=" + accountId + "&success=" + message);
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute("user") : null;
    }

    private OperationType parseType(String value) {
        if (value == null || value.isBlank() || value.equalsIgnoreCase("TOUS")) {
            return null;
        }
        try {
            return OperationType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseAmount(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

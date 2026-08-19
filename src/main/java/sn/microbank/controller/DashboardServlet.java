package sn.microbank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.microbank.service.AccountService;
import sn.microbank.service.ClientService;
import sn.microbank.service.OperationService;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final ClientService clientService = new ClientService();
    private final AccountService accountService = new AccountService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("nbClients", clientService.countAll());
        req.setAttribute("nbComptes", accountService.countAll());
        req.setAttribute("soldeTotal", accountService.sumSoldes());
        req.setAttribute("nbOperationsDuJour", operationService.countToday());

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}

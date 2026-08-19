package sn.microbank.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.microbank.model.Account;
import sn.microbank.model.Operation;
import sn.microbank.service.AccountService;
import sn.microbank.service.OperationService;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Export CSV de l'historique des operations d'un compte (section 21 du cahier des charges). */
@WebServlet("/export/csv")
public class OperationCsvServlet extends HttpServlet {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AccountService accountService = new AccountService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));

        Account account = accountService.findById(accountId);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<Operation> operations = operationService.findByAccountForExport(accountId, from, to);

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=operations_" + account.getNumeroCompte() + ".csv");

        resp.getOutputStream().write(0xEF);
        resp.getOutputStream().write(0xBB);
        resp.getOutputStream().write(0xBF);

        try (PrintWriter writer = new PrintWriter(resp.getOutputStream(), true, StandardCharsets.UTF_8)) {
            writer.println("Date;Reference;Type;Montant;Description");
            for (Operation op : operations) {
                writer.println(String.join(";",
                        op.getDateOperation().format(DATE_FMT),
                        escape(op.getReference()),
                        op.getType().toString(),
                        op.getMontant().toString(),
                        escape(op.getDescription())));
            }
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(";", ",").replace("\n", " ").replace("\r", " ");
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
}

package sn.microbank.controller;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sn.microbank.model.Account;
import sn.microbank.model.Operation;
import sn.microbank.model.OperationType;
import sn.microbank.service.AccountService;
import sn.microbank.service.OperationService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Genere le releve de compte au format PDF (section 20 du cahier des charges). */
@WebServlet("/statement/pdf")
public class StatementPdfServlet extends HttpServlet {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AccountService accountService = new AccountService();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long accountId = Long.valueOf(req.getParameter("accountId"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));
        if (to == null) {
            to = LocalDate.now();
        }
        if (from == null) {
            from = to.minusMonths(1);
        }

        Account account = accountService.findById(accountId);
        if (account == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<Operation> operations = operationService.findByAccountForExport(accountId, from, to);

        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition",
                "attachment; filename=releve_" + account.getNumeroCompte() + ".pdf");

        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        try {
            PdfWriter.getInstance(document, resp.getOutputStream());
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            Paragraph title = new Paragraph("MICROBANK", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("RELEVE DE COMPTE", headerFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(15);
            document.add(subtitle);

            document.add(new Paragraph("Client : " + account.getClient().getNomComplet(), normalFont));
            document.add(new Paragraph("Compte : " + account.getNumeroCompte()
                    + " (" + account.getType() + ")", normalFont));
            document.add(new Paragraph("Periode : " + from.format(DATE_FMT) + " - " + to.format(DATE_FMT), normalFont));
            document.add(new Paragraph("Solde actuel : " + account.getSolde() + " FCFA", normalFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{2, 2, 3, 2, 2});
            table.setWidthPercentage(100);
            addHeaderCell(table, "Date", headerFont);
            addHeaderCell(table, "Reference", headerFont);
            addHeaderCell(table, "Type", headerFont);
            addHeaderCell(table, "Montant", headerFont);
            addHeaderCell(table, "Solde apres", headerFont);

            BigDecimal totalDepots = BigDecimal.ZERO;
            BigDecimal totalRetraits = BigDecimal.ZERO;

            for (Operation op : operations) {
                table.addCell(new PdfPCell(new Phrase(op.getDateOperation().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), normalFont)));
                table.addCell(new PdfPCell(new Phrase(op.getReference(), normalFont)));
                table.addCell(new PdfPCell(new Phrase(op.getType().toString(), normalFont)));

                boolean credit = op.getType() == OperationType.DEPOT || op.getType() == OperationType.VIREMENT_RECU;
                String signe = credit ? "+" : "-";
                table.addCell(new PdfPCell(new Phrase(signe + op.getMontant() + " FCFA", normalFont)));
                table.addCell(new PdfPCell(new Phrase(
                        op.getSoldeApres() != null ? op.getSoldeApres() + " FCFA" : "-", normalFont)));

                if (credit) {
                    totalDepots = totalDepots.add(op.getMontant());
                } else {
                    totalRetraits = totalRetraits.add(op.getMontant());
                }
            }
            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total des depots : " + totalDepots + " FCFA", normalFont));
            document.add(new Paragraph("Total des retraits : " + totalRetraits + " FCFA", normalFont));
            document.add(new Paragraph("Solde final : " + account.getSolde() + " FCFA", headerFont));

        } catch (DocumentException e) {
            throw new ServletException("Erreur lors de la generation du PDF", e);
        } finally {
            document.close();
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new java.awt.Color(230, 230, 230));
        table.addCell(cell);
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

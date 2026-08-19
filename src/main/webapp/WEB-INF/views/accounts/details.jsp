<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="mb" uri="http://microbank.sn/functions" %>
<c:set var="pageTitle" value="Compte ${account.numeroCompte} - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Compte <c:out value="${account.numeroCompte}"/></h2>
    <a href="${pageContext.request.contextPath}/accounts" class="btn btn-outline-secondary">Retour</a>
</div>

<jsp:include page="../common/messages.jsp"/>

<div class="row g-4 mb-4">
    <div class="col-md-6">
        <div class="card p-4 h-100">
            <div class="row">
                <div class="col-6"><strong>Titulaire :</strong></div>
                <div class="col-6">
                    <a href="${pageContext.request.contextPath}/clients/details?id=${account.client.id}">
                        <c:out value="${account.client.nomComplet}"/>
                    </a>
                </div>
                <div class="col-6 mt-2"><strong>Type :</strong></div>
                <div class="col-6 mt-2"><c:out value="${account.type}"/></div>
                <div class="col-6 mt-2"><strong>Solde :</strong></div>
                <div class="col-6 mt-2 fw-bold fs-5">
                    <fmt:formatNumber value="${account.solde}" pattern="#,##0"/> FCFA
                </div>
                <div class="col-6 mt-2"><strong>Date d'ouverture :</strong></div>
                <div class="col-6 mt-2"><c:out value="${mb:date(account.dateOuverture)}"/></div>
                <div class="col-6 mt-2"><strong>Statut :</strong></div>
                <div class="col-6 mt-2">
                    <span class="badge ${account.statut == 'ACTIF' ? 'bg-success' : account.statut == 'BLOQUE' ? 'bg-warning' : 'bg-secondary'}">
                        <c:out value="${account.statut}"/>
                    </span>
                </div>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/accounts/status" class="mt-3 d-flex gap-2">
                <input type="hidden" name="id" value="${account.id}">
                <select name="statut" class="form-select form-select-sm w-auto">
                    <option value="ACTIF" ${account.statut == 'ACTIF' ? 'selected' : ''}>ACTIF</option>
                    <option value="BLOQUE" ${account.statut == 'BLOQUE' ? 'selected' : ''}>BLOQUE</option>
                    <option value="CLOTURE" ${account.statut == 'CLOTURE' ? 'selected' : ''}>CLOTURE</option>
                </select>
                <button type="submit" class="btn btn-sm btn-outline-dark">Changer le statut</button>
            </form>
        </div>
    </div>

    <div class="col-md-6">
        <div class="card p-4 h-100">
            <h5>Operations</h5>
            <div class="d-flex flex-wrap gap-2 mb-3">
                <a href="${pageContext.request.contextPath}/operations/deposit?accountId=${account.id}" class="btn btn-success btn-sm">Depot</a>
                <a href="${pageContext.request.contextPath}/operations/withdraw?accountId=${account.id}" class="btn btn-danger btn-sm">Retrait</a>
                <a href="${pageContext.request.contextPath}/operations/transfer?accountId=${account.id}" class="btn btn-primary btn-sm">Virement</a>
                <a href="${pageContext.request.contextPath}/operations?accountId=${account.id}" class="btn btn-outline-secondary btn-sm">Historique complet</a>
            </div>
            <h6>Documents</h6>
            <div class="d-flex flex-wrap gap-2">
                <a href="${pageContext.request.contextPath}/statement/pdf?accountId=${account.id}" class="btn btn-outline-dark btn-sm">Telecharger le releve PDF</a>
                <a href="${pageContext.request.contextPath}/export/csv?accountId=${account.id}" class="btn btn-outline-dark btn-sm">Exporter CSV</a>
            </div>
        </div>
    </div>
</div>

<h4>Dernieres operations</h4>
<div class="table-responsive">
<table class="table table-hover bg-white">
    <thead class="table-dark">
    <tr>
        <th>Date</th>
        <th>Reference</th>
        <th>Type</th>
        <th>Montant</th>
        <th>Solde</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="op" items="${recentOperations}">
        <tr>
            <td><c:out value="${mb:datetime(op.dateOperation)}"/></td>
            <td><c:out value="${op.reference}"/></td>
            <td><c:out value="${op.type}"/></td>
            <td class="${op.type == 'DEPOT' || op.type == 'VIREMENT_RECU' ? 'text-success' : 'text-danger'}">
                <c:out value="${op.type == 'DEPOT' || op.type == 'VIREMENT_RECU' ? '+' : '-'}"/><fmt:formatNumber value="${op.montant}" pattern="#,##0"/> FCFA
            </td>
            <td><fmt:formatNumber value="${op.soldeApres}" pattern="#,##0"/> FCFA</td>
        </tr>
    </c:forEach>
    <c:if test="${empty recentOperations}">
        <tr><td colspan="5" class="text-center text-muted py-3">Aucune operation.</td></tr>
    </c:if>
    </tbody>
</table>
</div>

<jsp:include page="../common/footer.jsp"/>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="mb" uri="http://microbank.sn/functions" %>
<c:set var="pageTitle" value="Historique - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Historique du compte <c:out value="${account.numeroCompte}"/></h2>
    <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}" class="btn btn-outline-secondary">Retour au compte</a>
</div>

<jsp:include page="../common/messages.jsp"/>

<form method="get" action="${pageContext.request.contextPath}/operations" class="row g-2 mb-4 align-items-end">
    <input type="hidden" name="accountId" value="${account.id}">
    <div class="col-auto">
        <label class="form-label mb-0">Type</label>
        <select name="type" class="form-select">
            <option value="" ${empty type ? 'selected' : ''}>Tous</option>
            <option value="DEPOT" ${type == 'DEPOT' ? 'selected' : ''}>DEPOT</option>
            <option value="RETRAIT" ${type == 'RETRAIT' ? 'selected' : ''}>RETRAIT</option>
            <option value="VIREMENT_EMIS" ${type == 'VIREMENT_EMIS' ? 'selected' : ''}>VIREMENT EMIS</option>
            <option value="VIREMENT_RECU" ${type == 'VIREMENT_RECU' ? 'selected' : ''}>VIREMENT RECU</option>
        </select>
    </div>
    <div class="col-auto">
        <label class="form-label mb-0">Du</label>
        <input type="date" name="from" class="form-control" value="${from}">
    </div>
    <div class="col-auto">
        <label class="form-label mb-0">Au</label>
        <input type="date" name="to" class="form-control" value="${to}">
    </div>
    <div class="col-auto">
        <label class="form-label mb-0">Montant min</label>
        <input type="number" step="0.01" name="montantMin" class="form-control" value="${montantMin}">
    </div>
    <div class="col-auto">
        <label class="form-label mb-0">Montant max</label>
        <input type="number" step="0.01" name="montantMax" class="form-control" value="${montantMax}">
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary">Rechercher</button>
    </div>
    <div class="col-auto">
        <a href="${pageContext.request.contextPath}/operations?accountId=${account.id}" class="btn btn-outline-secondary">Reinitialiser</a>
    </div>
</form>

<div class="mb-3">
    <a class="btn btn-outline-dark btn-sm" target="_blank"
       href="<c:url value='/export/csv'><c:param name='accountId' value='${account.id}'/><c:param name='from' value='${from}'/><c:param name='to' value='${to}'/></c:url>">
        Exporter CSV
    </a>
    <a class="btn btn-outline-dark btn-sm" target="_blank"
       href="<c:url value='/statement/pdf'><c:param name='accountId' value='${account.id}'/><c:param name='from' value='${from}'/><c:param name='to' value='${to}'/></c:url>">
        Telecharger le releve PDF
    </a>
</div>

<div class="table-responsive">
<table class="table table-hover bg-white">
    <thead class="table-dark">
    <tr>
        <th>Date</th>
        <th>Reference</th>
        <th>Type</th>
        <th>Montant</th>
        <th>Solde</th>
        <th>Description</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="op" items="${pageResult.content}">
        <tr>
            <td><c:out value="${mb:datetime(op.dateOperation)}"/></td>
            <td><c:out value="${op.reference}"/></td>
            <td><c:out value="${op.type}"/></td>
            <td class="${op.type == 'DEPOT' || op.type == 'VIREMENT_RECU' ? 'text-success' : 'text-danger'}">
                <c:out value="${op.type == 'DEPOT' || op.type == 'VIREMENT_RECU' ? '+' : '-'}"/><fmt:formatNumber value="${op.montant}" pattern="#,##0"/> FCFA
            </td>
            <td><fmt:formatNumber value="${op.soldeApres}" pattern="#,##0"/> FCFA</td>
            <td><c:out value="${op.description}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty pageResult.content}">
        <tr><td colspan="6" class="text-center text-muted py-4">Aucune operation trouvee.</td></tr>
    </c:if>
    </tbody>
</table>
</div>

<c:if test="${pageResult.totalPages > 1}">
<nav>
    <ul class="pagination">
        <li class="page-item ${!pageResult.hasPrevious ? 'disabled' : ''}">
            <a class="page-link" href="<c:url value='/operations'><c:param name='accountId' value='${account.id}'/><c:param name='type' value='${type}'/><c:param name='from' value='${from}'/><c:param name='to' value='${to}'/><c:param name='montantMin' value='${montantMin}'/><c:param name='montantMax' value='${montantMax}'/><c:param name='page' value='${pageResult.page - 1}'/><c:param name='size' value='${pageResult.size}'/></c:url>">&laquo; Precedent</a>
        </li>
        <c:forEach begin="0" end="${pageResult.totalPages - 1}" var="i">
            <li class="page-item ${i == pageResult.page ? 'active' : ''}">
                <a class="page-link" href="<c:url value='/operations'><c:param name='accountId' value='${account.id}'/><c:param name='type' value='${type}'/><c:param name='from' value='${from}'/><c:param name='to' value='${to}'/><c:param name='montantMin' value='${montantMin}'/><c:param name='montantMax' value='${montantMax}'/><c:param name='page' value='${i}'/><c:param name='size' value='${pageResult.size}'/></c:url>"><c:out value="${i + 1}"/></a>
            </li>
        </c:forEach>
        <li class="page-item ${!pageResult.hasNext ? 'disabled' : ''}">
            <a class="page-link" href="<c:url value='/operations'><c:param name='accountId' value='${account.id}'/><c:param name='type' value='${type}'/><c:param name='from' value='${from}'/><c:param name='to' value='${to}'/><c:param name='montantMin' value='${montantMin}'/><c:param name='montantMax' value='${montantMax}'/><c:param name='page' value='${pageResult.page + 1}'/><c:param name='size' value='${pageResult.size}'/></c:url>">Suivant &raquo;</a>
        </li>
    </ul>
</nav>
</c:if>

<jsp:include page="../common/footer.jsp"/>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Comptes - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<h2 class="mb-4">Comptes</h2>
<jsp:include page="../common/messages.jsp"/>

<form method="get" action="${pageContext.request.contextPath}/accounts" class="row g-2 mb-4">
    <div class="col-auto">
        <input type="text" name="search" class="form-control" placeholder="Numero de compte, nom, prenom..."
               value="${search}">
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary">Rechercher</button>
    </div>
    <c:if test="${not empty search}">
        <div class="col-auto">
            <a href="${pageContext.request.contextPath}/accounts" class="btn btn-outline-secondary">Reinitialiser</a>
        </div>
    </c:if>
</form>

<div class="table-responsive">
<table class="table table-hover bg-white align-middle">
    <thead class="table-dark">
    <tr>
        <th>Numero</th>
        <th>Titulaire</th>
        <th>Type</th>
        <th>Solde</th>
        <th>Statut</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="compte" items="${pageResult.content}">
        <tr>
            <td><c:out value="${compte.numeroCompte}"/></td>
            <td><c:out value="${compte.client.nomComplet}"/></td>
            <td><c:out value="${compte.type}"/></td>
            <td><fmt:formatNumber value="${compte.solde}" pattern="#,##0"/> FCFA</td>
            <td>
                <span class="badge ${compte.statut == 'ACTIF' ? 'bg-success' : compte.statut == 'BLOQUE' ? 'bg-warning' : 'bg-secondary'}">
                    <c:out value="${compte.statut}"/>
                </span>
            </td>
            <td>
                <a href="${pageContext.request.contextPath}/accounts/details?id=${compte.id}" class="btn btn-sm btn-outline-primary">Voir</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty pageResult.content}">
        <tr><td colspan="6" class="text-center text-muted py-4">Aucun compte trouve.</td></tr>
    </c:if>
    </tbody>
</table>
</div>

<c:if test="${pageResult.totalPages > 1}">
<nav>
    <ul class="pagination">
        <li class="page-item ${!pageResult.hasPrevious ? 'disabled' : ''}">
            <a class="page-link" href="<c:url value='/accounts'><c:param name='search' value='${search}'/><c:param name='page' value='${pageResult.page - 1}'/><c:param name='size' value='${pageResult.size}'/></c:url>">&laquo; Precedent</a>
        </li>
        <c:forEach begin="0" end="${pageResult.totalPages - 1}" var="i">
            <li class="page-item ${i == pageResult.page ? 'active' : ''}">
                <a class="page-link" href="<c:url value='/accounts'><c:param name='search' value='${search}'/><c:param name='page' value='${i}'/><c:param name='size' value='${pageResult.size}'/></c:url>"><c:out value="${i + 1}"/></a>
            </li>
        </c:forEach>
        <li class="page-item ${!pageResult.hasNext ? 'disabled' : ''}">
            <a class="page-link" href="<c:url value='/accounts'><c:param name='search' value='${search}'/><c:param name='page' value='${pageResult.page + 1}'/><c:param name='size' value='${pageResult.size}'/></c:url>">Suivant &raquo;</a>
        </li>
    </ul>
</nav>
</c:if>

<jsp:include page="../common/footer.jsp"/>

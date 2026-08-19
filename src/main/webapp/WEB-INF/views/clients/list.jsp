<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Clients - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Clients</h2>
    <a href="${pageContext.request.contextPath}/clients/new" class="btn btn-primary">+ Nouveau client</a>
</div>

<jsp:include page="../common/messages.jsp"/>

<form method="get" action="${pageContext.request.contextPath}/clients" class="row g-2 mb-4">
    <div class="col-auto">
        <input type="text" name="search" class="form-control" placeholder="Nom, prenom, telephone, piece..."
               value="${search}">
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary">Rechercher</button>
    </div>
    <c:if test="${not empty search}">
        <div class="col-auto">
            <a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary">Reinitialiser</a>
        </div>
    </c:if>
</form>

<div class="table-responsive">
<table class="table table-hover bg-white align-middle">
    <thead class="table-dark">
    <tr>
        <th>N&#176;</th>
        <th>Nom</th>
        <th>Prenom</th>
        <th>Telephone</th>
        <th>Email</th>
        <th>Statut</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="client" items="${pageResult.content}">
        <tr>
            <td>C<c:out value="${client.id}"/></td>
            <td><c:out value="${client.nom}"/></td>
            <td><c:out value="${client.prenom}"/></td>
            <td><c:out value="${client.telephone}"/></td>
            <td><c:out value="${client.email}"/></td>
            <td>
                <span class="badge ${client.statut == 'ACTIF' ? 'bg-success' : 'bg-secondary'}">
                    <c:out value="${client.statut}"/>
                </span>
            </td>
            <td class="table-actions">
                <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}"
                   class="btn btn-sm btn-outline-primary">Voir</a>
                <a href="${pageContext.request.contextPath}/clients/edit?id=${client.id}"
                   class="btn btn-sm btn-outline-secondary">Modifier</a>
                <a href="${pageContext.request.contextPath}/clients/delete?id=${client.id}"
                   class="btn btn-sm btn-outline-danger"
                   onclick="return confirm('Supprimer ce client ?');">Supprimer</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty pageResult.content}">
        <tr>
            <td colspan="7" class="text-center text-muted py-4">Aucun client trouve.</td>
        </tr>
    </c:if>
    </tbody>
</table>
</div>

<c:if test="${pageResult.totalPages > 1}">
<nav>
    <ul class="pagination">
        <li class="page-item ${!pageResult.hasPrevious ? 'disabled' : ''}">
            <a class="page-link" href="<c:url value='/clients'><c:param name='search' value='${search}'/><c:param name='page' value='${pageResult.page - 1}'/><c:param name='size' value='${pageResult.size}'/></c:url>">&laquo; Precedent</a>
        </li>
        <c:forEach begin="0" end="${pageResult.totalPages - 1}" var="i">
            <li class="page-item ${i == pageResult.page ? 'active' : ''}">
                <a class="page-link" href="<c:url value='/clients'><c:param name='search' value='${search}'/><c:param name='page' value='${i}'/><c:param name='size' value='${pageResult.size}'/></c:url>"><c:out value="${i + 1}"/></a>
            </li>
        </c:forEach>
        <li class="page-item ${!pageResult.hasNext ? 'disabled' : ''}">
            <a class="page-link" href="<c:url value='/clients'><c:param name='search' value='${search}'/><c:param name='page' value='${pageResult.page + 1}'/><c:param name='size' value='${pageResult.size}'/></c:url>">Suivant &raquo;</a>
        </li>
    </ul>
</nav>
</c:if>

<jsp:include page="../common/footer.jsp"/>

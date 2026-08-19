<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Utilisateurs - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2>Utilisateurs</h2>
    <a href="${pageContext.request.contextPath}/users/new" class="btn btn-primary">+ Nouvel utilisateur</a>
</div>

<jsp:include page="../common/messages.jsp"/>

<div class="table-responsive">
<table class="table table-hover bg-white align-middle">
    <thead class="table-dark">
    <tr>
        <th>Nom</th>
        <th>Prenom</th>
        <th>Login</th>
        <th>Role</th>
        <th>Statut</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="u" items="${users}">
        <tr>
            <td><c:out value="${u.nom}"/></td>
            <td><c:out value="${u.prenom}"/></td>
            <td><c:out value="${u.login}"/></td>
            <td><span class="badge bg-info text-dark"><c:out value="${u.role}"/></span></td>
            <td>
                <span class="badge ${u.statut == 'ACTIF' ? 'bg-success' : 'bg-secondary'}"><c:out value="${u.statut}"/></span>
            </td>
            <td class="table-actions">
                <a href="${pageContext.request.contextPath}/users/edit?id=${u.id}" class="btn btn-sm btn-outline-secondary">Modifier</a>
                <a href="${pageContext.request.contextPath}/users/toggle?id=${u.id}" class="btn btn-sm btn-outline-warning"
                   onclick="return confirm('Changer le statut de cet utilisateur ?');">
                    <c:out value="${u.statut == 'ACTIF' ? 'Desactiver' : 'Activer'}"/>
                </a>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</div>

<jsp:include page="../common/footer.jsp"/>

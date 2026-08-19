<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="mb" uri="http://microbank.sn/functions" %>
<c:set var="pageTitle" value="Detail client - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2><c:out value="${client.nomComplet}"/></h2>
    <div>
        <a href="${pageContext.request.contextPath}/accounts/new?clientId=${client.id}" class="btn btn-success">+ Ouvrir un compte</a>
        <a href="${pageContext.request.contextPath}/clients/edit?id=${client.id}" class="btn btn-outline-secondary">Modifier</a>
        <a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary">Retour</a>
    </div>
</div>

<jsp:include page="../common/messages.jsp"/>

<div class="card p-4 mb-4">
    <div class="row">
        <div class="col-md-4"><strong>Nom :</strong> <c:out value="${client.nom}"/></div>
        <div class="col-md-4"><strong>Prenom :</strong> <c:out value="${client.prenom}"/></div>
        <div class="col-md-4"><strong>Statut :</strong>
            <span class="badge ${client.statut == 'ACTIF' ? 'bg-success' : 'bg-secondary'}"><c:out value="${client.statut}"/></span>
        </div>
        <div class="col-md-4 mt-2"><strong>Telephone :</strong> <c:out value="${client.telephone}"/></div>
        <div class="col-md-4 mt-2"><strong>Email :</strong> <c:out value="${client.email}"/></div>
        <div class="col-md-4 mt-2"><strong>Date de naissance :</strong>
            <c:out value="${mb:date(client.dateNaissance)}"/>
        </div>
        <div class="col-md-4 mt-2"><strong>Numero de piece :</strong> <c:out value="${client.numeroPiece}"/></div>
        <div class="col-md-4 mt-2"><strong>Date de creation :</strong>
            <c:out value="${mb:date(client.dateCreation)}"/>
        </div>
        <div class="col-md-8 mt-2"><strong>Adresse :</strong> <c:out value="${client.adresse}"/></div>
    </div>
</div>

<h4>Comptes</h4>
<div class="table-responsive">
<table class="table table-hover bg-white">
    <thead class="table-dark">
    <tr>
        <th>Numero</th>
        <th>Type</th>
        <th>Solde</th>
        <th>Date d'ouverture</th>
        <th>Statut</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="compte" items="${comptes}">
        <tr>
            <td><c:out value="${compte.numeroCompte}"/></td>
            <td><c:out value="${compte.type}"/></td>
            <td><fmt:formatNumber value="${compte.solde}" pattern="#,##0"/> FCFA</td>
            <td><c:out value="${mb:date(compte.dateOuverture)}"/></td>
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
    <c:if test="${empty comptes}">
        <tr><td colspan="6" class="text-center text-muted py-3">Aucun compte pour ce client.</td></tr>
    </c:if>
    </tbody>
</table>
</div>

<jsp:include page="../common/footer.jsp"/>

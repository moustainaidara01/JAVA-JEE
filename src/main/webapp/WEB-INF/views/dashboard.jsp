<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Tableau de bord - MicroBank Manager" scope="request"/>
<jsp:include page="common/header.jsp"/>

<h2 class="mb-4">Tableau de bord</h2>
<jsp:include page="common/messages.jsp"/>

<div class="row g-4">
    <div class="col-md-3">
        <div class="card card-stat p-3">
            <div class="text-muted">Clients</div>
            <div class="stat-value text-primary"><c:out value="${nbClients}"/></div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card card-stat p-3">
            <div class="text-muted">Comptes</div>
            <div class="stat-value text-success"><c:out value="${nbComptes}"/></div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card card-stat p-3">
            <div class="text-muted">Solde total</div>
            <div class="stat-value text-dark">
                <fmt:formatNumber value="${soldeTotal}" pattern="#,##0"/> FCFA
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card card-stat p-3">
            <div class="text-muted">Operations du jour</div>
            <div class="stat-value text-warning"><c:out value="${nbOperationsDuJour}"/></div>
        </div>
    </div>
</div>

<div class="mt-5">
    <h5>Acces rapide</h5>
    <a href="${pageContext.request.contextPath}/clients/new" class="btn btn-primary me-2">+ Nouveau client</a>
    <a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary me-2">Liste des clients</a>
    <a href="${pageContext.request.contextPath}/accounts" class="btn btn-outline-secondary">Liste des comptes</a>
</div>

<jsp:include page="common/footer.jsp"/>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Ouverture de compte - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<h2 class="mb-4">Ouverture d'un compte</h2>
<jsp:include page="../common/messages.jsp"/>

<div class="card p-4" style="max-width: 500px;">
    <form method="post" action="${pageContext.request.contextPath}/accounts/create">
        <input type="hidden" name="clientId" value="${client.id}">

        <div class="mb-3">
            <label class="form-label">Client</label>
            <input type="text" class="form-control" value="${client.nomComplet}" disabled>
        </div>

        <div class="mb-3">
            <label class="form-label d-block">Type de compte</label>
            <div class="form-check form-check-inline">
                <input class="form-check-input" type="radio" name="type" id="typeCourant" value="COURANT" checked>
                <label class="form-check-label" for="typeCourant">Compte courant</label>
            </div>
            <div class="form-check form-check-inline">
                <input class="form-check-input" type="radio" name="type" id="typeEpargne" value="EPARGNE">
                <label class="form-check-label" for="typeEpargne">Compte epargne</label>
            </div>
        </div>

        <div class="mb-3">
            <label class="form-label">Depot initial (FCFA)</label>
            <input type="number" min="0" step="0.01" class="form-control" name="depotInitial" value="0">
        </div>

        <button type="submit" class="btn btn-success">Creer le compte</button>
        <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}" class="btn btn-outline-secondary">Annuler</a>
    </form>
</div>

<jsp:include page="../common/footer.jsp"/>

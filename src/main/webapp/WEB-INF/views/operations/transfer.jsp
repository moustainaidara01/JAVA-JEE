<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Virement - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<h2 class="mb-4">Virement depuis le compte <c:out value="${account.numeroCompte}"/></h2>
<jsp:include page="../common/messages.jsp"/>

<div class="card p-4" style="max-width: 480px;">
    <p>Titulaire : <strong><c:out value="${account.client.nomComplet}"/></strong></p>
    <p>Solde actuel : <strong><fmt:formatNumber value="${account.solde}" pattern="#,##0"/> FCFA</strong></p>

    <form method="post" action="${pageContext.request.contextPath}/operations/transfer">
        <input type="hidden" name="accountId" value="${account.id}">
        <div class="mb-3">
            <label class="form-label">Numero du compte destination *</label>
            <input type="text" class="form-control" name="destinationNumero" required autofocus>
        </div>
        <div class="mb-3">
            <label class="form-label">Montant (FCFA) *</label>
            <input type="number" min="0.01" step="0.01" max="${account.solde}" class="form-control" name="montant" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Description</label>
            <input type="text" class="form-control" name="description">
        </div>
        <button type="submit" class="btn btn-primary">Valider le virement</button>
        <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}" class="btn btn-outline-secondary">Annuler</a>
    </form>
</div>

<jsp:include page="../common/footer.jsp"/>

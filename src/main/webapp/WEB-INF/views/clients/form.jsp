<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${not empty client.id}"/>
<c:set var="pageTitle" value="${isEdit ? 'Modifier' : 'Nouveau'} client - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<h2 class="mb-4"><c:out value="${isEdit ? 'Modifier le client' : 'Nouveau client'}"/></h2>
<jsp:include page="../common/messages.jsp"/>

<div class="card p-4">
<form method="post"
      action="${pageContext.request.contextPath}/clients/${isEdit ? 'update' : 'create'}">

    <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${client.id}">
    </c:if>

    <div class="row g-3">
        <div class="col-md-6">
            <label class="form-label">Nom *</label>
            <input type="text" class="form-control" name="nom" value="${client.nom}" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Prenom *</label>
            <input type="text" class="form-control" name="prenom" value="${client.prenom}" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Date de naissance</label>
            <input type="date" class="form-control" name="dateNaissance" value="${client.dateNaissance}">
        </div>
        <div class="col-md-6">
            <label class="form-label">Telephone *</label>
            <input type="text" class="form-control" name="telephone" value="${client.telephone}" required>
        </div>
        <div class="col-md-6">
            <label class="form-label">Email</label>
            <input type="email" class="form-control" name="email" value="${client.email}">
        </div>
        <div class="col-md-6">
            <label class="form-label">Numero de piece</label>
            <input type="text" class="form-control" name="numeroPiece" value="${client.numeroPiece}">
        </div>
        <div class="col-12">
            <label class="form-label">Adresse</label>
            <textarea class="form-control" name="adresse" rows="2">${client.adresse}</textarea>
        </div>
        <c:if test="${isEdit}">
            <div class="col-md-4">
                <label class="form-label">Statut</label>
                <select class="form-select" name="statut">
                    <option value="ACTIF" ${client.statut == 'ACTIF' ? 'selected' : ''}>ACTIF</option>
                    <option value="INACTIF" ${client.statut == 'INACTIF' ? 'selected' : ''}>INACTIF</option>
                </select>
            </div>
        </c:if>
    </div>

    <div class="mt-4">
        <button type="submit" class="btn btn-primary">Enregistrer</button>
        <a href="${pageContext.request.contextPath}/clients" class="btn btn-outline-secondary">Annuler</a>
    </div>
</form>
</div>

<jsp:include page="../common/footer.jsp"/>

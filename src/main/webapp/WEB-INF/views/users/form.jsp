<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${not empty editedUser.id}"/>
<c:set var="pageTitle" value="${isEdit ? 'Modifier' : 'Nouvel'} utilisateur - MicroBank Manager" scope="request"/>
<jsp:include page="../common/header.jsp"/>

<h2 class="mb-4"><c:out value="${isEdit ? 'Modifier utilisateur' : 'Nouvel utilisateur'}"/></h2>
<jsp:include page="../common/messages.jsp"/>

<div class="card p-4" style="max-width: 500px;">
<form method="post" action="${pageContext.request.contextPath}/users/${isEdit ? 'update' : 'create'}">
    <c:if test="${isEdit}">
        <input type="hidden" name="id" value="${editedUser.id}">
    </c:if>

    <div class="mb-3">
        <label class="form-label">Nom *</label>
        <input type="text" class="form-control" name="nom" value="${editedUser.nom}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Prenom *</label>
        <input type="text" class="form-control" name="prenom" value="${editedUser.prenom}" required>
    </div>
    <div class="mb-3">
        <label class="form-label">Login *</label>
        <input type="text" class="form-control" name="login" value="${editedUser.login}" ${isEdit ? 'readonly' : 'required'}>
    </div>
    <div class="mb-3">
        <label class="form-label">Mot de passe <c:if test="${!isEdit}">*</c:if></label>
        <input type="password" class="form-control" name="password" ${isEdit ? '' : 'required'}
               placeholder="${isEdit ? 'Laisser vide pour ne pas changer' : ''}">
    </div>
    <div class="mb-3">
        <label class="form-label">Role *</label>
        <select class="form-select" name="role" required>
            <option value="AGENT" ${editedUser.role == 'AGENT' ? 'selected' : ''}>AGENT</option>
            <option value="ADMIN" ${editedUser.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
        </select>
    </div>

    <button type="submit" class="btn btn-primary">Enregistrer</button>
    <a href="${pageContext.request.contextPath}/users" class="btn btn-outline-secondary">Annuler</a>
</form>
</div>

<jsp:include page="../common/footer.jsp"/>

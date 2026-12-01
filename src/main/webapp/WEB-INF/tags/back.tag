<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="path" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="backHref" value="${path}"/>
<a class="btn btn-outline-secondary sq-back" href="<c:out value='${backHref}'/>">
    <span class="sq-back-icon" aria-hidden="true">←</span>
    <c:out value="${label}"/>
</a>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="registerError" value="${error}" scope="request"/>
<jsp:include page="/includes/auth-layout.jsp">
    <jsp:param name="action" value="register" />
</jsp:include>

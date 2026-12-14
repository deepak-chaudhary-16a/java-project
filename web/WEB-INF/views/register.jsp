<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<div class="narrow">
  <h1>Create a student account</h1>
  <% if (request.getAttribute("error") != null) { %><p class="notice bad" role="alert"><%= h(request.getAttribute("error")) %></p><% } %>
  <form method="post" action="/register" class="stack">
    <input type="hidden" name="csrf" value="<%= csrf %>">
    <label>Full name <input name="name" value="<%= h(request.getParameter("name")) %>" required maxlength="60"></label>
    <label>Email <input type="email" name="email" value="<%= h(request.getParameter("email")) %>" required></label>
    <label>Password, at least 6 characters <input type="password" name="password" minlength="6" required></label>
    <button>Create account</button>
  </form>
  <p><a href="/login">Back to log in</a></p>
</div>
<%@ include file="bottom.jspf" %>

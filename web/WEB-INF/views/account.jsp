<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<h1>My account</h1>
<p><%= h(me.str("name")) %>, <%= h(me.str("email")) %>, <%= me.str("role").toLowerCase() %></p>
<% if (request.getAttribute("error") != null) { %><p class="notice bad" role="alert"><%= h(request.getAttribute("error")) %></p><% } %>
<div class="adder">
  <h2>Change password</h2>
  <form method="post" action="/account" class="stack wide">
    <input type="hidden" name="csrf" value="<%= csrf %>">
    <label>Current password <input type="password" name="current" required autocomplete="current-password"></label>
    <label>New password, at least 6 characters <input type="password" name="password" minlength="6" required autocomplete="new-password"></label>
    <label>Repeat new password <input type="password" name="confirm" minlength="6" required autocomplete="new-password"></label>
    <button>Change password</button>
  </form>
</div>
<%@ include file="bottom.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<div class="entry">
  <section class="hero">
    <span class="logo big">J</span>
    <h1>Java Intelligent Project</h1>
    <p>Online examination with live timer, auto-save and instant results.</p>
    <ul class="features">
      <li><b>&#9201;</b>Timed exams that submit on their own</li>
      <li><b>&#10003;</b>Every answer saved as you go</li>
      <li><b>&#9733;</b>Score and answer review right away</li>
    </ul>
  </section>
  <section class="panel">
    
    <h2>Welcome back</h2>
    <p class="muted">Log in to continue.</p>
    <% if (request.getAttribute("error") != null) { %><p class="notice bad" role="alert"><%= h(request.getAttribute("error")) %></p><% } %>
    <form method="post" action="/login" class="stack">
      <input type="hidden" name="csrf" value="<%= csrf %>">
      <label>Email <input type="email" name="email" value="<%= h(request.getParameter("email")) %>" required autofocus></label>
      <label>Password <input type="password" name="password" required></label>
      <button>Log in</button>
    </form>
    <p>New student? <a href="/register">Create an account</a></p>
  </section>
</div>
<%@ include file="bottom.jspf" %>

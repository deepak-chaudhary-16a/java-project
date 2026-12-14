<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> qs = (List<Row>) request.getAttribute("questions"); StringBuilder ids = new StringBuilder();
   for (Row q : qs) ids.append(ids.length() == 0 ? "" : ",").append(q.num("id")); %>
<h1>Practice: <%= h(request.getAttribute("heading")) %></h1>
<p>Answer what you can. Skipped questions count as wrong. No timer.</p>
<form method="post" action="/student/practice">
  <input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="ids" value="<%= ids %>">
  <% int i = 0; for (Row q : qs) { i++; %>
  <fieldset class="question">
    <legend>Question <%= i %> of <%= qs.size() %> <span class="tag <%= q.str("difficulty").toLowerCase() %>"><%= q.str("difficulty").toLowerCase() %></span></legend>
    <p class="stem"><%= h(q.str("body")) %></p>
    <% for (String o : new String[] {"A", "B", "C", "D"}) { %>
      <label class="option"><input type="radio" name="q<%= q.num("id") %>" value="<%= o %>"><span class="bubble"><%= o %></span><span><%= h(q.str("opt_" + o.toLowerCase())) %></span></label>
    <% } %>
  </fieldset>
  <% } %>
  <p><button>Check my answers</button> <a class="button quiet" href="/student/practice">Cancel</a></p>
</form>
<%@ include file="bottom.jspf" %>

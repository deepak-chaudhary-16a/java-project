<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n, static exam.Html.date" %>
<%@ include file="top.jspf" %>
<% List<Row> entries = (List<Row>) request.getAttribute("entries"); %>
<h1>Activity log</h1>
<p>The last 200 events: logins, failed logins, locked accounts, password changes, exams and imports.</p>
<% if (entries.isEmpty()) { %><p class="empty">Nothing has happened yet.</p><% } else { %>
<div class="scroll"><table>
  <thead><tr><th>When</th><th>Who</th><th>Event</th><th>Details</th></tr></thead>
  <tbody>
  <% for (Row e : entries) { String a = e.str("action"); boolean warn = a.contains("FAILED") || a.contains("LOCK"); %>
    <tr><td><%= date(e.get("at")) %></td><td><%= e.get("name") == null ? "unknown" : h(e.str("name")) %></td>
      <td><span class="tag <%= warn ? "warn" : "" %>"><%= h(a.replace('_', ' ').toLowerCase()) %></span></td><td><%= h(e.str("detail")) %></td></tr>
  <% } %>
  </tbody>
</table></div>
<% } %>
<%@ include file="bottom.jspf" %>

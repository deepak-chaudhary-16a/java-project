<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n, static exam.Html.date" %>
<%@ include file="top.jspf" %>
<% List<Row> exams = (List<Row>) request.getAttribute("exams"); List<Row> subjects = (List<Row>) request.getAttribute("subjects"); %>
<h1>Exams</h1>
<form method="get" action="/teacher/new" class="inline">
  <label>Subject <select name="subjectId"><% for (Row s : subjects) { %><option value="<%= s.num("id") %>"><%= h(s.str("name")) %></option><% } %></select></label>
  <button>Create exam</button>
</form>
<% if (exams.isEmpty()) { %><p class="empty">No exams yet. Pick a subject and create the first one.</p><% } %>
<ul class="rows">
<% for (Row e : exams) { %>
  <li>
    <div>
      <h2><%= h(e.str("title")) %> <span class="tag <%= e.is("published") ? "live" : "" %>"><%= e.is("published") ? "Published" : "Draft" %></span></h2>
      <p><%= h(e.str("subject")) %>. <%= e.num("questions") %> questions, <%= e.num("duration_min") %> minutes, taken by <%= e.num("taken") %>.
         <% if (e.get("opens_at") != null || e.get("closes_at") != null) { %><br>Open <%= e.get("opens_at") == null ? "any time" : "from " + date(e.get("opens_at")) %><%= e.get("closes_at") == null ? "" : " until " + date(e.get("closes_at")) %>.<% } %></p>
    </div>
    <a class="button quiet" href="/teacher/results?id=<%= e.num("id") %>">Results</a>
    <a class="button quiet" href="/teacher/analytics?id=<%= e.num("id") %>">Analytics</a>
    <form method="post" action="/teacher/publish"><input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="id" value="<%= e.num("id") %>">
      <button class="quiet"><%= e.is("published") ? "Unpublish" : "Publish" %></button></form>
    <form method="post" action="/teacher/delete" data-confirm="Delete this exam and all its results?"><input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="id" value="<%= e.num("id") %>">
      <button class="link">Delete</button></form>
  </li>
<% } %>
</ul>
<script src="/static/app.js"></script>
<%@ include file="bottom.jspf" %>

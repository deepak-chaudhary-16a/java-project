<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> qs = (List<Row>) request.getAttribute("questions"); %>
<h1>Create exam</h1>
<% if (qs.isEmpty()) { %><p class="empty">This subject has no questions yet. <a href="/teacher/questions">Add questions</a> first.</p>
<% } else { %>
<form method="post" action="/teacher/new" class="stack wide">
  <input type="hidden" name="csrf" value="<%= csrf %>">
  <input type="hidden" name="subjectId" value="<%= h(request.getParameter("subjectId")) %>">
  <label>Exam title <input name="title" required maxlength="100"></label>
  <div class="trio">
    <label>Time in minutes <input type="number" name="minutes" value="15" min="1" max="300" required></label>
    <label>Pass percentage <input type="number" name="pass" value="40" min="1" max="100" required></label>
    <label>Wrong answer <select name="negative"><option value="0">Cuts nothing</option><option value="0.25">Cuts 0.25</option><option value="0.5">Cuts 0.5</option></select></label>
  </div>
  <div class="trio">
    <label>Opens at (optional) <input type="datetime-local" name="opens"></label>
    <label>Closes at (optional) <input type="datetime-local" name="closes"></label>
  </div>
  <p class="hint">Students can start the exam only between these times. Leave both empty to keep it open all the time.</p>
  <fieldset><legend>Questions</legend>
    <% for (Row q : qs) { %><label class="pick"><input type="checkbox" name="question" value="<%= q.num("id") %>" checked>
      <span><%= h(q.str("body")) %> (<%= q.num("marks") %> mark<%= q.num("marks") > 1 ? "s" : "" %>, <%= q.str("difficulty").toLowerCase() %><%= q.str("topic").isEmpty() ? "" : ", " + h(q.str("topic")) %>)</span></label><% } %>
  </fieldset>
  <button>Save exam</button>
</form>
<% } %>
<%@ include file="bottom.jspf" %>

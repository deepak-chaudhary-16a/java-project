<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n, static exam.Html.span" %>
<%@ include file="top.jspf" %>
<% Row e = (Row) request.getAttribute("exam"); List<Row> rows = (List<Row>) request.getAttribute("rows");
   int done = 0, passed = 0, sum = 0;
   for (Row r : rows) if (r.get("submitted_at") != null) { done++; int p = exam.Attempts.percent(r); sum += p; if (p >= e.num("pass_percent")) passed++; } %>
<h1>Results: <%= h(e.str("title")) %></h1>
<% if (rows.isEmpty()) { %><p class="empty">No student has taken this exam yet.</p>
<% } else { %>
<p><%= done %> submitted, <%= passed %> passed, average <%= done == 0 ? 0 : sum / done %>%.</p>
<p><a class="button quiet" href="/teacher/results.csv?id=<%= e.num("id") %>">Download CSV</a>
  <a class="button quiet" href="/teacher/analytics?id=<%= e.num("id") %>">Exam analytics</a></p>
<div class="scroll"><table>
  <thead><tr><th>Rank</th><th>Student</th><th>Score</th><th>Percent</th><th>Time taken</th><th>Tab switches</th><th></th></tr></thead>
  <tbody>
  <% int rank = 0, shown = 0; double last = -1;
     for (Row r : rows) { boolean s = r.get("submitted_at") != null;
       if (s) { shown++; if (r.dec("score") != last) rank = shown; last = r.dec("score"); } %>
    <tr><td><%= s ? "#" + rank : "" %></td><td><%= h(r.str("name")) %><br><small><%= h(r.str("email")) %></small></td>
      <td><%= s ? n(r.dec("score")) + " / " + r.num("total") : "In progress" %></td>
      <td><%= s ? exam.Attempts.percent(r) + "%" : "" %></td>
      <td><%= s ? span(r.time("submitted_at") - r.time("started_at")) : "" %></td>
      <td><%= r.num("tab_switches") >= 3 ? "<span class=\"flag\">" + r.num("tab_switches") + " (check)</span>" : String.valueOf(r.num("tab_switches")) %></td>
      <td><form method="post" action="/teacher/reset" data-confirm="Clear this attempt so the student can retake the exam?">
        <input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="attemptId" value="<%= r.num("id") %>">
        <input type="hidden" name="examId" value="<%= e.num("id") %>"><button class="link">Allow retake</button></form></td></tr>
  <% } %>
  </tbody>
</table></div>
<% } %>
<script src="/static/app.js"></script>
<%@ include file="bottom.jspf" %>

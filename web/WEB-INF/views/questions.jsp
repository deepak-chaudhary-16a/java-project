<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> qs = (List<Row>) request.getAttribute("questions"); List<Row> subjects = (List<Row>) request.getAttribute("subjects");
   List<Row> topics = (List<Row>) request.getAttribute("topics");
   String fSubject = request.getParameter("subjectId") == null ? "" : request.getParameter("subjectId");
   String fTopic = request.getParameter("topic") == null ? "" : request.getParameter("topic"); %>
<h1>Question bank</h1>
<p><a class="button quiet" href="/teacher/import">Import many questions from CSV</a></p>
<details class="adder"><summary>Add a question</summary>
  <form method="post" action="/teacher/questions" class="stack wide">
    <input type="hidden" name="csrf" value="<%= csrf %>">
    <label>Subject <select name="subjectId"><% for (Row s : subjects) { %><option value="<%= s.num("id") %>"><%= h(s.str("name")) %></option><% } %></select></label>
    <label>Question <textarea name="body" rows="3" maxlength="500" required></textarea></label>
    <% for (String o : new String[] {"a", "b", "c", "d"}) { %>
      <label>Option <%= o.toUpperCase() %> <input name="<%= o %>" maxlength="500" required></label>
    <% } %>
    <div class="trio">
      <label>Correct option <select name="correct"><option>A</option><option>B</option><option>C</option><option>D</option></select></label>
      <label>Marks <input type="number" name="marks" value="1" min="1" max="20" required></label>
      <label>Difficulty <select name="difficulty"><option value="EASY">Easy</option><option value="MEDIUM" selected>Medium</option><option value="HARD">Hard</option></select></label>
    </div>
    <label>Topic <input name="topic" maxlength="60" list="topic-list" placeholder="For example Collections. Used for weak-topic reports."></label>
    <label>Explanation shown after the exam <textarea name="explanation" rows="2" maxlength="500"></textarea></label>
    <button>Add question</button>
  </form>
</details>
<datalist id="topic-list"><% for (Row t : topics) { %><option value="<%= h(t.str("topic")) %>"><% } %></datalist>
<form method="get" action="/teacher/questions" class="inline">
  <label>Subject <select name="subjectId"><option value="">All</option>
    <% for (Row s : subjects) { %><option value="<%= s.num("id") %>" <%= String.valueOf(s.num("id")).equals(fSubject) ? "selected" : "" %>><%= h(s.str("name")) %></option><% } %></select></label>
  <label>Topic <select name="topic"><option value="">All</option>
    <% for (Row t : topics) { %><option <%= t.str("topic").equals(fTopic) ? "selected" : "" %>><%= h(t.str("topic")) %></option><% } %></select></label>
  <label>Search <input name="search" value="<%= h(request.getParameter("search")) %>" maxlength="60"></label>
  <button>Filter</button>
</form>
<p><%= qs.size() %> question(s) shown.</p>
<div class="scroll"><table>
  <thead><tr><th>Question</th><th>Subject and topic</th><th>Answer</th><th>Marks</th><th></th></tr></thead>
  <tbody>
  <% for (Row q : qs) { %>
    <tr><td><%= h(q.str("body")) %></td>
      <td><%= h(q.str("subject")) %><br><small><%= h(q.str("topic")) %></small> <span class="tag <%= q.str("difficulty").toLowerCase() %>"><%= q.str("difficulty").toLowerCase() %></span></td>
      <td><%= h(q.str("opt_" + q.str("correct").toLowerCase())) %></td><td><%= q.num("marks") %></td>
      <td><a href="/teacher/questions/edit?id=<%= q.num("id") %>">Edit</a>
        <form method="post" action="/teacher/questions/remove" data-confirm="Remove this question?">
        <input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="id" value="<%= q.num("id") %>">
        <button class="link">Remove</button></form></td></tr>
  <% } %>
  </tbody>
</table></div>
<script src="/static/app.js"></script>
<%@ include file="bottom.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% Row q = (Row) request.getAttribute("q"); boolean locked = Boolean.TRUE.equals(request.getAttribute("locked")); String dis = locked ? "readonly" : ""; %>
<h1>Edit question</h1>
<% if (locked) { %><p class="notice">Students have already answered this question. You can fix the wording, topic, difficulty and explanation. The options, correct answer and marks are locked so old results stay correct.</p><% } %>
<form method="post" action="/teacher/questions/edit" class="stack wide">
  <input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="id" value="<%= q.num("id") %>">
  <label>Question <textarea name="body" rows="3" maxlength="500" required><%= h(q.str("body")) %></textarea></label>
  <% for (String o : new String[] {"a", "b", "c", "d"}) { %>
    <label>Option <%= o.toUpperCase() %> <input name="<%= o %>" maxlength="500" value="<%= h(q.str("opt_" + o)) %>" required <%= dis %>></label>
  <% } %>
  <div class="trio">
    <label>Correct option <select name="correct" <%= locked ? "disabled" : "" %>>
      <% for (String o : new String[] {"A", "B", "C", "D"}) { %><option <%= o.equals(q.str("correct")) ? "selected" : "" %>><%= o %></option><% } %></select></label>
    <label>Marks <input type="number" name="marks" value="<%= q.num("marks") %>" min="1" max="20" required <%= dis %>></label>
    <label>Difficulty <select name="difficulty">
      <% for (String d : new String[] {"EASY", "MEDIUM", "HARD"}) { %><option value="<%= d %>" <%= d.equals(q.str("difficulty")) ? "selected" : "" %>><%= d.charAt(0) + d.substring(1).toLowerCase() %></option><% } %></select></label>
  </div>
  <label>Topic <input name="topic" maxlength="60" value="<%= h(q.str("topic")) %>"></label>
  <label>Explanation shown after the exam <textarea name="explanation" rows="2" maxlength="500"><%= h(q.str("explanation")) %></textarea></label>
  <div class="trio"><button>Save changes</button> <a class="button quiet" href="/teacher/questions">Back to question bank</a></div>
</form>
<%@ include file="bottom.jspf" %>

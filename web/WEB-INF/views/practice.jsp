<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, java.net.URLEncoder, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> subjects = (List<Row>) request.getAttribute("subjects"); List<Row> topics = (List<Row>) request.getAttribute("topics"); %>
<h1>Practice</h1>
<p>Short quizzes with no timer and no marks on your record. You see the right answer and the explanation straight after.</p>
<% for (Row s : subjects) { %>
<section class="card">
  <h2><%= h(s.str("name")) %> <small><%= s.num("questions") %> questions</small></h2>
  <% if (s.num("questions") == 0) { %><p>No questions yet.</p><% } else { %>
  <form method="get" action="/student/practice" class="inline">
    <input type="hidden" name="subjectId" value="<%= s.num("id") %>">
    <label>Questions <select name="count"><option>5</option><option selected>10</option><option>15</option><option>20</option></select></label>
    <button>Start mixed practice</button>
  </form>
  <p class="hint">Or practise one topic:</p>
  <div class="picker">
    <% for (Row t : topics) if (t.num("subject_id") == s.num("id")) { %>
      <a class="chip" href="/student/practice?subjectId=<%= s.num("id") %>&amp;topic=<%= URLEncoder.encode(t.str("topic"), "UTF-8") %>&amp;count=10"><%= h(t.str("topic")) %> (<%= t.num("n") %>)</a>
    <% } %>
  </div>
  <% } %>
</section>
<% } %>
<%@ include file="bottom.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n, static exam.Html.date" %>
<%@ include file="top.jspf" %>
<% List<Row> exams = (List<Row>) request.getAttribute("exams");
   int completed = 0, passedCount = 0, best = 0;
   for (Row e : exams) if (e.get("submitted_at") != null) {
     int p = exam.Attempts.percent(e); completed++; best = Math.max(best, p);
     if (p >= e.num("pass_percent")) passedCount++;
   } %>
<section class="welcome">
  <h1>Hello, <%= h(me.str("name")) %> &#128075;</h1>
  <p>Pick an exam below. The timer starts only when you say so.</p>
</section>
<div class="stats">
  <div><span>Exams listed</span><strong><%= exams.size() %></strong></div>
  <div><span>Completed</span><strong><%= completed %></strong></div>
  <div><span>Passed</span><strong><%= passedCount %></strong></div>
  <div><span>Best score</span><strong><%= best %>%</strong></div>
</div>
<p><a class="button quiet" href="/student/practice">Practice with instant feedback</a> <a class="button quiet" href="/student/progress">See my progress</a></p>
<h2>My exams</h2>
<%
   if (exams.isEmpty()) { %><p class="empty">No exam is open yet. Check again after your teacher publishes one.</p><% } %>
<ul class="rows">
<% long now = System.currentTimeMillis();
   for (Row e : exams) { boolean started = e.get("attempt_id") != null, done = e.get("submitted_at") != null;
     boolean notYet = e.get("opens_at") != null && now < e.time("opens_at"), closed = e.get("closes_at") != null && now > e.time("closes_at"); %>
  <li>
    <div>
      <h2><%= h(e.str("title")) %></h2>
      <p><%= h(e.str("subject")) %>. <%= e.num("questions") %> questions in <%= e.num("duration_min") %> minutes.
         Pass at <%= e.num("pass_percent") %>%.
         <%= e.dec("negative_marks") > 0 ? n(e.dec("negative_marks")) + " marks cut for a wrong answer." : "No negative marking." %>
         <% if (e.get("opens_at") != null || e.get("closes_at") != null) { %><br><b>Open <%= e.get("opens_at") == null ? "now" : "from " + date(e.get("opens_at")) %><%= e.get("closes_at") == null ? "" : " until " + date(e.get("closes_at")) %>.</b><% } %></p>
    </div>
    <% if (done) { %>
      <strong class="score"><%= n(e.dec("score")) %> / <%= e.num("total") %></strong>
      <a class="button quiet" href="/student/result?id=<%= e.num("attempt_id") %>">View result</a>
    <% } else if (started) { %>
      <a class="button" href="/student/exam?id=<%= e.num("attempt_id") %>">Continue exam</a>
    <% } else if (notYet) { %>
      <span class="tag">Opens <%= date(e.get("opens_at")) %></span>
    <% } else if (closed) { %>
      <span class="tag warn">Closed</span>
    <% } else { %>
      <form method="post" action="/student/start" data-confirm="The timer starts now and cannot be paused. Start the exam?">
        <input type="hidden" name="csrf" value="<%= csrf %>">
        <input type="hidden" name="examId" value="<%= e.num("id") %>">
        <button>Start exam</button>
      </form>
    <% } %>
  </li>
<% } %>
</ul>
<script src="/static/app.js"></script>
<%@ include file="bottom.jspf" %>

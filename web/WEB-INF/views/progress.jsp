<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, java.net.URLEncoder, static exam.Html.h, static exam.Html.n, static exam.Html.date" %>
<%@ include file="top.jspf" %>
<% List<Row> history = (List<Row>) request.getAttribute("history"); List<Row> topics = (List<Row>) request.getAttribute("topics");
   Row practice = (Row) request.getAttribute("practice");
   int sum = 0, best = 0; for (Row r : history) { sum += r.num("percent"); best = Math.max(best, r.num("percent")); }
   int avg = history.isEmpty() ? 0 : sum / history.size();
   int pn = practice.num("n"), pp = pn == 0 ? 0 : practice.num("ok") * 100 / pn;
   int trend = history.size() >= 2 ? history.get(history.size() - 1).num("percent") - history.get(0).num("percent") : 0; %>
<h1>My progress</h1>
<div class="stats">
  <div><span>Exams taken</span><strong><%= history.size() %></strong></div>
  <div><span>Average score</span><strong><%= avg %>%</strong></div>
  <div><span>Best score</span><strong><%= best %>%</strong></div>
  <div><span>Practice accuracy</span><strong><%= pn == 0 ? "-" : pp + "%" %></strong></div>
</div>

<div class="grid2">
<section class="card">
  <h2>Score trend</h2>
  <% if (history.isEmpty()) { %><p>Take an exam and your scores will be drawn here.</p>
  <% } else { int cnt = history.size(); %>
  <svg class="trend" viewBox="0 0 400 170" role="img" aria-label="Line chart of your exam scores over time">
    <% for (int g = 0; g <= 100; g += 25) { int y = 140 - g * 120 / 100; %>
      <line x1="34" x2="390" y1="<%= y %>" y2="<%= y %>" stroke="#e4e1f5"/><text x="4" y="<%= y + 4 %>"><%= g %>%</text>
    <% } %>
    <%
      StringBuilder pts = new StringBuilder();
      for (int i = 0; i < cnt; i++) { double x = cnt == 1 ? 212 : 44 + i * (336.0 / (cnt - 1)); double y = 140 - history.get(i).num("percent") * 1.2;
        pts.append(String.format("%.1f,%.1f ", x, y)); }
    %>
    <% if (cnt > 1) { %><polyline points="<%= pts %>" fill="none" stroke="#7c3aed" stroke-width="3" stroke-linejoin="round"/><% } %>
    <% for (int i = 0; i < cnt; i++) { double x = cnt == 1 ? 212 : 44 + i * (336.0 / (cnt - 1)); double y = 140 - history.get(i).num("percent") * 1.2; %>
      <circle cx="<%= String.format("%.1f", x) %>" cy="<%= String.format("%.1f", y) %>" r="5" fill="<%= history.get(i).num("percent") >= history.get(i).num("pass_percent") ? "#16a34a" : "#e11d48" %>">
        <title><%= h(history.get(i).str("title")) %>: <%= history.get(i).num("percent") %>%</title></circle>
      <text x="<%= String.format("%.1f", x - 4) %>" y="162"><%= i + 1 %></text>
    <% } %>
  </svg>
  <p class="hint">Green dot: passed. Red dot: not passed. Hover a dot for the exam name.
    <% if (history.size() >= 2) { %><b><%= trend > 0 ? "You improved by " + trend + " points since your first exam." : trend < 0 ? "Your latest score is " + (-trend) + " points below your first exam." : "Your latest score matches your first exam." %></b><% } %></p>
  <ol><% for (Row r : history) { %><li><%= h(r.str("title")) %>: <%= r.num("percent") %>% on <%= date(r.get("submitted_at")) %></li><% } %></ol>
  <% } %>
</section>

<section class="card">
  <h2>What to study next</h2>
  <% int shown = 0; for (Row t : topics) { if (t.num("n") >= 2 && t.num("percent") < 60 && shown < 5) { shown++; %>
    <p><b><%= h(t.str("topic")) %></b> <small>(<%= h(t.str("subject")) %>)</small><br>
      You got <%= t.num("ok") %> of <%= t.num("n") %> right (<%= t.num("percent") %>%).
      <a href="/student/practice?subjectId=<%= t.num("subject_id") %>&amp;topic=<%= URLEncoder.encode(t.str("topic"), "UTF-8") %>&amp;count=10">Practise this topic</a></p>
  <% } } %>
  <% if (topics.isEmpty()) { %><p>Not enough data yet. Finish an exam or a practice quiz and your weak topics will show up here.</p>
  <% } else if (shown == 0) { %><p>No weak topic found. Every topic with enough answers is at 60% or better. Keep practising to stay sharp.</p><% } %>
  <p class="hint">Based on all your submitted exams and practice answers. A topic needs at least 2 answers to be judged.</p>
</section>
</div>

<% if (!topics.isEmpty()) { %>
<section class="card">
  <h2>All topics</h2>
  <div class="bars">
  <% for (Row t : topics) { int p = t.num("percent"); %>
    <div class="bar-row wide-label"><span><%= h(t.str("topic")) %></span>
      <div class="track"><div class="fill <%= p >= 70 ? "good" : p >= 40 ? "mid" : "low" %>" style="width:<%= p %>%"></div></div>
      <span><%= t.num("ok") %> / <%= t.num("n") %></span></div>
  <% } %>
  </div>
</section>
<% } %>
<%@ include file="bottom.jspf" %>

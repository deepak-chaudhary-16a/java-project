<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% Row a = (Row) request.getAttribute("attempt"); List<Row> qs = (List<Row>) request.getAttribute("answers");
   int pct = exam.Attempts.percent(a); boolean passed = pct >= a.num("pass_percent");
   int right = 0, wrong = 0, skipped = 0;
   java.util.Map<String, int[]> byTopic = new java.util.TreeMap<>();
   for (Row q : qs) {
     boolean ok = q.get("selected") != null && q.str("selected").equals(q.str("correct"));
     if (q.get("selected") == null) skipped++; else if (ok) right++; else wrong++;
     if (!q.str("topic").isEmpty()) { int[] t = byTopic.computeIfAbsent(q.str("topic"), k -> new int[2]); t[1]++; if (ok) t[0]++; }
   }
   int taken = (Integer) request.getAttribute("taken"), rank = (Integer) request.getAttribute("rank"), below = (Integer) request.getAttribute("below"); %>
<section class="marksheet">
  <div class="ring <%= passed ? "pass" : "fail" %>" style="--p:<%= pct %>"><span><%= pct %>%</span></div>
  <div>
    <h1><%= h(a.str("title")) %></h1>
    <p><%= h(a.str("student")) %>, <%= h(a.str("subject")) %></p>
    <p><%= right %> correct, <%= wrong %> wrong, <%= skipped %> skipped</p>
    <p class="rank"><b>Rank <%= rank %> of <%= taken %></b><%= taken > 1 ? ", ahead of " + (below * 100 / (taken - 1)) + "% of the others" : "" %>. Class average <%= request.getAttribute("classAvg") %>%.</p>
  </div>
  <div class="total"><strong><%= n(a.dec("score")) %><small> / <%= a.num("total") %></small></strong>
    <span class="stamp <%= passed ? "pass" : "fail" %>"><%= passed ? "Passed" : "Not passed" %> with <%= pct %>%</span></div>
</section>
<p class="noprint"><button type="button" data-print>Print or save as PDF</button> <a class="button quiet" href="/home">Back to my exams</a></p>
<% if (!byTopic.isEmpty()) { %>
<section class="card">
  <h2>How you did by topic</h2>
  <div class="bars">
  <% for (java.util.Map.Entry<String, int[]> t : byTopic.entrySet()) { int p = t.getValue()[0] * 100 / t.getValue()[1]; %>
    <div class="bar-row wide-label"><span><%= h(t.getKey()) %></span>
      <div class="track"><div class="fill <%= p >= 70 ? "good" : p >= 40 ? "mid" : "low" %>" style="width:<%= p %>%"></div></div>
      <span><%= t.getValue()[0] %> / <%= t.getValue()[1] %></span></div>
  <% } %>
  </div>
  <p class="hint">See <a href="/student/progress">My progress</a> for weak topics across all your exams and practice.</p>
</section>
<% } %>
<h2>Answer review</h2>
<% for (Row q : qs) { %>
<div class="question shown">
  <p class="stem"><%= q.num("position") %>. <%= h(q.str("body")) %></p>
  <% for (String o : new String[] {"A", "B", "C", "D"}) {
       boolean correct = o.equals(q.str("correct")), picked = o.equals(q.str("selected")); %>
    <div class="option <%= correct ? "right" : picked ? "wrong" : "" %>">
      <span class="bubble <%= picked ? "on" : "" %>"><%= o %></span>
      <span><%= h(q.str("opt_" + o.toLowerCase())) %>
        <% if (correct) { %><em>Correct answer</em><% } %><% if (picked) { %><em>Your answer</em><% } %></span>
    </div>
  <% } %>
  <% if (!q.str("explanation").isEmpty()) { %><p class="explain"><b>Why:</b> <%= h(q.str("explanation")) %></p><% } %>
</div>
<% } %>
<script src="/static/app.js"></script>
<%@ include file="bottom.jspf" %>

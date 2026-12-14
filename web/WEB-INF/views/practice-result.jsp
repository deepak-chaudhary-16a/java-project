<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> graded = (List<Row>) request.getAttribute("graded"); int right = (Integer) request.getAttribute("right");
   int pct = right * 100 / graded.size(); %>
<section class="marksheet">
  <div class="ring <%= pct >= 60 ? "pass" : "fail" %>" style="--p:<%= pct %>"><span><%= pct %>%</span></div>
  <div><h1>Practice done</h1><p><%= right %> right out of <%= graded.size() %>. This was practice, so it is not in your exam record.</p></div>
</section>
<p class="noprint"><a class="button" href="/student/practice">Practise again</a> <a class="button quiet" href="/student/progress">My progress</a></p>
<h2>Review</h2>
<% int i = 0; for (Row q : graded) { i++; %>
<div class="question shown">
  <p class="stem"><%= i %>. <%= h(q.str("body")) %></p>
  <% for (String o : new String[] {"A", "B", "C", "D"}) {
       boolean correct = o.equals(q.str("correct")), picked = o.equals(q.str("selected")); %>
    <div class="option <%= correct ? "right" : picked ? "wrong" : "" %>">
      <span class="bubble <%= picked ? "on" : "" %>"><%= o %></span>
      <span><%= h(q.str("opt_" + o.toLowerCase())) %>
        <% if (correct) { %><em>Correct answer</em><% } %><% if (picked) { %><em>Your answer</em><% } %></span>
    </div>
  <% } %>
  <% if (q.get("selected") == null) { %><p class="hint">You skipped this one.</p><% } %>
  <% if (!q.str("explanation").isEmpty()) { %><p class="explain"><b>Why:</b> <%= h(q.str("explanation")) %></p><% } %>
</div>
<% } %>
<%@ include file="bottom.jspf" %>

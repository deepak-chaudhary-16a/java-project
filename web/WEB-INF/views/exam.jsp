<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% Row a = (Row) request.getAttribute("attempt"); List<Row> qs = (List<Row>) request.getAttribute("answers");
   long left = Math.max(0, exam.Attempts.deadline(a) - System.currentTimeMillis()); %>
<form id="paper" method="post" action="/student/submit" data-left="<%= left %>" data-id="<%= a.num("id") %>">
  <input type="hidden" name="csrf" value="<%= csrf %>">
  <input type="hidden" name="id" value="<%= a.num("id") %>">
  <div class="exam">
    <div>
      <h1><%= h(a.str("title")) %></h1>
      <p id="status" class="notice bad" role="alert" hidden></p>
      <% for (Row q : qs) { %>
      <fieldset class="question" id="q<%= q.num("position") %>" data-qid="<%= q.num("question_id") %>"
                data-marked="<%= q.is("marked") ? 1 : 0 %>">
        <legend>Question <%= q.num("position") %> of <%= qs.size() %></legend>
        <p class="stem"><%= h(q.str("body")) %></p>
        <% for (String o : new String[] {"A", "B", "C", "D"}) { %>
          <label class="option">
            <input type="radio" name="q<%= q.num("question_id") %>" value="<%= o %>" <%= o.equals(q.str("selected")) ? "checked" : "" %>>
            <span class="bubble"><%= o %></span>
            <span><%= h(q.str("opt_" + o.toLowerCase())) %></span>
          </label>
        <% } %>
        <div class="tools">
          <button type="button" class="link clear">Clear answer</button>
          <button type="button" class="link mark">Mark for review</button>
        </div>
      </fieldset>
      <% } %>
      <div class="steps">
        <button type="button" class="quiet" id="prev">Previous</button>
        <button type="button" class="quiet" id="next">Next</button>
      </div>
    </div>
    <aside>
      <p class="clock"><span>Time left</span><output id="clock">--:--</output></p>
      <div class="palette">
        <% for (Row q : qs) { %><button type="button" data-go="<%= q.num("position") %>"><%= q.num("position") %></button><% } %>
      </div>
      <ul class="key"><li class="done">Answered</li><li class="review">For review</li><li>Not answered</li></ul>
      <button id="finish">Submit exam</button>
    </aside>
  </div>
</form>
<script src="/static/app.js"></script>
<%@ include file="bottom.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> subjects = (List<Row>) request.getAttribute("subjects");
   Integer imported = (Integer) request.getAttribute("imported"); List<String> errors = (List<String>) request.getAttribute("errors"); %>
<h1>Import questions from CSV</h1>
<% if (imported != null && imported > 0) { %><p class="notice"><%= imported %> question(s) imported. <a href="/teacher/questions">Open the question bank</a></p><% } %>
<% if (errors != null && !errors.isEmpty()) { %>
  <div class="notice bad" role="alert"><b><%= errors.size() %> problem(s), those rows were skipped:</b>
    <ul><% for (int i = 0; i < Math.min(15, errors.size()); i++) { %><li><%= h(errors.get(i)) %></li><% } %></ul>
    <% if (errors.size() > 15) { %><p>and <%= errors.size() - 15 %> more.</p><% } %></div>
<% } %>
<div class="card">
  <h2>How it works</h2>
  <p>Make the file in Excel or Google Sheets and save it as CSV. One row per question. Columns in this order:</p>
  <pre>question, option A, option B, option C, option D, correct, marks, topic, difficulty, explanation</pre>
  <p class="hint">Only the first six columns are required. Marks default to 1 and difficulty to medium. Up to 500 questions at a time.</p>
  <p><a class="button quiet" href="/teacher/sample.csv">Download a sample file</a></p>
</div>
<form method="post" action="/teacher/import" class="stack wide">
  <input type="hidden" name="csrf" value="<%= csrf %>">
  <label>Subject <select name="subjectId"><% for (Row s : subjects) { %><option value="<%= s.num("id") %>"><%= h(s.str("name")) %></option><% } %></select></label>
  <label>Choose a CSV file <input type="file" id="csvfile" accept=".csv,text/csv,text/plain"></label>
  <label>Or paste the CSV text here <textarea class="code" id="csvtext" name="csv" rows="10" required></textarea></label>
  <button>Import</button>
</form>
<script src="/static/app.js"></script>
<script>
  // Read the chosen file in the browser and put its text into the box above.
  document.getElementById('csvfile').addEventListener('change', e => {
    const f = e.target.files[0];
    if (f) f.text().then(t => { document.getElementById('csvtext').value = t; });
  });
</script>
<%@ include file="bottom.jspf" %>

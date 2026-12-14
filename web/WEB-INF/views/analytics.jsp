<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n, static exam.Html.span" %>
<%@ include file="top.jspf" %>
<% Row e = (Row) request.getAttribute("exam"); int count = (Integer) request.getAttribute("count");
   int[] buckets = (int[]) request.getAttribute("buckets"); List<Row> qs = (List<Row>) request.getAttribute("questions");
   List<Row> flagged = (List<Row>) request.getAttribute("flagged");
   int max = 1; for (int b : buckets) max = Math.max(max, b); %>
<h1>Analytics: <%= h(e.str("title")) %></h1>
<p><%= h(e.str("subject")) %>. <a href="/teacher/results?id=<%= e.num("id") %>">Back to results</a></p>
<% if (count == 0) { %><p class="empty">No student has submitted this exam yet. Analytics appear after the first submission.</p>
<% } else { %>
<div class="stats">
  <div><span>Submitted</span><strong><%= count %></strong></div>
  <div><span>Pass rate</span><strong><%= (Integer) request.getAttribute("passed") * 100 / count %>%</strong></div>
  <div><span>Average / median</span><strong><%= request.getAttribute("avg") %>% / <%= request.getAttribute("median") %>%</strong></div>
  <div><span>Highest / lowest</span><strong><%= request.getAttribute("high") %>% / <%= request.getAttribute("low") %>%</strong></div>
</div>
<p style="color:#e6e3ff">Average time taken: <%= span((Long) request.getAttribute("avgTime")) %> of <%= e.num("duration_min") %> minutes.</p>

<div class="grid2">
  <section class="card">
    <h2>Score spread</h2>
    <div class="histo" role="img" aria-label="Number of students in each 10 percent score band">
      <% for (int i = 0; i < 10; i++) { %><div><b><%= buckets[i] %></b><i style="height:<%= String.format(java.util.Locale.ROOT, "%.2f", buckets[i] * 7.0 / max) %>rem"></i><span><%= i * 10 %>s</span></div><% } %>
    </div>
    <p class="hint">Each bar is a 10 percent band, from 0 to 100. The last band includes 100.</p>
  </section>
  <section class="card">
    <h2>Students to look at</h2>
    <% if (flagged.isEmpty()) { %><p>Nobody left the exam tab 3 or more times.</p>
    <% } else { %><ul><% for (Row f : flagged) { %><li><%= h(f.str("name")) %>: <span class="flag"><%= f.num("tab_switches") %> tab switches</span>, scored <%= exam.Attempts.percent(f) %>%</li><% } %></ul>
    <p class="hint">Switching tabs is not proof of cheating. Use it as a reason to talk to the student.</p><% } %>
  </section>
</div>

<section class="card">
  <h2>Question by question, hardest first</h2>
  <p class="hint">Percent of students who got it right. If many students pick the same wrong option, the question may be confusing or the topic needs revision.</p>
  <div class="scroll"><table>
    <thead><tr><th>Question</th><th>Topic</th><th>Correct</th><th>Skipped</th><th>Most chosen wrong option</th></tr></thead>
    <tbody>
    <% for (Row q : qs) { int p = q.num("percent"); %>
      <tr><td><%= h(q.str("body")) %></td><td><%= h(q.str("topic")) %></td>
        <td style="min-width:10rem"><div class="bar-row wide-label" style="grid-template-columns:1fr 3rem"><div class="track"><div class="fill <%= p >= 70 ? "good" : p >= 40 ? "mid" : "low" %>" style="width:<%= p %>%"></div></div><span><%= p %>%</span></div></td>
        <td><%= q.num("skipped") %> of <%= q.num("n") %></td>
        <td><%= q.str("trap").isEmpty() ? "None" : "Option " + h(q.str("trap")) %></td></tr>
    <% } %>
    </tbody>
  </table></div>
</section>
<% } %>
<%@ include file="bottom.jspf" %>

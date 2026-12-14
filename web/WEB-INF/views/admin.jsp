<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, exam.Db.Row, static exam.Html.h, static exam.Html.n" %>
<%@ include file="top.jspf" %>
<% List<Row> users = (List<Row>) request.getAttribute("users"); List<Row> subjects = (List<Row>) request.getAttribute("subjects"); %>
<% Row st = (Row) request.getAttribute("stats"); long now = System.currentTimeMillis(); %>
<h1>People and subjects</h1>
<div class="stats">
  <div><span>Students</span><strong><%= st.num("students") %></strong></div>
  <div><span>Teachers</span><strong><%= st.num("teachers") %></strong></div>
  <div><span>Exams / questions</span><strong><%= st.num("exams") %> / <%= st.num("questions") %></strong></div>
  <div><span>Exams submitted</span><strong><%= st.num("submitted") %></strong></div>
</div>
<% if (st.num("locked") > 0) { %><p class="notice bad"><%= st.num("locked") %> account(s) are locked after too many wrong passwords. Use Unlock below.</p><% } %>
<p><a class="button quiet" href="/admin/log">Open activity log</a></p>
<h2>Subjects</h2>
<p><% for (Row s : subjects) { %><span class="tag"><%= h(s.str("name")) %>: <%= s.num("questions") %> questions</span> <% } %></p>
<form method="post" action="/admin/subject" class="inline">
  <input type="hidden" name="csrf" value="<%= csrf %>">
  <label>New subject <input name="name" required maxlength="60"></label><button>Add subject</button>
</form>
<h2>Accounts</h2>
<form method="post" action="/admin/user" class="inline">
  <input type="hidden" name="csrf" value="<%= csrf %>">
  <label>Name <input name="name" required></label><label>Email <input type="email" name="email" required></label>
  <label>Password <input type="password" name="password" minlength="6" required></label>
  <label>Role <select name="role"><option value="TEACHER">Teacher</option><option value="STUDENT">Student</option><option value="ADMIN">Admin</option></select></label>
  <button>Add account</button>
</form>
<div class="scroll"><table>
  <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Block</th><th>Set new password</th></tr></thead>
  <tbody>
  <% for (Row u : users) { %>
    <tr><td><%= h(u.str("name")) %></td><td><%= h(u.str("email")) %></td><td><%= u.str("role").toLowerCase() %></td>
      <td><%= !u.is("active") ? "Blocked" : u.time("locked_until") > now ? "Locked" : "Active" %></td>
      <td><% if (u.num("id") != me.num("id")) { %><form method="post" action="/admin/toggle">
        <input type="hidden" name="csrf" value="<%= csrf %>"><input type="hidden" name="id" value="<%= u.num("id") %>">
        <button class="link"><%= u.is("active") ? "Block" : "Unblock" %></button></form><% } %>
        <% if (u.time("locked_until") > now) { %><form method="post" action="/admin/unlock"><input type="hidden" name="csrf" value="<%= csrf %>">
        <input type="hidden" name="id" value="<%= u.num("id") %>"><button class="link">Unlock</button></form><% } %></td>
      <td><form method="post" action="/admin/reset" class="inline tight"><input type="hidden" name="csrf" value="<%= csrf %>">
        <input type="hidden" name="id" value="<%= u.num("id") %>"><input type="password" name="password" minlength="6" placeholder="New password" aria-label="New password for <%= h(u.str("name")) %>" required>
        <button class="quiet">Reset</button></form></td></tr>
  <% } %>
  </tbody>
</table></div>
<%@ include file="bottom.jspf" %>
